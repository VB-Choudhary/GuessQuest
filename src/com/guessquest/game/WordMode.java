package com.guessquest.game;

import com.guessquest.common.GameSettings;
import com.guessquest.common.GuessFeedback;
import com.guessquest.common.RoundClue;

import java.util.*;

/**
 * Strategy implementation for 'Guess the Word'.
 * Selects an authoritative secret word from the repository, scrambles its characters,
 * and tracks word length, category, and progressive letter reveals.
 */
public class WordMode implements GameMode {

    private final WordRepository wordRepository;
    private final Random random = new Random();
    private final Set<String> solvedPlayers = Collections.synchronizedSet(new HashSet<>());

    private String secretWord;
    private String category;
    private String scrambledWord;
    private int currentRound;
    private int totalRounds;
    private int durationSeconds;
    private int hintStage = 0; // 0 = none, 1 = first letter, 2 = first & last letter

    public WordMode(WordRepository wordRepository) {
        this.wordRepository = wordRepository;
    }

    @Override
    public void startRound(int roundNumber, GameSettings settings) {
        this.currentRound = roundNumber;
        this.totalRounds = settings.getTotalRounds();
        this.durationSeconds = settings.getRoundDurationSeconds();
        this.solvedPlayers.clear();
        this.hintStage = 0;

        WordRepository.WordEntry entry = wordRepository.getRandomWord();
        this.secretWord = entry.getWord();
        this.category = entry.getCategory();
        this.scrambledWord = scramble(secretWord);

        System.out.println("[WordMode] Round " + roundNumber + " initialized. Secret: " + secretWord + " (Category: " + category + ", Scrambled: " + scrambledWord + ")");
    }

    private String scramble(String word) {
        if (word == null || word.length() <= 1) {
            return word;
        }

        List<Character> chars = new ArrayList<>();
        for (char c : word.toCharArray()) {
            chars.add(c);
        }

        StringBuilder sb = new StringBuilder();
        int attempts = 0;
        do {
            Collections.shuffle(chars, random);
            sb.setLength(0);
            for (char c : chars) {
                sb.append(c);
            }
            attempts++;
        } while (sb.toString().equalsIgnoreCase(word) && attempts < 10);

        // Separate characters with spaces for clean puzzle display
        StringBuilder formatted = new StringBuilder();
        for (int i = 0; i < sb.length(); i++) {
            formatted.append(sb.charAt(i));
            if (i < sb.length() - 1) {
                formatted.append(" ");
            }
        }
        return formatted.toString();
    }

    @Override
    public RoundClue getPublicClue() {
        return new RoundClue(
                currentRound,
                totalRounds,
                getModeName(),
                durationSeconds,
                category,
                scrambledWord,
                secretWord.length(),
                "Unscramble the " + secretWord.length() + "-letter word in category [" + category + "]"
        );
    }

    @Override
    public GuessFeedback evaluateGuess(String playerId, String guessInput, double elapsedSeconds, int currentSolveCount) {
        if (solvedPlayers.contains(playerId)) {
            return new GuessFeedback(guessInput, true, "You have already solved this round!", elapsedSeconds, 0);
        }

        if (guessInput == null || guessInput.trim().isEmpty()) {
            return new GuessFeedback("", false, "Please enter your guess.", elapsedSeconds, 0);
        }

        String cleaned = guessInput.trim().toUpperCase();

        if (cleaned.length() != secretWord.length()) {
            return new GuessFeedback(cleaned, false,
                    "Length mismatch! The mystery word has " + secretWord.length() + " letters.", elapsedSeconds, 0);
        }

        if (cleaned.equalsIgnoreCase(secretWord)) {
            solvedPlayers.add(playerId);
            int rank = currentSolveCount + 1;
            return new GuessFeedback(cleaned, true,
                    "CORRECT! The word was " + secretWord + " (Solved in " + String.format("%.1f", elapsedSeconds) + "s)!", elapsedSeconds, rank);
        } else {
            return new GuessFeedback(cleaned, false,
                    "'" + cleaned + "' is incorrect! Keep unscrambling.", elapsedSeconds, 0);
        }
    }

    @Override
    public boolean isSolved(String playerId) {
        return solvedPlayers.contains(playerId);
    }

    @Override
    public String getSecretAnswer() {
        return secretWord;
    }

    @Override
    public String getModeName() {
        return "Guess the Word";
    }

    @Override
    public boolean canProvideProgressiveHint(double elapsedSeconds) {
        if (hintStage == 0 && elapsedSeconds >= durationSeconds * 0.40) {
            return true;
        }
        if (hintStage == 1 && elapsedSeconds >= durationSeconds * 0.70 && secretWord.length() >= 4) {
            return true;
        }
        return false;
    }

    @Override
    public String getProgressiveHint(double elapsedSeconds) {
        if (hintStage == 0) {
            hintStage = 1;
            return "Letter Hint: Starts with '" + secretWord.charAt(0) + "' (" + secretWord.length() + " letters total)";
        } else if (hintStage == 1) {
            hintStage = 2;
            return "Letter Hint: Ends with '" + secretWord.charAt(secretWord.length() - 1) + "'!";
        }
        return "";
    }

    @Override
    public void reset() {
        solvedPlayers.clear();
        hintStage = 0;
    }
}
