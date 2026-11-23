package com.guessquest.ui;

import com.guessquest.util.AppLogger;

import javax.swing.*;
import java.awt.Component;

/**
 * Clean user-facing error dialog helper.
 * Strictly presents polite, actionable descriptions without raw stack traces.
 */
public final class ErrorDialogs {

    private ErrorDialogs() {
        // Utility class
    }

    public static void showError(Component parent, String title, String friendlyMessage) {
        AppLogger.warning("Error Dialog shown: [" + title + "] " + friendlyMessage);
        JOptionPane.showMessageDialog(
                parent,
                friendlyMessage,
                title,
                JOptionPane.ERROR_MESSAGE
        );
    }

    public static void showWarning(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(
                parent,
                message,
                title,
                JOptionPane.WARNING_MESSAGE
        );
    }

    public static void showConnectionError(Component parent, String host, int port, String reason) {
        String msg = "Could not connect to GuessQuest server at " + host + ":" + port + ".\n\n" +
                "Reason: " + reason + "\n\n" +
                "Please check:\n" +
                "1. The host server is running and port " + port + " matches.\n" +
                "2. Both computers are on the same local network or Wi-Fi.\n" +
                "3. Windows Firewall on the host computer allows port " + port + ".";
        showError(parent, "Connection Failed", msg);
    }
}
