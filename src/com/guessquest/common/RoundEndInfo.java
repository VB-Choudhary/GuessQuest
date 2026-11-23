package com.guessquest.common;

import java.io.Serializable;
import java.util.List;

/**
 * Public summary broadcast to all players when a round terminates.
 * Formally reveals the secret target that was concealed during the round.
 */
public class RoundEndInfo implements Serializable {

    private static final long serialVersionUID = 294006L;

    private final int roundNumber;
    private final String secretAnswer;
    private final String reason;
    private final List<PlayerInfo> solvers;
    private final boolean hasNextRound;

    public RoundEndInfo(int roundNumber, String secretAnswer, String reason, List<PlayerInfo> solvers, boolean hasNextRound) {
        this.roundNumber = roundNumber;
        this.secretAnswer = secretAnswer;
        this.reason = reason;
        this.solvers = solvers;
        this.hasNextRound = hasNextRound;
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
