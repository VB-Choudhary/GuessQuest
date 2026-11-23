package com.guessquest.common;

import java.io.Serializable;

/**
 * Public puzzle information broadcast to clients at the start of a round.
 * Strictly authorative: NEVER contains the secret answer.
 */
public class RoundClue implements Serializable {

    private static final long serialVersionUID = 294004L;

    private final int roundNumber;
    private final int totalRounds;
    private final String modeName;
    private final int durationSeconds;
    private final String category;
    private final String primaryPrompt;
    private final int letterCount;
    private String hintText;

    public RoundClue(int roundNumber, int totalRounds, String modeName, int durationSeconds,
                     String category, String primaryPrompt, int letterCount, String hintText) {
        this.roundNumber = roundNumber;
        this.totalRounds = totalRounds;
        this.modeName = modeName;
        this.durationSeconds = durationSeconds;
        this.category = category;
        this.primaryPrompt = primaryPrompt;
        this.letterCount = letterCount;
        this.hintText = hintText;
    }

    public int getRoundNumber() {
        return roundNumber;
    }

    public int getTotalRounds() {
        return totalRounds;
    }

    public String getModeName() {
        return modeName;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }

    public String getCategory() {
        return category;
    }

    public String getPrimaryPrompt() {
        return primaryPrompt;
    }

    public int getLetterCount() {
        return letterCount;
    }

    public String getHintText() {
        return hintText;
    }

    public void setHintText(String hintText) {
        this.hintText = hintText;
    }

    @Override
    public String toString() {
        return "RoundClue{" +
                "round=" + roundNumber + "/" + totalRounds +
                ", mode='" + modeName + '\'' +
                ", prompt='" + primaryPrompt + '\'' +
                ", hint='" + hintText + '\'' +
                '}';
    }
}
