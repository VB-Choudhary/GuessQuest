package com.guessquest.server;

import com.guessquest.common.GameSettings;
import com.guessquest.common.PlayerInfo;

import java.util.*;

/**
 * Thread-safe Lobby state repository.
 * Enforces room rules, unique usernames, host authority, and readiness validation.
 */
public class Lobby {

    private final Map<String, PlayerInfo> players = new LinkedHashMap<>();
    private String hostId;
    private GameSettings settings = new GameSettings();
    private boolean gameInProgress = false;

    /**
     * Attempts to register a new player in the lobby.
     * Enforces case-insensitive username uniqueness.
     */
    public synchronized PlayerInfo addPlayer(String id, String username) throws LobbyException {
        if (gameInProgress) {
            throw new LobbyException("Match is currently in progress. Please wait for the current game to conclude.");
        }

        String trimmed = username.trim();
        for (PlayerInfo existing : players.values()) {
            if (existing.getUsername().equalsIgnoreCase(trimmed)) {
                throw new LobbyException("Username '" + trimmed + "' is already taken in this lobby.");
            }
        }

        boolean isFirst = players.isEmpty();
        if (isFirst) {
            this.hostId = id;
        }

        PlayerInfo player = new PlayerInfo(id, trimmed, isFirst);
        players.put(id, player);
        return player;
    }

    /**
     * Unregisters a player and promotes a new host if the original host disconnects.
     */
    public synchronized PlayerInfo removePlayer(String id) {
        PlayerInfo removed = players.remove(id);
        if (removed != null && id.equals(hostId)) {
            // Elect the next player as host
            if (!players.isEmpty()) {
                String nextHostId = players.keySet().iterator().next();
                this.hostId = nextHostId;
                PlayerInfo newHost = players.get(nextHostId);
                newHost.setHost(true);
                newHost.setReady(true);
                System.out.println("[Lobby] Host reassigned to: " + newHost.getUsername());
            } else {
                this.hostId = null;
            }
        }
        return removed;
    }

    public synchronized void toggleReady(String id) {
        PlayerInfo player = players.get(id);
        if (player != null) {
            player.setReady(!player.isReady());
        }
    }

    public synchronized void updateSettings(String requesterId, GameSettings newSettings) throws LobbyException {
        if (!requesterId.equals(hostId)) {
            throw new LobbyException("Only the lobby host can modify game settings.");
        }
        if (gameInProgress) {
            throw new LobbyException("Cannot modify settings while a game is running.");
        }
        this.settings = newSettings;
    }

    /**
     * Validates that all prerequisites to start a match are satisfied:
     * 1. Requester must be Host.
     * 2. Minimum of 2 players required.
     * 3. All non-host players must have toggled Ready.
     */
    public synchronized void validateCanStart(String requesterId) throws LobbyException {
        if (!requesterId.equals(hostId)) {
            throw new LobbyException("Only the lobby host can start the game.");
        }
        if (players.size() < 2) {
            throw new LobbyException("At least 2 players are required to start a multiplayer match.");
        }
        for (PlayerInfo player : players.values()) {
            if (!player.isReady()) {
                throw new LobbyException("Cannot start: Player '" + player.getUsername() + "' is not ready.");
            }
        }
    }

    public synchronized String kickPlayer(String requesterId, String targetUsername) throws LobbyException {
        if (!requesterId.equals(hostId)) {
            throw new LobbyException("Only the host has permissions to kick players.");
        }
        for (Map.Entry<String, PlayerInfo> entry : players.entrySet()) {
            if (entry.getValue().getUsername().equalsIgnoreCase(targetUsername.trim())) {
                if (entry.getKey().equals(hostId)) {
                    throw new LobbyException("Host cannot kick themselves.");
                }
                return entry.getKey();
            }
        }
        throw new LobbyException("Player '" + targetUsername + "' was not found in the lobby.");
    }

    public synchronized void resetPlayerRoundStates() {
        for (PlayerInfo p : players.values()) {
            p.resetForNewRound();
        }
    }

    public synchronized PlayerInfo getPlayer(String id) {
        return players.get(id);
    }

    public synchronized List<PlayerInfo> getPlayerList() {
        return new ArrayList<>(players.values());
    }

    public synchronized int getPlayerCount() {
        return players.size();
    }

    public synchronized String getHostId() {
        return hostId;
    }

    public synchronized GameSettings getSettings() {
        return settings;
    }

    public synchronized boolean isGameInProgress() {
        return gameInProgress;
    }

    public synchronized void setGameInProgress(boolean gameInProgress) {
        this.gameInProgress = gameInProgress;
    }
}
