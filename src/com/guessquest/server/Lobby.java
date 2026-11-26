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
    private String designatedHostUsername;
    private GameSettings settings = new GameSettings();
    private boolean gameInProgress = false;

    public synchronized void setDesignatedHostUsername(String designatedHostUsername) {
        this.designatedHostUsername = designatedHostUsername;
        if (designatedHostUsername != null && !designatedHostUsername.isBlank()) {
            for (PlayerInfo p : players.values()) {
                if (p.getUsername().equalsIgnoreCase(designatedHostUsername.trim())) {
                    this.hostId = p.getId();
                    p.setHost(true);
                    p.setReady(true);
                } else {
                    p.setHost(false);
                }
            }
        }
    }

    public synchronized String getDesignatedHostUsername() {
        return designatedHostUsername;
    }

    public synchronized boolean isHostPresent() {
        return hostId != null && players.containsKey(hostId);
    }

    /**
     * Attempts to register a new player in the lobby.
     * Enforces case-insensitive username uniqueness.
     * Accurately assigns host role based on designatedHostUsername or first player fallback.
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

        boolean isHost;
        if (designatedHostUsername != null && !designatedHostUsername.isBlank()) {
            isHost = trimmed.equalsIgnoreCase(designatedHostUsername.trim());
            if (isHost) {
                this.hostId = id;
            }
        } else {
            isHost = players.isEmpty();
            if (isHost) {
                this.hostId = id;
            }
        }

        PlayerInfo player = new PlayerInfo(id, trimmed, isHost, isHost);
        players.put(id, player);
        return player;
    }

    /**
     * Unregisters a player and promotes a new host only if no designated host was specified.
     */
    public synchronized PlayerInfo removePlayer(String id) {
        PlayerInfo removed = players.remove(id);
        if (removed != null && id.equals(hostId)) {
            this.hostId = null;
            if (designatedHostUsername == null || designatedHostUsername.isBlank()) {
                // Elect the next player as host only in ad-hoc non-designated lobbies
                if (!players.isEmpty()) {
                    String nextHostId = players.keySet().iterator().next();
                    this.hostId = nextHostId;
                    PlayerInfo newHost = players.get(nextHostId);
                    newHost.setHost(true);
                    newHost.setReady(true);
                    System.out.println("[Lobby] Host reassigned to: " + newHost.getUsername());
                }
            }
        }
        return removed;
    }

    public synchronized void toggleReady(String id) {
        PlayerInfo player = players.get(id);
        if (player != null) {
            // Host is always considered ready; non-host players toggle
            if (id.equals(hostId)) {
                player.setReady(true);
            } else {
                player.setReady(!player.isReady());
            }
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
     * 1. Host must be present in the lobby.
     * 2. Requester must be Host.
     * 3. Minimum of 2 players required.
     * 4. All players in the lobby must have toggled Ready.
     */
    public synchronized void validateCanStart(String requesterId) throws LobbyException {
        if (!isHostPresent()) {
            throw new LobbyException("Cannot start: The game host is not currently in the lobby.");
        }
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

    public synchronized boolean canStartGame() {
        if (!isHostPresent() || players.size() < 2) {
            return false;
        }
        for (PlayerInfo p : players.values()) {
            if (!p.isReady()) {
                return false;
            }
        }
        return true;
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
        List<PlayerInfo> list = new ArrayList<>(players.size());
        for (PlayerInfo p : players.values()) {
            list.add(p.copy());
        }
        return list;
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
