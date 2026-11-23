package test;

import com.guessquest.common.MatchResult;
import com.guessquest.game.PlayerScore;
import com.guessquest.persistence.HistoryStore;
import com.guessquest.persistence.SettingsStore;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Verifies SettingsStore and HistoryStore write and read from %APPDATA%\GuessQuest.
 */
public class PersistenceTest {

    public static void main(String[] args) throws Exception {
        System.out.println("[Test] Running PersistenceTest...");

        // 1. SettingsStore
        SettingsStore.saveSettings("Player_294", "192.168.1.50", 5294);
        String user = SettingsStore.getUsername("Default");
        String host = SettingsStore.getHost("127.0.0.1");
        int port = SettingsStore.getPort(1024);

        assertEquals("Player_294", user, "Saved username");
        assertEquals("192.168.1.50", host, "Saved host");
        assertEquals(5294, port, "Saved port");

        // 2. HistoryStore
        PlayerScore ps1 = new PlayerScore("Alice");
        ps1.recordRound(1, 15.0, 60); // 138 pts
        PlayerScore ps2 = new PlayerScore("Bob");
        ps2.recordRound(2, 35.0, 60); // 91 pts

        List<PlayerScore> winners = List.of(ps1);
        List<PlayerScore> standings = List.of(ps1, ps2);

        MatchResult match = new MatchResult("Guess the Number", 1, winners, standings, false);
        HistoryStore.recordMatch(match);

        // Verify CSV History read back
        List<String[]> csvRows = HistoryStore.getCsvHistory();
        assertTrue(!csvRows.isEmpty(), "CSV History should contain at least 1 record");
        System.out.println("  -> CSV row verified: " + String.join(" | ", csvRows.get(csvRows.size() - 1)));

        // Verify Binary Serialized Top Scores read back
        List<HistoryStore.TopScoreEntry> topScores = HistoryStore.getTopScores();
        assertTrue(!topScores.isEmpty(), "Top scores list should contain records");
        System.out.println("  -> Serialized Top Score #1: " + topScores.get(0).getUsername() + " (" + topScores.get(0).getScore() + " pts)");

        // Verify files in AppData folder
        Path dir = SettingsStore.getAppDataDirectory();
        assertTrue(Files.exists(dir.resolve("settings.properties")), "settings.properties exists in %APPDATA%");
        assertTrue(Files.exists(dir.resolve("match_history.csv")), "match_history.csv exists in %APPDATA%");
        assertTrue(Files.exists(dir.resolve("all_time_top_scores.dat")), "all_time_top_scores.dat exists in %APPDATA%");

        System.out.println("[Test] PersistenceTest: All assertions passed!");
    }

    private static void assertEquals(Object expected, Object actual, String msg) {
        if (!expected.equals(actual)) throw new AssertionError("FAILED: " + msg + " (Expected " + expected + ", Got " + actual + ")");
    }

    private static void assertTrue(boolean cond, String msg) {
        if (!cond) throw new AssertionError("FAILED: " + msg);
    }
}
