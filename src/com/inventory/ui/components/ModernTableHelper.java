package com.inventory.ui.components;

import com.inventory.model.InventoryItem;
import com.inventory.ui.theme.AppTheme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntSupplier;

/**
 * Helper konfigurasi JTable modern terskala otomatis dengan prioritas lebar optimal pada Nama Barang.
 */
public final class ModernTableHelper {

    private ModernTableHelper() {
    }

    /**
     * TableModel bersama untuk daftar InventoryItem dengan tipe kolom akurat agar sorting numerik bekerja tepat.
     */
    public static class InventoryTableModel extends AbstractTableModel {

        private static final String[] COLUMNS = {
                "SKU", "Nama Barang", "Kategori", "Stok", "Harga Satuan", "Total Nilai", "Status Stok"
        };

        private List<InventoryItem> rows = new ArrayList<>();

        public void setItems(List<InventoryItem> items) {
            this.rows = new ArrayList<>(items);
            fireTableDataChanged();
        }

        public InventoryItem getItemAt(int modelRow) {
            if (modelRow < 0 || modelRow >= rows.size()) {
                return null;
            }
            return rows.get(modelRow);
        }

        @Override
        public int getRowCount() {
            return rows.size();
        }

        @Override
        public int getColumnCount() {
            return COLUMNS.length;
        }

        @Override
        public String getColumnName(int column) {
            return COLUMNS[column];
        }

        @Override
        public Class<?> getColumnClass(int columnIndex) {
            switch (columnIndex) {
                case 3:
                    return Integer.class;
                case 4:
                case 5:
                    return Double.class;
                default:
                    return String.class;
            }
        }

        @Override
        public boolean isCellEditable(int rowIndex, int columnIndex) {
            return false;
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            InventoryItem item = rows.get(rowIndex);
            switch (columnIndex) {
                case 0:
                    return item.getSku();
                case 1:
                    return item.getNamaBarang();
                case 2:
                    return item.getKategori();
                case 3:
                    return item.getStok();
                case 4:
                    return item.getHargaSatuan();
                case 5:
                    return item.getTotalNilai();
                case 6:
                    return item.getStatusStok();
                default:
                    return "";
            }
        }
    }

    /**
     * Menerapkan seluruh styling Soft Modern UI terskala ke JTable dan JScrollPane.
     */
    public static void applyModernStyling(JTable table, JScrollPane scrollPane) {
        final int[] hoveredRow = {-1};
        IntSupplier hoverSupplier = () -> hoveredRow[0];

        table.setRowHeight(AppTheme.tableRowHeight());
        table.setFont(AppTheme.FONT_BODY);
        table.setForeground(AppTheme.TEXT_PRIMARY);
        table.setBackground(AppTheme.BG_CARD);
        table.setSelectionBackground(AppTheme.ROW_SELECTED);
        table.setSelectionForeground(AppTheme.TEXT_PRIMARY);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(AppTheme.ROW_DIVIDER);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);

        // Hover row tracking
        MouseAdapter hoverAdapter = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int r = table.rowAtPoint(e.getPoint());
                if (r != hoveredRow[0]) {
                    hoveredRow[0] = r;
                    table.repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (hoveredRow[0] != -1) {
                    hoveredRow[0] = -1;
                    table.repaint();
                }
            }
        };
        table.addMouseMotionListener(hoverAdapter);
        table.addMouseListener(hoverAdapter);

        // Header tabel bersih tanpa bevel/garis vertikal
        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(0, AppTheme.tableHeaderHeight()));
        header.setReorderingAllowed(false);
        header.setBackground(AppTheme.BG_SURFACE_SUBTLE);
        header.setDefaultRenderer(new ModernHeaderRenderer());

        // Proporsi lebar kolom (prioritas utama pada Nama Barang ~30-34% agar tidak terpotong "...")
        TableColumnModel cm = table.getColumnModel();
        if (cm.getColumnCount() >= 7) {
            configureColumn(cm.getColumn(0), 114, 126, 165); // SKU
            configureColumn(cm.getColumn(1), 270, 380, 900); // Nama Barang (fleksibel terbesar)
            configureColumn(cm.getColumn(2), 145, 175, 240); // Kategori
            configureColumn(cm.getColumn(3), 70, 84, 115);   // Stok
            configureColumn(cm.getColumn(4), 128, 148, 195); // Harga Satuan
            configureColumn(cm.getColumn(5), 138, 158, 210); // Total Nilai
            configureColumn(cm.getColumn(6), 132, 148, 185); // Status Stok

            cm.getColumn(0).setCellRenderer(new SkuBadgeRenderer(hoverSupplier));
            cm.getColumn(1).setCellRenderer(new ModernTextCellRenderer(SwingConstants.LEFT, AppTheme.FONT_BODY_BOLD, AppTheme.TEXT_PRIMARY, hoverSupplier));
            cm.getColumn(2).setCellRenderer(new ModernTextCellRenderer(SwingConstants.LEFT, AppTheme.FONT_BODY, AppTheme.TEXT_SECONDARY, hoverSupplier));
            cm.getColumn(3).setCellRenderer(new IntegerCellRenderer(hoverSupplier));
            cm.getColumn(4).setCellRenderer(new CurrencyCellRenderer(false, hoverSupplier));
            cm.getColumn(5).setCellRenderer(new CurrencyCellRenderer(true, hoverSupplier));
            cm.getColumn(6).setCellRenderer(new StatusPillRenderer(hoverSupplier));
        }

        if (scrollPane != null) {
            styleScrollPane(scrollPane, AppTheme.BG_CARD);
        }
    }

    private static void configureColumn(TableColumn col, int baseMin, int basePref, int baseMax) {
        col.setMinWidth(AppTheme.s(baseMin));
        col.setPreferredWidth(AppTheme.s(basePref));
        col.setMaxWidth(AppTheme.s(baseMax));
    }

    /**
     * Styling JScrollPane agar bebas border kotak dan memakai scrollbar tipis membulat terskala.
     */
    public static void styleScrollPane(JScrollPane scrollPane, Color viewportBg) {
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setBackground(viewportBg);
        if (scrollPane.getVerticalScrollBar() != null) {
            scrollPane.getVerticalScrollBar().setUI(new MinimalScrollBarUI());
            scrollPane.getVerticalScrollBar().setUnitIncrement(AppTheme.s(20));
            scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(AppTheme.s(10), Integer.MAX_VALUE));
        }
        if (scrollPane.getHorizontalScrollBar() != null) {
            scrollPane.getHorizontalScrollBar().setUI(new MinimalScrollBarUI());
            scrollPane.getHorizontalScrollBar().setUnitIncrement(AppTheme.s(20));
            scrollPane.getHorizontalScrollBar().setPreferredSize(new Dimension(Integer.MAX_VALUE, AppTheme.s(10)));
        }
    }

    private static class ModernHeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(
                    table, value, false, false, row, column
            );
            label.setOpaque(true);
            label.setBackground(AppTheme.BG_SURFACE_SUBTLE);
            label.setForeground(AppTheme.TEXT_SECONDARY);
            label.setFont(AppTheme.FONT_TABLE_HEADER);
            label.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, AppTheme.BORDER_HAIRLINE),
                    BorderFactory.createEmptyBorder(0, AppTheme.s(14), 0, AppTheme.s(14))
            ));

            int modelCol = table.convertColumnIndexToModel(column);
            if (modelCol == 3 || modelCol == 4 || modelCol == 5) {
                label.setHorizontalAlignment(SwingConstants.RIGHT);
            } else if (modelCol == 6) {
                label.setHorizontalAlignment(SwingConstants.CENTER);
            } else {
                label.setHorizontalAlignment(SwingConstants.LEFT);
            }
            return label;
        }
    }

    private static class ModernTextCellRenderer extends DefaultTableCellRenderer {
        private final Font cellFont;
        private final Color textColor;
        private final IntSupplier hoveredRowSupplier;

        ModernTextCellRenderer(int alignment, Font cellFont, Color textColor, IntSupplier hoveredRowSupplier) {
            setHorizontalAlignment(alignment);
            this.cellFont = cellFont;
            this.textColor = textColor;
            this.hoveredRowSupplier = hoveredRowSupplier;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(
                    table, value, isSelected, false, row, column
            );
            label.setFont(cellFont);
            label.setForeground(textColor);
            label.setBorder(BorderFactory.createEmptyBorder(0, AppTheme.s(14), 0, AppTheme.s(14)));
            label.setBackground(resolveRowBg(isSelected, row, hoveredRowSupplier.getAsInt()));
            return label;
        }
    }

    private static class IntegerCellRenderer extends DefaultTableCellRenderer {
        private final IntSupplier hoveredRowSupplier;

        IntegerCellRenderer(IntSupplier hoveredRowSupplier) {
            setHorizontalAlignment(SwingConstants.RIGHT);
            this.hoveredRowSupplier = hoveredRowSupplier;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            String text = value instanceof Number
                    ? AppTheme.formatInteger(((Number) value).intValue())
                    : String.valueOf(value);
            JLabel label = (JLabel) super.getTableCellRendererComponent(
                    table, text, isSelected, false, row, column
            );
            label.setFont(AppTheme.FONT_BODY_BOLD);
            label.setForeground(AppTheme.TEXT_PRIMARY);
            label.setBorder(BorderFactory.createEmptyBorder(0, AppTheme.s(14), 0, AppTheme.s(14)));
            label.setBackground(resolveRowBg(isSelected, row, hoveredRowSupplier.getAsInt()));
            return label;
        }
    }

    private static class CurrencyCellRenderer extends DefaultTableCellRenderer {
        private final boolean bold;
        private final IntSupplier hoveredRowSupplier;

        CurrencyCellRenderer(boolean bold, IntSupplier hoveredRowSupplier) {
            setHorizontalAlignment(SwingConstants.RIGHT);
            this.bold = bold;
            this.hoveredRowSupplier = hoveredRowSupplier;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            String formatted = value instanceof Number
                    ? AppTheme.formatRupiah(((Number) value).doubleValue())
                    : String.valueOf(value);
            JLabel label = (JLabel) super.getTableCellRendererComponent(
                    table, formatted, isSelected, false, row, column
            );
            label.setFont(bold ? AppTheme.FONT_BODY_BOLD : AppTheme.FONT_BODY);
            label.setForeground(bold ? AppTheme.TEXT_PRIMARY : AppTheme.TEXT_SECONDARY);
            label.setBorder(BorderFactory.createEmptyBorder(0, AppTheme.s(14), 0, AppTheme.s(14)));
            label.setBackground(resolveRowBg(isSelected, row, hoveredRowSupplier.getAsInt()));
            return label;
        }
    }

    /**
     * Renderer kapsul SKU halus terskala di kolom pertama agar kode barang mudah dipindai.
     */
    private static class SkuBadgeRenderer extends JComponent implements TableCellRenderer {
        private final IntSupplier hoveredRowSupplier;
        private String sku = "";
        private Color cellBg = AppTheme.BG_CARD;

        SkuBadgeRenderer(IntSupplier hoveredRowSupplier) {
            this.hoveredRowSupplier = hoveredRowSupplier;
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            this.sku = value == null ? "" : value.toString();
            this.cellBg = resolveRowBg(isSelected, row, hoveredRowSupplier.getAsInt());
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                AppTheme.applyRenderingHints(g2);
                g2.setColor(cellBg);
                g2.fillRect(0, 0, getWidth(), getHeight());

                if (sku.isEmpty()) {
                    return;
                }

                g2.setFont(AppTheme.FONT_BADGE);
                FontMetrics fm = g2.getFontMetrics();
                int padX = AppTheme.s(11);
                int leftMargin = AppTheme.s(14);
                int bw = Math.min(getWidth() - leftMargin - AppTheme.s(8), fm.stringWidth(sku) + padX * 2);
                int bh = AppTheme.s(30);
                int bx = leftMargin;
                int by = (getHeight() - bh) / 2;
                double arc = AppTheme.s(8) * 2.0;

                g2.setColor(AppTheme.SKU_BADGE_BG);
                g2.fill(new RoundRectangle2D.Double(bx, by, bw, bh, arc, arc));
                g2.setColor(AppTheme.BORDER_HAIRLINE);
                g2.setStroke(new BasicStroke(Math.max(1.0f, AppTheme.sf(1.0f))));
                g2.draw(new RoundRectangle2D.Double(bx + 0.5, by + 0.5, bw - 1.0, bh - 1.0, arc, arc));

                g2.setColor(AppTheme.SECONDARY_TEXT);
                int ty = by + (bh - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(sku, bx + padX, ty);
            } finally {
                g2.dispose();
            }
        }
    }

    private static Color resolveRowBg(boolean isSelected, int row, int hoveredRow) {
        if (isSelected) {
            return AppTheme.ROW_SELECTED;
        }
        if (row == hoveredRow) {
            return AppTheme.ROW_HOVER;
        }
        return AppTheme.BG_CARD;
    }

    /**
     * Scrollbar minimalis tipis tanpa tombol panah atas/bawah.
     */
    private static class MinimalScrollBarUI extends BasicScrollBarUI {

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return createZeroButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return createZeroButton();
        }

        private JButton createZeroButton() {
            JButton btn = new JButton();
            btn.setPreferredSize(new Dimension(0, 0));
            btn.setMinimumSize(new Dimension(0, 0));
            btn.setMaximumSize(new Dimension(0, 0));
            return btn;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
            g.setColor(c.getParent() != null ? c.getParent().getBackground() : AppTheme.BG_CARD);
            g.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
            if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                AppTheme.applyRenderingHints(g2);
                g2.setColor(isThumbRollover() ? AppTheme.SCROLL_THUMB_HOVER : AppTheme.SCROLL_THUMB);
                int pad = AppTheme.s(2);
                int w = Math.max(AppTheme.s(4), thumbBounds.width - pad * 2);
                int h = Math.max(AppTheme.s(18), thumbBounds.height - pad * 2);
                int arc = Math.min(w, h);
                g2.fill(new RoundRectangle2D.Double(thumbBounds.x + pad, thumbBounds.y + pad, w, h, arc, arc));
            } finally {
                g2.dispose();
            }
        }
    }
}
