package com.guessquest.server;

import com.guessquest.common.*;
import com.guessquest.game.RoundManager;
import com.guessquest.game.WordRepository;

import java.io.IOException;
import java.io.Serializable;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.function.Consumer;

/**
 * Authoritative GuessQuest TCP Game Server.
 * Runs acceptor loop, heartbeat monitor, client broadcast routing, and lobby lifecycle.
 */
public class GameServer {

    /**
     * DTO for atomic lobby synchronization across clients.
     */
    public static class LobbySnapshot implements Serializable {
        private static final long serialVersionUID = 294007L;
        private final List<PlayerInfo> players;
        private final GameSettings settings;
        private final boolean gameInProgress;

        public LobbySnapshot(List<PlayerInfo> players, GameSettings settings, boolean gameInProgress) {
            this.players = players;
            this.settings = settings;
            this.gameInProgress = gameInProgress;
        }

        public List<PlayerInfo> getPlayers() {
            return players;
        }

        public GameSettings getSettings() {
            return settings;
        }

        public boolean isGameInProgress() {
            return gameInProgress;
        }
    }

    private final int port;
    private final ConcurrentHashMap<String, ClientHandler> clients = new ConcurrentHashMap<>();
    private final Lobby lobby = new Lobby();
    private final WordRepository wordRepository = new WordRepository();
    private final RoundManager roundManager;

    private ServerSocket serverSocket;
    private Thread acceptorThread;
    private volatile boolean running = false;
    private Consumer<String> logListener;

    private final ScheduledExecutorService heartbeatExecutor = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "Thread-ServerHeartbeat");
        t.setDaemon(true);
        return t;
    });

    public GameServer(int port) {
        this.port = port;
        this.roundManager = new RoundManager(this, wordRepository);
    }

    public void setDesignatedHostUsername(String username) {
        lobby.setDesignatedHostUsername(username);
    }

    public synchronized void start() throws IOException {
        if (running) {
            return;
        }
        this.serverSocket = new ServerSocket(port);
        this.running = true;

        log("Server started on listening port " + port);

        // Start Acceptor Thread
        this.acceptorThread = new Thread(this::runAcceptorLoop, "Thread-ServerAcceptor");
        this.acceptorThread.setDaemon(true);
        this.acceptorThread.start();

        // Start Heartbeat PING monitor (every 5 seconds)
        heartbeatExecutor.scheduleAtFixedRate(this::checkHeartbeats, 5, 5, TimeUnit.SECONDS);
    }

    private void runAcceptorLoop() {
        while (running) {
            try {
                Socket clientSocket = serverSocket.accept();
                clientSocket.setTcpNoDelay(true); // Disable Nagle's algorithm for instant game packet delivery
                log("Incoming TCP connection from " + clientSocket.getRemoteSocketAddress());

                ClientHandler handler = new ClientHandler(clientSocket, this);
                Thread handlerThread = new Thread(handler);
                handlerThread.setDaemon(true);
                handlerThread.start();

            } catch (IOException e) {
                if (running) {
                    log("Acceptor error: " + e.getMessage());
                }
            }
        }
    }

    private void checkHeartbeats() {
        long now = System.currentTimeMillis();
        for (ClientHandler client : clients.values()) {
            if (now - client.getLastHeartbeatMillis() > 20000) { // 20s timeout
                log("Client '" + client.getUsername() + "' timed out (no heartbeat response). Disconnecting.");
                client.close();
            } else {
                client.sendMessage(new Message(MessageType.PING, "SERVER"));
            }
        }
    }

    public void onClientJoined(ClientHandler handler) {
        clients.put(handler.getId(), handler);
        log("Player '" + handler.getUsername() + "' joined the lobby.");
        broadcastLobbyUpdate();
    }

    public void onClientDisconnected(ClientHandler handler) {
        clients.remove(handler.getId());
        PlayerInfo removed = lobby.removePlayer(handler.getId());
        if (removed != null) {
            log("Player '" + removed.getUsername() + "' left the lobby.");
            roundManager.onPlayerDisconnected(removed.getUsername());
            broadcastLobbyUpdate();
        }
    }

    /**
     * Authoritative message router: validates client identity and checks domain logic.
     */
    public void handleClientMessage(ClientHandler handler, Message message) {
        try {
            switch (message.getType()) {
                case READY_TOGGLE:
                    lobby.toggleReady(handler.getId());
                    broadcastLobbyUpdate();
                    break;

                case SETTINGS_UPDATE:
                    if (message.getPayload() instanceof GameSettings) {
                        lobby.updateSettings(handler.getId(), (GameSettings) message.getPayload());
                        log("Lobby settings updated by Host.");
                        broadcastLobbyUpdate();
                    }
                    break;

                case START_GAME_REQUEST:
                    lobby.validateCanStart(handler.getId());
                    lobby.setGameInProgress(true);
                    log("Host started the multiplayer match.");
                    roundManager.startMatch(lobby.getSettings());
                    break;

                case GUESS_SUBMIT:
                    if (message.getPayload() instanceof String) {
                        roundManager.submitGuess(handler.getId(), (String) message.getPayload());
                    }
                    break;

                case KICK_REQUEST:
                    if (message.getPayload() instanceof String) {
                        String targetUser = (String) message.getPayload();
                        String targetId = lobby.kickPlayer(handler.getId(), targetUser);
                        ClientHandler targetHandler = clients.get(targetId);
                        if (targetHandler != null) {
                            targetHandler.sendMessage(new Message(MessageType.KICKED, "SERVER", "You were kicked by the host."));
                            targetHandler.close();
                            log("Host kicked player '" + targetUser + "'.");
                        }
                    }
                    break;

                case PLAY_AGAIN_REQUEST:
                    if (handler.getId().equals(lobby.getHostId())) {
                        log("Host initiated Play Again. Restarting match...");
                        roundManager.restartMatch();
                    }
                    break;

                default:
                    log("Unhandled message type: " + message.getType());
                    break;
            }
        } catch (LobbyException e) {
            handler.sendMessage(new Message(MessageType.LOBBY_UPDATE, "SERVER",
                    new LobbySnapshot(lobby.getPlayerList(), lobby.getSettings(), lobby.isGameInProgress())));
            // Send feedback
            log("Lobby validation rejected action from '" + handler.getUsername() + "': " + e.getMessage());
            handler.sendMessage(new Message(MessageType.GUESS_FEEDBACK, "SERVER",
                    new GuessFeedback("", false, e.getMessage(), 0, 0)));
        } catch (Exception e) {
            log("Error handling client message from '" + handler.getUsername() + "': " + e.getMessage());
        }
    }

    public void broadcast(Message message) {
        for (ClientHandler client : clients.values()) {
            client.sendMessage(message);
        }
    }

    public void sendToPlayer(String playerId, Message message) {
        ClientHandler handler = clients.get(playerId);
        if (handler != null) {
            handler.sendMessage(message);
        }
    }

    public void broadcastLobbyUpdate() {
        LobbySnapshot snapshot = new LobbySnapshot(
                lobby.getPlayerList(),
                lobby.getSettings(),
                lobby.isGameInProgress()
        );
        broadcast(new Message(MessageType.LOBBY_UPDATE, "SERVER", snapshot));
    }

    public synchronized void stop() {
        if (!running) {
            return;
        }
        running = false;
        log("Stopping server...");

        broadcast(new Message(MessageType.SERVER_SHUTDOWN, "SERVER", "Host server has closed."));

        for (ClientHandler client : clients.values()) {
            client.close();
        }
        clients.clear();

        roundManager.shutdown();
        heartbeatExecutor.shutdownNow();

        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException ignored) {}

        log("Server stopped successfully.");
    }

    public Lobby getLobby() {
        return lobby;
    }

    public RoundManager getRoundManager() {
        return roundManager;
    }

    public int getPort() {
        return port;
    }

    public boolean isRunning() {
        return running;
    }

    public void setLogListener(Consumer<String> listener) {
        this.logListener = listener;
    }

    private void log(String message) {
        System.out.println("[GameServer] " + message);
        if (logListener != null) {
            logListener.accept(message);
        }
    }
}
