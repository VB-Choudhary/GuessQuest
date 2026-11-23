package com.guessquest.ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Custom styled About Modal Dialog for GuessQuest.
 * Highlights Project Context: Section C, Roll No 294, Project 9.
 */
public class AboutDialog extends JDialog {

    public AboutDialog(JFrame parent) {
        super(parent, "About GuessQuest", true);
        initUI();
    }

    private void initUI() {
        setResizable(false);
        getContentPane().setBackground(Theme.BG_PRIMARY);
        setLayout(new BorderLayout());

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(Theme.BG_PRIMARY);
        contentPanel.setBorder(new EmptyBorder(24, 28, 20, 28));

        // Header Title
        JLabel titleLabel = new JLabel("GuessQuest");
        titleLabel.setFont(Theme.FONT_TITLE);
        titleLabel.setForeground(Theme.ACCENT_LIME);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Multiplayer Number & Word Game");
        subtitleLabel.setFont(Theme.FONT_SUBTITLE);
        subtitleLabel.setForeground(Theme.TEXT_WHITE);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        contentPanel.add(titleLabel);
        contentPanel.add(Box.createVerticalStrut(4));
        contentPanel.add(subtitleLabel);
        contentPanel.add(Box.createVerticalStrut(18));

        // Info Card
        JPanel card = Theme.createCardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setAlignmentX(Component.CENTER_ALIGNMENT);

        addInfoRow(card, "Course Project:", "Java Project (Section C)");
        addInfoRow(card, "Project ID:", "Project 9 — Multiplayer Number/Word Game");
        addInfoRow(card, "Developer Roll No:", "294");
        addInfoRow(card, "Review Window:", "18–19 Nov 2026");
        addInfoRow(card, "Architecture:", "Pure Java 21, Swing GUI, Sockets");
        addInfoRow(card, "Networking:", "Server-Authoritative, Serializable Messages");
        addInfoRow(card, "Default Port:", "5294 (Incorporating Roll 294)");

        contentPanel.add(card);
        contentPanel.add(Box.createVerticalStrut(20));

        // Close Button
        JButton closeBtn = Theme.createPrimaryButton("Got it!");
        closeBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        closeBtn.addActionListener(e -> dispose());
        contentPanel.add(closeBtn);

        add(contentPanel, BorderLayout.CENTER);
        pack();
        setLocationRelativeTo(getParent());
    }

    private void addInfoRow(JPanel container, String label, String value) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(380, 26));

        JLabel lbl = new JLabel(label);
        lbl.setFont(Theme.FONT_LABEL);
        lbl.setForeground(Theme.TEXT_MUTED);

        JLabel val = new JLabel(value);
        val.setFont(Theme.FONT_BOLD);
        val.setForeground(Theme.TEXT_WHITE);

        row.add(lbl, BorderLayout.WEST);
        row.add(val, BorderLayout.EAST);
        container.add(row);
        container.add(Box.createVerticalStrut(6));
    }
}
