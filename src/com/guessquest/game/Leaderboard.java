package com.guessquest.game;

import java.io.Serializable;
import java.util.*;

/**
 * Manages tournament rankings, tie-breaking logic, and co-winner evaluation.
 */
public class Leaderboard {

    /**
     * Immutable snapshot broadcast across the network after each round.
     */
    public static class LeaderboardSnapshot implements Serializable {
        private static final long serialVersionUID = 294012L;

        private final List<PlayerScore> standings;
        private final int roundNumber;
        private final int totalRounds;

        public LeaderboardSnapshot(List<PlayerScore> standings, int roundNumber, int totalRounds) {
            this.standings = standings;
            this.roundNumber = roundNumber;
            this.totalRounds = totalRounds;
        }

        public List<PlayerScore> getStandings() {
            return standings;
        }

        public int getRoundNumber() {
            return roundNumber;
        }

        public int getTotalRounds() {
            return totalRounds;
        }
    }

    private final Map<String, PlayerScore> scores = new LinkedHashMap<>();

    public synchronized void registerPlayer(String username) {
        String key = username.trim().toLowerCase();
        if (!scores.containsKey(key)) {
            scores.put(key, new PlayerScore(username.trim()));
        }
    }

    public synchronized void removePlayer(String username) {
        scores.remove(username.trim().toLowerCase());
    }

    public synchronized void recordRoundScore(String username, int solveRank, double solveTimeSeconds, int roundDurationSeconds) {
        String key = username.trim().toLowerCase();
        PlayerScore score = scores.get(key);
        if (score == null) {
            score = new PlayerScore(username.trim());
            scores.put(key, score);
        }
        score.recordRound(solveRank, solveTimeSeconds, roundDurationSeconds);
    }

    public synchronized List<PlayerScore> getRankedScores() {
        List<PlayerScore> list = new ArrayList<>(scores.values());
        Collections.sort(list);
        return list;
    }

    /**
     * Determines the tournament winner(s).
     * If multiple players have equal total scores, rounds won, and total solve times,
     * they are co-winners.
     */
    public synchronized List<PlayerScore> getWinners() {
        List<PlayerScore> ranked = getRankedScores();
        if (ranked.isEmpty()) {
            return Collections.emptyList();
        }

        List<PlayerScore> winners = new ArrayList<>();
        PlayerScore top = ranked.get(0);
        winners.add(top);

        for (int i = 1; i < ranked.size(); i++) {
            PlayerScore candidate = ranked.get(i);
            // Strict equality on all 3 criteria
            if (candidate.compareTo(top) == 0) {
                winners.add(candidate);
            } else {
                break;
            }
        }
        return winners;
    }

    public synchronized void resetAllScores() {
        for (PlayerScore ps : scores.values()) {
            ps.resetForNewMatch();
        }
    }

    public synchronized LeaderboardSnapshot getSnapshot(int roundNumber, int totalRounds) {
        return new LeaderboardSnapshot(getRankedScores(), roundNumber, totalRounds);
    }

    public synchronized int getPlayerCount() {
        return scores.size();
    }
}
