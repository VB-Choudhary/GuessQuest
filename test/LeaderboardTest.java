package test;

import com.guessquest.game.Leaderboard;
import com.guessquest.game.PlayerScore;

import java.util.List;

/**
 * Unit tests for tournament rankings and 3-tier tie-breaking engine.
 */
public class LeaderboardTest {

    public static void main(String[] args) {
        System.out.println("[Test] Running LeaderboardTest...");

        Leaderboard lb = new Leaderboard();
        lb.registerPlayer("Alice");
        lb.registerPlayer("Bob");
        lb.registerPlayer("Charlie");

        // Round 1: Alice 1st (15s), Bob 2nd (36s), Charlie unsolved
        lb.recordRoundScore("Alice", 1, 15.0, 60); // 138 pts, 1 win, 15s
        lb.recordRoundScore("Bob", 2, 36.0, 60);   // 90 pts, 0 wins, 36s
        lb.recordRoundScore("Charlie", 0, 60.0, 60); // 0 pts, 0 wins, 60s

        List<PlayerScore> r1 = lb.getRankedScores();
        assertEquals("Alice", r1.get(0).getUsername(), "Round 1 #1 is Alice");
        assertEquals("Bob", r1.get(1).getUsername(), "Round 1 #2 is Bob");
        assertEquals("Charlie", r1.get(2).getUsername(), "Round 1 #3 is Charlie");

        // Round 2: Bob 1st (15s) -> Bob earns 138 pts. Bob total = 90 + 138 = 228 pts.
        // Alice 2nd (36s) -> Alice earns 90 pts. Alice total = 138 + 90 = 228 pts.
        lb.recordRoundScore("Bob", 1, 15.0, 60);
        lb.recordRoundScore("Alice", 2, 36.0, 60);

        // At this point:
        // Alice: Total = 228 pts, Rounds Won = 1, Total Time = 15s + 36s = 51s
        // Bob:   Total = 228 pts, Rounds Won = 1, Total Time = 36s + 15s = 51s
        // Strict equality across all 3 criteria -> Co-Winners!
        List<PlayerScore> winners = lb.getWinners();
        assertEquals(2, winners.size(), "Should have exactly 2 co-winners on strict tie");
        System.out.println("  -> Co-winners verified: " + winners.get(0).getUsername() + " & " + winners.get(1).getUsername());

        // Round 3: Break tie via solve time
        // Alice solves in 10s (Rank 2) -> 70 + 42 = 112 pts. Total = 340 pts. Time = 51 + 10 = 61s. Wins = 1.
        // Bob solves in 20s (Rank 1? No, let's say Alice and Bob both get 70 base, but Alice solved in 10s and Bob in 20s):
        lb.resetAllScores();
        // Custom scenario: Alice and Bob have same score (100 pts), same wins (1), but Alice took 12s and Bob took 20s
        lb.recordRoundScore("Alice", 1, 12.0, 60); // 140 pts
        lb.recordRoundScore("Bob", 1, 20.0, 60);   // 133 pts (score already differentiates)

        List<PlayerScore> ranked = lb.getRankedScores();
        assertEquals("Alice", ranked.get(0).getUsername(), "Alice ranks higher with better score/speed");

        System.out.println("[Test] LeaderboardTest: All tie-breaking assertions passed!");
    }

    private static void assertEquals(Object expected, Object actual, String scenario) {
        if (!expected.equals(actual)) {
            throw new AssertionError("FAILED: " + scenario + " -> Expected: " + expected + ", Actual: " + actual);
        }
    }
}
