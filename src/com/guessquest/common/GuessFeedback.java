package com.guessquest.common;

import java.io.Serializable;

/**
 * Server-generated private evaluation returned to a guessing player.
 */
public class GuessFeedback implements Serializable {

    private static final long serialVersionUID = 294005L;

    private final String guess;
    private final boolean correct;
    private final String feedbackText;
    private final double elapsedSeconds;
    private final int solveRank;

    public GuessFeedback(String guess, boolean correct, String feedbackText, double elapsedSeconds, int solveRank) {
        this.guess = guess;
        this.correct = correct;
        this.feedbackText = feedbackText;
        this.elapsedSeconds = elapsedSeconds;
        this.solveRank = solveRank;
    }

    public String getGuess() {
        return guess;
    }

    public boolean isCorrect() {
        return correct;
    }

    public String getFeedbackText() {
        return feedbackText;
    }

    public double getElapsedSeconds() {
        return elapsedSeconds;
    }

    public int getSolveRank() {
        return solveRank;
    }

    @Override
    public String toString() {
        return "GuessFeedback{" +
                "guess='" + guess + '\'' +
                ", correct=" + correct +
                ", feedbackText='" + feedbackText + '\'' +
                ", solveRank=" + solveRank +
                '}';
    }
}
