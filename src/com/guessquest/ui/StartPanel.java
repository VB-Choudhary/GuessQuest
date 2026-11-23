package com.guessquest.ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Landing screen / Main menu for GuessQuest.
 * Provides entry points to Host, Join, About, and Exit workflows.
 */
public class StartPanel extends JPanel {

    private final MainFrame mainFrame;
    private BufferedImage logoImage;

    public StartPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        loadLogo();
        initUI();
    }

    private void loadLogo() {
        try {
            InputStream is = getClass().getResourceAsStream("/resources/branding/logo.png");
            if (is == null) {
                is = getClass().getResourceAsStream("/resources/icons/logo.png");
            }
            if (is != null) {
                logoImage = ImageIO.read(is);
            }
        } catch (Exception e) {
            System.err.println("[StartPanel] Logo banner will use fallback typography.");
        }
    }

    private void initUI() {
        setBackground(Theme.BG_PRIMARY);
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(10, 20, 10, 20);

        // 1. Logo / Header Branding
        if (logoImage != null) {
            JLabel logoLabel = new JLabel(new ImageIcon(logoImage));
            add(logoLabel, gbc);
        } else {
            JPanel textLogo = new JPanel();
            textLogo.setLayout(new BoxLayout(textLogo, BoxLayout.Y_AXIS));
            textLogo.setOpaque(false);

            JLabel title = new JLabel("GuessQuest");
            title.setFont(Theme.FONT_TITLE);
            title.setForeground(Theme.ACCENT_LIME);
            title.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel subtitle = new JLabel("MULTIPLAYER NUMBER & WORD QUEST");
            subtitle.setFont(Theme.FONT_SUBTITLE);
            subtitle.setForeground(Theme.TEXT_MUTED);
            subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

            textLogo.add(title);
            textLogo.add(Box.createVerticalStrut(4));
            textLogo.add(subtitle);
            add(textLogo, gbc);
        }

        // 2. Action Card Container
        gbc.gridy++;
        gbc.insets = new Insets(20, 20, 15, 20);
        JPanel card = Theme.createCardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(320, 290));

        JButton hostBtn = Theme.createPrimaryButton("Host Game");
        hostBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        hostBtn.setMaximumSize(new Dimension(260, 40));
        hostBtn.addActionListener(e -> mainFrame.showScreen(MainFrame.SCREEN_HOST));

        JButton joinBtn = Theme.createPrimaryButton("Join Game");
        joinBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        joinBtn.setMaximumSize(new Dimension(260, 40));
        joinBtn.addActionListener(e -> mainFrame.showScreen(MainFrame.SCREEN_JOIN));

        JButton historyBtn = Theme.createSecondaryButton("Match Records & Scores");
        historyBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        historyBtn.setMaximumSize(new Dimension(260, 38));
        historyBtn.addActionListener(e -> new HistoryDialog(mainFrame).setVisible(true));

        JButton aboutBtn = Theme.createSecondaryButton("About Quest");
        aboutBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        aboutBtn.setMaximumSize(new Dimension(260, 38));
        aboutBtn.addActionListener(e -> new AboutDialog(mainFrame).setVisible(true));

        JButton exitBtn = Theme.createSecondaryButton("Exit");
        exitBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        exitBtn.setMaximumSize(new Dimension(260, 38));
        exitBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                    mainFrame,
                    "Are you sure you want to exit GuessQuest?",
                    "Confirm Exit",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });

        card.add(Box.createVerticalGlue());
        card.add(hostBtn);
        card.add(Box.createVerticalStrut(10));
        card.add(joinBtn);
        card.add(Box.createVerticalStrut(10));
        card.add(historyBtn);
        card.add(Box.createVerticalStrut(10));
        card.add(aboutBtn);
        card.add(Box.createVerticalStrut(10));
        card.add(exitBtn);
        card.add(Box.createVerticalGlue());

        add(card, gbc);

        // 3. Footer tag
        gbc.gridy++;
        gbc.insets = new Insets(10, 20, 10, 20);
        JLabel footerLabel = new JLabel("GuessQuest v1.0 • Roll 294 • Section C • Pure Java 21");
        footerLabel.setFont(Theme.FONT_SMALL);
        footerLabel.setForeground(Theme.TEXT_MUTED);
        add(footerLabel, gbc);
    }
}
