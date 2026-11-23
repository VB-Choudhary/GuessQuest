package com.guessquest.persistence;

import com.guessquest.common.MatchResult;
import com.guessquest.game.PlayerScore;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Persistence engine managing:
 * 1. An append-only CSV match history log (match_history.csv).
 * 2. A serialized binary file recording all-time high scores (all_time_top_scores.dat).
 * Both files reside in %APPDATA%\GuessQuest.
 */
public final class HistoryStore {

    private static final String CSV_FILE_NAME = "match_history.csv";
    private static final String TOP_SCORES_FILE_NAME = "all_time_top_scores.dat";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private HistoryStore() {
        // Utility class
    }

    /**
     * Serializable entry representing a player's high score.
     */
    public static class TopScoreEntry implements Serializable, Comparable<TopScoreEntry> {
        private static final long serialVersionUID = 294020L;

        private final String date;
        private final String username;
        private final int score;
        private final String mode;

        public TopScoreEntry(String date, String username, int score, String mode) {
            this.date = date;
            this.username = username;
            this.score = score;
            this.mode = mode;
        }

        public String getDate() {
            return date;
        }

        public String getUsername() {
            return username;
        }

        public int getScore() {
            return score;
        }

        public String getMode() {
            return mode;
        }

        @Override
        public int compareTo(TopScoreEntry o) {
            return Integer.compare(o.score, this.score); // Descending
        }
    }

    /**
     * Top-level serialized object containing high scores list.
     */
    public static class TopScoresRecord implements Serializable {
        private static final long serialVersionUID = 294021L;

        private final List<TopScoreEntry> entries = new ArrayList<>();

        public List<TopScoreEntry> getEntries() {
            return entries;
        }
    }

    /**
     * Records a completed match to both the CSV file and binary top-scores file.
     */
    public static synchronized void recordMatch(MatchResult result) {
        if (result == null) return;

        Path appDataDir = SettingsStore.getAppDataDirectory();
        String dateStr = LocalDateTime.ofInstant(
                Instant.ofEpochMilli(result.getMatchTimestamp()), ZoneId.systemDefault()
        ).format(DATE_FORMATTER);

        // 1. Append to CSV file
        try {
            Path csvPath = appDataDir.resolve(CSV_FILE_NAME);
            boolean isNewFile = !Files.exists(csvPath) || Files.size(csvPath) == 0;

            try (BufferedWriter writer = Files.newBufferedWriter(
                    csvPath, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {

                if (isNewFile) {
                    writer.write("Timestamp,Date,GameMode,TotalRounds,PlayerCount,Winner,WinningScore,Summary");
                    writer.newLine();
                }

                String winnerName = result.getWinners().isEmpty() ? "None" : result.getWinnerDisplayString().replace(",", " ");
                int winningScore = result.getWinners().isEmpty() ? 0 : result.getWinners().get(0).getTotalScore();

                StringBuilder summary = new StringBuilder();
                for (PlayerScore ps : result.getFinalStandings()) {
                    summary.append(ps.getUsername()).append(":").append(ps.getTotalScore()).append("pts; ");
                }

                String line = String.format("%d,%s,%s,%d,%d,\"%s\",%d,\"%s\"",
                        result.getMatchTimestamp(),
                        dateStr,
                        result.getModeName(),
                        result.getTotalRounds(),
                        result.getFinalStandings().size(),
                        winnerName,
                        winningScore,
                        summary.toString().trim()
                );
                writer.write(line);
                writer.newLine();
            }
        } catch (Exception e) {
            System.err.println("[HistoryStore] Failed to write CSV match log: " + e.getMessage());
        }

        // 2. Update serialized Top Scores binary file
        try {
            Path datPath = appDataDir.resolve(TOP_SCORES_FILE_NAME);
            TopScoresRecord record = loadTopScoresRecord(datPath);

            // Add all players from this match
            for (PlayerScore ps : result.getFinalStandings()) {
                if (ps.getTotalScore() > 0) {
                    record.getEntries().add(new TopScoreEntry(
                            dateStr,
                            ps.getUsername(),
                            ps.getTotalScore(),
                            result.getModeName()
                    ));
                }
            }

            // Sort and prune to top 15
            Collections.sort(record.getEntries());
            while (record.getEntries().size() > 15) {
                record.getEntries().remove(record.getEntries().size() - 1);
            }

            // Write back binary object
            try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(datPath))) {
                oos.writeObject(record);
                oos.flush();
            }

        } catch (Exception e) {
            System.err.println("[HistoryStore] Failed to write binary top scores: " + e.getMessage());
        }
    }

    private static TopScoresRecord loadTopScoresRecord(Path datPath) {
        if (Files.exists(datPath)) {
            try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(datPath))) {
                Object obj = ois.readObject();
                if (obj instanceof TopScoresRecord) {
                    return (TopScoresRecord) obj;
                }
            } catch (Exception e) {
                System.err.println("[HistoryStore] Resetting unreadable top scores file: " + e.getMessage());
            }
        }
        return new TopScoresRecord();
    }

    public static synchronized List<TopScoreEntry> getTopScores() {
        Path datPath = SettingsStore.getAppDataDirectory().resolve(TOP_SCORES_FILE_NAME);
        return loadTopScoresRecord(datPath).getEntries();
    }

    public static synchronized List<String[]> getCsvHistory() {
        List<String[]> rows = new ArrayList<>();
        Path csvPath = SettingsStore.getAppDataDirectory().resolve(CSV_FILE_NAME);
        if (!Files.exists(csvPath)) {
            return rows;
        }

        try (BufferedReader reader = Files.newBufferedReader(csvPath, StandardCharsets.UTF_8)) {
            String line;
            boolean first = true;
            while ((line = reader.readLine()) != null) {
                if (first) {
                    first = false; // Skip CSV header
                    continue;
                }
                if (line.trim().isEmpty()) continue;
                // Simple CSV split handling quotes
                rows.add(parseCsvLine(line));
            }
        } catch (Exception e) {
            System.err.println("[HistoryStore] Failed to read CSV history: " + e.getMessage());
        }
        return rows;
    }

    private static String[] parseCsvLine(String line) {
        List<String> tokens = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean inQuotes = false;
        for (char c : line.toCharArray()) {
            if (c == '\"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                tokens.add(sb.toString().trim());
                sb.setLength(0);
            } else {
                sb.append(c);
            }
        }
        tokens.add(sb.toString().trim());
        return tokens.toArray(new String[0]);
    }
}
