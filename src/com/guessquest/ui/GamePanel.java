package com.guessquest.ui;

import com.guessquest.client.GameClient;
import com.guessquest.common.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * Main gameplay screen for active rounds.
 * Displays real-time countdown, polymorphic mystery clues, progressive hints,
 * private feedback history, and opponent solve status.
 */
public class GamePanel extends JPanel {

    private final MainFrame mainFrame;
    private GameClient client;

    private JLabel modeBadge;
    private JLabel roundLabel;
    private JLabel timerLabel;

    private JLabel clueTitle;
    private JLabel categoryPill;
    private JLabel primaryPromptLabel;
    private JLabel hintBanner;

    private JTextField guessField;
    private JButton submitBtn;
    private JLabel solveStatusBanner;

    private DefaultListModel<String> feedbackListModel;
    private JList<String> feedbackList;

    private DefaultListModel<String> opponentsListModel;
    private JList<String> opponentsList;

    private boolean isSolved = false;

    public GamePanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        initUI();
    }

    public void setClient(GameClient client) {
        this.client = client;
    }

    private void initUI() {
        setBackground(Theme.BG_PRIMARY);
        setLayout(new BorderLayout(14, 14));
        setBorder(new EmptyBorder(16, 24, 16, 24));

        // 1. Top HUD
        JPanel hudPanel = Theme.createCardPanel();
        hudPanel.setLayout(new BorderLayout(16, 0));

        JPanel leftHud = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        leftHud.setOpaque(false);

        modeBadge = new JLabel(" GAME MODE ");
        modeBadge.setFont(Theme.FONT_BOLD);
        modeBadge.setForeground(Theme.BG_PRIMARY);
        modeBadge.setBackground(Theme.ACCENT_LIME);
        modeBadge.setOpaque(true);
        modeBadge.setBorder(new EmptyBorder(4, 10, 4, 10));

        roundLabel = new JLabel("Round 1 of 3");
        roundLabel.setFont(Theme.FONT_HEADING);
        roundLabel.setForeground(Theme.TEXT_WHITE);

        leftHud.add(modeBadge);
        leftHud.add(roundLabel);
        hudPanel.add(leftHud, BorderLayout.WEST);

        // Center / Right Countdown Timer
        timerLabel = new JLabel("00:60");
        timerLabel.setFont(new Font("Consolas", Font.BOLD, 28));
        timerLabel.setForeground(Theme.ACCENT_LIME);
        timerLabel.setBorder(new EmptyBorder(0, 0, 0, 12));
        hudPanel.add(timerLabel, BorderLayout.EAST);

        add(hudPanel, BorderLayout.NORTH);

        // 2. Center Puzzle Card & Guess Input
        JPanel centerContainer = new JPanel();
        centerContainer.setLayout(new BoxLayout(centerContainer, BoxLayout.Y_AXIS));
        centerContainer.setOpaque(false);

        JPanel puzzleCard = Theme.createCardPanel();
        puzzleCard.setLayout(new BoxLayout(puzzleCard, BoxLayout.Y_AXIS));
        puzzleCard.setAlignmentX(Component.CENTER_ALIGNMENT);

        clueTitle = new JLabel("Mystery Puzzle");
        clueTitle.setFont(Theme.FONT_SUBTITLE);
        clueTitle.setForeground(Theme.TEXT_MUTED);
        clueTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        categoryPill = new JLabel(" Category: General ");
        categoryPill.setFont(Theme.FONT_SMALL);
        categoryPill.setForeground(Theme.TEXT_WHITE);
        categoryPill.setBackground(new Color(0x23, 0x56, 0x7A));
        categoryPill.setOpaque(true);
        categoryPill.setBorder(new EmptyBorder(3, 8, 3, 8));
        categoryPill.setAlignmentX(Component.CENTER_ALIGNMENT);

        primaryPromptLabel = new JLabel("P R O M P T");
        primaryPromptLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        primaryPromptLabel.setForeground(Theme.TEXT_WHITE);
        primaryPromptLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        hintBanner = new JLabel("Hint will appear during the round...");
        hintBanner.setFont(Theme.FONT_BODY);
        hintBanner.setForeground(Theme.ACCENT_LIME);
        hintBanner.setAlignmentX(Component.CENTER_ALIGNMENT);

        puzzleCard.add(clueTitle);
        puzzleCard.add(Box.createVerticalStrut(4));
        puzzleCard.add(categoryPill);
        puzzleCard.add(Box.createVerticalStrut(10));
        puzzleCard.add(primaryPromptLabel);
        puzzleCard.add(Box.createVerticalStrut(8));
        puzzleCard.add(hintBanner);

        centerContainer.add(puzzleCard);
        centerContainer.add(Box.createVerticalStrut(12));

        // Guess Input Row
        JPanel inputCard = Theme.createCardPanel();
        inputCard.setLayout(new BoxLayout(inputCard, BoxLayout.Y_AXIS));
        inputCard.setAlignmentX(Component.CENTER_ALIGNMENT);

        solveStatusBanner = new JLabel("Enter your guess below:");
        solveStatusBanner.setFont(Theme.FONT_LABEL);
        solveStatusBanner.setForeground(Theme.TEXT_MUTED);
        solveStatusBanner.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel inputRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        inputRow.setOpaque(false);
        inputRow.setAlignmentX(Component.CENTER_ALIGNMENT);

        guessField = Theme.createTextField("");
        guessField.setPreferredSize(new Dimension(320, 40));
        guessField.addActionListener(e -> handleSubmitGuess()); // Submit on Enter

        submitBtn = Theme.createPrimaryButton("Submit Guess");
        submitBtn.setPreferredSize(new Dimension(150, 40));
        submitBtn.addActionListener(e -> handleSubmitGuess());

        inputRow.add(guessField);
        inputRow.add(submitBtn);

        inputCard.add(solveStatusBanner);
        inputCard.add(Box.createVerticalStrut(4));
        inputCard.add(inputRow);

        centerContainer.add(inputCard);
        add(centerContainer, BorderLayout.CENTER);

        // 3. Bottom Split: Left = Private Feedback, Right = Opponent Roster
        JPanel bottomSplit = new JPanel(new GridLayout(1, 2, 14, 0));
        bottomSplit.setOpaque(false);
        bottomSplit.setPreferredSize(new Dimension(740, 150));

        // Feedback List
        JPanel feedbackCard = Theme.createCardPanel();
        feedbackCard.setLayout(new BorderLayout(0, 6));

        JLabel fbTitle = new JLabel("Private Guess Feedback History");
        fbTitle.setFont(Theme.FONT_LABEL);
        fbTitle.setForeground(Theme.TEXT_MUTED);
        feedbackCard.add(fbTitle, BorderLayout.NORTH);

        feedbackListModel = new DefaultListModel<>();
        feedbackList = new JList<>(feedbackListModel);
        feedbackList.setFont(Theme.FONT_MONO);
        feedbackList.setBackground(Theme.BG_INPUT);
        feedbackList.setForeground(Theme.TEXT_WHITE);

        JScrollPane fbScroll = new JScrollPane(feedbackList);
        fbScroll.setBorder(BorderFactory.createLineBorder(Theme.BG_CARD_BORDER));
        feedbackCard.add(fbScroll, BorderLayout.CENTER);
        bottomSplit.add(feedbackCard);

        // Opponents Roster
        JPanel opponentsCard = Theme.createCardPanel();
        opponentsCard.setLayout(new BorderLayout(0, 6));

        JLabel oppTitle = new JLabel("Opponents Solve Status");
        oppTitle.setFont(Theme.FONT_LABEL);
        oppTitle.setForeground(Theme.TEXT_MUTED);
        opponentsCard.add(oppTitle, BorderLayout.NORTH);

        opponentsListModel = new DefaultListModel<>();
        opponentsList = new JList<>(opponentsListModel);
        opponentsList.setFont(Theme.FONT_BODY);
        opponentsList.setBackground(Theme.BG_INPUT);
        opponentsList.setForeground(Theme.TEXT_WHITE);

        JScrollPane oppScroll = new JScrollPane(opponentsList);
        oppScroll.setBorder(BorderFactory.createLineBorder(Theme.BG_CARD_BORDER));
        opponentsCard.add(oppScroll, BorderLayout.CENTER);
        bottomSplit.add(opponentsCard);

        add(bottomSplit, BorderLayout.SOUTH);
    }

    public void onRoundStart(RoundClue clue) {
        this.isSolved = false;
        modeBadge.setText(" " + clue.getModeName().toUpperCase() + " ");
        roundLabel.setText("Round " + clue.getRoundNumber() + " of " + clue.getTotalRounds());
        timerLabel.setText(String.format("00:%02d", clue.getDurationSeconds()));
        timerLabel.setForeground(Theme.ACCENT_LIME);

        categoryPill.setText(" Category: " + clue.getCategory() +
                (clue.getLetterCount() > 0 ? " (" + clue.getLetterCount() + " letters)" : "") + " ");
        primaryPromptLabel.setText(clue.getPrimaryPrompt());
        hintBanner.setText(clue.getHintText());

        guessField.setText("");
        guessField.setEnabled(true);
        submitBtn.setEnabled(true);
        solveStatusBanner.setText("Enter your guess below:");
        solveStatusBanner.setForeground(Theme.TEXT_MUTED);

        feedbackListModel.clear();
        opponentsListModel.clear();
        guessField.requestFocusInWindow();
    }

    public void onTick(int secondsRemaining) {
        timerLabel.setText(String.format("00:%02d", secondsRemaining));
        if (secondsRemaining <= 10) {
            timerLabel.setForeground(Theme.ERROR_CORAL);
        } else {
            timerLabel.setForeground(Theme.ACCENT_LIME);
        }
    }

    public void onHint(String hintText) {
        hintBanner.setText(hintText);
    }

    public void onGuessFeedback(GuessFeedback feedback) {
        String entry = "[" + String.format("%.1f", feedback.getElapsedSeconds()) + "s] " +
                (feedback.getGuess().isEmpty() ? "(Empty)" : feedback.getGuess()) +
                " -> " + feedback.getFeedbackText();
        feedbackListModel.addElement(entry);
        feedbackList.ensureIndexIsVisible(feedbackListModel.size() - 1);

        if (feedback.isCorrect()) {
            this.isSolved = true;
            guessField.setEnabled(false);
            submitBtn.setEnabled(false);
            solveStatusBanner.setText("SOLVED (#" + feedback.getSolveRank() + ")! Waiting for other players...");
            solveStatusBanner.setForeground(Theme.ACCENT_LIME);
        }
    }

    public void onPlayerSolved(PlayerInfo player) {
        String entry = "• " + player.getUsername() + " solved! (#" + player.getSolveRank() +
                " in " + String.format("%.1f", player.getSolveTimeSeconds()) + "s)";
        opponentsListModel.addElement(entry);
        opponentsList.ensureIndexIsVisible(opponentsListModel.size() - 1);
    }

    public void onRoundEnd(RoundEndInfo endInfo) {
        guessField.setEnabled(false);
        submitBtn.setEnabled(false);

        StringBuilder sb = new StringBuilder();
        sb.append("Round ").append(endInfo.getRoundNumber()).append(" Concluded!\n\n");
        sb.append("• Reason: ").append(endInfo.getReason()).append("\n");
        sb.append("• Secret Answer: ").append(endInfo.getSecretAnswer()).append("\n\n");

        List<PlayerInfo> solvers = endInfo.getSolvers();
        if (solvers.isEmpty()) {
            sb.append("No players solved this round.\n");
        } else {
            sb.append("Round Solvers:\n");
            for (PlayerInfo p : solvers) {
                sb.append("  #").append(p.getSolveRank()).append(" - ").append(p.getUsername())
                        .append(" (").append(String.format("%.1f", p.getSolveTimeSeconds())).append("s)\n");
            }
        }

        if (endInfo.getLeaderboardSnapshot() != null) {
            sb.append("\n--- Current Tournament Standings ---\n");
            int rank = 1;
            for (com.guessquest.game.PlayerScore ps : endInfo.getLeaderboardSnapshot().getStandings()) {
                sb.append("  #").append(rank++).append("  ").append(ps.getUsername())
                        .append(" — Total: ").append(ps.getTotalScore()).append(" pts")
                        .append(" (This Round: +").append(ps.getLastRoundBreakdown().getTotalPoints()).append(" pts)\n");
            }
        }

        if (endInfo.isHasNextRound()) {
            sb.append("\nNext round starting in 5 seconds...");
        } else {
            sb.append("\nAll rounds complete! Announcing champion...");
        }

        JOptionPane.showMessageDialog(this, sb.toString(), "Round " + endInfo.getRoundNumber() + " Summary", JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleSubmitGuess() {
        if (isSolved || client == null || !client.isConnected()) {
            return;
        }

        String guess = guessField.getText().trim();
        if (guess.isEmpty()) {
            return;
        }

        client.send(new Message(MessageType.GUESS_SUBMIT, client.getUsername(), guess));
        guessField.setText("");
        guessField.requestFocusInWindow();
    }
}
