package com.inventory.ui;

import com.inventory.model.InventoryItem;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

/**
 * Custom TableCellRenderer untuk mewarnai kolom Status Stok (Aman, Menipis, Habis).
 */
public class StatusCellRenderer extends DefaultTableCellRenderer {

    private static final Color AMAN_BG = new Color(220, 252, 231);
    private static final Color AMAN_FG = new Color(21, 128, 61);

    private static final Color MENIPIS_BG = new Color(254, 243, 199);
    private static final Color MENIPIS_FG = new Color(180, 83, 9);

    private static final Color HABIS_BG = new Color(254, 226, 226);
    private static final Color HABIS_FG = new Color(185, 28, 28);

    private static final Color SELECTED_BG = new Color(219, 234, 254);

    public StatusCellRenderer() {
        setHorizontalAlignment(SwingConstants.CENTER);
        setOpaque(true);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
                                                   boolean isSelected, boolean hasFocus,
                                                   int row, int column) {
        JLabel label = (JLabel) super.getTableCellRendererComponent(
                table, value, isSelected, hasFocus, row, column
        );

        String status = value == null ? "" : value.toString();
        label.setFont(label.getFont().deriveFont(Font.BOLD));
        label.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));

        if (InventoryItem.STATUS_AMAN.equalsIgnoreCase(status)) {
            label.setForeground(AMAN_FG);
            label.setBackground(isSelected ? SELECTED_BG : AMAN_BG);
        } else if (InventoryItem.STATUS_MENIPIS.equalsIgnoreCase(status)) {
            label.setForeground(MENIPIS_FG);
            label.setBackground(isSelected ? SELECTED_BG : MENIPIS_BG);
        } else if (InventoryItem.STATUS_HABIS.equalsIgnoreCase(status)) {
            label.setForeground(HABIS_FG);
            label.setBackground(isSelected ? SELECTED_BG : HABIS_BG);
        } else {
            label.setForeground(table.getForeground());
            label.setBackground(isSelected ? SELECTED_BG : Color.WHITE);
        }

        return label;
    }
}
