package com.inventory.ui.components;

import com.inventory.model.InventoryItem;
import com.inventory.ui.theme.AppTheme;

import javax.swing.JComponent;
import javax.swing.JTable;
import javax.swing.table.TableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.function.IntSupplier;

/**
 * Custom TableCellRenderer terskala otomatis untuk menggambar pill badge membulat (• Aman / • Menipis / • Habis).
 */
public class StatusPillRenderer extends JComponent implements TableCellRenderer {

    private final IntSupplier hoveredRowSupplier;

    private String statusText = "";
    private Color cellBg = AppTheme.BG_CARD;
    private Color pillBg = AppTheme.CAT_LAINNYA_SURFACE;
    private Color pillFg = AppTheme.TEXT_PRIMARY;

    public StatusPillRenderer() {
        this(() -> -1);
    }

    public StatusPillRenderer(IntSupplier hoveredRowSupplier) {
        this.hoveredRowSupplier = hoveredRowSupplier != null ? hoveredRowSupplier : () -> -1;
        setOpaque(true);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
                                                   boolean isSelected, boolean hasFocus,
                                                   int row, int column) {
        statusText = value == null ? "" : value.toString();

        if (isSelected) {
            cellBg = AppTheme.ROW_SELECTED;
        } else if (row == hoveredRowSupplier.getAsInt()) {
            cellBg = AppTheme.ROW_HOVER;
        } else {
            cellBg = AppTheme.BG_CARD;
        }

        if (InventoryItem.STATUS_AMAN.equalsIgnoreCase(statusText)) {
            pillBg = AppTheme.STATUS_AMAN_BG;
            pillFg = AppTheme.STATUS_AMAN_FG;
        } else if (InventoryItem.STATUS_MENIPIS.equalsIgnoreCase(statusText)) {
            pillBg = AppTheme.STATUS_MENIPIS_BG;
            pillFg = AppTheme.STATUS_MENIPIS_FG;
        } else if (InventoryItem.STATUS_HABIS.equalsIgnoreCase(statusText)) {
            pillBg = AppTheme.STATUS_HABIS_BG;
            pillFg = AppTheme.STATUS_HABIS_FG;
        } else {
            pillBg = AppTheme.CAT_LAINNYA_SURFACE;
            pillFg = AppTheme.TEXT_SECONDARY;
        }

        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            AppTheme.applyRenderingHints(g2);

            // Latar belakang sel
            g2.setColor(cellBg);
            g2.fillRect(0, 0, getWidth(), getHeight());

            if (statusText.isEmpty()) {
                return;
            }

            g2.setFont(AppTheme.FONT_BADGE);
            FontMetrics fm = g2.getFontMetrics();
            int dotSize = AppTheme.s(7);
            int dotGap = AppTheme.s(7);
            int padX = AppTheme.s(13);
            int textWidth = fm.stringWidth(statusText);
            int pillWidth = padX * 2 + dotSize + dotGap + textWidth;
            int pillHeight = AppTheme.s(30);
            int pillX = (getWidth() - pillWidth) / 2;
            int pillY = (getHeight() - pillHeight) / 2;

            // Kapsul pill pastel
            g2.setColor(pillBg);
            g2.fill(new RoundRectangle2D.Double(pillX, pillY, pillWidth, pillHeight, pillHeight, pillHeight));

            // Titik indikator bulat
            double dotX = pillX + padX;
            double dotY = pillY + (pillHeight - dotSize) / 2.0;
            g2.setColor(pillFg);
            g2.fill(new Ellipse2D.Double(dotX, dotY, dotSize, dotSize));

            // Teks status
            int textX = pillX + padX + dotSize + dotGap;
            int textY = pillY + (pillHeight - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(statusText, textX, textY);
        } finally {
            g2.dispose();
        }
    }
}
