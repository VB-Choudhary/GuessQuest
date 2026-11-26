package com.guessquest.server;

import com.guessquest.common.Message;
import com.guessquest.common.MessageType;
import com.guessquest.common.PlayerInfo;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.net.SocketException;
import java.util.UUID;

/**
 * Dedicated socket worker thread per connected client.
 * Manages deserialization, unique handshake validation, and thread-safe packet transmission.
 */
public class ClientHandler implements Runnable {

    private final String id;
    private final Socket socket;
    private final GameServer server;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private volatile boolean running = true;
    private String username;
    private long lastHeartbeatMillis;

    public ClientHandler(Socket socket, GameServer server) {
        this.id = UUID.randomUUID().toString();
        this.socket = socket;
        this.server = server;
        this.lastHeartbeatMillis = System.currentTimeMillis();
    }

    @Override
    public void run() {
        Thread.currentThread().setName("Thread-ClientHandler-" + id.substring(0, 8));
        try {
            // Note: ObjectOutputStream must be created and flushed FIRST before ObjectInputStream to avoid stream header deadlock
            this.out = new ObjectOutputStream(socket.getOutputStream());
            this.out.flush();
            this.in = new ObjectInputStream(socket.getInputStream());

            // 1. Initial Handshake: Must receive JOIN_REQUEST
            Object firstObj = in.readObject();
            if (!(firstObj instanceof Message) || ((Message) firstObj).getType() != MessageType.JOIN_REQUEST) {
                sendDirect(new Message(MessageType.JOIN_REJECT, "SERVER", "Protocol violation: Expected JOIN_REQUEST."));
                close();
                return;
            }

            Message joinMsg = (Message) firstObj;
            String requestedUsername = (String) joinMsg.getPayload();

            PlayerInfo player;
            try {
                player = server.getLobby().addPlayer(id, requestedUsername);
                this.username = player.getUsername();
                Thread.currentThread().setName("Thread-Client-" + username);
            } catch (LobbyException e) {
                sendDirect(new Message(MessageType.JOIN_REJECT, "SERVER", e.getMessage()));
                close();
                return;
            }

            // Accept connection and notify all players
            sendDirect(new Message(MessageType.JOIN_ACCEPT, "SERVER", player));
            server.onClientJoined(this);

            // 2. Continuous incoming message loop
            while (running) {
                try {
                    Object obj = in.readObject();
                    if (obj instanceof Message) {
                        Message msg = (Message) obj;
                        this.lastHeartbeatMillis = System.currentTimeMillis();

                        if (msg.getType() == MessageType.PONG) {
                            continue; // Heartbeat acknowledged
                        }

                        // Authoritative validation: Verify sender identity matches connection
                        server.handleClientMessage(this, msg);
                    }
                } catch (ClassNotFoundException e) {
                    System.err.println("[ClientHandler:" + username + "] Deserialization error: " + e.getMessage());
                }
            }

        } catch (EOFException | SocketException e) {
            // Normal abrupt client disconnect (window closed or network lost)
            System.out.println("[ClientHandler] Client disconnected: " + (username != null ? username : socket.getRemoteSocketAddress()));
        } catch (Exception e) {
            System.err.println("[ClientHandler] Exception in client loop for " + username + ": " + e.getMessage());
        } finally {
            close();
            server.onClientDisconnected(this);
        }
    }

    /**
     * Thread-safe packet dispatch to this specific client.
     */
    public synchronized void sendMessage(Message message) {
        if (!running || out == null || socket == null || socket.isClosed()) {
            return;
        }
        try {
            out.reset(); // Crucial: Resets ObjectOutputStream cache to ensure fresh serialization of updated states
            out.writeObject(message);
            out.flush();
        } catch (IOException e) {
            if (running) {
                System.err.println("[ClientHandler:" + username + "] Write failed: " + e.getMessage());
            }
            close();
        }
    }

    private synchronized void sendDirect(Message message) throws IOException {
        out.reset();
        out.writeObject(message);
        out.flush();
    }

    public void close() {
        if (!running) {
            return;
        }
        running = false;
        try {
            if (in != null) in.close();
        } catch (IOException ignored) {}
        try {
            if (out != null) out.close();
        } catch (IOException ignored) {}
        try {
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException ignored) {}
    }

    public String getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public long getLastHeartbeatMillis() {
        return lastHeartbeatMillis;
    }
}
