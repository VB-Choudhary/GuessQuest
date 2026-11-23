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
 */
public class LobbyPanel extends JPanel {

    private final MainFrame mainFrame;
    private GameClient client;

    private JLabel titleLabel;
    private JLabel settingsSummaryLabel;
    private JTable playerTable;
    private DefaultTableModel tableModel;

    private JButton readyBtn;
    private JButton startBtn;
    private JButton leaveBtn;
    private boolean isReadyState = false;

    public LobbyPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        initUI();
    }

    public void setClient(GameClient client) {
        this.client = client;
        boolean isHost = client != null && client.getLocalPlayer() != null && client.getLocalPlayer().isHost();
        startBtn.setVisible(isHost);
        readyBtn.setText(isHost ? "Host Ready" : "Toggle Ready");
        this.isReadyState = isHost;
    }

    private void initUI() {
        setBackground(Theme.BG_PRIMARY);
        setLayout(new BorderLayout(20, 20));
        setBorder(new EmptyBorder(24, 30, 24, 30));

        // 1. Header
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setOpaque(false);

        titleLabel = new JLabel("Game Lobby — Match Gathering");
        titleLabel.setFont(Theme.FONT_TITLE);
        titleLabel.setForeground(Theme.ACCENT_LIME);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        settingsSummaryLabel = new JLabel("Configuring Session Parameters...");
        settingsSummaryLabel.setFont(Theme.FONT_SUBTITLE);
        settingsSummaryLabel.setForeground(Theme.TEXT_MUTED);
        settingsSummaryLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(titleLabel);
        headerPanel.add(Box.createVerticalStrut(4));
        headerPanel.add(settingsSummaryLabel);
        add(headerPanel, BorderLayout.NORTH);

        // 2. Center Roster Card
        JPanel card = Theme.createCardPanel();
        card.setLayout(new BorderLayout(12, 12));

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
        playerTable.setRowHeight(32);
        playerTable.setBackground(Theme.BG_INPUT);
        playerTable.setForeground(Theme.TEXT_WHITE);
        playerTable.setGridColor(Theme.BG_CARD_BORDER);
        playerTable.setSelectionBackground(new Color(0x23, 0x56, 0x7A));
        playerTable.getTableHeader().setFont(Theme.FONT_BOLD);
        playerTable.getTableHeader().setBackground(Theme.BG_CARD);
        playerTable.getTableHeader().setForeground(Theme.ACCENT_LIME);

        // Center align text in table
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        playerTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        playerTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        playerTable.getColumnModel().getColumn(2).setPreferredWidth(90);
        playerTable.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
        playerTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        playerTable.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);

        JScrollPane scrollPane = new JScrollPane(playerTable);
        scrollPane.getViewport().setBackground(Theme.BG_INPUT);
        scrollPane.setBorder(BorderFactory.createLineBorder(Theme.BG_CARD_BORDER));
        card.add(scrollPane, BorderLayout.CENTER);

        add(card, BorderLayout.CENTER);

        // 3. Bottom Controls Row
        JPanel bottomRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 0));
        bottomRow.setOpaque(false);

        leaveBtn = Theme.createSecondaryButton("Leave Lobby");
        leaveBtn.addActionListener(e -> handleLeaveLobby());

        readyBtn = Theme.createPrimaryButton("Toggle Ready");
        readyBtn.addActionListener(e -> handleToggleReady());

        startBtn = Theme.createPrimaryButton("Start Match");
        startBtn.setBackground(Theme.ACCENT_LIME);
        startBtn.setVisible(false);
        startBtn.addActionListener(e -> handleStartGame());

        bottomRow.add(leaveBtn);
        bottomRow.add(readyBtn);
        bottomRow.add(startBtn);
        add(bottomRow, BorderLayout.SOUTH);
    }

    public void updateLobbyState(GameServer.LobbySnapshot snapshot) {
        // 1. Update Settings banner
        GameSettings s = snapshot.getSettings();
        settingsSummaryLabel.setText("Mode: " + s.getMode().getDisplayName() +
                "  •  Rounds: " + s.getTotalRounds() +
                "  •  Timer: " + s.getRoundDurationSeconds() + "s" +
                (s.getMode() == GameSettings.ModeType.NUMBER ? "  •  Range: [" + s.getNumberMin() + ".." + s.getNumberMax() + "]" : ""));

        // 2. Update Table
        tableModel.setRowCount(0);
        List<PlayerInfo> players = snapshot.getPlayers();
        int idx = 1;
        boolean allReady = true;

        for (PlayerInfo p : players) {
            String role = p.isHost() ? "HOST" : "PLAYER";
            String status = p.isReady() ? "READY" : "WAITING";
            tableModel.addRow(new Object[]{idx++, p.getUsername(), role, status});

            if (!p.isReady()) {
                allReady = false;
            }

            // Sync our local player's state
            if (client != null && p.getUsername().equalsIgnoreCase(client.getUsername())) {
                this.isReadyState = p.isReady();
                readyBtn.setText(isReadyState ? "Cancel Ready" : "Set Ready");
            }
        }

        // Host Start button enabled check: >= 2 players and all ready
        if (client != null && client.getLocalPlayer() != null && client.getLocalPlayer().isHost()) {
            boolean canStart = (players.size() >= 2 && allReady);
            startBtn.setEnabled(canStart);
            startBtn.setToolTipText(canStart ? "Start game session now" : "Requires at least 2 players and all players READY");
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
