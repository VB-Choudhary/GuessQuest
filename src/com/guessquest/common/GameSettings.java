package com.guessquest.common;

import java.io.Serializable;

/**
 * Host-configurable parameters for a GuessQuest game session.
 */
public class GameSettings implements Serializable {

    private static final long serialVersionUID = 294003L;

    public enum ModeType {
        NUMBER("Guess the Number"),
        WORD("Guess the Word");

        private final String displayName;

        ModeType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }

        @Override
        public String toString() {
            return displayName;
        }
    }

    private ModeType mode;
    private int totalRounds;
    private int roundDurationSeconds;
    private int numberMin;
    private int numberMax;

    public GameSettings() {
        // Defaults
        this.mode = ModeType.NUMBER;
        this.totalRounds = 3;
        this.roundDurationSeconds = 60;
        this.numberMin = 1;
        this.numberMax = 100;
    }

    public GameSettings(ModeType mode, int totalRounds, int roundDurationSeconds, int numberMin, int numberMax) {
        this.mode = mode;
        this.totalRounds = totalRounds;
        this.roundDurationSeconds = roundDurationSeconds;
        this.numberMin = numberMin;
        this.numberMax = numberMax;
    }

    public ModeType getMode() {
        return mode;
    }

    public void setMode(ModeType mode) {
        this.mode = mode;
    }

    public int getTotalRounds() {
        return totalRounds;
    }

    public void setTotalRounds(int totalRounds) {
        this.totalRounds = Math.max(1, Math.min(10, totalRounds));
    }

    public int getRoundDurationSeconds() {
        return roundDurationSeconds;
    }

    public void setRoundDurationSeconds(int roundDurationSeconds) {
        this.roundDurationSeconds = Math.max(15, Math.min(300, roundDurationSeconds));
    }

    public int getNumberMin() {
        return numberMin;
    }

    public void setNumberMin(int numberMin) {
        this.numberMin = numberMin;
    }

    public int getNumberMax() {
        return numberMax;
    }

    public void setNumberMax(int numberMax) {
        this.numberMax = numberMax;
    }

    @Override
    public String toString() {
        return "GameSettings{" +
                "mode=" + mode +
                ", totalRounds=" + totalRounds +
                ", roundDurationSeconds=" + roundDurationSeconds +
                ", numberRange=[" + numberMin + ".." + numberMax + "]" +
                '}';
    }
}
