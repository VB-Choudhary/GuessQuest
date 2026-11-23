package com.guessquest.game;

import com.guessquest.common.GameSettings;
import com.guessquest.common.GuessFeedback;
import com.guessquest.common.RoundClue;

/**
 * Strategy contract for all game modes in GuessQuest.
 * Guarantees polymorphism so RoundManager never requires mode-specific if/else checks.
 */
public interface GameMode {

    /**
     * Prepares and initializes secret targets and puzzles for a new round.
     */
    void startRound(int roundNumber, GameSettings settings);

    /**
     * Returns the public puzzle clue safe for client display (never reveals secret answer).
     */
    RoundClue getPublicClue();

    /**
     * Evaluates a player's raw guess input against the authorative secret answer.
     */
    GuessFeedback evaluateGuess(String playerId, String guessInput, double elapsedSeconds, int currentSolveCount);

    /**
     * Checks whether a specific player has already solved this round's puzzle.
     */
    boolean isSolved(String playerId);

    /**
     * Returns the secret answer (only invoked when round terminates).
     */
    String getSecretAnswer();

    /**
     * Display name of this mode.
     */
    String getModeName();

    /**
     * Checks if a progressive hint is available based on elapsed round time.
     */
    boolean canProvideProgressiveHint(double elapsedSeconds);

    /**
     * Generates a progressive hint string for broadcast.
     */
    String getProgressiveHint(double elapsedSeconds);

    /**
     * Clears solver state and resets for subsequent rounds.
     */
    void reset();
}
