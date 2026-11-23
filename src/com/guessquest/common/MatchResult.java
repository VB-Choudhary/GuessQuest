package com.guessquest.common;

import com.guessquest.game.PlayerScore;

import java.io.Serializable;
import java.util.List;

/**
 * Summary of a finished tournament match.
 * Broadcast with MessageType.MATCH_OVER.
 */
public class MatchResult implements Serializable {

    private static final long serialVersionUID = 294013L;

    private final String modeName;
    private final int totalRounds;
    private final List<PlayerScore> winners;
    private final List<PlayerScore> finalStandings;
    private final boolean tie;
    private final long matchTimestamp;

    public MatchResult(String modeName, int totalRounds, List<PlayerScore> winners,
                       List<PlayerScore> finalStandings, boolean tie) {
        this.modeName = modeName;
        this.totalRounds = totalRounds;
        this.winners = winners;
        this.finalStandings = finalStandings;
        this.tie = tie;
        this.matchTimestamp = System.currentTimeMillis();
    }

    public String getModeName() {
        return modeName;
    }

    public int getTotalRounds() {
        return totalRounds;
    }

    public List<PlayerScore> getWinners() {
        return winners;
    }

    public List<PlayerScore> getFinalStandings() {
        return finalStandings;
    }

    public boolean isTie() {
        return tie;
    }

    public long getMatchTimestamp() {
        return matchTimestamp;
    }

    public String getWinnerDisplayString() {
        if (winners.isEmpty()) {
            return "No Winner";
        }
        if (tie && winners.size() > 1) {
            StringBuilder sb = new StringBuilder("Co-Winners: ");
            for (int i = 0; i < winners.size(); i++) {
                sb.append(winners.get(i).getUsername());
                if (i < winners.size() - 1) sb.append(" & ");
            }
            return sb.toString();
        }
        return "Winner: " + winners.get(0).getUsername();
    }

    @Override
    public String toString() {
        return "MatchResult{" +
                "mode='" + modeName + '\'' +
                ", rounds=" + totalRounds +
                ", winners=" + getWinnerDisplayString() +
                ", standingsCount=" + (finalStandings != null ? finalStandings.size() : 0) +
                '}';
    }
}
