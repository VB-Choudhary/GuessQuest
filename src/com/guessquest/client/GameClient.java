package com.guessquest.client;

import com.guessquest.common.Message;
import com.guessquest.common.MessageType;
import com.guessquest.common.PlayerInfo;

import javax.swing.SwingUtilities;
import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketException;

/**
 * Network client for GuessQuest.
 * Handles TCP socket connection, daemon listener thread, and thread-safe packet dispatch.
 * All incoming events are delivered onto the Swing Event Dispatch Thread (EDT).
 */
public class GameClient {

    public interface ClientListener {
        void onMessageReceived(Message message);
        void onConnectionLost(String reason);
    }

    private final String host;
    private final int port;
    private final String username;

    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private Thread listenerThread;
    private volatile boolean connected = false;
    private PlayerInfo localPlayer;
    private ClientListener listener;

    public GameClient(String host, int port, String username) {
        this.host = host;
        this.port = port;
        this.username = username.trim();
    }

    public void setListener(ClientListener listener) {
        this.listener = listener;
    }

    /**
     * Connects to the host server with a 5000ms timeout and completes the handshake.
     * Note: Must NOT be called directly on the EDT to prevent UI freezing.
     */
    public PlayerInfo connect() throws ConnectionException {
        try {
            this.socket = new Socket();
            this.socket.setTcpNoDelay(true);
            this.socket.connect(new InetSocketAddress(host, port), 5000);

            // ObjectOutputStream must be flushed first to send stream header
            this.out = new ObjectOutputStream(socket.getOutputStream());
            this.out.flush();
            this.in = new ObjectInputStream(socket.getInputStream());

            // 1. Send Handshake JOIN_REQUEST
            out.writeObject(new Message(MessageType.JOIN_REQUEST, username, username));
            out.flush();

            // 2. Await Handshake Response
            Object responseObj = in.readObject();
            if (!(responseObj instanceof Message)) {
                throw new ConnectionException("Malformed handshake response from server.");
            }

            Message response = (Message) responseObj;
            if (response.getType() == MessageType.JOIN_REJECT) {
                String error = (String) response.getPayload();
                disconnect();
                throw new ConnectionException("Join Rejected: " + error);
            }

            if (response.getType() != MessageType.JOIN_ACCEPT) {
                throw new ConnectionException("Unexpected response type: " + response.getType());
            }

            this.localPlayer = (PlayerInfo) response.getPayload();
            this.connected = true;

            // 3. Start background listener daemon thread
            this.listenerThread = new Thread(this::runListenerLoop, "Thread-ClientListener-" + username);
            this.listenerThread.setDaemon(true);
            this.listenerThread.start();

            return localPlayer;

        } catch (ConnectionException e) {
            disconnect();
            throw e;
        } catch (Exception e) {
            disconnect();
            throw new ConnectionException("Failed to connect to " + host + ":" + port + " (" + e.getMessage() + ")", e);
        }
    }

    private void runListenerLoop() {
        while (connected) {
            try {
                Object obj = in.readObject();
                if (obj instanceof Message) {
                    Message msg = (Message) obj;

                    // Automatically respond to server heartbeat PING
                    if (msg.getType() == MessageType.PING) {
                        send(new Message(MessageType.PONG, username));
                        continue;
                    }

                    // Dispatch all network events to the Swing Event Dispatch Thread (EDT)
                    if (listener != null) {
                        SwingUtilities.invokeLater(() -> listener.onMessageReceived(msg));
                    }
                }
            } catch (EOFException | SocketException e) {
                if (connected) {
                    notifyConnectionLost("Connection to server was lost.");
                }
                break;
            } catch (Exception e) {
                if (connected) {
                    notifyConnectionLost("Network communication error: " + e.getMessage());
                }
                break;
            }
        }
        disconnect();
    }

    private void notifyConnectionLost(String reason) {
        connected = false;
        if (listener != null) {
            SwingUtilities.invokeLater(() -> listener.onConnectionLost(reason));
        }
    }

    /**
     * Thread-safe packet sending.
     */
    public synchronized void send(Message message) {
        if (!connected || out == null) {
            return;
        }
        try {
            out.reset();
            out.writeObject(message);
            out.flush();
        } catch (IOException e) {
            notifyConnectionLost("Failed to write to server: " + e.getMessage());
        }
    }

    public synchronized void disconnect() {
        if (!connected && socket == null) {
            return;
        }
        connected = false;
        try {
            if (out != null) out.close();
        } catch (IOException ignored) {}
        try {
            if (in != null) in.close();
        } catch (IOException ignored) {}
        try {
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException ignored) {}
    }

    public boolean isConnected() {
        return connected;
    }

    public synchronized PlayerInfo getLocalPlayer() {
        return localPlayer;
    }

    public synchronized void setLocalPlayer(PlayerInfo localPlayer) {
        this.localPlayer = localPlayer;
    }

    public String getUsername() {
        return username;
    }
}
