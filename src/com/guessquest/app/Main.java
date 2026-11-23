package com.guessquest.app;

import com.guessquest.ui.ErrorDialogs;
import com.guessquest.ui.MainFrame;
import com.guessquest.util.AppLogger;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Main application launcher for GuessQuest.
 * Initializes the AppLogger, installs a global uncaught exception handler,
 * and launches the Swing interface safely on the Event Dispatch Thread (EDT).
 */
public class Main {

    public static void main(String[] args) {
        // 1. Initialize persistent application logging
        AppLogger.init();
        AppLogger.info("Starting GuessQuest (Java 21 LTS, Roll No: 294)");

        // 2. Install global uncaught exception handler (prevents app death & logs details)
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            AppLogger.severe("Uncaught exception on thread: " + thread.getName(), throwable);
            SwingUtilities.invokeLater(() -> ErrorDialogs.showError(
                    null,
                    "Application Notice",
                    "An unexpected error occurred. The application remains running,\n" +
                    "and diagnostic details have been recorded in your log file."
            ));
        });

        System.out.println("==================================================");
        System.out.println(" GuessQuest - Multiplayer Number/Word Game");
        System.out.println(" Course: College Java Project (Section C)");
        System.out.println(" Developer Roll No: 294");
        System.out.println(" Java Version: " + System.getProperty("java.version"));
        System.out.println("==================================================");

        // 3. Schedule GUI creation on the Swing Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ex) {
                AppLogger.warning("Could not set cross-platform LookAndFeel: " + ex.getMessage());
            }

            MainFrame frame = new MainFrame();
            frame.setVisible(true);
            AppLogger.info("MainFrame launched on EDT successfully.");
        });
    }
}
