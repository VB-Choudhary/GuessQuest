package com.guessquest.ui;

import com.guessquest.util.Validator;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Screen for configuring and starting the authoritative game server.
 * Default port: 5294 (incorporating Roll No 294).
 */
public class HostSetupPanel extends JPanel {

    private final MainFrame mainFrame;
    private JTextField portField;
    private JLabel portErrorLabel;

    public HostSetupPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        initUI();
    }

    private void initUI() {
        setBackground(Theme.BG_PRIMARY);
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(10, 20, 15, 20);

        // 1. Header
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setOpaque(false);

        JLabel title = new JLabel("Host New Game");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.ACCENT_LIME);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Configure your server lobby to host peer players");
        subtitle.setFont(Theme.FONT_SUBTITLE);
        subtitle.setForeground(Theme.TEXT_MUTED);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(title);
        headerPanel.add(Box.createVerticalStrut(4));
        headerPanel.add(subtitle);
        add(headerPanel, gbc);

        // 2. Setup Form Card
        gbc.gridy++;
        JPanel card = Theme.createCardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(380, 280));

        // Port Input Field
        JLabel portLabel = Theme.createInputLabel("Server Listening Port (1024 - 65535):");
        portLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        portField = Theme.createTextField("5294"); // Roll 294 embedded
        portField.setAlignmentX(Component.LEFT_ALIGNMENT);
        portField.setMaximumSize(new Dimension(330, 38));

        portErrorLabel = Theme.createErrorLabel();
        portErrorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(portLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(portField);
        card.add(Box.createVerticalStrut(4));
        card.add(portErrorLabel);
        card.add(Box.createVerticalStrut(12));

        // Mode Preview Badges
        JLabel modeLabel = Theme.createInputLabel("Supported Game Modes (Phase 2):");
        modeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(modeLabel);
        card.add(Box.createVerticalStrut(6));

        JPanel badgeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        badgeRow.setOpaque(false);
        badgeRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        badgeRow.add(createPill("1. Guess the Number"));
        badgeRow.add(createPill("2. Guess the Word"));
        card.add(badgeRow);

        card.add(Box.createVerticalStrut(24));

        // Action Buttons Row
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton backBtn = Theme.createSecondaryButton("Back");
        backBtn.setPreferredSize(new Dimension(120, 40));
        backBtn.addActionListener(e -> {
            clearErrors();
            mainFrame.showScreen(MainFrame.SCREEN_START);
        });

        JButton startBtn = Theme.createPrimaryButton("Launch Server");
        startBtn.setPreferredSize(new Dimension(170, 40));
        startBtn.addActionListener(e -> handleLaunchServer());

        btnRow.add(backBtn);
        btnRow.add(startBtn);
        card.add(btnRow);

        add(card, gbc);
    }

    private void handleLaunchServer() {
        clearErrors();
        String portText = portField.getText();
        Validator.ValidationResult result = Validator.validatePort(portText);

        if (!result.isValid()) {
            portErrorLabel.setText(result.getMessage());
            portField.requestFocusInWindow();
            return;
        }

        // Successful validation in Phase 1
        JOptionPane.showMessageDialog(
                this,
                "Port " + portText.trim() + " validated successfully!\n\n" +
                "[Phase 1 Verified]\n" +
                "Server socket listener and lobby threads will be wired in Phase 2.",
                "Server Configuration Ready",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void clearErrors() {
        portErrorLabel.setText(" ");
    }

    private JLabel createPill(String text) {
        JLabel pill = new JLabel(text);
        pill.setFont(Theme.FONT_SMALL);
        pill.setForeground(Theme.TEXT_WHITE);
        pill.setBackground(new Color(0x21, 0x4E, 0x6E));
        pill.setOpaque(true);
        pill.setBorder(new EmptyBorder(4, 10, 4, 10));
        return pill;
    }
}
