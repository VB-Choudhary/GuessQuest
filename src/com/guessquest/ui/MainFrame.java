package com.guessquest.ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.*;

/**
 * Top-level application window for GuessQuest.
 * Manages CardLayout screen navigation and multi-resolution window/taskbar icons.
 */
public class MainFrame extends JFrame {

    public static final String SCREEN_START = "START";
    public static final String SCREEN_HOST  = "HOST";
    public static final String SCREEN_JOIN  = "JOIN";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel containerPanel = new JPanel(cardLayout);

    public MainFrame() {
        super("GuessQuest — Multiplayer Number & Word Game (Roll 294)");
        initWindow();
    }

    private void initWindow() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 620);
        setMinimumSize(new Dimension(700, 540));
        setLocationRelativeTo(null); // Center on screen
        getContentPane().setBackground(Theme.BG_PRIMARY);

        // Load multi-resolution application icons for titlebar and taskbar
        loadWindowIcons();

        // Register screens in CardLayout
        containerPanel.setBackground(Theme.BG_PRIMARY);
        containerPanel.add(new StartPanel(this), SCREEN_START);
        containerPanel.add(new HostSetupPanel(this), SCREEN_HOST);
        containerPanel.add(new JoinPanel(this), SCREEN_JOIN);

        add(containerPanel, BorderLayout.CENTER);
        showScreen(SCREEN_START);
    }

    /**
     * Loads the multi-resolution PNG icon ladder so Windows selects the sharpest
     * image for the title bar (16/32px), taskbar (32/48px), and Alt+Tab (64/128/256px).
     */
    private void loadWindowIcons() {
        int[] sizes = {16, 32, 48, 64, 128, 256};
        List<Image> icons = new ArrayList<>();

        for (int size : sizes) {
            String resourcePath = "/resources/icons/icon-" + size + ".png";
            try (InputStream is = getClass().getResourceAsStream(resourcePath)) {
                if (is != null) {
                    BufferedImage img = ImageIO.read(is);
                    if (img != null) {
                        icons.add(img);
                    }
                }
            } catch (Exception e) {
                // Silently skip if resource not available yet
            }
        }

        if (!icons.isEmpty()) {
            setIconImages(icons);
        }
    }

    /**
     * Switches the active panel in the CardLayout.
     */
    public void showScreen(String screenName) {
        cardLayout.show(containerPanel, screenName);
    }
}
