package com.guessquest.game;

import com.guessquest.common.GameSettings;
import com.guessquest.common.GuessFeedback;
import com.guessquest.common.RoundClue;

import java.util.Collections;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

/**
 * Strategy implementation for 'Guess the Number'.
 * Authoritatively generates a secret number and returns higher/lower directional hints.
 */
public class NumberMode implements GameMode {

    private final Random random = new Random();
    private final Set<String> solvedPlayers = Collections.synchronizedSet(new HashSet<>());

    private int secretTarget;
    private int minRange;
    private int maxRange;
    private int currentRound;
    private int totalRounds;
    private int durationSeconds;
    private boolean hintGiven = false;

    @Override
    public void startRound(int roundNumber, GameSettings settings) {
        this.currentRound = roundNumber;
        this.totalRounds = settings.getTotalRounds();
        this.durationSeconds = settings.getRoundDurationSeconds();
        this.minRange = settings.getNumberMin();
        this.maxRange = Math.max(minRange + 5, settings.getNumberMax());

        // Generate authoritative secret number [minRange, maxRange]
        this.secretTarget = minRange + random.nextInt((maxRange - minRange) + 1);
        this.solvedPlayers.clear();
        this.hintGiven = false;

        System.out.println("[NumberMode] Round " + roundNumber + " initialized. Target: " + secretTarget + " (Range: " + minRange + ".." + maxRange + ")");
    }

    @Override
    public RoundClue getPublicClue() {
        String prompt = "Find the secret number between " + minRange + " and " + maxRange;
        return new RoundClue(
                currentRound,
                totalRounds,
                getModeName(),
                durationSeconds,
                "Numeric Range",
                prompt,
                0,
                "Enter any number from " + minRange + " to " + maxRange
        );
    }

    @Override
    public GuessFeedback evaluateGuess(String playerId, String guessInput, double elapsedSeconds, int currentSolveCount) {
        if (solvedPlayers.contains(playerId)) {
            return new GuessFeedback(guessInput, true, "You have already solved this round!", elapsedSeconds, 0);
        }

        if (guessInput == null || guessInput.trim().isEmpty()) {
            return new GuessFeedback("", false, "Please enter a valid numeric guess.", elapsedSeconds, 0);
        }

        int guessedNumber;
        try {
            guessedNumber = Integer.parseInt(guessInput.trim());
        } catch (NumberFormatException e) {
            return new GuessFeedback(guessInput.trim(), false, "Invalid input: '" + guessInput.trim() + "' is not an integer.", elapsedSeconds, 0);
        }

        if (guessedNumber < minRange || guessedNumber > maxRange) {
            return new GuessFeedback(String.valueOf(guessedNumber), false,
                    "Out of range! Guess must be between " + minRange + " and " + maxRange + ".", elapsedSeconds, 0);
        }

        if (guessedNumber == secretTarget) {
            solvedPlayers.add(playerId);
            int rank = currentSolveCount + 1;
            return new GuessFeedback(String.valueOf(guessedNumber), true,
                    "CORRECT! The number was " + secretTarget + " (Solved in " + String.format("%.1f", elapsedSeconds) + "s)!", elapsedSeconds, rank);
        } else if (guessedNumber < secretTarget) {
            return new GuessFeedback(String.valueOf(guessedNumber), false,
                    "Too LOW! (" + guessedNumber + " < Secret)", elapsedSeconds, 0);
        } else {
            return new GuessFeedback(String.valueOf(guessedNumber), false,
                    "Too HIGH! (" + guessedNumber + " > Secret)", elapsedSeconds, 0);
        }
    }

    @Override
    public boolean isSolved(String playerId) {
        return solvedPlayers.contains(playerId);
    }

    @Override
    public String getSecretAnswer() {
        return String.valueOf(secretTarget);
    }

    @Override
    public String getModeName() {
        return "Guess the Number";
    }

    @Override
    public boolean canProvideProgressiveHint(double elapsedSeconds) {
        // Offer parity hint halfway through the round duration
        return !hintGiven && (elapsedSeconds >= durationSeconds * 0.50);
    }

    @Override
    public String getProgressiveHint(double elapsedSeconds) {
        hintGiven = true;
        boolean isEven = (secretTarget % 2 == 0);
        return "Parity Hint: The secret number is " + (isEven ? "EVEN" : "ODD") + "!";
    }

    @Override
    public void reset() {
        solvedPlayers.clear();
        hintGiven = false;
    }
}
