package rentalkamera.util;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.JTableHeader;

/** Konstanta tema dan komponen helper Swing agar tampilan konsisten & rapi. */
public final class ModernUI {
    public static final Color PRIMARY = new Color(15, 76, 129);
    public static final Color BG_LIGHT = new Color(241, 245, 249);
    public static final Color BORDER = new Color(203, 213, 225);
    public static final Color GREEN = new Color(22, 138, 72);
    public static final Color AMBER = new Color(217, 130, 15);
    public static final Color RED = new Color(198, 40, 40);
    public static final Color SLATE = new Color(71, 85, 105);

    private ModernUI() {
    }

    public static JButton button(String teks, Color warna) {
        JButton b = new JButton(teks);
        b.setBackground(warna);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setMargin(new Insets(6, 14, 6, 14));
        return b;
    }

    public static JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(12, 14, 12, 14)));
        return p;
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(26);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.setGridColor(new Color(226, 232, 240));
        JTableHeader header = table.getTableHeader();
        header.setBackground(PRIMARY);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("SansSerif", Font.BOLD, 12));
        header.setPreferredSize(new Dimension(0, 30));
    }

    public static JLabel heading(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(new Font("SansSerif", Font.BOLD, 14));
        l.setForeground(PRIMARY);
        return l;
    }
}
