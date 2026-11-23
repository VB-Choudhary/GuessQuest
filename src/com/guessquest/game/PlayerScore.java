package com.guessquest.game;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Tracks a player's cumulative tournament points, rounds won, and solve times.
 */
public class PlayerScore implements Serializable, Comparable<PlayerScore> {

    private static final long serialVersionUID = 294011L;

    private final String username;
    private int totalScore;
    private int roundsWon;
    private double totalSolveTimeSeconds;
    private final List<Integer> roundScores = new ArrayList<>();
    private ScoreCalculator.ScoreBreakdown lastRoundBreakdown;

    public PlayerScore(String username) {
        this.username = username;
        this.totalScore = 0;
        this.roundsWon = 0;
        this.totalSolveTimeSeconds = 0.0;
        this.lastRoundBreakdown = new ScoreCalculator.ScoreBreakdown(0, 0, 0);
    }

    public void recordRound(int solveRank, double solveTimeSeconds, int roundDurationSeconds) {
        ScoreCalculator.ScoreBreakdown breakdown = ScoreCalculator.calculate(solveRank, solveTimeSeconds, roundDurationSeconds);
        this.lastRoundBreakdown = breakdown;
        this.roundScores.add(breakdown.getTotalPoints());
        this.totalScore += breakdown.getTotalPoints();

        if (solveRank == 1) {
            this.roundsWon++;
        }

        if (solveRank > 0) {
            this.totalSolveTimeSeconds += solveTimeSeconds;
        } else {
            // For unsolved rounds, add full duration to total time
            this.totalSolveTimeSeconds += roundDurationSeconds;
        }
    }

    public void resetForNewMatch() {
        this.totalScore = 0;
        this.roundsWon = 0;
        this.totalSolveTimeSeconds = 0.0;
        this.roundScores.clear();
        this.lastRoundBreakdown = new ScoreCalculator.ScoreBreakdown(0, 0, 0);
    }

    public String getUsername() {
        return username;
    }

    public int getTotalScore() {
        return totalScore;
    }

    public int getRoundsWon() {
        return roundsWon;
    }

    public double getTotalSolveTimeSeconds() {
        return totalSolveTimeSeconds;
    }

    public List<Integer> getRoundScores() {
        return new ArrayList<>(roundScores);
    }

    public ScoreCalculator.ScoreBreakdown getLastRoundBreakdown() {
        return lastRoundBreakdown;
    }

    /**
     * 3-Tier Tie-Breaking Comparison:
     * 1. Total score (descending)
     * 2. Rounds won (descending)
     * 3. Total solve time (ascending: faster is better)
     */
    @Override
    public int compareTo(PlayerScore other) {
        if (other == null) return -1;

        // 1. Total Score (descending)
        if (this.totalScore != other.totalScore) {
            return Integer.compare(other.totalScore, this.totalScore);
        }

        // 2. Rounds Won (descending)
        if (this.roundsWon != other.roundsWon) {
            return Integer.compare(other.roundsWon, this.roundsWon);
        }

        // 3. Total Solve Time (ascending: lower time ranks higher)
        return Double.compare(this.totalSolveTimeSeconds, other.totalSolveTimeSeconds);
    }

    @Override
    public String toString() {
        return username + ": " + totalScore + " pts (Wins: " + roundsWon + ", Time: " +
                String.format("%.1f", totalSolveTimeSeconds) + "s)";
    }
}
