package com.guessquest.ui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Central design token repository and custom UI component factory for GuessQuest.
 * Strict palette: Deep Teal (#0F2A3D), Neon Lime (#B6F23C), Crisp White (#F5FAFF).
 */
public final class Theme {

    // Primary Brand Palette
    public static final Color BG_PRIMARY        = new Color(0x0F, 0x2A, 0x3D); // Deep Teal
    public static final Color BG_CARD           = new Color(0x17, 0x3B, 0x54); // Elevated Teal
    public static final Color BG_CARD_BORDER    = new Color(0x23, 0x56, 0x7A);
    public static final Color BG_INPUT          = new Color(0x0A, 0x1E, 0x2C); // Sunken Input Field
    public static final Color BORDER_INPUT      = new Color(0x25, 0x54, 0x76);
    public static final Color BORDER_FOCUS      = new Color(0xB6, 0xF2, 0x3C);

    public static final Color ACCENT_LIME       = new Color(0xB6, 0xF2, 0x3C); // Neon Lime
    public static final Color ACCENT_LIME_HOVER = new Color(0xC9, 0xF8, 0x5E);
    public static final Color ACCENT_LIME_PRESS = new Color(0x9E, 0xD4, 0x2C);

    public static final Color ACCENT_GOLD       = new Color(0xFF, 0xB7, 0x03); // Warm Gold / Amber (Host Badge)
    public static final Color ACCENT_GOLD_HOVER = new Color(0xFF, 0xC6, 0x33);

    public static final Color TEXT_WHITE        = new Color(0xF5, 0xFA, 0xFF); // Primary White
    public static final Color TEXT_MUTED        = new Color(0x8E, 0xAF, 0xCE); // Slate Subtitles
    public static final Color ERROR_CORAL       = new Color(0xFF, 0x6B, 0x6B); // Validation Red
    public static final Color SUCCESS_TEAL      = new Color(0x4E, 0xCC, 0xA3);

    // Standard Typography
    public static final Font FONT_TITLE   = new Font("Segoe UI", Font.BOLD, 26);
    public static final Font FONT_SUBTITLE= new Font("Segoe UI Semibold", Font.PLAIN, 15);
    public static final Font FONT_HEADING = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_BODY    = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_BOLD    = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_LABEL   = new Font("Segoe UI Semibold", Font.PLAIN, 13);
    public static final Font FONT_SMALL   = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_MONO    = new Font("Consolas", Font.BOLD, 14);

    private Theme() {
        // Prevent instantiation
    }

    /**
     * Creates a high-contrast Neon Lime primary action button.
     */
    public static JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) {
                    g2.setColor(ACCENT_LIME_PRESS);
                } else if (getModel().isRollover()) {
                    g2.setColor(ACCENT_LIME_HOVER);
                } else {
                    g2.setColor(ACCENT_LIME);
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };

        btn.setFont(FONT_BOLD);
        btn.setForeground(BG_PRIMARY);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(200, 42));
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
        return btn;
    }

    /**
     * Creates an outlined secondary button with Neon Lime border and white text.
     */
    public static JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                if (getModel().isPressed()) {
                    g2.setColor(new Color(0x1B, 0x43, 0x5F));
                } else if (getModel().isRollover()) {
                    g2.setColor(new Color(0x21, 0x4E, 0x6E));
                } else {
                    g2.setColor(BG_CARD);
                }
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);

                // Lime outline
                g2.setColor(getModel().isRollover() ? ACCENT_LIME : BG_CARD_BORDER);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);

                g2.dispose();
                super.paintComponent(g);
            }
        };

        btn.setFont(FONT_BOLD);
        btn.setForeground(TEXT_WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(140, 40));
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
        return btn;
    }

    /**
     * Creates a rounded card container with elevated surface color and clean border.
     */
    public static JPanel createCardPanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_CARD);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.setColor(BG_CARD_BORDER);
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(20, 24, 20, 24));
        return panel;
    }

    /**
     * Creates a stylized text input field with dark teal sunken background and focus glow.
     */
    public static JTextField createTextField(String defaultText) {
        JTextField field = new JTextField(defaultText) {
            private boolean isFocused = false;

            {
                addFocusListener(new java.awt.event.FocusAdapter() {
                    @Override
                    public void focusGained(java.awt.event.FocusEvent e) {
                        isFocused = true;
                        repaint();
                    }

                    @Override
                    public void focusLost(java.awt.event.FocusEvent e) {
                        isFocused = false;
                        repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_INPUT);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }

            @Override
            protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isFocused ? BORDER_FOCUS : BORDER_INPUT);
                g2.setStroke(new BasicStroke(isFocused ? 1.8f : 1.2f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.dispose();
            }
        };

        field.setFont(FONT_BODY);
        field.setForeground(TEXT_WHITE);
        field.setCaretColor(ACCENT_LIME);
        field.setOpaque(false);
        field.setBorder(new EmptyBorder(8, 12, 8, 12));
        field.setPreferredSize(new Dimension(280, 38));
        return field;
    }

    /**
     * Creates an inline error label in Coral Red.
     */
    public static JLabel createErrorLabel() {
        JLabel label = new JLabel(" ");
        label.setFont(FONT_SMALL);
        label.setForeground(ERROR_CORAL);
        return label;
    }

    /**
     * Creates an input label in Cool Slate.
     */
    public static JLabel createInputLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_LABEL);
        label.setForeground(TEXT_MUTED);
        return label;
    }
}
