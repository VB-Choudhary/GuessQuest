package com.guessquest.game;

import java.io.Serializable;

/**
 * Pure, deterministic score calculation engine for GuessQuest.
 * Calculates solve-order base points and time bonuses proportional to remaining seconds.
 * 100% side-effect free and testable.
 */
public final class ScoreCalculator {

    private ScoreCalculator() {
        // Utility class
    }

    /**
     * Immutable breakdown of points awarded for a round.
     */
    public static class ScoreBreakdown implements Serializable {
        private static final long serialVersionUID = 294010L;

        private final int basePoints;
        private final int timeBonus;
        private final int totalPoints;

        public ScoreBreakdown(int basePoints, int timeBonus, int totalPoints) {
            this.basePoints = basePoints;
            this.timeBonus = timeBonus;
            this.totalPoints = totalPoints;
        }

        public int getBasePoints() {
            return basePoints;
        }

        public int getTimeBonus() {
            return timeBonus;
        }

        public int getTotalPoints() {
            return totalPoints;
        }

        @Override
        public String toString() {
            return totalPoints + " pts (Base: " + basePoints + ", Time Bonus: +" + timeBonus + ")";
        }
    }

    /**
     * Calculates the round score based on solve order rank and solve speed.
     *
     * @param solveRank            1 for first solver, 2 for second, etc. 0 if unsolved.
     * @param solveTimeSeconds     Seconds elapsed before solving.
     * @param roundDurationSeconds Total allotted time for the round.
     * @return ScoreBreakdown containing base points, time bonus, and total round score.
     */
    public static ScoreBreakdown calculate(int solveRank, double solveTimeSeconds, int roundDurationSeconds) {
        if (solveRank <= 0 || solveTimeSeconds < 0 || roundDurationSeconds <= 0) {
            return new ScoreBreakdown(0, 0, 0);
        }

        // 1. Solve Order Base Points
        int basePoints;
        switch (solveRank) {
            case 1:
                basePoints = 100;
                break;
            case 2:
                basePoints = 70;
                break;
            case 3:
                basePoints = 50;
                break;
            case 4:
                basePoints = 30;
                break;
            default:
                basePoints = 10;
                break;
        }

        // 2. Proportional Time Bonus (up to 50 bonus points)
        double remainingSeconds = Math.max(0.0, (double) roundDurationSeconds - solveTimeSeconds);
        int timeBonus = (int) Math.round((remainingSeconds / (double) roundDurationSeconds) * 50.0);
        timeBonus = Math.max(0, Math.min(50, timeBonus));

        int total = basePoints + timeBonus;
        return new ScoreBreakdown(basePoints, timeBonus, total);
    }
}
