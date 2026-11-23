package test;

import com.guessquest.common.GameSettings;
import com.guessquest.common.GuessFeedback;
import com.guessquest.common.RoundClue;
import com.guessquest.game.NumberMode;

/**
 * Unit tests for NumberMode strategy.
 */
public class NumberModeTest {

    public static void main(String[] args) {
        System.out.println("[Test] Running NumberModeTest...");

        NumberMode mode = new NumberMode();
        GameSettings settings = new GameSettings(GameSettings.ModeType.NUMBER, 3, 60, 10, 50);
        mode.startRound(1, settings);

        // 1. Verify target in range
        int target = Integer.parseInt(mode.getSecretAnswer());
        assertTrue(target >= 10 && target <= 50, "Target must be between 10 and 50 (Got: " + target + ")");

        // 2. Public clue never contains target
        RoundClue clue = mode.getPublicClue();
        assertFalse(clue.getPrimaryPrompt().contains(String.valueOf(target)), "Public clue must not leak target");
        assertEquals("Guess the Number", clue.getModeName(), "Mode name");

        // 3. Directional feedback
        if (target > 10) {
            GuessFeedback fbLow = mode.evaluateGuess("P1", "10", 5.0, 0);
            assertFalse(fbLow.isCorrect(), "10 should be low if target > 10");
            assertTrue(fbLow.getFeedbackText().contains("LOW"), "Should say LOW");
        }

        if (target < 50) {
            GuessFeedback fbHigh = mode.evaluateGuess("P1", "50", 10.0, 0);
            assertFalse(fbHigh.isCorrect(), "50 should be high if target < 50");
            assertTrue(fbHigh.getFeedbackText().contains("HIGH"), "Should say HIGH");
        }

        // 4. Out of range input
        GuessFeedback fbOutOfRange = mode.evaluateGuess("P1", "999", 12.0, 0);
        assertFalse(fbOutOfRange.isCorrect(), "Out of range guess rejected");
        assertTrue(fbOutOfRange.getFeedbackText().contains("Out of range"), "Out of range notice");

        // 5. Correct guess
        GuessFeedback fbCorrect = mode.evaluateGuess("P1", String.valueOf(target), 15.0, 0);
        assertTrue(fbCorrect.isCorrect(), "Exact target guess must be CORRECT");
        assertEquals(1, fbCorrect.getSolveRank(), "Rank #1");
        assertTrue(mode.isSolved("P1"), "Player marked solved");

        // 6. Progressive parity hint
        assertFalse(mode.canProvideProgressiveHint(10.0), "No hint at 10s (needs 30s for 60s round)");
        assertTrue(mode.canProvideProgressiveHint(31.0), "Hint available after 50% elapsed");
        String hint = mode.getProgressiveHint(31.0);
        assertTrue(hint.contains("Parity Hint"), "Should provide parity hint");
        assertFalse(mode.canProvideProgressiveHint(35.0), "Hint should not repeat");

        System.out.println("[Test] NumberModeTest: All assertions passed!");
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
