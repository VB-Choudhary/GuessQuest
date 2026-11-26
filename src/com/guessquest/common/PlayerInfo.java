package com.guessquest.common;

import java.io.Serializable;
import java.util.Objects;

/**
 * Snapshot of a player's public identity and current match status.
 */
public class PlayerInfo implements Serializable {

    private static final long serialVersionUID = 294002L;

    private final String id;
    private final String username;
    private boolean isHost;
    private boolean isReady;
    private boolean isSolved;
    private int solveRank;
    private double solveTimeSeconds;

    public PlayerInfo(String id, String username, boolean isHost) {
        this(id, username, isHost, isHost);
    }

    public PlayerInfo(String id, String username, boolean isHost, boolean isReady) {
        this.id = id;
        this.username = username;
        this.isHost = isHost;
        this.isReady = isReady;
        this.isSolved = false;
        this.solveRank = 0;
        this.solveTimeSeconds = 0.0;
    }

    public PlayerInfo copy() {
        PlayerInfo copy = new PlayerInfo(id, username, isHost, isReady);
        copy.setSolved(isSolved);
        copy.setSolveRank(solveRank);
        copy.setSolveTimeSeconds(solveTimeSeconds);
        return copy;
    }

    public String getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public boolean isHost() {
        return isHost;
    }

    public void setHost(boolean host) {
        isHost = host;
    }

    public boolean isReady() {
        return isReady;
    }

    public void setReady(boolean ready) {
        isReady = ready;
    }

    public boolean isSolved() {
        return isSolved;
    }

    public void setSolved(boolean solved) {
        isSolved = solved;
    }

    public int getSolveRank() {
        return solveRank;
    }

    public void setSolveRank(int solveRank) {
        this.solveRank = solveRank;
    }

    public double getSolveTimeSeconds() {
        return solveTimeSeconds;
    }

    public void setSolveTimeSeconds(double solveTimeSeconds) {
        this.solveTimeSeconds = solveTimeSeconds;
    }

    public void resetForNewRound() {
        this.isSolved = false;
        this.solveRank = 0;
        this.solveTimeSeconds = 0.0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PlayerInfo that = (PlayerInfo) o;
        return Objects.equals(username.toLowerCase(), that.username.toLowerCase());
    }

    @Override
    public int hashCode() {
        return username.toLowerCase().hashCode();
    }

    @Override
    public String toString() {
        return username + (isHost ? " [HOST]" : "") + (isReady ? " (Ready)" : " (Waiting)");
    }
}
