package com.guessquest.common;

import com.guessquest.game.Leaderboard;
import java.io.Serializable;
import java.util.List;

/**
 * Public summary broadcast to all players when a round terminates.
 * Formally reveals the secret target and delivers the current leaderboard standings.
 */
public class RoundEndInfo implements Serializable {

    private static final long serialVersionUID = 294006L;

    private final int roundNumber;
    private final String secretAnswer;
    private final String reason;
    private final List<PlayerInfo> solvers;
    private final boolean hasNextRound;
    private final Leaderboard.LeaderboardSnapshot leaderboardSnapshot;

    public RoundEndInfo(int roundNumber, String secretAnswer, String reason,
                        List<PlayerInfo> solvers, boolean hasNextRound,
                        Leaderboard.LeaderboardSnapshot leaderboardSnapshot) {
        this.roundNumber = roundNumber;
        this.secretAnswer = secretAnswer;
        this.reason = reason;
        this.solvers = solvers;
        this.hasNextRound = hasNextRound;
        this.leaderboardSnapshot = leaderboardSnapshot;
    }

    public int getRoundNumber() {
        return roundNumber;
    }

    public String getSecretAnswer() {
        return secretAnswer;
    }

    public String getReason() {
        return reason;
    }

    public List<PlayerInfo> getSolvers() {
        return solvers;
    }

    public boolean isHasNextRound() {
        return hasNextRound;
    }

    public Leaderboard.LeaderboardSnapshot getLeaderboardSnapshot() {
        return leaderboardSnapshot;
    }

    @Override
    public String toString() {
        return "RoundEndInfo{" +
                "round=" + roundNumber +
                ", secretAnswer='" + secretAnswer + '\'' +
                ", reason='" + reason + '\'' +
                ", solversCount=" + (solvers != null ? solvers.size() : 0) +
                ", hasNextRound=" + hasNextRound +
                '}';
    }
}
