package com.inventory.ui.views;

import com.inventory.model.InventoryItem;
import com.inventory.service.InventoryManager;
import com.inventory.ui.components.ModernTableHelper;
import com.inventory.ui.components.RoundedPanel;
import com.inventory.ui.components.SearchField;
import com.inventory.ui.components.SegmentedStockBar;
import com.inventory.ui.components.SoftButton;
import com.inventory.ui.components.SoftComboBox;
import com.inventory.ui.theme.AppTheme;
import com.inventory.ui.theme.VectorIcons;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Halaman utama Inventaris terskala otomatis: Header + Aksi Cepat, Hero Overview Strip, Category Pill Tabs, dan Tabel Inventaris lega.
 */
public class InventoryView extends JPanel {

    private static final String FILTER_ALL_CATEGORY = "Semua Kategori";
    private static final String FILTER_ALL_STATUS = "Semua Status";

    private final InventoryManager manager;
    private final Runnable onAddRequested;
    private final Consumer<InventoryItem> onEditRequested;
    private final Consumer<InventoryItem> onDeleteRequested;
    private final Runnable onSaveCsvRequested;
    private final Runnable onImportCsvRequested;
    private final Runnable onExportCsvRequested;

    // Header & Hero Overview
    private JLabel lblPageSubtitle;
    private JLabel lblTotalNilai;
    private JLabel lblTotalUnit;
    private JLabel lblAttentionChip;
    private JLabel lblTotalJenis;
    private SegmentedStockBar segmentedStockBar;

    // Filter & Pill Tabs
    private final Map<String, SoftButton> categoryPillButtons = new LinkedHashMap<>();
    private String activeCategoryFilter = FILTER_ALL_CATEGORY;
    private SearchField searchField;
    private SoftComboBox<String> cmbStatusFilter;

    // Table & Contextual Buttons
    private final ModernTableHelper.InventoryTableModel tableModel = new ModernTableHelper.InventoryTableModel();
    private JTable inventoryTable;
    private SoftButton btnEdit;
    private SoftButton btnDelete;

    // Footer Status
    private JLabel lblRowCounter;
    private JLabel lblSaveIndicator;

    public InventoryView(InventoryManager manager,
                         Runnable onAddRequested,
                         Consumer<InventoryItem> onEditRequested,
                         Consumer<InventoryItem> onDeleteRequested,
                         Runnable onSaveCsvRequested,
                         Runnable onImportCsvRequested,
                         Runnable onExportCsvRequested) {
        this.manager = manager;
        this.onAddRequested = onAddRequested;
        this.onEditRequested = onEditRequested;
        this.onDeleteRequested = onDeleteRequested;
        this.onSaveCsvRequested = onSaveCsvRequested;
        this.onImportCsvRequested = onImportCsvRequested;
        this.onExportCsvRequested = onExportCsvRequested;

        setBackground(AppTheme.BG_CANVAS);
        setLayout(new BorderLayout(0, AppTheme.s(18)));
        setBorder(BorderFactory.createEmptyBorder(AppTheme.s(28), AppTheme.s(32), AppTheme.s(26), AppTheme.s(32)));

        buildLayout();
        registerListeners();
    }

    private void buildLayout() {
        JPanel topStack = new JPanel();
        topStack.setOpaque(false);
        topStack.setLayout(new BoxLayout(topStack, BoxLayout.Y_AXIS));

        topStack.add(createHeaderRow());
        topStack.add(Box.createVerticalStrut(AppTheme.s(20)));
        topStack.add(createHeroOverviewCard());
        topStack.add(Box.createVerticalStrut(AppTheme.s(16)));
        topStack.add(createCategoryPillBar());

        add(topStack, BorderLayout.NORTH);
        add(createTableCard(), BorderLayout.CENTER);
    }

    private JPanel createHeaderRow() {
        JPanel header = new JPanel(new BorderLayout(AppTheme.s(16), 0));
        header.setOpaque(false);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel titleCol = new JPanel();
        titleCol.setOpaque(false);
        titleCol.setLayout(new BoxLayout(titleCol, BoxLayout.Y_AXIS));

        JLabel lblTitle = new JLabel("Inventaris Barang");
        lblTitle.setFont(AppTheme.FONT_PAGE_TITLE);
        lblTitle.setForeground(AppTheme.TEXT_PRIMARY);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblPageSubtitle = new JLabel("0 jenis barang terdaftar • Sumber aktif: data/inventory.csv");
        lblPageSubtitle.setFont(AppTheme.FONT_SUBTITLE);
        lblPageSubtitle.setForeground(AppTheme.TEXT_SECONDARY);
        lblPageSubtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        titleCol.add(lblTitle);
        titleCol.add(Box.createVerticalStrut(AppTheme.s(4)));
        titleCol.add(lblPageSubtitle);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, AppTheme.s(10), AppTheme.s(4)));
        actions.setOpaque(false);

        SoftButton btnSave = new SoftButton("Simpan CSV", SoftButton.Variant.SECONDARY,
                VectorIcons.save(16, AppTheme.SECONDARY_TEXT));
        SoftButton btnImport = new SoftButton("Import", SoftButton.Variant.SECONDARY,
                VectorIcons.importCsv(16, AppTheme.SECONDARY_TEXT));
        SoftButton btnExport = new SoftButton("Export", SoftButton.Variant.SECONDARY,
                VectorIcons.exportCsv(16, AppTheme.SECONDARY_TEXT));
        SoftButton btnAdd = new SoftButton("Tambah Barang", SoftButton.Variant.PRIMARY,
                VectorIcons.plus(16, AppTheme.PRIMARY_TEXT));

        btnSave.addActionListener(e -> onSaveCsvRequested.run());
        btnImport.addActionListener(e -> onImportCsvRequested.run());
        btnExport.addActionListener(e -> onExportCsvRequested.run());
        btnAdd.addActionListener(e -> onAddRequested.run());

        actions.add(btnSave);
        actions.add(btnImport);
        actions.add(btnExport);
        actions.add(btnAdd);

        header.add(titleCol, BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);
        return header;
    }

    private RoundedPanel createHeroOverviewCard() {
        RoundedPanel hero = new RoundedPanel(new GridBagLayout());
        hero.setBorder(BorderFactory.createEmptyBorder(AppTheme.s(22), AppTheme.s(26), AppTheme.s(20), AppTheme.s(26)));
        hero.setAlignmentX(Component.LEFT_ALIGNMENT);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.gridy = 0;

        // Sisi Kiri: Total Nilai & Total Unit
        JPanel leftSide = new JPanel();
        leftSide.setOpaque(false);
        leftSide.setLayout(new BoxLayout(leftSide, BoxLayout.Y_AXIS));

        JLabel lblNilaiTitle = new JLabel("Total Nilai Inventaris");
        lblNilaiTitle.setFont(AppTheme.FONT_TABLE_HEADER);
        lblNilaiTitle.setForeground(AppTheme.TEXT_SECONDARY);
        lblNilaiTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblTotalNilai = new JLabel("Rp 0");
        lblTotalNilai.setFont(AppTheme.FONT_KPI_VALUE);
        lblTotalNilai.setForeground(AppTheme.TEXT_PRIMARY);
        lblTotalNilai.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel subMetrics = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        subMetrics.setOpaque(false);
        subMetrics.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblTotalUnit = new JLabel("Total Unit Stok: 0 unit");
        lblTotalUnit.setFont(AppTheme.FONT_HELPER_BOLD);
        lblTotalUnit.setForeground(AppTheme.TEXT_SECONDARY);

        lblAttentionChip = new JLabel();
        lblAttentionChip.setFont(AppTheme.FONT_HELPER_BOLD);
        lblAttentionChip.setForeground(AppTheme.STATUS_MENIPIS_FG);
        lblAttentionChip.setBorder(BorderFactory.createEmptyBorder(0, AppTheme.s(14), 0, 0));

        subMetrics.add(lblTotalUnit);
        subMetrics.add(lblAttentionChip);

        leftSide.add(lblNilaiTitle);
        leftSide.add(Box.createVerticalStrut(AppTheme.s(6)));
        leftSide.add(lblTotalNilai);
        leftSide.add(Box.createVerticalStrut(AppTheme.s(8)));
        leftSide.add(subMetrics);

        gbc.gridx = 0;
        gbc.weightx = 0.42;
        gbc.insets = AppTheme.insets(0, 0, 0, 22);
        hero.add(leftSide, gbc);

        // Garis pemisah vertikal halus
        JPanel verticalDivider = new JPanel();
        verticalDivider.setBackground(AppTheme.BORDER_HAIRLINE);
        verticalDivider.setPreferredSize(new Dimension(1, AppTheme.s(76)));

        gbc.gridx = 1;
        gbc.weightx = 0.0;
        gbc.insets = AppTheme.insets(4, 0, 4, 24);
        hero.add(verticalDivider, gbc);

        // Sisi Kanan: Total Jenis Barang + SegmentedStockBar
        JPanel rightSide = new JPanel(new BorderLayout(0, AppTheme.s(10)));
        rightSide.setOpaque(false);

        JPanel rightHeader = new JPanel(new BorderLayout());
        rightHeader.setOpaque(false);

        JLabel lblHealthTitle = new JLabel("Ringkasan Ketersediaan Stok");
        lblHealthTitle.setFont(AppTheme.FONT_TABLE_HEADER);
        lblHealthTitle.setForeground(AppTheme.TEXT_SECONDARY);

        lblTotalJenis = new JLabel("0 Jenis Barang");
        lblTotalJenis.setFont(AppTheme.FONT_SECTION_TITLE);
        lblTotalJenis.setForeground(AppTheme.TEXT_PRIMARY);

        rightHeader.add(lblHealthTitle, BorderLayout.WEST);
        rightHeader.add(lblTotalJenis, BorderLayout.EAST);

        segmentedStockBar = new SegmentedStockBar();

        rightSide.add(rightHeader, BorderLayout.NORTH);
        rightSide.add(segmentedStockBar, BorderLayout.CENTER);

        gbc.gridx = 2;
        gbc.weightx = 0.58;
        gbc.insets = AppTheme.insets(0, 0, 0, 0);
        hero.add(rightSide, gbc);

        return hero;
    }

    private JPanel createCategoryPillBar() {
        JPanel pillBar = new JPanel(new FlowLayout(FlowLayout.LEFT, AppTheme.s(8), 0));
        pillBar.setOpaque(false);
        pillBar.setAlignmentX(Component.LEFT_ALIGNMENT);
        pillBar.setBorder(BorderFactory.createEmptyBorder(0, -AppTheme.s(8), 0, 0));

        addCategoryPill(pillBar, "Semua", FILTER_ALL_CATEGORY);
        for (String kategori : InventoryItem.KATEGORI_OPTIONS) {
            addCategoryPill(pillBar, kategori, kategori);
        }
        updatePillStates();
        return pillBar;
    }

    private void addCategoryPill(JPanel container, String label, String filterKey) {
        SoftButton pill = new SoftButton(label, SoftButton.Variant.PILL_TAB);
        pill.addActionListener(e -> {
            activeCategoryFilter = filterKey;
            updatePillStates();
            refreshTableOnly();
        });
        categoryPillButtons.put(filterKey, pill);
        container.add(pill);
    }

    private void updatePillStates() {
        for (Map.Entry<String, SoftButton> entry : categoryPillButtons.entrySet()) {
            entry.getValue().setActiveState(entry.getKey().equalsIgnoreCase(activeCategoryFilter));
        }
    }

    private RoundedPanel createTableCard() {
        RoundedPanel card = new RoundedPanel(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(AppTheme.s(18), AppTheme.s(20), 0, AppTheme.s(20)));

        // Toolbar Pencarian, Filter Status & Aksi Kontekstual
        JPanel toolbar = new JPanel(new BorderLayout(AppTheme.s(12), 0));
        toolbar.setOpaque(false);
        toolbar.setBorder(BorderFactory.createEmptyBorder(0, 0, AppTheme.s(14), 0));

        JPanel leftControls = new JPanel(new FlowLayout(FlowLayout.LEFT, AppTheme.s(10), 0));
        leftControls.setOpaque(false);
        leftControls.setBorder(BorderFactory.createEmptyBorder(0, -AppTheme.s(10), 0, 0));

        searchField = new SearchField("Cari kode SKU atau nama barang...");
        searchField.setPreferredSize(new Dimension(AppTheme.s(340), AppTheme.fieldHeight()));

        cmbStatusFilter = new SoftComboBox<>(new String[]{
                FILTER_ALL_STATUS,
                InventoryItem.STATUS_AMAN,
                InventoryItem.STATUS_MENIPIS,
                InventoryItem.STATUS_HABIS
        });
        cmbStatusFilter.setPreferredSize(new Dimension(AppTheme.s(175), AppTheme.fieldHeight()));

        leftControls.add(searchField);
        leftControls.add(cmbStatusFilter);

        JPanel rightControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, AppTheme.s(10), 0));
        rightControls.setOpaque(false);

        btnEdit = new SoftButton("Edit", SoftButton.Variant.SECONDARY,
                VectorIcons.editPencil(16, AppTheme.SECONDARY_TEXT));
        btnDelete = new SoftButton("Hapus", SoftButton.Variant.SOFT_DANGER,
                VectorIcons.trash(16, AppTheme.DANGER_SOFT_TEXT));
        btnEdit.setEnabled(false);
        btnDelete.setEnabled(false);

        rightControls.add(btnEdit);
        rightControls.add(btnDelete);

        toolbar.add(leftControls, BorderLayout.WEST);
        toolbar.add(rightControls, BorderLayout.EAST);

        // JTable modern
        inventoryTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(inventoryTable);
        ModernTableHelper.applyModernStyling(inventoryTable, scrollPane);

        // Footer bar lembut di dalam kartu tabel
        lblRowCounter = new JLabel("Menampilkan 0 dari 0 barang");
        lblRowCounter.setFont(AppTheme.FONT_FOOTER);
        lblRowCounter.setForeground(AppTheme.TEXT_SECONDARY);

        lblSaveIndicator = new JLabel("Tersimpan di data/inventory.csv",
                VectorIcons.statusDot(8, AppTheme.STATUS_AMAN_FG), JLabel.LEFT);
        lblSaveIndicator.setIconTextGap(AppTheme.s(7));
        lblSaveIndicator.setFont(AppTheme.FONT_HELPER_BOLD);
        lblSaveIndicator.setForeground(AppTheme.STATUS_AMAN_FG);

        JPanel cleanFooter = new JPanel(new BorderLayout(AppTheme.s(12), 0));
        cleanFooter.setOpaque(false);
        cleanFooter.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, AppTheme.BORDER_HAIRLINE),
                BorderFactory.createEmptyBorder(AppTheme.s(13), AppTheme.s(4), AppTheme.s(13), AppTheme.s(4))
        ));
        cleanFooter.add(lblRowCounter, BorderLayout.WEST);
        cleanFooter.add(lblSaveIndicator, BorderLayout.EAST);

        card.add(toolbar, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);
        card.add(cleanFooter, BorderLayout.SOUTH);
        return card;
    }

    private void registerListeners() {
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refreshTableOnly();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refreshTableOnly();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refreshTableOnly();
            }
        });

        cmbStatusFilter.addActionListener(e -> refreshTableOnly());

        inventoryTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                boolean hasSelection = getSelectedItem() != null;
                btnEdit.setEnabled(hasSelection);
                btnDelete.setEnabled(hasSelection);
            }
        });

        btnEdit.addActionListener(e -> {
            InventoryItem selected = getSelectedItem();
            if (selected != null) {
                onEditRequested.accept(selected);
            }
        });

        btnDelete.addActionListener(e -> {
            InventoryItem selected = getSelectedItem();
            if (selected != null) {
                onDeleteRequested.accept(selected);
            }
        });

        // Double-click untuk Edit & klik kanan untuk menu cepat
        JPopupMenu contextMenu = new JPopupMenu();
        JMenuItem miEdit = new JMenuItem("Edit Barang", VectorIcons.editPencil(15, AppTheme.SECONDARY_TEXT));
        JMenuItem miDelete = new JMenuItem("Hapus Barang", VectorIcons.trash(15, AppTheme.DANGER_SOFT_TEXT));
        miEdit.setBorder(BorderFactory.createEmptyBorder(AppTheme.s(7), AppTheme.s(12), AppTheme.s(7), AppTheme.s(16)));
        miDelete.setBorder(BorderFactory.createEmptyBorder(AppTheme.s(7), AppTheme.s(12), AppTheme.s(7), AppTheme.s(16)));
        miEdit.addActionListener(e -> {
            InventoryItem selected = getSelectedItem();
            if (selected != null) {
                onEditRequested.accept(selected);
            }
        });
        miDelete.addActionListener(e -> {
            InventoryItem selected = getSelectedItem();
            if (selected != null) {
                onDeleteRequested.accept(selected);
            }
        });
        contextMenu.add(miEdit);
        contextMenu.add(miDelete);

        inventoryTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
                    int row = inventoryTable.rowAtPoint(e.getPoint());
                    if (row >= 0) {
                        inventoryTable.setRowSelectionInterval(row, row);
                        InventoryItem selected = getSelectedItem();
                        if (selected != null) {
                            onEditRequested.accept(selected);
                        }
                    }
                }
            }

            @Override
            public void mousePressed(MouseEvent e) {
                maybeShowPopup(e);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                maybeShowPopup(e);
            }

            private void maybeShowPopup(MouseEvent e) {
                if (e.isPopupTrigger()) {
                    int row = inventoryTable.rowAtPoint(e.getPoint());
                    if (row >= 0) {
                        inventoryTable.setRowSelectionInterval(row, row);
                        contextMenu.show(inventoryTable, e.getX(), e.getY());
                    }
                }
            }
        });
    }

    public void selectCategoryFilter(String kategori) {
        if (kategori == null || !categoryPillButtons.containsKey(kategori)) {
            activeCategoryFilter = FILTER_ALL_CATEGORY;
        } else {
            activeCategoryFilter = kategori;
        }
        cmbStatusFilter.setSelectedItem(FILTER_ALL_STATUS);
        searchField.setText("");
        updatePillStates();
        refreshTableOnly();
    }

    public void refreshData(String sourcePathLabel, boolean hasUnsavedChanges, String statusMessage) {
        int totalJenis = manager.getTotalJenisBarang();
        int totalUnit = manager.getTotalUnitStok();
        double totalNilai = manager.getTotalNilaiInventaris();
        int aman = manager.countByStatus(InventoryItem.STATUS_AMAN);
        int menipis = manager.countByStatus(InventoryItem.STATUS_MENIPIS);
        int habis = manager.countByStatus(InventoryItem.STATUS_HABIS);
        int kritis = menipis + habis;

        lblPageSubtitle.setText(AppTheme.formatInteger(totalJenis)
                + " jenis barang terdaftar  •  Sumber aktif: " + sourcePathLabel);
        lblTotalNilai.setText(AppTheme.formatRupiah(totalNilai));
        lblTotalUnit.setText("Total Unit Stok: " + AppTheme.formatInteger(totalUnit) + " unit");
        lblTotalJenis.setText(AppTheme.formatInteger(totalJenis) + " Jenis Barang");

        if (kritis > 0) {
            lblAttentionChip.setText("• " + kritis + " barang perlu restock");
            lblAttentionChip.setForeground(habis > 0 ? AppTheme.STATUS_HABIS_FG : AppTheme.STATUS_MENIPIS_FG);
        } else {
            lblAttentionChip.setText("• Semua stok aman");
            lblAttentionChip.setForeground(AppTheme.STATUS_AMAN_FG);
        }

        segmentedStockBar.setCounts(aman, menipis, habis);
        updateSaveStatus(hasUnsavedChanges, statusMessage);
        refreshTableOnly();
    }

    public void updateSaveStatus(boolean hasUnsavedChanges, String statusMessage) {
        if (hasUnsavedChanges) {
            lblSaveIndicator.setIcon(VectorIcons.statusDot(8, AppTheme.STATUS_MENIPIS_FG));
            lblSaveIndicator.setForeground(AppTheme.STATUS_MENIPIS_FG);
            lblSaveIndicator.setText(statusMessage + " (belum disimpan ke CSV)");
        } else {
            lblSaveIndicator.setIcon(VectorIcons.statusDot(8, AppTheme.STATUS_AMAN_FG));
            lblSaveIndicator.setForeground(AppTheme.STATUS_AMAN_FG);
            lblSaveIndicator.setText(statusMessage);
        }
    }

    private void refreshTableOnly() {
        String keyword = searchField.getText();
        String status = (String) cmbStatusFilter.getSelectedItem();
        List<InventoryItem> filtered = manager.searchAndFilter(keyword, activeCategoryFilter, status);
        tableModel.setItems(filtered);

        lblRowCounter.setText("Menampilkan " + AppTheme.formatInteger(filtered.size())
                + " dari " + AppTheme.formatInteger(manager.getTotalJenisBarang()) + " barang");

        boolean hasSelection = getSelectedItem() != null;
        btnEdit.setEnabled(hasSelection);
        btnDelete.setEnabled(hasSelection);
    }

    private InventoryItem getSelectedItem() {
        int viewRow = inventoryTable.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        int modelRow = inventoryTable.convertRowIndexToModel(viewRow);
        return tableModel.getItemAt(modelRow);
    }
}
