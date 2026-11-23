package test;

import com.guessquest.game.ScoreCalculator;

/**
 * Unit tests for deterministic score calculation engine.
 */
public class ScoreCalculatorTest {

    public static void main(String[] args) {
        System.out.println("[Test] Running ScoreCalculatorTest...");

        // 1. First solve at 15s in 60s round -> Remaining = 45s. Base = 100, Bonus = round((45/60)*50) = 38 -> Total = 138
        ScoreCalculator.ScoreBreakdown b1 = ScoreCalculator.calculate(1, 15.0, 60);
        assertEquals(100, b1.getBasePoints(), "1st rank base points");
        assertEquals(38, b1.getTimeBonus(), "1st rank time bonus at 15s/60s");
        assertEquals(138, b1.getTotalPoints(), "1st rank total points");

        // 2. Second solve at 36s in 60s round -> Remaining = 24s. Base = 70, Bonus = round((24/60)*50) = 20 -> Total = 90
        ScoreCalculator.ScoreBreakdown b2 = ScoreCalculator.calculate(2, 36.0, 60);
        assertEquals(70, b2.getBasePoints(), "2nd rank base points");
        assertEquals(20, b2.getTimeBonus(), "2nd rank time bonus at 36s/60s");
        assertEquals(90, b2.getTotalPoints(), "2nd rank total points");

        // 3. Third solve at 50s in 60s round -> Remaining = 10s. Base = 50, Bonus = round((10/60)*50) = 8 -> Total = 58
        ScoreCalculator.ScoreBreakdown b3 = ScoreCalculator.calculate(3, 50.0, 60);
        assertEquals(50, b3.getBasePoints(), "3rd rank base points");
        assertEquals(8, b3.getTimeBonus(), "3rd rank time bonus at 50s/60s");
        assertEquals(58, b3.getTotalPoints(), "3rd rank total points");

        // 4. Fourth solve -> Base = 30
        ScoreCalculator.ScoreBreakdown b4 = ScoreCalculator.calculate(4, 59.0, 60);
        assertEquals(30, b4.getBasePoints(), "4th rank base points");

        // 5. Fifth+ solve -> Base = 10
        ScoreCalculator.ScoreBreakdown b5 = ScoreCalculator.calculate(5, 59.5, 60);
        assertEquals(10, b5.getBasePoints(), "5th rank base points");

        // 6. Unsolved (rank 0) -> Base = 0, Bonus = 0, Total = 0
        ScoreCalculator.ScoreBreakdown bUnsolved = ScoreCalculator.calculate(0, 60.0, 60);
        assertEquals(0, bUnsolved.getBasePoints(), "Unsolved base points");
        assertEquals(0, bUnsolved.getTimeBonus(), "Unsolved time bonus");
        assertEquals(0, bUnsolved.getTotalPoints(), "Unsolved total points");

        // 7. Instant solve (0s) -> Max bonus 50
        ScoreCalculator.ScoreBreakdown bInstant = ScoreCalculator.calculate(1, 0.0, 60);
        assertEquals(100, bInstant.getBasePoints(), "Instant base points");
        assertEquals(50, bInstant.getTimeBonus(), "Instant max time bonus");
        assertEquals(150, bInstant.getTotalPoints(), "Instant total points");

        System.out.println("[Test] ScoreCalculatorTest: All 7 assertions passed!");
    }

    private static void assertEquals(int expected, int actual, String scenario) {
        if (expected != actual) {
            throw new AssertionError("FAILED: " + scenario + " -> Expected: " + expected + ", Actual: " + actual);
        }
    }
}
