package com.guessquest.ui;

import com.guessquest.common.GameSettings;
import com.guessquest.common.PlayerInfo;
import com.guessquest.server.GameServer;
import com.guessquest.util.NetUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Host control console. Displays real-time server diagnostics, LAN IP,
 * connected player moderation (kick), game settings controls, and live socket log.
 */
public class HostDashboardPanel extends JPanel {

    private final MainFrame mainFrame;
    private GameServer server;

    private JLabel ipValueLabel;
    private JLabel portValueLabel;
    private JTable playersTable;
    private DefaultTableModel playersModel;
    private JTextArea logArea;

    private JComboBox<GameSettings.ModeType> modeCombo;
    private JSpinner roundsSpinner;
    private JSpinner durationSpinner;
    private JTextField minField;
    private JTextField maxField;

    private JButton kickBtn;
    private JButton joinAsPlayerBtn;
    private JButton stopServerBtn;

    public HostDashboardPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        initUI();
    }

    public void setServer(GameServer server) {
        this.server = server;
        this.portValueLabel.setText(String.valueOf(server.getPort()));
        this.ipValueLabel.setText(NetUtil.getLocalIPv4());

        // Connect live log output
        server.setLogListener(msg -> SwingUtilities.invokeLater(() -> {
            logArea.append(msg + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        }));
    }

    private void initUI() {
        setBackground(Theme.BG_PRIMARY);
        setLayout(new BorderLayout(16, 16));
        setBorder(new EmptyBorder(16, 20, 16, 20));

        // 1. Top Bar: Server Diagnostics
        JPanel topBar = Theme.createCardPanel();
        topBar.setLayout(new BorderLayout(14, 0));

        JPanel infoGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 4));
        infoGroup.setOpaque(false);

        JLabel statusBadge = new JLabel(" SERVER ACTIVE ");
        statusBadge.setFont(Theme.FONT_BOLD);
        statusBadge.setForeground(Theme.BG_PRIMARY);
        statusBadge.setBackground(Theme.ACCENT_LIME);
        statusBadge.setOpaque(true);
        statusBadge.setBorder(new EmptyBorder(4, 8, 4, 8));

        JLabel ipLabel = new JLabel("Host LAN IPv4:");
        ipLabel.setFont(Theme.FONT_LABEL);
        ipLabel.setForeground(Theme.TEXT_MUTED);

        ipValueLabel = new JLabel("Detecting...");
        ipValueLabel.setFont(Theme.FONT_MONO);
        ipValueLabel.setForeground(Theme.TEXT_WHITE);

        JLabel portLabel = new JLabel("Port:");
        portLabel.setFont(Theme.FONT_LABEL);
        portLabel.setForeground(Theme.TEXT_MUTED);

        portValueLabel = new JLabel("5294");
        portValueLabel.setFont(Theme.FONT_MONO);
        portValueLabel.setForeground(Theme.ACCENT_LIME);

        infoGroup.add(statusBadge);
        infoGroup.add(ipLabel);
        infoGroup.add(ipValueLabel);
        infoGroup.add(portLabel);
        infoGroup.add(portValueLabel);
        topBar.add(infoGroup, BorderLayout.WEST);

        stopServerBtn = Theme.createSecondaryButton("Stop Server");
        stopServerBtn.setPreferredSize(new Dimension(130, 36));
        stopServerBtn.addActionListener(e -> handleStopServer());
        topBar.add(stopServerBtn, BorderLayout.EAST);

        add(topBar, BorderLayout.NORTH);

        // 2. Center Split (Players & Settings on top, Live Log on bottom)
        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 14, 0));
        centerPanel.setOpaque(false);

        // Left Panel: Connected Players & Moderation
        JPanel leftCard = Theme.createCardPanel();
        leftCard.setLayout(new BorderLayout(8, 8));

        JLabel leftTitle = new JLabel("Lobby Players & Moderation");
        leftTitle.setFont(Theme.FONT_HEADING);
        leftTitle.setForeground(Theme.TEXT_WHITE);
        leftCard.add(leftTitle, BorderLayout.NORTH);

        playersModel = new DefaultTableModel(new String[]{"Handle", "Role", "Ready"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        playersTable = new JTable(playersModel);
        playersTable.setFont(Theme.FONT_BODY);
        playersTable.setRowHeight(28);
        playersTable.setBackground(Theme.BG_INPUT);
        playersTable.setForeground(Theme.TEXT_WHITE);
        playersTable.setGridColor(Theme.BG_CARD_BORDER);
        playersTable.getTableHeader().setBackground(Theme.BG_CARD);
        playersTable.getTableHeader().setForeground(Theme.ACCENT_LIME);

        JScrollPane playersScroll = new JScrollPane(playersTable);
        playersScroll.getViewport().setBackground(Theme.BG_INPUT);
        playersScroll.setBorder(BorderFactory.createLineBorder(Theme.BG_CARD_BORDER));
        leftCard.add(playersScroll, BorderLayout.CENTER);

        kickBtn = Theme.createSecondaryButton("Kick Selected Player");
        kickBtn.setForeground(Theme.ERROR_CORAL);
        kickBtn.addActionListener(e -> handleKickPlayer());
        leftCard.add(kickBtn, BorderLayout.SOUTH);

        centerPanel.add(leftCard);

        // Right Panel: Game Settings Configurator
        JPanel rightCard = Theme.createCardPanel();
        rightCard.setLayout(new BoxLayout(rightCard, BoxLayout.Y_AXIS));

        JLabel rightTitle = new JLabel("Session Game Settings");
        rightTitle.setFont(Theme.FONT_HEADING);
        rightTitle.setForeground(Theme.TEXT_WHITE);
        rightTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        rightCard.add(rightTitle);
        rightCard.add(Box.createVerticalStrut(12));

        // Mode
        JLabel modeLbl = Theme.createInputLabel("Game Mode:");
        modeLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        modeCombo = new JComboBox<>(GameSettings.ModeType.values());
        modeCombo.setFont(Theme.FONT_BODY);
        modeCombo.setBackground(Theme.BG_INPUT);
        modeCombo.setForeground(Theme.TEXT_WHITE);
        modeCombo.setMaximumSize(new Dimension(320, 36));
        modeCombo.setAlignmentX(Component.LEFT_ALIGNMENT);

        rightCard.add(modeLbl);
        rightCard.add(Box.createVerticalStrut(4));
        rightCard.add(modeCombo);
        rightCard.add(Box.createVerticalStrut(10));

        // Rounds
        JLabel roundsLbl = Theme.createInputLabel("Total Rounds (1 to 10):");
        roundsLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        roundsSpinner = new JSpinner(new SpinnerNumberModel(3, 1, 10, 1));
        roundsSpinner.setFont(Theme.FONT_BODY);
        roundsSpinner.setMaximumSize(new Dimension(320, 36));
        roundsSpinner.setAlignmentX(Component.LEFT_ALIGNMENT);

        rightCard.add(roundsLbl);
        rightCard.add(Box.createVerticalStrut(4));
        rightCard.add(roundsSpinner);
        rightCard.add(Box.createVerticalStrut(10));

        // Duration
        JLabel durLbl = Theme.createInputLabel("Round Duration Seconds (15 to 180):");
        durLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        durationSpinner = new JSpinner(new SpinnerNumberModel(60, 15, 180, 5));
        durationSpinner.setFont(Theme.FONT_BODY);
        durationSpinner.setMaximumSize(new Dimension(320, 36));
        durationSpinner.setAlignmentX(Component.LEFT_ALIGNMENT);

        rightCard.add(durLbl);
        rightCard.add(Box.createVerticalStrut(4));
        rightCard.add(durationSpinner);
        rightCard.add(Box.createVerticalStrut(10));

        // Numeric Range (Min - Max)
        JPanel rangeRow = new JPanel(new GridLayout(1, 2, 8, 0));
        rangeRow.setOpaque(false);
        rangeRow.setMaximumSize(new Dimension(320, 56));
        rangeRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel minCol = new JPanel(new BorderLayout(0, 4));
        minCol.setOpaque(false);
        minCol.add(Theme.createInputLabel("Range Min:"), BorderLayout.NORTH);
        minField = Theme.createTextField("1");
        minCol.add(minField, BorderLayout.CENTER);

        JPanel maxCol = new JPanel(new BorderLayout(0, 4));
        maxCol.setOpaque(false);
        maxCol.add(Theme.createInputLabel("Range Max:"), BorderLayout.NORTH);
        maxField = Theme.createTextField("100");
        maxCol.add(maxField, BorderLayout.CENTER);

        rangeRow.add(minCol);
        rangeRow.add(maxCol);
        rightCard.add(rangeRow);
        rightCard.add(Box.createVerticalStrut(14));

        JButton applySettingsBtn = Theme.createPrimaryButton("Apply Settings");
        applySettingsBtn.setPreferredSize(new Dimension(180, 38));
        applySettingsBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        applySettingsBtn.addActionListener(e -> handleApplySettings());
        rightCard.add(applySettingsBtn);

        centerPanel.add(rightCard);

        // Center split wrapping
        JPanel centerWrapper = new JPanel(new BorderLayout(0, 12));
        centerWrapper.setOpaque(false);
        centerWrapper.add(centerPanel, BorderLayout.CENTER);

        // 3. Bottom: Real-Time Live Socket Log
        JPanel logCard = Theme.createCardPanel();
        logCard.setLayout(new BorderLayout(0, 6));
        logCard.setPreferredSize(new Dimension(740, 140));

        JLabel logTitle = new JLabel("Live Server Socket Event Log");
        logTitle.setFont(Theme.FONT_SMALL);
        logTitle.setForeground(Theme.TEXT_MUTED);
        logCard.add(logTitle, BorderLayout.NORTH);

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(Theme.FONT_MONO);
        logArea.setBackground(Theme.BG_INPUT);
        logArea.setForeground(Theme.ACCENT_LIME);
        logArea.setBorder(new EmptyBorder(6, 8, 6, 8));

        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setBorder(BorderFactory.createLineBorder(Theme.BG_CARD_BORDER));
        logCard.add(logScroll, BorderLayout.CENTER);

        // Bottom Action Controls
        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        actionRow.setOpaque(false);

        joinAsPlayerBtn = Theme.createPrimaryButton("Join Lobby as Player");
        joinAsPlayerBtn.setPreferredSize(new Dimension(220, 40));
        joinAsPlayerBtn.addActionListener(e -> handleJoinAsPlayer());
        actionRow.add(joinAsPlayerBtn);

        centerWrapper.add(logCard, BorderLayout.SOUTH);
        add(centerWrapper, BorderLayout.CENTER);
        add(actionRow, BorderLayout.SOUTH);
    }

    private void handleApplySettings() {
        if (server == null) return;
        try {
            GameSettings.ModeType mode = (GameSettings.ModeType) modeCombo.getSelectedItem();
            int rounds = (Integer) roundsSpinner.getValue();
            int duration = (Integer) durationSpinner.getValue();
            int min = Integer.parseInt(minField.getText().trim());
            int max = Integer.parseInt(maxField.getText().trim());

            if (min >= max) {
                JOptionPane.showMessageDialog(this, "Range Min must be less than Range Max.", "Invalid Range", JOptionPane.ERROR_MESSAGE);
                return;
            }

            GameSettings s = new GameSettings(mode, rounds, duration, min, max);
            server.getLobby().updateSettings(server.getLobby().getHostId(), s);
            server.broadcastLobbyUpdate();
            JOptionPane.showMessageDialog(this, "Game settings updated and synced with all clients.", "Settings Applied", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Range min and max must be integer numbers.", "Number Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleKickPlayer() {
        int selected = playersTable.getSelectedRow();
        if (selected < 0) {
            JOptionPane.showMessageDialog(this, "Select a player from the table to kick.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String targetUser = (String) playersModel.getValueAt(selected, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to kick '" + targetUser + "'?", "Confirm Kick", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                String targetId = server.getLobby().kickPlayer(server.getLobby().getHostId(), targetUser);
                server.sendToPlayer(targetId, new com.guessquest.common.Message(
                        com.guessquest.common.MessageType.KICKED, "SERVER", "You were kicked by the host."));
                server.onClientDisconnected(new com.guessquest.server.ClientHandler(null, server) {
                    @Override
                    public String getId() { return targetId; }
                    @Override
                    public String getUsername() { return targetUser; }
                });
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Kick Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleJoinAsPlayer() {
        // Automatically connects a client for the host on this machine
        mainFrame.connectAsHostPlayer(server.getPort());
    }

    private void handleStopServer() {
        int confirm = JOptionPane.showConfirmDialog(this, "Stopping the server will disconnect all players. Continue?", "Confirm Stop", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (server != null) {
                server.stop();
            }
            mainFrame.showScreen(MainFrame.SCREEN_START);
        }
    }

    public void refreshPlayerList(List<PlayerInfo> players) {
        playersModel.setRowCount(0);
        for (PlayerInfo p : players) {
            playersModel.addRow(new Object[]{p.getUsername(), p.isHost() ? "HOST" : "PLAYER", p.isReady() ? "READY" : "WAITING"});
        }
    }
}
