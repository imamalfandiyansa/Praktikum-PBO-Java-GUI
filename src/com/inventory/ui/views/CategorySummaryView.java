package com.inventory.ui.views;

import com.inventory.model.InventoryItem;
import com.inventory.service.InventoryManager;
import com.inventory.ui.components.CategoryDonutChart;
import com.inventory.ui.components.ModernTableHelper;
import com.inventory.ui.components.RoundedPanel;
import com.inventory.ui.components.SoftButton;
import com.inventory.ui.theme.AppTheme;
import com.inventory.ui.theme.VectorIcons;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Halaman Ringkasan Kategori terskala otomatis: visualisasi agregasi HashMap berupa Donut Chart & Grid Kartu Pastel.
 */
public class CategorySummaryView extends JPanel {

    private final InventoryManager manager;
    private final Runnable onSaveCsvRequested;
    private final Consumer<String> onCategoryClicked;

    private CategoryDonutChart donutChart;
    private JPanel legendListPanel;
    private JLabel lblHealthSummary;
    private JPanel cardsGridPanel;

    public CategorySummaryView(InventoryManager manager,
                               Runnable onSaveCsvRequested,
                               Consumer<String> onCategoryClicked) {
        this.manager = manager;
        this.onSaveCsvRequested = onSaveCsvRequested;
        this.onCategoryClicked = onCategoryClicked;

        setBackground(AppTheme.BG_CANVAS);
        setLayout(new BorderLayout());

        JPanel scrollContent = new JPanel();
        scrollContent.setBackground(AppTheme.BG_CANVAS);
        scrollContent.setLayout(new BoxLayout(scrollContent, BoxLayout.Y_AXIS));
        scrollContent.setBorder(BorderFactory.createEmptyBorder(AppTheme.s(28), AppTheme.s(32), AppTheme.s(30), AppTheme.s(32)));

        scrollContent.add(createHeader());
        scrollContent.add(Box.createVerticalStrut(AppTheme.s(20)));
        scrollContent.add(createAnalyticsCard());
        scrollContent.add(Box.createVerticalStrut(AppTheme.s(22)));
        scrollContent.add(createSectionLabel("Rincian per Kategori (Klik kartu untuk filter di Inventaris)"));
        scrollContent.add(Box.createVerticalStrut(AppTheme.s(14)));

        cardsGridPanel = new JPanel(new GridLayout(0, 3, AppTheme.s(18), AppTheme.s(18)));
        cardsGridPanel.setOpaque(false);
        cardsGridPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollContent.add(cardsGridPanel);

        JScrollPane scrollPane = new JScrollPane(scrollContent);
        ModernTableHelper.styleScrollPane(scrollPane, AppTheme.BG_CANVAS);
        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(AppTheme.s(16), 0));
        header.setOpaque(false);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, AppTheme.s(76)));

        JPanel titleCol = new JPanel();
        titleCol.setOpaque(false);
        titleCol.setLayout(new BoxLayout(titleCol, BoxLayout.Y_AXIS));

        JLabel lblTitle = new JLabel("Ringkasan Kategori");
        lblTitle.setFont(AppTheme.FONT_PAGE_TITLE);
        lblTitle.setForeground(AppTheme.TEXT_PRIMARY);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSubtitle = new JLabel("Agregasi jumlah jenis barang, total unit stok, dan valuasi inventaris berbasis HashMap.");
        lblSubtitle.setFont(AppTheme.FONT_SUBTITLE);
        lblSubtitle.setForeground(AppTheme.TEXT_SECONDARY);
        lblSubtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        titleCol.add(lblTitle);
        titleCol.add(Box.createVerticalStrut(AppTheme.s(4)));
        titleCol.add(lblSubtitle);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, AppTheme.s(4)));
        actions.setOpaque(false);
        SoftButton btnSave = new SoftButton("Simpan CSV", SoftButton.Variant.SECONDARY,
                VectorIcons.save(16, AppTheme.SECONDARY_TEXT));
        btnSave.addActionListener(e -> onSaveCsvRequested.run());
        actions.add(btnSave);

        header.add(titleCol, BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);
        return header;
    }

    private RoundedPanel createAnalyticsCard() {
        RoundedPanel card = new RoundedPanel(new GridBagLayout());
        card.setBorder(BorderFactory.createEmptyBorder(AppTheme.s(24), AppTheme.s(26), AppTheme.s(24), AppTheme.s(26)));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, AppTheme.s(350)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.BOTH;

        // Kiri: Donut Chart
        JPanel chartWrapper = new JPanel(new BorderLayout(0, AppTheme.s(10)));
        chartWrapper.setOpaque(false);

        JLabel lblChartTitle = new JLabel("Distribusi Valuasi per Kategori", SwingConstants.CENTER);
        lblChartTitle.setFont(AppTheme.FONT_SECTION_TITLE);
        lblChartTitle.setForeground(AppTheme.TEXT_PRIMARY);

        donutChart = new CategoryDonutChart();

        chartWrapper.add(lblChartTitle, BorderLayout.NORTH);
        chartWrapper.add(donutChart, BorderLayout.CENTER);

        gbc.gridx = 0;
        gbc.weightx = 0.36;
        gbc.insets = AppTheme.insets(0, 0, 0, 24);
        card.add(chartWrapper, gbc);

        // Pemisah vertikal halus
        JPanel divider = new JPanel();
        divider.setBackground(AppTheme.BORDER_HAIRLINE);
        divider.setPreferredSize(new Dimension(1, AppTheme.s(220)));
        gbc.gridx = 1;
        gbc.weightx = 0.0;
        gbc.insets = AppTheme.insets(8, 0, 8, 24);
        card.add(divider, gbc);

        // Kanan: Legend Detail + Ringkasan Kesehatan Stok
        JPanel rightCol = new JPanel(new BorderLayout(0, AppTheme.s(14)));
        rightCol.setOpaque(false);

        JLabel lblLegendHeader = new JLabel("Komposisi Nilai & Stok per Kategori");
        lblLegendHeader.setFont(AppTheme.FONT_SECTION_TITLE);
        lblLegendHeader.setForeground(AppTheme.TEXT_PRIMARY);

        legendListPanel = new JPanel();
        legendListPanel.setOpaque(false);
        legendListPanel.setLayout(new BoxLayout(legendListPanel, BoxLayout.Y_AXIS));

        RoundedPanel healthFooter = new RoundedPanel(12, AppTheme.BG_SURFACE_SUBTLE, AppTheme.BORDER_HAIRLINE);
        healthFooter.setLayout(new BorderLayout());
        healthFooter.setBorder(BorderFactory.createEmptyBorder(AppTheme.s(11), AppTheme.s(14), AppTheme.s(11), AppTheme.s(14)));
        lblHealthSummary = new JLabel("Kesehatan Stok: 0% Aman");
        lblHealthSummary.setFont(AppTheme.FONT_HELPER_BOLD);
        lblHealthSummary.setForeground(AppTheme.TEXT_SECONDARY);
        healthFooter.add(lblHealthSummary, BorderLayout.CENTER);

        rightCol.add(lblLegendHeader, BorderLayout.NORTH);
        rightCol.add(legendListPanel, BorderLayout.CENTER);
        rightCol.add(healthFooter, BorderLayout.SOUTH);

        gbc.gridx = 2;
        gbc.weightx = 0.64;
        gbc.insets = AppTheme.insets(0, 0, 0, 0);
        card.add(rightCol, gbc);

        return card;
    }

    private JLabel createSectionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(AppTheme.FONT_SECTION_TITLE);
        label.setForeground(AppTheme.TEXT_PRIMARY);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    public void refreshData() {
        Map<String, InventoryManager.CategorySummary> summaries = manager.getCategorySummaries();
        double grandTotalValue = manager.getTotalNilaiInventaris();
        int totalItems = manager.getTotalJenisBarang();
        int amanCount = manager.countByStatus(InventoryItem.STATUS_AMAN);
        int menipisCount = manager.countByStatus(InventoryItem.STATUS_MENIPIS);
        int habisCount = manager.countByStatus(InventoryItem.STATUS_HABIS);

        List<CategoryDonutChart.Slice> slices = new ArrayList<>();
        legendListPanel.removeAll();
        cardsGridPanel.removeAll();

        for (InventoryManager.CategorySummary summary : summaries.values()) {
            Color accent = AppTheme.getCategoryAccent(summary.getKategori());
            double share = grandTotalValue > 0 ? (summary.getTotalNilai() / grandTotalValue) * 100.0 : 0.0;

            slices.add(new CategoryDonutChart.Slice(summary.getKategori(), summary.getTotalNilai(), accent));
            legendListPanel.add(createLegendRow(summary, accent, share));
            legendListPanel.add(Box.createVerticalStrut(AppTheme.s(9)));

            cardsGridPanel.add(createCategoryCard(summary, share));
        }

        if (summaries.isEmpty()) {
            JLabel empty = new JLabel("Belum ada data inventaris untuk diringkas.");
            empty.setFont(AppTheme.FONT_BODY);
            empty.setForeground(AppTheme.TEXT_MUTED);
            legendListPanel.add(empty);
        }

        donutChart.setSlices(
                slices,
                summaries.size() + " Kategori",
                AppTheme.formatInteger(totalItems) + " Jenis Barang"
        );

        int amanPct = totalItems > 0 ? (int) Math.round((amanCount * 100.0) / totalItems) : 0;
        lblHealthSummary.setText(
                "Kesehatan Stok: " + amanPct + "% Aman (" + amanCount + ")  •  "
                        + "Menipis: " + menipisCount + "  •  "
                        + "Habis: " + habisCount + "  •  "
                        + "Total Valuasi: " + AppTheme.formatRupiah(grandTotalValue)
        );

        legendListPanel.revalidate();
        legendListPanel.repaint();
        cardsGridPanel.revalidate();
        cardsGridPanel.repaint();
    }

    private JPanel createLegendRow(InventoryManager.CategorySummary summary, Color accent, double share) {
        JPanel row = new JPanel(new BorderLayout(AppTheme.s(10), 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, AppTheme.s(34)));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, AppTheme.s(8), AppTheme.s(2)));
        left.setOpaque(false);

        JLabel lblName = new JLabel(summary.getKategori(), VectorIcons.statusDot(10, accent), JLabel.LEFT);
        lblName.setIconTextGap(AppTheme.s(9));
        lblName.setFont(AppTheme.FONT_BODY_BOLD);
        lblName.setForeground(AppTheme.TEXT_PRIMARY);

        JLabel lblItems = new JLabel("(" + summary.getJumlahJenisBarang() + " item • " + summary.getTotalStok() + " unit)");
        lblItems.setFont(AppTheme.FONT_HELPER);
        lblItems.setForeground(AppTheme.TEXT_SECONDARY);

        left.add(lblName);
        left.add(lblItems);

        JLabel lblRight = new JLabel(String.format(Locale.ROOT, "%.1f%%  •  %s", share, AppTheme.formatRupiah(summary.getTotalNilai())));
        lblRight.setFont(AppTheme.FONT_BODY_BOLD);
        lblRight.setForeground(AppTheme.TEXT_PRIMARY);

        row.add(left, BorderLayout.WEST);
        row.add(lblRight, BorderLayout.EAST);
        return row;
    }

    private RoundedPanel createCategoryCard(InventoryManager.CategorySummary summary, double share) {
        Color surface = AppTheme.getCategorySurface(summary.getKategori());
        Color accent = AppTheme.getCategoryAccent(summary.getKategori());

        RoundedPanel card = new RoundedPanel(AppTheme.BASE_RADIUS_CARD, AppTheme.BG_CARD, AppTheme.BORDER_HAIRLINE);
        card.setLayout(new BorderLayout(0, AppTheme.s(14)));
        card.setBorder(BorderFactory.createEmptyBorder(AppTheme.s(20), AppTheme.s(22), AppTheme.s(20), AppTheme.s(22)));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Top badge pastel kategori + persentase
        JPanel topRow = new JPanel(new BorderLayout(AppTheme.s(8), 0));
        topRow.setOpaque(false);

        RoundedPanel tag = new RoundedPanel(10, surface, null);
        tag.setLayout(new FlowLayout(FlowLayout.LEFT, AppTheme.s(11), AppTheme.s(5)));
        JLabel lblCat = new JLabel(summary.getKategori());
        lblCat.setFont(AppTheme.FONT_BADGE);
        lblCat.setForeground(accent);
        tag.add(lblCat);

        JLabel lblShare = new JLabel(String.format(Locale.ROOT, "%.1f%%", share));
        lblShare.setFont(AppTheme.FONT_HELPER_BOLD);
        lblShare.setForeground(AppTheme.TEXT_SECONDARY);

        topRow.add(tag, BorderLayout.WEST);
        topRow.add(lblShare, BorderLayout.EAST);

        // Center: Total Nilai besar
        JPanel valueBox = new JPanel();
        valueBox.setOpaque(false);
        valueBox.setLayout(new BoxLayout(valueBox, BoxLayout.Y_AXIS));

        JLabel lblValCaption = new JLabel("Total Nilai Kategori");
        lblValCaption.setFont(AppTheme.FONT_HELPER);
        lblValCaption.setForeground(AppTheme.TEXT_SECONDARY);

        JLabel lblVal = new JLabel(AppTheme.formatRupiah(summary.getTotalNilai()));
        lblVal.setFont(AppTheme.font(Font.BOLD, 21f));
        lblVal.setForeground(AppTheme.TEXT_PRIMARY);

        valueBox.add(lblValCaption);
        valueBox.add(Box.createVerticalStrut(AppTheme.s(4)));
        valueBox.add(lblVal);

        // Bottom: 2 metrik sejajar (Jenis Barang & Unit Stok)
        JPanel metrics = new JPanel(new GridLayout(1, 2, AppTheme.s(10), 0));
        metrics.setOpaque(false);
        metrics.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, AppTheme.BORDER_HAIRLINE),
                BorderFactory.createEmptyBorder(AppTheme.s(12), 0, 0, 0)
        ));

        metrics.add(createMiniMetric("Jenis Barang", AppTheme.formatInteger(summary.getJumlahJenisBarang()) + " SKU"));
        metrics.add(createMiniMetric("Total Unit", AppTheme.formatInteger(summary.getTotalStok()) + " unit"));

        card.add(topRow, BorderLayout.NORTH);
        card.add(valueBox, BorderLayout.CENTER);
        card.add(metrics, BorderLayout.SOUTH);

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBorderColor(accent);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setBorderColor(AppTheme.BORDER_HAIRLINE);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                onCategoryClicked.accept(summary.getKategori());
            }
        });

        return card;
    }

    private JPanel createMiniMetric(String label, String value) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        JLabel lbl = new JLabel(label);
        lbl.setFont(AppTheme.FONT_HELPER);
        lbl.setForeground(AppTheme.TEXT_MUTED);

        JLabel val = new JLabel(value);
        val.setFont(AppTheme.FONT_BODY_BOLD);
        val.setForeground(AppTheme.TEXT_PRIMARY);

        p.add(lbl);
        p.add(Box.createVerticalStrut(AppTheme.s(3)));
        p.add(val);
        return p;
    }
}
