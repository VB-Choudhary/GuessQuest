package com.guessquest.ui;

import com.guessquest.persistence.SettingsStore;
import com.guessquest.util.Validator;
import java.awt.*;
import javax.swing.*;

/**
 * Screen for client players to enter credentials and target server address.
 * Automatically persists and pre-populates previous connection parameters.
 */
public class JoinPanel extends JPanel {

    private final MainFrame mainFrame;
    private JTextField usernameField;
    private JTextField hostField;
    private JTextField portField;

    private JLabel usernameErrorLabel;
    private JLabel hostErrorLabel;
    private JLabel portErrorLabel;

    public JoinPanel(MainFrame mainFrame) {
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

        JLabel title = new JLabel("Join Multiplayer Quest");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.ACCENT_LIME);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Connect to an active game host lobby");
        subtitle.setFont(Theme.FONT_SUBTITLE);
        subtitle.setForeground(Theme.TEXT_MUTED);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(title);
        headerPanel.add(Box.createVerticalStrut(4));
        headerPanel.add(subtitle);
        add(headerPanel, gbc);

        // 2. Form Card
        gbc.gridy++;
        JPanel card = Theme.createCardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(380, 370));

        // Load persisted settings
        String savedUsername = SettingsStore.getUsername("Player_294");
        String savedHost = SettingsStore.getHost("127.0.0.1");
        int savedPort = SettingsStore.getPort(5294);

        // Username Field
        JLabel userLabel = Theme.createInputLabel("Player Handle / Username (3-16 chars):");
        userLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        usernameField = Theme.createTextField(savedUsername);
        usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);
        usernameField.setMaximumSize(new Dimension(330, 38));
        usernameErrorLabel = Theme.createErrorLabel();
        usernameErrorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(userLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(usernameField);
        card.add(Box.createVerticalStrut(2));
        card.add(usernameErrorLabel);
        card.add(Box.createVerticalStrut(10));

        // Server Host Field
        JLabel hostLabel = Theme.createInputLabel("Server IP Address or Hostname:");
        hostLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        hostField = Theme.createTextField(savedHost);
        hostField.setAlignmentX(Component.LEFT_ALIGNMENT);
        hostField.setMaximumSize(new Dimension(330, 38));
        hostErrorLabel = Theme.createErrorLabel();
        hostErrorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(hostLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(hostField);
        card.add(Box.createVerticalStrut(2));
        card.add(hostErrorLabel);
        card.add(Box.createVerticalStrut(10));

        // Server Port Field
        JLabel portLabel = Theme.createInputLabel("Server Port (1024 - 65535):");
        portLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        portField = Theme.createTextField(String.valueOf(savedPort));
        portField.setAlignmentX(Component.LEFT_ALIGNMENT);
        portField.setMaximumSize(new Dimension(330, 38));
        portErrorLabel = Theme.createErrorLabel();
        portErrorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(portLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(portField);
        card.add(Box.createVerticalStrut(2));
        card.add(portErrorLabel);
        card.add(Box.createVerticalStrut(18));

        // Buttons
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton backBtn = Theme.createSecondaryButton("Back");
        backBtn.setPreferredSize(new Dimension(120, 40));
        backBtn.addActionListener(e -> {
            clearErrors();
            mainFrame.showScreen(MainFrame.SCREEN_START);
        });

        JButton connectBtn = Theme.createPrimaryButton("Connect");
        connectBtn.setPreferredSize(new Dimension(170, 40));
        connectBtn.addActionListener(e -> handleConnect());

        btnRow.add(backBtn);
        btnRow.add(connectBtn);
        card.add(btnRow);

        add(card, gbc);
    }

    private void handleConnect() {
        clearErrors();

        String username = usernameField.getText();
        String host = hostField.getText();
        String portStr = portField.getText();

        Validator.ValidationResult userResult = Validator.validateUsername(username);
        Validator.ValidationResult hostResult = Validator.validateHost(host);
        Validator.ValidationResult portResult = Validator.validatePort(portStr);

        boolean hasError = false;

        if (!userResult.isValid()) {
            usernameErrorLabel.setText(userResult.getMessage());
            if (!hasError) usernameField.requestFocusInWindow();
            hasError = true;
        }

        if (!hostResult.isValid()) {
            hostErrorLabel.setText(hostResult.getMessage());
            if (!hasError) hostField.requestFocusInWindow();
            hasError = true;
        }

        if (!portResult.isValid()) {
            portErrorLabel.setText(portResult.getMessage());
            if (!hasError) portField.requestFocusInWindow();
            hasError = true;
        }

        if (hasError) {
            return;
        }

        int port = Integer.parseInt(portStr.trim());
        SettingsStore.saveSettings(username.trim(), host.trim(), port);
        mainFrame.connectClient(host.trim(), port, username.trim());
    }

    private void clearErrors() {
        usernameErrorLabel.setText(" ");
        hostErrorLabel.setText(" ");
        portErrorLabel.setText(" ");
    }
}
