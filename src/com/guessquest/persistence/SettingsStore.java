package com.guessquest.persistence;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Persists user connection preferences (handle, last server host, port) in %APPDATA%\GuessQuest.
 * Fully resilient: Missing or corrupt properties files never crash the app.
 */
public final class SettingsStore {

    private static final String APP_FOLDER_NAME = "GuessQuest";
    private static final String SETTINGS_FILE_NAME = "settings.properties";

    private static final String KEY_USERNAME = "player.username";
    private static final String KEY_HOST     = "server.host";
    private static final String KEY_PORT     = "server.port";

    private SettingsStore() {
        // Utility class
    }

    /**
     * Resolves and ensures the existence of the %APPDATA%\GuessQuest directory.
     */
    public static Path getAppDataDirectory() {
        String appData = System.getenv("APPDATA");
        Path dir;
        if (appData != null && !appData.trim().isEmpty()) {
            dir = Paths.get(appData, APP_FOLDER_NAME);
        } else {
            // Non-Windows or fallback
            dir = Paths.get(System.getProperty("user.home"), "." + APP_FOLDER_NAME.toLowerCase());
        }

        try {
            if (!Files.exists(dir)) {
                Files.createDirectories(dir);
            }
        } catch (Exception e) {
            System.err.println("[SettingsStore] Could not create app data directory: " + e.getMessage());
        }
        return dir;
    }

    private static Path getSettingsPath() {
        return getAppDataDirectory().resolve(SETTINGS_FILE_NAME);
    }

    public static Properties loadSettings() {
        Properties props = new Properties();
        Path path = getSettingsPath();
        if (Files.exists(path)) {
            try (InputStream in = Files.newInputStream(path)) {
                props.load(in);
            } catch (Exception e) {
                System.err.println("[SettingsStore] Failed to load settings: " + e.getMessage());
            }
        }
        return props;
    }

    public static void saveSettings(String username, String host, int port) {
        Properties props = loadSettings();
        if (username != null && !username.trim().isEmpty()) {
            props.setProperty(KEY_USERNAME, username.trim());
        }
        if (host != null && !host.trim().isEmpty()) {
            props.setProperty(KEY_HOST, host.trim());
        }
        if (port >= 1024 && port <= 65535) {
            props.setProperty(KEY_PORT, String.valueOf(port));
        }

        Path path = getSettingsPath();
        try (OutputStream out = Files.newOutputStream(path)) {
            props.store(out, "GuessQuest User Configuration");
        } catch (Exception e) {
            System.err.println("[SettingsStore] Failed to save settings: " + e.getMessage());
        }
    }

    public static String getUsername(String fallback) {
        return loadSettings().getProperty(KEY_USERNAME, fallback);
    }

    public static String getHost(String fallback) {
        return loadSettings().getProperty(KEY_HOST, fallback);
    }

    public static int getPort(int fallback) {
        String portStr = loadSettings().getProperty(KEY_PORT);
        if (portStr != null) {
            try {
                return Integer.parseInt(portStr.trim());
            } catch (NumberFormatException ignored) {}
        }
        return fallback;
    }
}
