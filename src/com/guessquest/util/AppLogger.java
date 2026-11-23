package com.guessquest.util;

import com.guessquest.persistence.SettingsStore;

import java.io.IOException;
import java.nio.file.Path;
import java.util.logging.*;

/**
 * Application logger using java.util.logging.
 * Appends diagnostic logs to %APPDATA%\GuessQuest\guessquest.log and prints to console.
 */
public final class AppLogger {

    private static final Logger LOGGER = Logger.getLogger("GuessQuest");
    private static boolean initialized = false;

    private AppLogger() {
        // Utility class
    }

    public static synchronized void init() {
        if (initialized) return;

        try {
            LOGGER.setUseParentHandlers(false);
            LOGGER.setLevel(Level.INFO);

            // 1. Console Handler
            ConsoleHandler ch = new ConsoleHandler();
            ch.setLevel(Level.INFO);
            ch.setFormatter(new SimpleFormatter() {
                private static final String FORMAT = "[%1$tF %1$tT] [%2$-7s] %3$s %n";
                @Override
                public synchronized String format(LogRecord lr) {
                    return String.format(FORMAT,
                            new java.util.Date(lr.getMillis()),
                            lr.getLevel().getLocalizedName(),
                            lr.getMessage()
                    );
                }
            });
            LOGGER.addHandler(ch);

            // 2. File Handler in %APPDATA%\GuessQuest\guessquest.log
            Path logPath = SettingsStore.getAppDataDirectory().resolve("guessquest.log");
            FileHandler fh = new FileHandler(logPath.toString(), 1024 * 1024, 2, true);
            fh.setLevel(Level.ALL);
            fh.setFormatter(new SimpleFormatter());
            LOGGER.addHandler(fh);

            initialized = true;
            LOGGER.info("AppLogger initialized. Log file: " + logPath.toAbsolutePath());

        } catch (IOException e) {
            System.err.println("[AppLogger] Could not initialize file handler: " + e.getMessage());
        }
    }

    public static void info(String message) {
        if (!initialized) init();
        LOGGER.info(message);
    }

    public static void warning(String message) {
        if (!initialized) init();
        LOGGER.warning(message);
    }

    public static void severe(String message, Throwable t) {
        if (!initialized) init();
        LOGGER.log(Level.SEVERE, message, t);
    }
}
