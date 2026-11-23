package com.guessquest.ui;

import com.guessquest.persistence.HistoryStore;
import com.guessquest.persistence.SettingsStore;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Historical matches and all-time records viewer.
 * Visualizes both the CSV log and the Java-serialized binary high scores.
 */
public class HistoryDialog extends JDialog {

    public HistoryDialog(JFrame parent) {
        super(parent, "GuessQuest — Match History & All-Time Top Scores", true);
        initUI();
    }

    private void initUI() {
        setSize(780, 520);
        setMinimumSize(new Dimension(650, 420));
        setLocationRelativeTo(getParent());
        getContentPane().setBackground(Theme.BG_PRIMARY);
        setLayout(new BorderLayout(12, 12));

        // 1. Header
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(16, 20, 4, 20));

        JLabel title = new JLabel("Match History & Top Scores");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.ACCENT_LIME);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel pathLabel = new JLabel("Storage Directory: " + SettingsStore.getAppDataDirectory().toAbsolutePath());
        pathLabel.setFont(Theme.FONT_SMALL);
        pathLabel.setForeground(Theme.TEXT_MUTED);
        pathLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(pathLabel);
        add(header, BorderLayout.NORTH);

        // 2. Tabbed Pane (CSV vs Binary Serialization)
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(Theme.FONT_BOLD);
        tabbedPane.setBackground(Theme.BG_CARD);
        tabbedPane.setForeground(Theme.TEXT_WHITE);

        // Tab 1: CSV Match History
        tabbedPane.addTab("CSV Match History Log", createCsvHistoryPanel());

        // Tab 2: Binary Serialized Top Scores
        tabbedPane.addTab("All-Time Top Scores (Serialized)", createTopScoresPanel());

        add(tabbedPane, BorderLayout.CENTER);

        // 3. Close Button
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottom.setOpaque(false);
        bottom.setBorder(new EmptyBorder(8, 0, 14, 0));

        JButton closeBtn = Theme.createPrimaryButton("Close");
        closeBtn.setPreferredSize(new Dimension(140, 38));
        closeBtn.addActionListener(e -> dispose());
        bottom.add(closeBtn);

        add(bottom, BorderLayout.SOUTH);
    }

    private JPanel createCsvHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(Theme.BG_PRIMARY);
        panel.setBorder(new EmptyBorder(12, 16, 12, 16));

        String[] cols = {"Date", "Mode", "Rounds", "Players", "Winner", "Winning Score", "Summary"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        List<String[]> rows = HistoryStore.getCsvHistory();
        for (String[] r : rows) {
            if (r.length >= 8) {
                // r[0] is Timestamp, r[1] is Date, r[2] is Mode, r[3] is Rounds, r[4] is PlayerCount, r[5] is Winner, r[6] is WinningScore, r[7] is Summary
                model.addRow(new Object[]{r[1], r[2], r[3], r[4], r[5], r[6] + " pts", r[7]});
            }
        }

        JTable table = createStyledTable(model);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createTopScoresPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(Theme.BG_PRIMARY);
        panel.setBorder(new EmptyBorder(12, 16, 12, 16));

        String[] cols = {"Rank", "Date", "Player", "High Score", "Game Mode"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        List<HistoryStore.TopScoreEntry> topScores = HistoryStore.getTopScores();
        int rank = 1;
        for (HistoryStore.TopScoreEntry entry : topScores) {
            model.addRow(new Object[]{
                    "#" + (rank++),
                    entry.getDate(),
                    entry.getUsername(),
                    entry.getScore() + " pts",
                    entry.getMode()
            });
        }

        JTable table = createStyledTable(model);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(Theme.FONT_BODY);
        table.setRowHeight(28);
        table.setBackground(Theme.BG_INPUT);
        table.setForeground(Theme.TEXT_WHITE);
        table.setGridColor(Theme.BG_CARD_BORDER);
        table.getTableHeader().setFont(Theme.FONT_BOLD);
        table.getTableHeader().setBackground(Theme.BG_CARD);
        table.getTableHeader().setForeground(Theme.ACCENT_LIME);

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(JLabel.CENTER);
        if (table.getColumnCount() > 0) {
            table.getColumnModel().getColumn(0).setCellRenderer(center);
        }
        return table;
    }
}
