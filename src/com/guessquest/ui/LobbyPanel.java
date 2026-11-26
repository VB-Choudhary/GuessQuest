package com.guessquest.ui;

import com.guessquest.client.GameClient;
import com.guessquest.common.GameSettings;
import com.guessquest.common.Message;
import com.guessquest.common.MessageType;
import com.guessquest.common.PlayerInfo;
import com.guessquest.server.GameServer;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Lobby screen where players gather, toggle readiness, and inspect session settings.
 * Features distinctive Host vs Player badges, dynamic title synchronization,
 * and strict host-only match initiation controls.
 */
public class LobbyPanel extends JPanel {

    private final MainFrame mainFrame;
    private GameClient client;

    private JLabel titleLabel;
    private JLabel youAreLabel;
    private JLabel roleBadgeLabel;
    private JLabel settingsSummaryLabel;

    private JTable playerTable;
    private DefaultTableModel tableModel;

    private JButton readyBtn;
    private JButton startBtn;
    private JButton leaveBtn;
    private JLabel waitingLabel;
    private JLabel startHintLabel;

    private boolean isReadyState = false;

    public LobbyPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        initUI();
    }

    public void setClient(GameClient client) {
        this.client = client;
        refreshLocalIdentity(null);
    }

    private void initUI() {
        setBackground(Theme.BG_PRIMARY);
        setLayout(new BorderLayout(16, 16));
        setBorder(new EmptyBorder(18, 28, 18, 28));

        // 1. Header with Title & Prominent Identity Badge
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setOpaque(false);

        titleLabel = new JLabel("Game Lobby — Match Gathering");
        titleLabel.setFont(Theme.FONT_TITLE);
        titleLabel.setForeground(Theme.TEXT_WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Top Banner Badge: "YOU ARE: <username>  [👑 HOST]" or "[PLAYER]"
        JPanel badgeRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        badgeRow.setOpaque(false);
        badgeRow.setAlignmentX(Component.CENTER_ALIGNMENT);

        youAreLabel = new JLabel("YOU ARE: Connecting...");
        youAreLabel.setFont(Theme.FONT_HEADING);
        youAreLabel.setForeground(Theme.TEXT_WHITE);

        roleBadgeLabel = new JLabel(" PLAYER ");
        roleBadgeLabel.setFont(Theme.FONT_BOLD);
        roleBadgeLabel.setOpaque(true);
        roleBadgeLabel.setBackground(Theme.ACCENT_LIME);
        roleBadgeLabel.setForeground(Theme.BG_PRIMARY);
        roleBadgeLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.ACCENT_LIME.brighter(), 1),
                BorderFactory.createEmptyBorder(3, 10, 3, 10)
        ));

        badgeRow.add(youAreLabel);
        badgeRow.add(roleBadgeLabel);

        settingsSummaryLabel = new JLabel("Configuring Session Parameters...");
        settingsSummaryLabel.setFont(Theme.FONT_BODY);
        settingsSummaryLabel.setForeground(Theme.TEXT_MUTED);
        settingsSummaryLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(titleLabel);
        headerPanel.add(Box.createVerticalStrut(6));
        headerPanel.add(badgeRow);
        headerPanel.add(Box.createVerticalStrut(6));
        headerPanel.add(settingsSummaryLabel);
        add(headerPanel, BorderLayout.NORTH);

        // 2. Center Roster Card
        JPanel card = Theme.createCardPanel();
        card.setLayout(new BorderLayout(10, 10));

        JLabel rosterTitle = new JLabel("Connected Players Roster");
        rosterTitle.setFont(Theme.FONT_HEADING);
        rosterTitle.setForeground(Theme.TEXT_WHITE);
        card.add(rosterTitle, BorderLayout.NORTH);

        String[] columns = {"#", "Player Handle", "Role", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        playerTable = new JTable(tableModel);
        playerTable.setFont(Theme.FONT_BODY);
        playerTable.setRowHeight(34);
        playerTable.setBackground(Theme.BG_INPUT);
        playerTable.setForeground(Theme.TEXT_WHITE);
        playerTable.setGridColor(Theme.BG_CARD_BORDER);
        playerTable.setSelectionBackground(new Color(0x23, 0x56, 0x7A));
        playerTable.getTableHeader().setFont(Theme.FONT_BOLD);
        playerTable.getTableHeader().setBackground(Theme.BG_CARD);
        playerTable.getTableHeader().setForeground(Theme.ACCENT_LIME);

        // Custom High-Contrast Cell Renderer
        DefaultTableCellRenderer customRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(JLabel.CENTER);

                if (isSelected) {
                    c.setBackground(new Color(0x23, 0x56, 0x7A));
                    c.setForeground(Theme.TEXT_WHITE);
                    return c;
                }

                c.setBackground(row % 2 == 0 ? Theme.BG_INPUT : new Color(0x0E, 0x24, 0x34));
                String str = value != null ? value.toString() : "";

                if (column == 1) { // Player Handle
                    if (str.contains("(You)")) {
                        c.setForeground(Theme.ACCENT_LIME);
                        c.setFont(Theme.FONT_BOLD);
                    } else {
                        c.setForeground(Theme.TEXT_WHITE);
                        c.setFont(Theme.FONT_BODY);
                    }
                } else if (column == 2) { // Role
                    if (str.contains("HOST")) {
                        c.setForeground(Theme.ACCENT_GOLD);
                        c.setFont(Theme.FONT_BOLD);
                    } else {
                        c.setForeground(Theme.TEXT_MUTED);
                        c.setFont(Theme.FONT_BODY);
                    }
                } else if (column == 3) { // Status
                    if ("READY".equals(str)) {
                        c.setForeground(Theme.ACCENT_LIME);
                        c.setFont(Theme.FONT_BOLD);
                    } else {
                        c.setForeground(Theme.TEXT_MUTED);
                        c.setFont(Theme.FONT_BODY);
                    }
                } else {
                    c.setForeground(Theme.TEXT_MUTED);
                    c.setFont(Theme.FONT_BODY);
                }
                return c;
            }
        };

        for (int i = 0; i < playerTable.getColumnCount(); i++) {
            playerTable.getColumnModel().getColumn(i).setCellRenderer(customRenderer);
        }
        playerTable.getColumnModel().getColumn(0).setPreferredWidth(45);
        playerTable.getColumnModel().getColumn(1).setPreferredWidth(180);
        playerTable.getColumnModel().getColumn(2).setPreferredWidth(110);
        playerTable.getColumnModel().getColumn(3).setPreferredWidth(110);

        JScrollPane scrollPane = new JScrollPane(playerTable);
        scrollPane.getViewport().setBackground(Theme.BG_INPUT);
        scrollPane.setBorder(BorderFactory.createLineBorder(Theme.BG_CARD_BORDER));
        card.add(scrollPane, BorderLayout.CENTER);

        add(card, BorderLayout.CENTER);

        // 3. Bottom Controls Area (Leave, Ready / Waiting Text, Start Match + Hint)
        JPanel bottomContainer = new JPanel();
        bottomContainer.setLayout(new BoxLayout(bottomContainer, BoxLayout.Y_AXIS));
        bottomContainer.setOpaque(false);

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        buttonRow.setOpaque(false);

        leaveBtn = Theme.createSecondaryButton("Leave Lobby");
        leaveBtn.addActionListener(e -> handleLeaveLobby());

        readyBtn = Theme.createPrimaryButton("Set Ready");
        readyBtn.addActionListener(e -> handleToggleReady());

        waitingLabel = new JLabel("Waiting for host to start the match...");
        waitingLabel.setFont(Theme.FONT_SUBTITLE);
        waitingLabel.setForeground(Theme.ACCENT_LIME);
        waitingLabel.setVisible(false);

        startBtn = Theme.createPrimaryButton("Start Match");
        startBtn.setBackground(Theme.ACCENT_GOLD);
        startBtn.setForeground(Theme.BG_PRIMARY);
        startBtn.setVisible(false);
        startBtn.setEnabled(false);
        startBtn.addActionListener(e -> handleStartGame());

        buttonRow.add(leaveBtn);
        buttonRow.add(readyBtn);
        buttonRow.add(waitingLabel);
        buttonRow.add(startBtn);

        startHintLabel = new JLabel("Need at least 2 players and everyone READY");
        startHintLabel.setFont(Theme.FONT_SMALL);
        startHintLabel.setForeground(Theme.TEXT_MUTED);
        startHintLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        startHintLabel.setVisible(false);

        bottomContainer.add(buttonRow);
        bottomContainer.add(Box.createVerticalStrut(6));
        bottomContainer.add(startHintLabel);

        add(bottomContainer, BorderLayout.SOUTH);
    }

    private void refreshLocalIdentity(PlayerInfo localPlayer) {
        if (client == null) {
            return;
        }

        String username = client.getUsername();
        boolean isHost = (localPlayer != null && localPlayer.isHost()) ||
                (client.getLocalPlayer() != null && client.getLocalPlayer().isHost());

        youAreLabel.setText("YOU ARE: " + username);

        if (isHost) {
            roleBadgeLabel.setText(" 👑 HOST ");
            roleBadgeLabel.setBackground(Theme.ACCENT_GOLD);
            roleBadgeLabel.setForeground(Theme.BG_PRIMARY);
            roleBadgeLabel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Theme.ACCENT_GOLD.brighter(), 1),
                    BorderFactory.createEmptyBorder(3, 10, 3, 10)
            ));
        } else {
            roleBadgeLabel.setText(" PLAYER ");
            roleBadgeLabel.setBackground(Theme.ACCENT_LIME);
            roleBadgeLabel.setForeground(Theme.BG_PRIMARY);
            roleBadgeLabel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Theme.ACCENT_LIME.brighter(), 1),
                    BorderFactory.createEmptyBorder(3, 10, 3, 10)
            ));
        }

        mainFrame.updateWindowTitle(username, isHost);
    }

    public void updateLobbyState(GameServer.LobbySnapshot snapshot) {
        // 1. Update Settings banner
        GameSettings s = snapshot.getSettings();
        settingsSummaryLabel.setText("Mode: " + s.getMode().getDisplayName() +
                "  •  Rounds: " + s.getTotalRounds() +
                "  •  Timer: " + s.getRoundDurationSeconds() + "s" +
                (s.getMode() == GameSettings.ModeType.NUMBER ? "  •  Range: [" + s.getNumberMin() + ".." + s.getNumberMax() + "]" : ""));

        // 2. Identify local player and determine host role from snapshot
        List<PlayerInfo> players = snapshot.getPlayers();
        PlayerInfo localPlayer = null;
        for (PlayerInfo p : players) {
            if (client != null && p.getUsername().equalsIgnoreCase(client.getUsername())) {
                localPlayer = p;
                this.isReadyState = p.isReady();
                break;
            }
        }

        refreshLocalIdentity(localPlayer);

        boolean isLocalHost = (localPlayer != null && localPlayer.isHost());

        // 3. Update Table
        tableModel.setRowCount(0);
        int idx = 1;
        int readyCount = 0;
        int totalPlayers = players.size();

        for (PlayerInfo p : players) {
            boolean isSelf = client != null && p.getUsername().equalsIgnoreCase(client.getUsername());
            String handleText = isSelf ? p.getUsername() + " (You)" : p.getUsername();
            String roleText = p.isHost() ? "👑 HOST" : "PLAYER";
            String statusText = p.isReady() ? "READY" : "WAITING";

            tableModel.addRow(new Object[]{idx++, handleText, roleText, statusText});

            if (p.isReady()) {
                readyCount++;
            }
        }

        boolean allReady = (totalPlayers > 0 && readyCount == totalPlayers);

        // 4. Role-Specific Controls
        if (isLocalHost) {
            // Host window: hide waiting text and regular ready button; show Start Match + live hint
            waitingLabel.setVisible(false);
            readyBtn.setVisible(false);
            startBtn.setVisible(true);
            startHintLabel.setVisible(true);

            boolean canStart = (totalPlayers >= 2 && allReady);
            startBtn.setEnabled(canStart);

            if (totalPlayers < 2) {
                startHintLabel.setText("Need at least 2 players to start (Currently: " + totalPlayers + "/2)");
                startHintLabel.setForeground(Theme.TEXT_MUTED);
            } else if (!allReady) {
                startHintLabel.setText("Need everyone READY to start (" + readyCount + "/" + totalPlayers + " ready)");
                startHintLabel.setForeground(Theme.TEXT_MUTED);
            } else {
                startHintLabel.setText("All players ready! Click Start Match.");
                startHintLabel.setForeground(Theme.ACCENT_LIME);
            }

        } else {
            // Player window: show waiting text and toggle ready button; hide Start Match
            startBtn.setVisible(false);
            startHintLabel.setVisible(false);
            waitingLabel.setVisible(true);
            readyBtn.setVisible(true);

            readyBtn.setText(isReadyState ? "Cancel Ready" : "Set Ready");
            if (isReadyState) {
                readyBtn.setBackground(Theme.BG_CARD);
                readyBtn.setForeground(Theme.TEXT_WHITE);
            } else {
                readyBtn.setBackground(Theme.ACCENT_LIME);
                readyBtn.setForeground(Theme.BG_PRIMARY);
            }
        }
    }

    private void handleToggleReady() {
        if (client != null && client.isConnected()) {
            client.send(new Message(MessageType.READY_TOGGLE, client.getUsername()));
        }
    }

    private void handleStartGame() {
        if (client != null && client.isConnected()) {
            client.send(new Message(MessageType.START_GAME_REQUEST, client.getUsername()));
        }
    }

    private void handleLeaveLobby() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to leave the lobby?",
                "Confirm Leave",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (client != null) {
                client.disconnect();
            }
            mainFrame.showScreen(MainFrame.SCREEN_START);
        }
    }
}
