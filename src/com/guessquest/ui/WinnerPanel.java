package com.guessquest.ui;

import com.guessquest.client.GameClient;
import com.guessquest.common.MatchResult;
import com.guessquest.common.Message;
import com.guessquest.common.MessageType;
import com.guessquest.game.PlayerScore;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Tournament conclusion and award ceremony screen.
 * Displays champion(s), co-winner ties, final standings table, and Play Again controls.
 */
public class WinnerPanel extends JPanel {

    private final MainFrame mainFrame;
    private GameClient client;
    private MatchResult lastResult;

    private JLabel titleLabel;
    private JLabel winnerAnnouncementLabel;
    private JLabel matchDetailsLabel;

    private JTable standingsTable;
    private DefaultTableModel tableModel;

    private JButton playAgainBtn;
    private JButton returnLobbyBtn;
    private JButton historyBtn;
    private JButton exitMenuBtn;

    public WinnerPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        initUI();
    }

    public void setClient(GameClient client) {
        this.client = client;
    }

    private void initUI() {
        setBackground(Theme.BG_PRIMARY);
        setLayout(new BorderLayout(16, 16));
        setBorder(new EmptyBorder(20, 28, 20, 28));

        // 1. Header Trophy Banner
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setOpaque(false);

        titleLabel = new JLabel("TOURNAMENT COMPLETE");
        titleLabel.setFont(Theme.FONT_SUBTITLE);
        titleLabel.setForeground(Theme.TEXT_MUTED);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        winnerAnnouncementLabel = new JLabel("Winner Announcement");
        winnerAnnouncementLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        winnerAnnouncementLabel.setForeground(Theme.ACCENT_LIME);
        winnerAnnouncementLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        matchDetailsLabel = new JLabel("Mode • Rounds Summary");
        matchDetailsLabel.setFont(Theme.FONT_BODY);
        matchDetailsLabel.setForeground(Theme.TEXT_WHITE);
        matchDetailsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(titleLabel);
        headerPanel.add(Box.createVerticalStrut(4));
        headerPanel.add(winnerAnnouncementLabel);
        headerPanel.add(Box.createVerticalStrut(6));
        headerPanel.add(matchDetailsLabel);
        add(headerPanel, BorderLayout.NORTH);

        // 2. Center Standings Card
        JPanel card = Theme.createCardPanel();
        card.setLayout(new BorderLayout(10, 10));

        JLabel tableTitle = new JLabel("Final Tournament Standings & Rankings");
        tableTitle.setFont(Theme.FONT_HEADING);
        tableTitle.setForeground(Theme.TEXT_WHITE);
        card.add(tableTitle, BorderLayout.NORTH);

        String[] columns = {"Rank", "Player", "Total Score", "Rounds Won", "Total Time", "Round Scores"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        standingsTable = new JTable(tableModel);
        standingsTable.setFont(Theme.FONT_BODY);
        standingsTable.setRowHeight(32);
        standingsTable.setBackground(Theme.BG_INPUT);
        standingsTable.setForeground(Theme.TEXT_WHITE);
        standingsTable.setGridColor(Theme.BG_CARD_BORDER);
        standingsTable.getTableHeader().setFont(Theme.FONT_BOLD);
        standingsTable.getTableHeader().setBackground(Theme.BG_CARD);
        standingsTable.getTableHeader().setForeground(Theme.ACCENT_LIME);

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(JLabel.CENTER);
        standingsTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        standingsTable.getColumnModel().getColumn(0).setCellRenderer(center);
        standingsTable.getColumnModel().getColumn(2).setPreferredWidth(90);
        standingsTable.getColumnModel().getColumn(2).setCellRenderer(center);
        standingsTable.getColumnModel().getColumn(3).setPreferredWidth(90);
        standingsTable.getColumnModel().getColumn(3).setCellRenderer(center);
        standingsTable.getColumnModel().getColumn(4).setPreferredWidth(90);
        standingsTable.getColumnModel().getColumn(4).setCellRenderer(center);

        JScrollPane scroll = new JScrollPane(standingsTable);
        scroll.getViewport().setBackground(Theme.BG_INPUT);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BG_CARD_BORDER));
        card.add(scroll, BorderLayout.CENTER);

        add(card, BorderLayout.CENTER);

        // 3. Bottom Controls
        JPanel bottomRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        bottomRow.setOpaque(false);

        historyBtn = Theme.createSecondaryButton("Match Records");
        historyBtn.setPreferredSize(new Dimension(150, 42));
        historyBtn.addActionListener(e -> new HistoryDialog(mainFrame).setVisible(true));

        exitMenuBtn = Theme.createSecondaryButton("Main Menu");
        exitMenuBtn.setPreferredSize(new Dimension(130, 42));
        exitMenuBtn.addActionListener(e -> {
            if (client != null) client.disconnect();
            mainFrame.showScreen(MainFrame.SCREEN_START);
        });

        returnLobbyBtn = Theme.createSecondaryButton("Return to Lobby");
        returnLobbyBtn.setPreferredSize(new Dimension(150, 42));
        returnLobbyBtn.addActionListener(e -> mainFrame.showScreen(MainFrame.SCREEN_LOBBY));

        playAgainBtn = Theme.createPrimaryButton("Play Again");
        playAgainBtn.setPreferredSize(new Dimension(160, 42));
        playAgainBtn.addActionListener(e -> handlePlayAgain());

        bottomRow.add(historyBtn);
        bottomRow.add(exitMenuBtn);
        bottomRow.add(returnLobbyBtn);
        bottomRow.add(playAgainBtn);
        add(bottomRow, BorderLayout.SOUTH);
    }

    public void onMatchOver(MatchResult result) {
        this.lastResult = result;
        winnerAnnouncementLabel.setText(result.getWinnerDisplayString());
        matchDetailsLabel.setText("Mode: " + result.getModeName() + "  •  Total Rounds: " + result.getTotalRounds());

        tableModel.setRowCount(0);
        List<PlayerScore> standings = result.getFinalStandings();
        int rank = 1;
        for (PlayerScore ps : standings) {
            String rankStr = "#" + rank++;
            if (rank - 1 == 1) {
                rankStr = "1st [WINNER]";
            }
            StringBuilder roundsList = new StringBuilder();
            for (int r : ps.getRoundScores()) {
                roundsList.append(r).append(" ");
            }

            tableModel.addRow(new Object[]{
                    rankStr,
                    ps.getUsername(),
                    ps.getTotalScore() + " pts",
                    ps.getRoundsWon(),
                    String.format("%.1f", ps.getTotalSolveTimeSeconds()) + "s",
                    roundsList.toString().trim()
            });
        }

        boolean isHost = client != null && client.getLocalPlayer() != null && client.getLocalPlayer().isHost();
        playAgainBtn.setEnabled(isHost);
        playAgainBtn.setToolTipText(isHost ? "Restart tournament with same players" : "Waiting for host to restart");
    }

    private void handlePlayAgain() {
        if (client != null && client.isConnected()) {
            client.send(new Message(MessageType.PLAY_AGAIN_REQUEST, client.getUsername()));
        }
    }
}
