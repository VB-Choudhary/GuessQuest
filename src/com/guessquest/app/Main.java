package com.guessquest.app;

import com.guessquest.ui.MainFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Main application launcher for GuessQuest.
 * Ensures strict thread-safety by initializing Swing components on the Event Dispatch Thread (EDT).
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println(" GuessQuest - Multiplayer Number/Word Game");
        System.out.println(" Course: College Java Project (Section C)");
        System.out.println(" Developer Roll No: 294");
        System.out.println(" Java Version: " + System.getProperty("java.version"));
        System.out.println("==================================================");

        // Schedule GUI creation on the Swing Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            try {
                // Apply cross-platform LookAndFeel baseline to ensure consistent custom colors
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ex) {
                System.err.println("[Main] Could not set cross-platform LookAndFeel: " + ex.getMessage());
            }

            MainFrame frame = new MainFrame();
            frame.setVisible(true);
            System.out.println("[GuessQuest] GUI launched successfully on EDT.");
        });
    }
}
