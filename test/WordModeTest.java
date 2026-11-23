package test;

import com.guessquest.common.GameSettings;
import com.guessquest.common.GuessFeedback;
import com.guessquest.common.RoundClue;
import com.guessquest.game.WordMode;
import com.guessquest.game.WordRepository;

/**
 * Unit tests for WordMode strategy.
 */
public class WordModeTest {

    public static void main(String[] args) {
        System.out.println("[Test] Running WordModeTest...");

        WordRepository repo = new WordRepository();
        WordMode mode = new WordMode(repo);
        GameSettings settings = new GameSettings(GameSettings.ModeType.WORD, 3, 60, 1, 100);
        mode.startRound(1, settings);

        String secret = mode.getSecretAnswer();
        assertTrue(secret != null && !secret.isEmpty(), "Secret word must exist");

        // 1. Public clue
        RoundClue clue = mode.getPublicClue();
        assertEquals("Guess the Word", clue.getModeName(), "Mode name");
        assertEquals(secret.length(), clue.getLetterCount(), "Letter count");
        assertFalse(clue.getPrimaryPrompt().replace(" ", "").equals(secret), "Scrambled letters should not equal original");

        // 2. Length mismatch
        GuessFeedback fbLen = mode.evaluateGuess("P1", "A", 5.0, 0);
        assertFalse(fbLen.isCorrect(), "Single char guess rejected");
        assertTrue(fbLen.getFeedbackText().contains("Length mismatch"), "Length mismatch feedback");

        // 3. Case-insensitive correct guess
        GuessFeedback fbCorrect = mode.evaluateGuess("P1", secret.toLowerCase(), 12.0, 0);
        assertTrue(fbCorrect.isCorrect(), "Case-insensitive guess must be correct");
        assertTrue(mode.isSolved("P1"), "Player marked solved");

        // 4. Progressive hints at 40% (24s) and 70% (42s)
        assertFalse(mode.canProvideProgressiveHint(10.0), "No hint at 10s");
        assertTrue(mode.canProvideProgressiveHint(25.0), "Hint 1 available after 40%");
        String hint1 = mode.getProgressiveHint(25.0);
        assertTrue(hint1.contains("Starts with"), "Hint 1 reveals starting letter");

        assertFalse(mode.canProvideProgressiveHint(30.0), "Hint 2 not yet available at 30s");
        assertTrue(mode.canProvideProgressiveHint(43.0), "Hint 2 available after 70%");
        String hint2 = mode.getProgressiveHint(43.0);
        assertTrue(hint2.contains("Ends with"), "Hint 2 reveals ending letter");

        System.out.println("[Test] WordModeTest: All assertions passed!");
    }

    private static void assertTrue(boolean cond, String msg) {
        if (!cond) throw new AssertionError("FAILED: " + msg);
    }

    private static void assertFalse(boolean cond, String msg) {
        if (cond) throw new AssertionError("FAILED: " + msg);
    }

    private static void assertEquals(Object expected, Object actual, String msg) {
        if (!expected.equals(actual)) throw new AssertionError("FAILED: " + msg + " (Expected " + expected + ", Got " + actual + ")");
    }
}
