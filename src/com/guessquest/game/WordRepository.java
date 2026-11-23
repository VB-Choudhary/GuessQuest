package com.guessquest.game;

import com.guessquest.persistence.SettingsStore;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

/**
 * Word repository for Guess the Word mode.
 * Reads data/words.txt with robust fallback to an embedded in-memory database.
 */
public class WordRepository {

    public static class WordEntry {
        private final String category;
        private final String word;

        public WordEntry(String category, String word) {
            this.category = category.trim();
            this.word = word.trim().toUpperCase();
        }

        public String getCategory() {
            return category;
        }

        public String getWord() {
            return word;
        }
    }

    private final List<WordEntry> words = new ArrayList<>();
    private final Map<String, List<WordEntry>> wordsByCategory = new HashMap<>();
    private final Random random = new Random();

    public WordRepository() {
        loadWords();
    }

    private void loadWords() {
        boolean loaded = false;

        // 1. Try reading from %APPDATA%\GuessQuest\words.txt
        Path appDataWords = SettingsStore.getAppDataDirectory().resolve("words.txt");
        if (Files.exists(appDataWords)) {
            try (BufferedReader reader = Files.newBufferedReader(appDataWords, StandardCharsets.UTF_8)) {
                parseReader(reader);
                if (!words.isEmpty()) {
                    loaded = true;
                    System.out.println("[WordRepository] Loaded " + words.size() + " words from " + appDataWords.toAbsolutePath());
                }
            } catch (Exception e) {
                System.err.println("[WordRepository] Could not read " + appDataWords + ": " + e.getMessage());
            }
        }

        // 2. Try reading from filesystem: data/words.txt
        Path filePath = Paths.get("data", "words.txt");
        if (!loaded && Files.exists(filePath)) {
            try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
                parseReader(reader);
                if (!words.isEmpty()) {
                    loaded = true;
                    System.out.println("[WordRepository] Loaded " + words.size() + " words from " + filePath.toAbsolutePath());
                }
            } catch (Exception e) {
                System.err.println("[WordRepository] Could not read " + filePath + ": " + e.getMessage());
            }
        }

        // 3. Try loading from classpath and extract to %APPDATA%\GuessQuest\words.txt
        if (!loaded) {
            try (InputStream is = getClass().getResourceAsStream("/data/words.txt")) {
                if (is != null) {
                    byte[] bytes = is.readAllBytes();
                    try (BufferedReader reader = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(bytes), StandardCharsets.UTF_8))) {
                        parseReader(reader);
                        if (!words.isEmpty()) {
                            loaded = true;
                            System.out.println("[WordRepository] Loaded " + words.size() + " words from classpath.");
                        }
                    }
                    // Copy to %APPDATA%\GuessQuest\words.txt for user customization
                    if (!Files.exists(appDataWords)) {
                        Files.write(appDataWords, bytes);
                        System.out.println("[WordRepository] Extracted default words.txt to " + appDataWords.toAbsolutePath());
                    }
                }
            } catch (Exception e) {
                System.err.println("[WordRepository] Classpath load failed: " + e.getMessage());
            }
        }

        // 3. Fallback to embedded static database (guarantees >= 60 words across 5 categories)
        if (!loaded || words.size() < 60) {
            System.out.println("[WordRepository] Applying embedded fallback words database.");
            loadEmbeddedFallback();
        }
    }

    private void parseReader(BufferedReader reader) throws Exception {
        String line;
        while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            String[] parts = line.split(",", 2);
            if (parts.length == 2) {
                addWord(parts[0], parts[1]);
            }
        }
    }

    private void addWord(String category, String word) {
        String cat = category.trim();
        String w = word.trim().toUpperCase();
        if (!w.isEmpty()) {
            WordEntry entry = new WordEntry(cat, w);
            words.add(entry);
            wordsByCategory.computeIfAbsent(cat, k -> new ArrayList<>()).add(entry);
        }
    }

    private void loadEmbeddedFallback() {
        String[][] data = {
                {"Animals", "ELEPHANT"}, {"Animals", "DOLPHIN"}, {"Animals", "GIRAFFE"},
                {"Animals", "KANGAROO"}, {"Animals", "CHEETAH"}, {"Animals", "PENGUIN"},
                {"Animals", "OCTOPUS"}, {"Animals", "FLAMINGO"}, {"Animals", "HEDGEHOG"},
                {"Animals", "CHAMELEON"}, {"Animals", "PLATYPUS"}, {"Animals", "GORILLA"},
                {"Animals", "ALLIGATOR"}, {"Animals", "SQUIRREL"}, {"Animals", "ZEBRA"},

                {"Countries", "BRAZIL"}, {"Countries", "CANADA"}, {"Countries", "DENMARK"},
                {"Countries", "EGYPT"}, {"Countries", "FRANCE"}, {"Countries", "GERMANY"},
                {"Countries", "INDIA"}, {"Countries", "JAPAN"}, {"Countries", "MEXICO"},
                {"Countries", "NORWAY"}, {"Countries", "PORTUGAL"}, {"Countries", "SWITZERLAND"},
                {"Countries", "THAILAND"}, {"Countries", "AUSTRALIA"}, {"Countries", "ARGENTINA"},

                {"Science", "GRAVITY"}, {"Science", "OXYGEN"}, {"Science", "ELECTRON"},
                {"Science", "PHOTOSYNTHESIS"}, {"Science", "TELESCOPE"}, {"Science", "MOLECULE"},
                {"Science", "QUANTUM"}, {"Science", "NEURON"}, {"Science", "FOSSIL"},
                {"Science", "GALAXY"}, {"Science", "EVOLUTION"}, {"Science", "ASTEROID"},
                {"Science", "RADIATION"}, {"Science", "MAGNETISM"}, {"Science", "CHLOROPHYLL"},

                {"Sports", "CRICKET"}, {"Sports", "FOOTBALL"}, {"Sports", "BASKETBALL"},
                {"Sports", "BADMINTON"}, {"Sports", "SWIMMING"}, {"Sports", "VOLLEYBALL"},
                {"Sports", "ARCHERY"}, {"Sports", "BASEBALL"}, {"Sports", "GYMNASTICS"},
                {"Sports", "MARATHON"}, {"Sports", "TAEKWONDO"}, {"Sports", "SNOWBOARDING"},
                {"Sports", "WRESTLING"}, {"Sports", "TENNIS"}, {"Sports", "HOCKEY"},

                {"Technology", "ALGORITHM"}, {"Technology", "DATABASE"}, {"Technology", "PROCESSOR"},
                {"Technology", "COMPILER"}, {"Technology", "FIREWALL"}, {"Technology", "ENCRYPTION"},
                {"Technology", "INTERNET"}, {"Technology", "BANDWIDTH"}, {"Technology", "MICROCHIP"},
                {"Technology", "SATELLITE"}, {"Technology", "ROBOTICS"}, {"Technology", "MULTITHREADING"},
                {"Technology", "BLOCKCHAIN"}, {"Technology", "KEYBOARD"}, {"Technology", "MONITOR"}
        };

        for (String[] pair : data) {
            addWord(pair[0], pair[1]);
        }
    }

    public WordEntry getRandomWord() {
        if (words.isEmpty()) {
            return new WordEntry("General", "JAVA");
        }
        return words.get(random.nextInt(words.size()));
    }

    public int getWordCount() {
        return words.size();
    }

    public Set<String> getCategories() {
        return Collections.unmodifiableSet(wordsByCategory.keySet());
    }
}
