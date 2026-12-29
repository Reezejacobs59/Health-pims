package com.healthfirst.util;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

/**
 * Central place for all colours and fonts used across HealthFirst PIMS.
 * near-black backgrounds, warm gold accents and cream text.
 */
public final class Theme {

    // Core palette
    public static final Color BG_DARK       = new Color(0x14, 0x14, 0x14); // page background
    public static final Color BG_PANEL      = new Color(0x1E, 0x1E, 0x1E); // cards / panels
    public static final Color BG_PANEL_ALT  = new Color(0x26, 0x24, 0x20); // slightly lighter panel
    public static final Color GOLD          = new Color(0xC9, 0xA2, 0x27); // primary accent
    public static final Color GOLD_DARK     = new Color(0xA3, 0x82, 0x1D); // hover / pressed
    public static final Color CREAM         = new Color(0xF5, 0xF1, 0xE8); // primary text on dark
    public static final Color MUTED         = new Color(0xB9, 0xB2, 0xA6); // secondary text
    public static final Color BORDER        = new Color(0x3A, 0x36, 0x2E);
    public static final Color DANGER        = new Color(0xC0, 0x4A, 0x3E);
    public static final Color SUCCESS       = new Color(0x5E, 0x8D, 0x5A);
    public static final Color TABLE_ROW_ALT = new Color(0x22, 0x21, 0x1D);

    public static final Font FONT_TITLE   = new Font("Serif", Font.BOLD, 28);
    public static final Font FONT_SUBTLE  = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_HEADING = new Font("Serif", Font.BOLD, 18);
    public static final Font FONT_LABEL   = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_BUTTON  = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_TABLE   = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_TABLE_HEAD = new Font("SansSerif", Font.BOLD, 13);

    private Theme() {}

    /** A gold, rounded "call to action" button (e.g. BOOK A TABLE / LOGIN). */
    public static JButton goldButton(String text) {
        JButton b = new JButton(text.toUpperCase());
        b.setFont(FONT_BUTTON);
        b.setForeground(BG_DARK);
        b.setBackground(GOLD);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(10, 22, 10, 22));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addChangeListener(e -> {
            if (b.getModel().isPressed() || b.getModel().isRollover()) {
                b.setBackground(GOLD_DARK);
            } else {
                b.setBackground(GOLD);
            }
        });
        return b;
    }

    /** A plain outlined button used for secondary actions. */
    public static JButton outlineButton(String text) {
        JButton b = new JButton(text.toUpperCase());
        b.setFont(FONT_BUTTON);
        b.setForeground(CREAM);
        b.setBackground(BG_PANEL_ALT);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(GOLD, 1),
                BorderFactory.createEmptyBorder(9, 20, 9, 20)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    /** A destructive (delete) button. */
    public static JButton dangerButton(String text) {
        JButton b = new JButton(text.toUpperCase());
        b.setFont(FONT_BUTTON);
        b.setForeground(CREAM);
        b.setBackground(DANGER);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JTextField textField() {
        JTextField f = new JTextField();
        styleField(f);
        return f;
    }

    public static JPasswordField passwordField() {
        JPasswordField f = new JPasswordField();
        styleField(f);
        return f;
    }

    private static void styleField(JTextField f) {
        f.setBackground(BG_PANEL_ALT);
        f.setForeground(CREAM);
        f.setCaretColor(GOLD);
        f.setFont(FONT_LABEL);
        f.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
    }

    public static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(MUTED);
        l.setFont(FONT_LABEL);
        return l;
    }

    public static void styleTable(JTable table) {
        table.setBackground(BG_PANEL);
        table.setForeground(CREAM);
        table.setFont(FONT_TABLE);
        table.setRowHeight(28);
        table.setGridColor(BORDER);
        table.setSelectionBackground(GOLD_DARK);
        table.setSelectionForeground(Color.WHITE);
        table.getTableHeader().setBackground(BG_PANEL_ALT);
        table.getTableHeader().setForeground(GOLD);
        table.getTableHeader().setFont(FONT_TABLE_HEAD);
        table.setFillsViewportHeight(true);
    }

    public static void styleScroll(JScrollPane sp) {
        sp.getViewport().setBackground(BG_PANEL);
        sp.setBorder(new LineBorder(BORDER, 1));
    }
}
