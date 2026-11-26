package com.guessquest.ui;

import com.guessquest.client.ConnectionException;
import com.guessquest.client.GameClient;
import com.guessquest.common.*;
import com.guessquest.server.GameServer;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Top-level application frame for GuessQuest.
 * Coordinates CardLayout navigation between Start, Host Dashboard, Lobby, and Game screens.
 * Routes network events from GameClient directly to the active panels on the EDT.
 */
public class MainFrame extends JFrame implements GameClient.ClientListener {

    public static final String SCREEN_START          = "START";
    public static final String SCREEN_HOST           = "HOST";
    public static final String SCREEN_JOIN           = "JOIN";
    public static final String SCREEN_HOST_DASHBOARD = "HOST_DASHBOARD";
    public static final String SCREEN_LOBBY          = "LOBBY";
    public static final String SCREEN_GAME           = "GAME";
    public static final String SCREEN_WINNER         = "WINNER";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel containerPanel = new JPanel(cardLayout);

    private StartPanel startPanel;
    private HostSetupPanel hostSetupPanel;
    private JoinPanel joinPanel;
    private HostDashboardPanel hostDashboardPanel;
    private LobbyPanel lobbyPanel;
    private GamePanel gamePanel;
    private WinnerPanel winnerPanel;

    private GameServer activeServer;
    private GameClient activeClient;
    private String activeHostUsername = "Host_294";
    private String currentTitleUsername;
    private Boolean currentTitleIsHost;

    public MainFrame() {
        super("GuessQuest — Multiplayer Number & Word Game (Roll 294)");
        initWindow();
    }

    private void initWindow() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(860, 660);
        setMinimumSize(new Dimension(740, 560));
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BG_PRIMARY);

        loadWindowIcons();

        // Instantiate panels
        startPanel = new StartPanel(this);
        hostSetupPanel = new HostSetupPanel(this);
        joinPanel = new JoinPanel(this);
        hostDashboardPanel = new HostDashboardPanel(this);
        lobbyPanel = new LobbyPanel(this);
        gamePanel = new GamePanel(this);
        winnerPanel = new WinnerPanel(this);

        containerPanel.setBackground(Theme.BG_PRIMARY);
        containerPanel.add(startPanel, SCREEN_START);
        containerPanel.add(hostSetupPanel, SCREEN_HOST);
        containerPanel.add(joinPanel, SCREEN_JOIN);
        containerPanel.add(hostDashboardPanel, SCREEN_HOST_DASHBOARD);
        containerPanel.add(lobbyPanel, SCREEN_LOBBY);
        containerPanel.add(gamePanel, SCREEN_GAME);
        containerPanel.add(winnerPanel, SCREEN_WINNER);

        add(containerPanel, BorderLayout.CENTER);
        showScreen(SCREEN_START);
    }

    private void loadWindowIcons() {
        int[] sizes = {16, 32, 48, 64, 128, 256};
        List<Image> icons = new ArrayList<>();

        for (int size : sizes) {
            String pathBranding = "/resources/branding/icon-" + size + ".png";
            String pathIcons = "/resources/icons/icon-" + size + ".png";
            InputStream is = getClass().getResourceAsStream(pathBranding);
            if (is == null) {
                is = getClass().getResourceAsStream(pathIcons);
            }
            if (is != null) {
                try (InputStream stream = is) {
                    BufferedImage img = ImageIO.read(stream);
                    if (img != null) {
                        icons.add(img);
                    }
                } catch (Exception ignored) {}
            }
        }

        if (!icons.isEmpty()) {
            setIconImages(icons);
        }
    }

    public void showScreen(String screenName) {
        if (SCREEN_START.equals(screenName)) {
            setTitle("GuessQuest — Multiplayer Number & Word Game (Roll 294)");
            currentTitleUsername = null;
            currentTitleIsHost = null;
        } else if (currentTitleUsername != null && currentTitleIsHost != null) {
            updateWindowTitle(currentTitleUsername, currentTitleIsHost);
        }
        cardLayout.show(containerPanel, screenName);
    }

    public void updateWindowTitle(String username, boolean isHost) {
        this.currentTitleUsername = username;
        this.currentTitleIsHost = isHost;
        String role = isHost ? "HOST" : "PLAYER";
        setTitle("GuessQuest - " + username + " [" + role + "]");
    }

    public void startServerAndOpenDashboard(int port) {
        startServerAndOpenDashboard(port, "Host_294");
    }

    /**
     * Initializes and starts the authoritative GameServer on the chosen port with designated host.
     */
    public void startServerAndOpenDashboard(int port, String hostUsername) {
        try {
            this.activeHostUsername = (hostUsername != null && !hostUsername.isBlank()) ? hostUsername.trim() : "Host_294";
            if (activeServer != null && activeServer.isRunning()) {
                activeServer.stop();
            }
            activeServer = new GameServer(port);
            activeServer.setDesignatedHostUsername(this.activeHostUsername);
            activeServer.start();

            hostDashboardPanel.setServer(activeServer);
            showScreen(SCREEN_HOST_DASHBOARD);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Failed to bind server to port " + port + ":\n" + e.getMessage() +
                            "\n\nMake sure the port is not already in use by another application.",
                    "Server Launch Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Connects the local host player to their own running server instance.
     */
    public void connectAsHostPlayer(int port) {
        connectClient("127.0.0.1", port, activeHostUsername);
    }

    /**
     * Asynchronously connects a GameClient off the EDT to keep UI fully responsive.
     */
    public void connectClient(String host, int port, String username) {
        Thread connectThread = new Thread(() -> {
            try {
                if (activeClient != null) {
                    activeClient.disconnect();
                }

                GameClient client = new GameClient(host, port, username);
                client.setListener(this);
                PlayerInfo localPlayer = client.connect();

                SwingUtilities.invokeLater(() -> {
                    this.activeClient = client;
                    updateWindowTitle(localPlayer.getUsername(), localPlayer.isHost());
                    lobbyPanel.setClient(client);
                    gamePanel.setClient(client);
                    winnerPanel.setClient(client);
                    showScreen(SCREEN_LOBBY);
                });

            } catch (ConnectionException ex) {
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this,
                            ex.getMessage(),
                            "Connection Failed",
                            JOptionPane.ERROR_MESSAGE);
                });
            }
        }, "Thread-ClientConnectWorker");
        connectThread.setDaemon(true);
        connectThread.start();
    }

    // --- GameClient.ClientListener Implementation (Dispatched to EDT) ---

    @Override
    public void onMessageReceived(Message message) {
        switch (message.getType()) {
            case LOBBY_UPDATE:
                if (message.getPayload() instanceof GameServer.LobbySnapshot) {
                    GameServer.LobbySnapshot snapshot = (GameServer.LobbySnapshot) message.getPayload();
                    if (activeClient != null) {
                        for (PlayerInfo p : snapshot.getPlayers()) {
                            if (p.getUsername().equalsIgnoreCase(activeClient.getUsername())) {
                                activeClient.setLocalPlayer(p);
                                updateWindowTitle(p.getUsername(), p.isHost());
                                break;
                            }
                        }
                    }
                    lobbyPanel.updateLobbyState(snapshot);
                    if (hostDashboardPanel != null) {
                        hostDashboardPanel.refreshPlayerList(snapshot.getPlayers());
                    }
                }
                break;

            case ROUND_START:
                if (message.getPayload() instanceof RoundClue) {
                    showScreen(SCREEN_GAME);
                    gamePanel.onRoundStart((RoundClue) message.getPayload());
                }
                break;

            case ROUND_TICK:
                if (message.getPayload() instanceof Integer) {
                    gamePanel.onTick((Integer) message.getPayload());
                }
                break;

            case ROUND_HINT:
                if (message.getPayload() instanceof String) {
                    gamePanel.onHint((String) message.getPayload());
                }
                break;

            case GUESS_FEEDBACK:
                if (message.getPayload() instanceof GuessFeedback) {
                    gamePanel.onGuessFeedback((GuessFeedback) message.getPayload());
                }
                break;

            case PLAYER_SOLVED:
                if (message.getPayload() instanceof PlayerInfo) {
                    gamePanel.onPlayerSolved((PlayerInfo) message.getPayload());
                }
                break;

            case ROUND_END:
                if (message.getPayload() instanceof RoundEndInfo) {
                    gamePanel.onRoundEnd((RoundEndInfo) message.getPayload());
                }
                break;

            case MATCH_OVER:
                if (message.getPayload() instanceof MatchResult) {
                    winnerPanel.onMatchOver((MatchResult) message.getPayload());
                    showScreen(SCREEN_WINNER);
                }
                break;

            case KICKED:
                JOptionPane.showMessageDialog(this,
                        (String) message.getPayload(),
                        "Disconnected by Host",
                        JOptionPane.WARNING_MESSAGE);
                showScreen(SCREEN_START);
                break;

            case SERVER_SHUTDOWN:
                JOptionPane.showMessageDialog(this,
                        "The game server has shut down.",
                        "Server Closed",
                        JOptionPane.INFORMATION_MESSAGE);
                showScreen(SCREEN_START);
                break;

            default:
                break;
        }
    }

    @Override
    public void onConnectionLost(String reason) {
        JOptionPane.showMessageDialog(this,
                reason,
                "Disconnected",
                JOptionPane.ERROR_MESSAGE);
        showScreen(SCREEN_START);
    }
}
