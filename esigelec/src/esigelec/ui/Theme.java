package esigelec.ui;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class Theme {

    // Couleurs
    public static final Color NAVY        = new Color(0x1a2540);
    public static final Color NAVY_LIGHT  = new Color(0x253152);
    public static final Color TEAL        = new Color(0x2ab4a0);
    public static final Color TEAL_LIGHT  = new Color(0x3dd6c0);
    public static final Color AMBER       = new Color(0xf5a623);
    public static final Color ROSE        = new Color(0xe85d7a);
    public static final Color VIOLET      = new Color(0x7c6ef5);
    public static final Color BLUE        = new Color(0x1a7ac2);
    public static final Color GREEN       = new Color(0x27ae60);
    public static final Color SURFACE     = new Color(0xf4f6fb);
    public static final Color WHITE       = Color.WHITE;
    public static final Color TEXT_PRI    = new Color(0x1a2540);
    public static final Color TEXT_SEC    = new Color(0x6b7a99);
    public static final Color TEXT_MUTED  = new Color(0x9ba8c4);
    public static final Color BORDER      = new Color(0xe2e8f4);

    // Polices
    public static final Font FONT_TITLE  = new Font("SansSerif", Font.BOLD, 20);
    public static final Font FONT_SUB    = new Font("SansSerif", Font.PLAIN, 12);
    public static final Font FONT_BODY   = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_BOLD   = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_SMALL  = new Font("SansSerif", Font.PLAIN, 11);
    public static final Font FONT_H2     = new Font("SansSerif", Font.BOLD, 16);
    public static final Font FONT_H3     = new Font("SansSerif", Font.BOLD, 14);
    public static final Font FONT_KPI    = new Font("SansSerif", Font.BOLD, 30);

    // ── Helpers de création de composants ───────────────────────

    public static JButton primaryButton(String label) {
        JButton btn = new JButton(label);
        btn.setBackground(TEAL);
        btn.setForeground(WHITE);
        btn.setFont(FONT_BOLD);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        return btn;
    }

    public static JButton dangerButton(String label) {
        JButton btn = primaryButton(label);
        btn.setBackground(ROSE);
        return btn;
    }

    public static JButton secondaryButton(String label) {
        JButton btn = new JButton(label);
        btn.setBackground(SURFACE);
        btn.setForeground(TEXT_SEC);
        btn.setFont(FONT_BODY);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1, true),
            BorderFactory.createEmptyBorder(7, 14, 7, 14)
        ));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        return btn;
    }

    public static JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1, true),
            BorderFactory.createEmptyBorder(16, 18, 16, 18)
        ));
        return p;
    }

    public static JLabel titleLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_TITLE);
        l.setForeground(NAVY);
        return l;
    }

    public static JLabel h2Label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_H2);
        l.setForeground(NAVY);
        return l;
    }

    public static JLabel h3Label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_H3);
        l.setForeground(NAVY);
        return l;
    }

    public static JLabel mutedLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_SMALL);
        l.setForeground(TEXT_MUTED);
        return l;
    }

    public static JLabel badge(String text, Color bg, Color fg) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(new Font("SansSerif", Font.BOLD, 11));
        l.setForeground(fg);
        l.setBackground(bg);
        l.setOpaque(true);
        l.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
        return l;
    }

    public static JTextField styledField(int cols) {
        JTextField f = new JTextField(cols);
        f.setFont(FONT_BODY);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1, true),
            BorderFactory.createEmptyBorder(7, 10, 7, 10)
        ));
        return f;
    }

    public static JPasswordField styledPassField(int cols) {
        JPasswordField f = new JPasswordField(cols);
        f.setFont(FONT_BODY);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1, true),
            BorderFactory.createEmptyBorder(7, 10, 7, 10)
        ));
        return f;
    }

    public static JTable styledTable(javax.swing.table.TableModel model) {
        JTable t = new JTable(model);
        t.setFont(FONT_BODY);
        t.setRowHeight(34);
        t.setGridColor(BORDER);
        t.setBackground(WHITE);
        t.setSelectionBackground(new Color(0xd6f5f1));
        t.setSelectionForeground(TEXT_PRI);
        t.getTableHeader().setFont(FONT_BOLD);
        t.getTableHeader().setBackground(SURFACE);
        t.getTableHeader().setForeground(TEXT_SEC);
        t.setIntercellSpacing(new Dimension(10, 4));
        t.setFillsViewportHeight(true);
        return t;
    }

    /** Barre de progression colorée */
    public static JProgressBar progressBar(int val, int max, Color color) {
        JProgressBar pb = new JProgressBar(0, max);
        pb.setValue(val);
        pb.setForeground(color);
        pb.setBackground(BORDER);
        pb.setBorderPainted(false);
        pb.setStringPainted(false);
        pb.setPreferredSize(new Dimension(120, 6));
        return pb;
    }

    /** Séparateur horizontal */
    public static JSeparator separator() {
        JSeparator sep = new JSeparator();
        sep.setForeground(BORDER);
        return sep;
    }

    public static Color statutColor(String statut) {
        return switch (statut) {
            case "Active"    -> GREEN;
            case "En cours"  -> AMBER;
            case "Clôturée"  -> ROSE;
            default          -> TEXT_MUTED;
        };
    }

    public static Color inscriptionStatutColor(String statut) {
        return switch (statut) {
            case "Validée"    -> GREEN;
            case "En attente" -> AMBER;
            case "Refusée"    -> ROSE;
            default           -> TEXT_MUTED;
        };
    }
}
