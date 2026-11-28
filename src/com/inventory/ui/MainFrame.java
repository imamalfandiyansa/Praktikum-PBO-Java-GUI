package com.inventory.ui;

import com.inventory.exception.DuplicateSkuException;
import com.inventory.exception.InvalidInventoryDataException;
import com.inventory.io.CsvInventoryStorage;
import com.inventory.model.InventoryItem;
import com.inventory.service.InventoryManager;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;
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
import java.awt.Insets;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Jendela utama aplikasi desktop Mini Inventory Manager (Java Swing).
 */
public class MainFrame extends JFrame {

    private static final Path DEFAULT_CSV_PATH = Paths.get("data", "inventory.csv");

    // Palet warna UI modern
    private static final Color HEADER_BG = new Color(15, 23, 42);
    private static final Color HEADER_SUBTITLE = new Color(148, 163, 184);
    private static final Color CANVAS_BG = new Color(241, 245, 249);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color BORDER_SOFT = new Color(226, 232, 240);
    private static final Color TEXT_PRIMARY = new Color(15, 23, 42);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Color ZEBRA_ALT = new Color(248, 250, 252);
    private static final Color SELECTION_BG = new Color(219, 234, 254);

    private static final Color ACCENT_BLUE = new Color(37, 99, 235);
    private static final Color ACCENT_TEAL = new Color(13, 148, 136);
    private static final Color ACCENT_GREEN = new Color(22, 163, 74);
    private static final Color ACCENT_RED = new Color(220, 38, 38);
    private static final Color ACCENT_AMBER = new Color(217, 119, 6);
    private static final Color ACCENT_INDIGO = new Color(79, 70, 229);

    private final InventoryManager manager = new InventoryManager();
    private final CsvInventoryStorage storage = new CsvInventoryStorage();
    private final InventoryTableModel tableModel = new InventoryTableModel();

    private final DecimalFormat currencyFormatter;
    private final DecimalFormat integerFormatter;

    // Label KPI Dashboard
    private JLabel lblTotalJenis;
    private JLabel lblTotalUnit;
    private JLabel lblTotalNilai;
    private JLabel lblPerluPerhatian;

    // Komponen Form CRUD
    private JLabel lblFormMode;
    private JTextField txtSku;
    private JTextField txtNamaBarang;
    private JComboBox<String> cmbKategori;
    private JTextField txtStok;
    private JTextField txtHargaSatuan;
    private JButton btnAutoSku;
    private JButton btnTambah;
    private JButton btnUpdate;
    private JButton btnHapus;
    private JButton btnBersihkan;

    // Komponen Pencarian, Filter & Tabel
    private JTextField txtSearch;
    private JComboBox<String> cmbFilterKategori;
    private JComboBox<String> cmbFilterStatus;
    private JTable inventoryTable;

    // Status Bar
    private JLabel lblStatusBar;

    // State seleksi saat mode edit
    private String selectedOriginalSku;
    private Path currentFilePath = DEFAULT_CSV_PATH;

    public MainFrame() {
        DecimalFormatSymbols idSymbols = new DecimalFormatSymbols(Locale.ROOT);
        idSymbols.setGroupingSeparator('.');
        idSymbols.setDecimalSeparator(',');
        this.currencyFormatter = new DecimalFormat("#,##0.##", idSymbols);
        this.integerFormatter = new DecimalFormat("#,##0", idSymbols);

        initializeWindow();
        buildLayout();
        registerListeners();
        loadInitialData();
    }

    private void initializeWindow() {
        setTitle("Mini Inventory Manager — Aplikasi Manajemen Stok & Inventaris Barang");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 700);
        setMinimumSize(new Dimension(980, 620));
        setLocationRelativeTo(null);
        getContentPane().setBackground(CANVAS_BG);
        setLayout(new BorderLayout(0, 0));
    }

    private void buildLayout() {
        add(createNorthSection(), BorderLayout.NORTH);

        JPanel bodyPanel = new JPanel(new BorderLayout(14, 14));
        bodyPanel.setBackground(CANVAS_BG);
        bodyPanel.setBorder(new EmptyBorder(12, 16, 12, 16));
        bodyPanel.add(createFormPanel(), BorderLayout.WEST);
        bodyPanel.add(createTableSection(), BorderLayout.CENTER);
        add(bodyPanel, BorderLayout.CENTER);

        add(createSouthActionBar(), BorderLayout.SOUTH);
    }

    private JPanel createNorthSection() {
        JPanel northWrapper = new JPanel(new BorderLayout());
        northWrapper.setBackground(CANVAS_BG);

        // Header bar gelap
        JPanel headerBar = new JPanel(new BorderLayout());
        headerBar.setBackground(HEADER_BG);
        headerBar.setBorder(new EmptyBorder(14, 20, 14, 20));

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));

        JLabel lblTitle = new JLabel("Mini Inventory Manager");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 21));
        lblTitle.setForeground(Color.WHITE);

        JLabel lblSubtitle = new JLabel("Sistem Manajemen Stok & Inventaris Barang — Java Swing (Pure JDK)");
        lblSubtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSubtitle.setForeground(HEADER_SUBTITLE);

        titleBox.add(lblTitle);
        titleBox.add(Box.createVerticalStrut(3));
        titleBox.add(lblSubtitle);

        JLabel lblBadge = new JLabel("CSV Storage • Live Filter");
        lblBadge.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblBadge.setForeground(new Color(191, 219, 254));
        lblBadge.setBorder(new CompoundBorder(
                new LineBorder(new Color(51, 65, 85), 1, true),
                new EmptyBorder(5, 10, 5, 10)
        ));

        headerBar.add(titleBox, BorderLayout.WEST);
        headerBar.add(lblBadge, BorderLayout.EAST);

        // 4 Kartu Statistik Ringkasan
        JPanel kpiPanel = new JPanel(new GridLayout(1, 4, 12, 0));
        kpiPanel.setBackground(CANVAS_BG);
        kpiPanel.setBorder(new EmptyBorder(12, 16, 0, 16));

        lblTotalJenis = new JLabel("0");
        lblTotalUnit = new JLabel("0");
        lblTotalNilai = new JLabel("Rp 0");
        lblPerluPerhatian = new JLabel("0");

        kpiPanel.add(createStatCard("Total Jenis Barang", lblTotalJenis, "Item SKU terdaftar", ACCENT_BLUE));
        kpiPanel.add(createStatCard("Total Unit Stok", lblTotalUnit, "Akumulasi seluruh unit", ACCENT_TEAL));
        kpiPanel.add(createStatCard("Total Nilai Inventaris", lblTotalNilai, "Estimasi nilai stok aktif", ACCENT_GREEN));
        kpiPanel.add(createStatCard("Stok Menipis / Habis", lblPerluPerhatian, "Stok <= 5 unit (perlu restock)", ACCENT_AMBER));

        northWrapper.add(headerBar, BorderLayout.NORTH);
        northWrapper.add(kpiPanel, BorderLayout.CENTER);
        return northWrapper;
    }

    private JPanel createStatCard(String title, JLabel valueLabel, String caption, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(CARD_BG);
        card.setBorder(new CompoundBorder(
                new MatteBorder(0, 4, 0, 0, accentColor),
                new CompoundBorder(
                        new LineBorder(BORDER_SOFT, 1),
                        new EmptyBorder(10, 14, 10, 14)
                )
        ));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblTitle.setForeground(TEXT_MUTED);

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        valueLabel.setForeground(TEXT_PRIMARY);

        JLabel lblCaption = new JLabel(caption);
        lblCaption.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblCaption.setForeground(TEXT_MUTED);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(lblCaption, BorderLayout.SOUTH);
        return card;
    }

    private JPanel createFormPanel() {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(CARD_BG);
        card.setPreferredSize(new Dimension(340, 0));
        card.setBorder(new CompoundBorder(
                new LineBorder(BORDER_SOFT, 1, true),
                new EmptyBorder(14, 16, 14, 16)
        ));

        // Header Form
        JPanel formHeader = new JPanel(new BorderLayout(0, 3));
        formHeader.setOpaque(false);
        formHeader.setBorder(new MatteBorder(0, 0, 1, 0, BORDER_SOFT));

        JLabel lblHeading = new JLabel("Form Data Barang");
        lblHeading.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblHeading.setForeground(TEXT_PRIMARY);

        lblFormMode = new JLabel("Mode: Tambah Barang Baru");
        lblFormMode.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblFormMode.setForeground(ACCENT_BLUE);
        lblFormMode.setBorder(new EmptyBorder(0, 0, 8, 0));

        formHeader.add(lblHeading, BorderLayout.NORTH);
        formHeader.add(lblFormMode, BorderLayout.SOUTH);

        // Input GridBagLayout
        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        fieldsPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 0, 5, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        txtSku = createStyledTextField();
        btnAutoSku = createSecondaryButton("Auto SKU");
        btnAutoSku.setToolTipText("Buat kode SKU otomatis sesuai kategori terpilih");

        JPanel skuRow = new JPanel(new BorderLayout(6, 0));
        skuRow.setOpaque(false);
        skuRow.add(txtSku, BorderLayout.CENTER);
        skuRow.add(btnAutoSku, BorderLayout.EAST);

        txtNamaBarang = createStyledTextField();
        cmbKategori = new JComboBox<>(InventoryItem.KATEGORI_OPTIONS);
        cmbKategori.setPreferredSize(new Dimension(0, 32));
        txtStok = createStyledTextField();
        txtHargaSatuan = createStyledTextField();

        int row = 0;
        addFieldRow(fieldsPanel, gbc, row++, "Kode SKU *", skuRow);
        addFieldRow(fieldsPanel, gbc, row++, "Nama Barang *", txtNamaBarang);
        addFieldRow(fieldsPanel, gbc, row++, "Kategori *", cmbKategori);
        addFieldRow(fieldsPanel, gbc, row++, "Jumlah Stok (>= 0) *", txtStok);
        addFieldRow(fieldsPanel, gbc, row++, "Harga Satuan (Rp, > 0) *", txtHargaSatuan);

        // Info aturan status stok
        JLabel lblHint = new JLabel("<html><body style='color:#64748B;font-size:10px;'>"
                + "<b>Aturan Status Otomatis:</b><br/>"
                + "• Habis: stok = 0 &nbsp;|&nbsp; Menipis: 1–5 &nbsp;|&nbsp; Aman: &gt; 5<br/>"
                + "• Klik baris di tabel untuk mengedit atau menghapus data."
                + "</body></html>");
        lblHint.setBorder(new CompoundBorder(
                new LineBorder(BORDER_SOFT, 1, true),
                new EmptyBorder(8, 10, 8, 10)
        ));
        lblHint.setOpaque(true);
        lblHint.setBackground(ZEBRA_ALT);

        gbc.gridy = row * 2;
        gbc.insets = new Insets(10, 0, 4, 0);
        fieldsPanel.add(lblHint, gbc);

        // Filler agar form tetap rapi di atas saat jendela di-resize
        gbc.gridy = row * 2 + 1;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        JPanel spacer = new JPanel();
        spacer.setOpaque(false);
        fieldsPanel.add(spacer, gbc);

        // Panel Tombol CRUD 2x2
        JPanel buttonGrid = new JPanel(new GridLayout(2, 2, 8, 8));
        buttonGrid.setOpaque(false);
        buttonGrid.setBorder(new EmptyBorder(8, 0, 0, 0));

        btnTambah = createAccentButton("Tambah", ACCENT_BLUE);
        btnUpdate = createAccentButton("Update", ACCENT_TEAL);
        btnHapus = createAccentButton("Hapus", ACCENT_RED);
        btnBersihkan = createSecondaryButton("Bersihkan");

        btnUpdate.setEnabled(false);
        btnHapus.setEnabled(false);

        buttonGrid.add(btnTambah);
        buttonGrid.add(btnUpdate);
        buttonGrid.add(btnHapus);
        buttonGrid.add(btnBersihkan);

        card.add(formHeader, BorderLayout.NORTH);
        card.add(fieldsPanel, BorderLayout.CENTER);
        card.add(buttonGrid, BorderLayout.SOUTH);
        return card;
    }

    private void addFieldRow(JPanel panel, GridBagConstraints gbc, int logicalRow, String labelText, Component field) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        label.setForeground(TEXT_PRIMARY);

        gbc.gridx = 0;
        gbc.gridy = logicalRow * 2;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 0, 2, 0);
        panel.add(label, gbc);

        gbc.gridy = logicalRow * 2 + 1;
        gbc.insets = new Insets(0, 0, 4, 0);
        panel.add(field, gbc);
    }

    private JPanel createTableSection() {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(CARD_BG);
        card.setBorder(new CompoundBorder(
                new LineBorder(BORDER_SOFT, 1, true),
                new EmptyBorder(12, 14, 14, 14)
        ));

        // Toolbar Pencarian & Filter
        JPanel filterToolbar = new JPanel(new GridBagLayout());
        filterToolbar.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(0, 0, 0, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblSearch = new JLabel("Cari (SKU / Nama):");
        lblSearch.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblSearch.setForeground(TEXT_PRIMARY);

        txtSearch = createStyledTextField();
        txtSearch.setToolTipText("Ketik potongan kode SKU atau nama barang...");

        cmbFilterKategori = new JComboBox<>();
        cmbFilterKategori.addItem("Semua Kategori");
        for (String kategori : InventoryItem.KATEGORI_OPTIONS) {
            cmbFilterKategori.addItem(kategori);
        }
        cmbFilterKategori.setPreferredSize(new Dimension(165, 32));

        cmbFilterStatus = new JComboBox<>(new String[]{
                "Semua Status",
                InventoryItem.STATUS_AMAN,
                InventoryItem.STATUS_MENIPIS,
                InventoryItem.STATUS_HABIS
        });
        cmbFilterStatus.setPreferredSize(new Dimension(130, 32));

        gbc.gridx = 0;
        gbc.weightx = 0;
        filterToolbar.add(lblSearch, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        filterToolbar.add(txtSearch, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        filterToolbar.add(cmbFilterKategori, gbc);

        gbc.gridx = 3;
        gbc.insets = new Insets(0, 0, 0, 0);
        filterToolbar.add(cmbFilterStatus, gbc);

        // Tabel Inventaris
        inventoryTable = new JTable(tableModel);
        inventoryTable.setRowHeight(30);
        inventoryTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        inventoryTable.setAutoCreateRowSorter(true);
        inventoryTable.setShowHorizontalLines(true);
        inventoryTable.setShowVerticalLines(false);
        inventoryTable.setGridColor(BORDER_SOFT);
        inventoryTable.setIntercellSpacing(new Dimension(0, 1));
        inventoryTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        inventoryTable.setFillsViewportHeight(true);

        JTableHeader header = inventoryTable.getTableHeader();
        header.setFont(new Font("SansSerif", Font.BOLD, 12));
        header.setPreferredSize(new Dimension(0, 34));
        header.setReorderingAllowed(false);

        configureTableColumns();

        JScrollPane scrollPane = new JScrollPane(inventoryTable);
        scrollPane.setBorder(new LineBorder(BORDER_SOFT, 1));
        scrollPane.getViewport().setBackground(Color.WHITE);

        card.add(filterToolbar, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);
        return card;
    }

    private void configureTableColumns() {
        TableColumnModel columnModel = inventoryTable.getColumnModel();
        int[] widths = {95, 220, 130, 65, 115, 130, 95};
        for (int i = 0; i < widths.length; i++) {
            columnModel.getColumn(i).setPreferredWidth(widths[i]);
        }

        ZebraTextRenderer leftRenderer = new ZebraTextRenderer(SwingConstants.LEFT, false);
        ZebraTextRenderer boldLeftRenderer = new ZebraTextRenderer(SwingConstants.LEFT, true);
        ZebraTextRenderer centerRenderer = new ZebraTextRenderer(SwingConstants.CENTER, false);
        CurrencyCellRenderer currencyRenderer = new CurrencyCellRenderer();
        StatusCellRenderer statusRenderer = new StatusCellRenderer();

        columnModel.getColumn(0).setCellRenderer(boldLeftRenderer);   // SKU
        columnModel.getColumn(1).setCellRenderer(leftRenderer);       // Nama Barang
        columnModel.getColumn(2).setCellRenderer(leftRenderer);       // Kategori
        columnModel.getColumn(3).setCellRenderer(centerRenderer);     // Stok
        columnModel.getColumn(4).setCellRenderer(currencyRenderer);   // Harga Satuan
        columnModel.getColumn(5).setCellRenderer(currencyRenderer);   // Total Nilai
        columnModel.getColumn(6).setCellRenderer(statusRenderer);     // Status Stok
    }

    private JPanel createSouthActionBar() {
        JPanel southBar = new JPanel(new BorderLayout(12, 0));
        southBar.setBackground(CARD_BG);
        southBar.setBorder(new CompoundBorder(
                new MatteBorder(1, 0, 0, 0, BORDER_SOFT),
                new EmptyBorder(10, 16, 10, 16)
        ));

        JPanel actionButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actionButtons.setOpaque(false);

        JButton btnSimpanCsv = createAccentButton("Simpan CSV", ACCENT_GREEN);
        JButton btnExportCsv = createSecondaryButton("Export CSV...");
        JButton btnImportCsv = createSecondaryButton("Import CSV...");
        JButton btnRingkasanKategori = createAccentButton("Ringkasan Kategori", ACCENT_INDIGO);

        btnSimpanCsv.addActionListener(e -> handleSaveDefaultCsv());
        btnExportCsv.addActionListener(e -> handleExportCsv());
        btnImportCsv.addActionListener(e -> handleImportCsv());
        btnRingkasanKategori.addActionListener(e -> showCategorySummaryDialog());

        actionButtons.add(btnSimpanCsv);
        actionButtons.add(btnExportCsv);
        actionButtons.add(btnImportCsv);
        actionButtons.add(btnRingkasanKategori);

        lblStatusBar = new JLabel("Siap.");
        lblStatusBar.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblStatusBar.setForeground(TEXT_MUTED);
        lblStatusBar.setHorizontalAlignment(SwingConstants.RIGHT);

        southBar.add(actionButtons, BorderLayout.WEST);
        southBar.add(lblStatusBar, BorderLayout.CENTER);
        return southBar;
    }

    private void registerListeners() {
        btnAutoSku.addActionListener(e -> {
            String selectedCategory = (String) cmbKategori.getSelectedItem();
            txtSku.setText(manager.generateAutoSku(selectedCategory));
            txtNamaBarang.requestFocusInWindow();
        });

        btnTambah.addActionListener(e -> handleCreateItem());
        btnUpdate.addActionListener(e -> handleUpdateItem());
        btnHapus.addActionListener(e -> handleDeleteItem());
        btnBersihkan.addActionListener(e -> clearFormAndSelection());

        // Live Search Listener
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refreshTableView();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refreshTableView();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refreshTableView();
            }
        });

        cmbFilterKategori.addActionListener(e -> refreshTableView());
        cmbFilterStatus.addActionListener(e -> refreshTableView());

        // Klik baris tabel -> isi form otomatis
        inventoryTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                populateFormFromSelectedRow();
            }
        });
    }

    private void loadInitialData() {
        try {
            storage.ensureParentDirectory(DEFAULT_CSV_PATH);
            if (Files.exists(DEFAULT_CSV_PATH)) {
                List<InventoryItem> loaded = storage.load(DEFAULT_CSV_PATH);
                manager.replaceAll(loaded);
                currentFilePath = DEFAULT_CSV_PATH;
                refreshAllViews();
                updateStatus("Data berhasil dimuat: " + loaded.size() + " barang (" + DEFAULT_CSV_PATH + ")");
            } else {
                refreshAllViews();
                updateStatus("Folder data siap. Belum ada file " + DEFAULT_CSV_PATH + " (0 barang).");
            }
        } catch (IOException | InvalidInventoryDataException | DuplicateSkuException ex) {
            refreshAllViews();
            updateStatus("Gagal memuat data awal dari " + DEFAULT_CSV_PATH);
            showErrorDialog("Gagal Memuat Data Awal",
                    "Terjadi kesalahan saat membaca file " + DEFAULT_CSV_PATH + ":\n" + ex.getMessage());
        }
    }

    private void handleCreateItem() {
        try {
            FormInput input = readAndParseFormInput();
            InventoryItem added = manager.addItem(
                    input.sku, input.namaBarang, input.kategori, input.stok, input.hargaSatuan
            );
            refreshAllViews();
            clearFormAndSelection();
            updateStatus("Barang '" + added.getSku() + " - " + added.getNamaBarang() + "' berhasil ditambahkan.");
        } catch (NumberFormatException ex) {
            showErrorDialog("Format Angka Tidak Valid",
                    "Pastikan Stok berupa bilangan bulat dan Harga Satuan berupa angka valid.\nDetail: " + ex.getMessage());
        } catch (InvalidInventoryDataException | DuplicateSkuException ex) {
            showErrorDialog("Validasi Data Gagal", ex.getMessage());
        }
    }

    private void handleUpdateItem() {
        if (selectedOriginalSku == null) {
            showErrorDialog("Belum Ada Barang Dipilih", "Pilih salah satu baris di tabel terlebih dahulu untuk mengubah data.");
            return;
        }
        try {
            FormInput input = readAndParseFormInput();
            InventoryItem updated = manager.updateItem(
                    selectedOriginalSku, input.sku, input.namaBarang, input.kategori, input.stok, input.hargaSatuan
            );
            refreshAllViews();
            clearFormAndSelection();
            updateStatus("Barang '" + updated.getSku() + " - " + updated.getNamaBarang() + "' berhasil diperbarui.");
        } catch (NumberFormatException ex) {
            showErrorDialog("Format Angka Tidak Valid",
                    "Pastikan Stok berupa bilangan bulat dan Harga Satuan berupa angka valid.\nDetail: " + ex.getMessage());
        } catch (InvalidInventoryDataException | DuplicateSkuException ex) {
            showErrorDialog("Gagal Memperbarui Barang", ex.getMessage());
        }
    }

    private void handleDeleteItem() {
        if (selectedOriginalSku == null) {
            showErrorDialog("Belum Ada Barang Dipilih", "Pilih salah satu baris di tabel terlebih dahulu untuk menghapus data.");
            return;
        }

        InventoryItem target = manager.findBySku(selectedOriginalSku);
        String label = target != null
                ? target.getSku() + " — " + target.getNamaBarang()
                : selectedOriginalSku;

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Apakah Anda yakin ingin menghapus barang berikut?\n" + label,
                "Konfirmasi Hapus Barang",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            boolean removed = manager.deleteItem(selectedOriginalSku);
            if (removed) {
                refreshAllViews();
                clearFormAndSelection();
                updateStatus("Barang '" + label + "' telah dihapus.");
            }
        }
    }

    private void handleSaveDefaultCsv() {
        try {
            storage.save(DEFAULT_CSV_PATH, manager.getAllItems());
            currentFilePath = DEFAULT_CSV_PATH;
            updateStatus("Data tersimpan ke " + DEFAULT_CSV_PATH + " (" + manager.getTotalJenisBarang() + " barang).");
            JOptionPane.showMessageDialog(
                    this,
                    "Berhasil menyimpan " + manager.getTotalJenisBarang() + " barang ke:\n" + DEFAULT_CSV_PATH.toAbsolutePath(),
                    "Simpan CSV Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IOException ex) {
            showErrorDialog("Gagal Menyimpan CSV", "Tidak dapat menulis file CSV:\n" + ex.getMessage());
        }
    }

    private void handleExportCsv() {
        JFileChooser chooser = createCsvFileChooser("Export Data Inventaris ke CSV");
        chooser.setSelectedFile(new File("inventory-export.csv"));
        int result = chooser.showSaveDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        Path targetPath = ensureCsvExtension(chooser.getSelectedFile().toPath());
        try {
            storage.save(targetPath, manager.getAllItems());
            updateStatus("Berhasil export " + manager.getTotalJenisBarang() + " barang ke " + targetPath.getFileName());
            JOptionPane.showMessageDialog(
                    this,
                    "Data berhasil di-export ke:\n" + targetPath.toAbsolutePath(),
                    "Export CSV Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IOException ex) {
            showErrorDialog("Gagal Export CSV", "Terjadi kesalahan saat menulis file:\n" + ex.getMessage());
        }
    }

    private void handleImportCsv() {
        JFileChooser chooser = createCsvFileChooser("Import Data Inventaris dari CSV");
        int result = chooser.showOpenDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        Path sourcePath = chooser.getSelectedFile().toPath();
        try {
            List<InventoryItem> importedItems = storage.load(sourcePath);
            manager.replaceAll(importedItems);
            currentFilePath = sourcePath;
            refreshAllViews();
            clearFormAndSelection();
            updateStatus("Berhasil import " + importedItems.size() + " barang dari " + sourcePath.getFileName());
            JOptionPane.showMessageDialog(
                    this,
                    "Berhasil memuat " + importedItems.size() + " barang dari:\n" + sourcePath.toAbsolutePath(),
                    "Import CSV Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IOException ex) {
            showErrorDialog("Gagal Membaca File CSV", "File tidak dapat dibuka atau dibaca:\n" + ex.getMessage());
        } catch (InvalidInventoryDataException | DuplicateSkuException ex) {
            showErrorDialog("Isi File CSV Tidak Valid",
                    "Import dibatalkan agar data saat ini tetap aman.\nDetail: " + ex.getMessage());
        }
    }

    private void showCategorySummaryDialog() {
        Map<String, InventoryManager.CategorySummary> summaryMap = manager.getCategorySummaries();

        JDialog dialog = new JDialog(this, "Ringkasan Inventaris per Kategori", true);
        dialog.setSize(620, 380);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(0, 10));
        dialog.getContentPane().setBackground(CANVAS_BG);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(HEADER_BG);
        headerPanel.setBorder(new EmptyBorder(12, 16, 12, 16));
        JLabel lblTitle = new JLabel("Ringkasan Inventaris Berdasarkan Kategori");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblTitle.setForeground(Color.WHITE);
        headerPanel.add(lblTitle, BorderLayout.WEST);

        String[] columns = {"Kategori", "Jumlah Jenis Barang", "Total Unit Stok", "Total Nilai (Rp)"};
        Object[][] rows = new Object[summaryMap.size()][4];
        int index = 0;
        for (InventoryManager.CategorySummary summary : summaryMap.values()) {
            rows[index][0] = summary.getKategori();
            rows[index][1] = summary.getJumlahJenisBarang();
            rows[index][2] = summary.getTotalStok();
            rows[index][3] = summary.getTotalNilai();
            index++;
        }

        JTable summaryTable = new JTable(rows, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        summaryTable.setRowHeight(30);
        summaryTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        summaryTable.setShowHorizontalLines(true);
        summaryTable.setShowVerticalLines(false);
        summaryTable.setGridColor(BORDER_SOFT);
        summaryTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        summaryTable.getTableHeader().setPreferredSize(new Dimension(0, 32));

        summaryTable.getColumnModel().getColumn(0).setCellRenderer(new ZebraTextRenderer(SwingConstants.LEFT, true));
        summaryTable.getColumnModel().getColumn(1).setCellRenderer(new ZebraTextRenderer(SwingConstants.CENTER, false));
        summaryTable.getColumnModel().getColumn(2).setCellRenderer(new ZebraTextRenderer(SwingConstants.CENTER, false));
        summaryTable.getColumnModel().getColumn(3).setCellRenderer(new CurrencyCellRenderer());

        JScrollPane scrollPane = new JScrollPane(summaryTable);
        scrollPane.setBorder(new EmptyBorder(0, 14, 0, 14));
        scrollPane.getViewport().setBackground(Color.WHITE);

        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBackground(CARD_BG);
        footerPanel.setBorder(new CompoundBorder(
                new MatteBorder(1, 0, 0, 0, BORDER_SOFT),
                new EmptyBorder(10, 16, 10, 16)
        ));

        JLabel lblGrandTotal = new JLabel(
                "Total Keseluruhan: " + manager.getTotalJenisBarang() + " jenis barang  •  "
                        + integerFormatter.format(manager.getTotalUnitStok()) + " unit  •  "
                        + formatRupiah(manager.getTotalNilaiInventaris())
        );
        lblGrandTotal.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblGrandTotal.setForeground(TEXT_PRIMARY);

        JButton btnClose = createAccentButton("Tutup", ACCENT_BLUE);
        btnClose.addActionListener(e -> dialog.dispose());

        footerPanel.add(lblGrandTotal, BorderLayout.WEST);
        footerPanel.add(btnClose, BorderLayout.EAST);

        dialog.add(headerPanel, BorderLayout.NORTH);
        dialog.add(scrollPane, BorderLayout.CENTER);
        dialog.add(footerPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void populateFormFromSelectedRow() {
        int viewRow = inventoryTable.getSelectedRow();
        if (viewRow == -1) {
            return;
        }
        int modelRow = inventoryTable.convertRowIndexToModel(viewRow);
        InventoryItem item = tableModel.getItemAt(modelRow);
        if (item == null) {
            return;
        }

        selectedOriginalSku = item.getSku();
        txtSku.setText(item.getSku());
        txtNamaBarang.setText(item.getNamaBarang());
        selectCategoryInCombo(item.getKategori());
        txtStok.setText(String.valueOf(item.getStok()));
        txtHargaSatuan.setText(formatPlainNumber(item.getHargaSatuan()));

        lblFormMode.setText("Mode: Edit Barang (" + item.getSku() + ")");
        lblFormMode.setForeground(ACCENT_TEAL);
        btnUpdate.setEnabled(true);
        btnHapus.setEnabled(true);
    }

    private void selectCategoryInCombo(String kategori) {
        for (int i = 0; i < cmbKategori.getItemCount(); i++) {
            if (cmbKategori.getItemAt(i).equalsIgnoreCase(kategori)) {
                cmbKategori.setSelectedIndex(i);
                return;
            }
        }
        cmbKategori.addItem(kategori);
        cmbKategori.setSelectedItem(kategori);
    }

    private void clearFormAndSelection() {
        selectedOriginalSku = null;
        txtSku.setText("");
        txtNamaBarang.setText("");
        cmbKategori.setSelectedIndex(0);
        txtStok.setText("");
        txtHargaSatuan.setText("");
        inventoryTable.clearSelection();

        lblFormMode.setText("Mode: Tambah Barang Baru");
        lblFormMode.setForeground(ACCENT_BLUE);
        btnUpdate.setEnabled(false);
        btnHapus.setEnabled(false);
    }

    private void refreshAllViews() {
        refreshSummaryCards();
        refreshTableView();
    }

    private void refreshSummaryCards() {
        lblTotalJenis.setText(integerFormatter.format(manager.getTotalJenisBarang()));
        lblTotalUnit.setText(integerFormatter.format(manager.getTotalUnitStok()));
        lblTotalNilai.setText(formatRupiah(manager.getTotalNilaiInventaris()));
        lblPerluPerhatian.setText(integerFormatter.format(manager.getJumlahMenipisAtauHabis()));
    }

    private void refreshTableView() {
        String keyword = txtSearch.getText();
        String kategori = (String) cmbFilterKategori.getSelectedItem();
        String status = (String) cmbFilterStatus.getSelectedItem();
        List<InventoryItem> filtered = manager.searchAndFilter(keyword, kategori, status);
        tableModel.setItems(filtered);
    }

    private FormInput readAndParseFormInput() throws InvalidInventoryDataException {
        String sku = txtSku.getText();
        String nama = txtNamaBarang.getText();
        String kategori = (String) cmbKategori.getSelectedItem();
        String stokText = txtStok.getText().trim();
        String hargaText = txtHargaSatuan.getText().trim();

        if (stokText.isEmpty()) {
            throw new InvalidInventoryDataException("Kolom Stok tidak boleh kosong.");
        }
        if (hargaText.isEmpty()) {
            throw new InvalidInventoryDataException("Kolom Harga Satuan tidak boleh kosong.");
        }

        int stok = Integer.parseInt(stokText);
        double harga = Double.parseDouble(hargaText);
        return new FormInput(sku, nama, kategori, stok, harga);
    }

    private JFileChooser createCsvFileChooser(String dialogTitle) {
        JFileChooser chooser = new JFileChooser(currentFilePath.toAbsolutePath().getParent().toFile());
        chooser.setDialogTitle(dialogTitle);
        chooser.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));
        return chooser;
    }

    private Path ensureCsvExtension(Path path) {
        String fileName = path.getFileName().toString();
        if (!fileName.toLowerCase(Locale.ROOT).endsWith(".csv")) {
            return path.resolveSibling(fileName + ".csv");
        }
        return path;
    }

    private void updateStatus(String message) {
        lblStatusBar.setText(message);
    }

    private void showErrorDialog(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }

    private String formatRupiah(double value) {
        return "Rp " + currencyFormatter.format(value);
    }

    private String formatPlainNumber(double value) {
        if (value == Math.rint(value)) {
            return String.format(Locale.ROOT, "%.0f", value);
        }
        return String.format(Locale.ROOT, "%.2f", value);
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setPreferredSize(new Dimension(0, 32));
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        return field;
    }

    private JButton createAccentButton(String text, Color backgroundColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(backgroundColor);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(button.getPreferredSize().width + 12, 34));
        return button;
    }

    private JButton createSecondaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setForeground(TEXT_PRIMARY);
        button.setBackground(new Color(226, 232, 240));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(button.getPreferredSize().width + 10, 34));
        return button;
    }

    private static class FormInput {
        final String sku;
        final String namaBarang;
        final String kategori;
        final int stok;
        final double hargaSatuan;

        FormInput(String sku, String namaBarang, String kategori, int stok, double hargaSatuan) {
            this.sku = sku;
            this.namaBarang = namaBarang;
            this.kategori = kategori;
            this.stok = stok;
            this.hargaSatuan = hargaSatuan;
        }
    }

    /**
     * TableModel khusus untuk menampilkan daftar InventoryItem dengan tipe kolom akurat untuk sorting.
     */
    private static class InventoryTableModel extends AbstractTableModel {

        private static final String[] COLUMNS = {
                "SKU", "Nama Barang", "Kategori", "Stok", "Harga Satuan", "Total Nilai", "Status Stok"
        };

        private List<InventoryItem> rows = new ArrayList<>();

        public void setItems(List<InventoryItem> items) {
            this.rows = new ArrayList<>(items);
            fireTableDataChanged();
        }

        public InventoryItem getItemAt(int rowIndex) {
            if (rowIndex < 0 || rowIndex >= rows.size()) {
                return null;
            }
            return rows.get(rowIndex);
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
     * Renderer teks dengan zebra striping dan padding nyaman.
     */
    private static class ZebraTextRenderer extends DefaultTableCellRenderer {
        private final boolean bold;

        ZebraTextRenderer(int alignment, boolean bold) {
            setHorizontalAlignment(alignment);
            this.bold = bold;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column
            );
            label.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            label.setFont(label.getFont().deriveFont(bold ? Font.BOLD : Font.PLAIN));
            label.setForeground(TEXT_PRIMARY);
            if (isSelected) {
                label.setBackground(SELECTION_BG);
            } else {
                label.setBackground(row % 2 == 0 ? Color.WHITE : ZEBRA_ALT);
            }
            return label;
        }
    }

    /**
     * Renderer format mata uang Rupiah (contoh: Rp 150.000) dengan zebra striping.
     */
    private class CurrencyCellRenderer extends DefaultTableCellRenderer {
        CurrencyCellRenderer() {
            setHorizontalAlignment(SwingConstants.RIGHT);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            String formatted = value instanceof Number
                    ? formatRupiah(((Number) value).doubleValue())
                    : String.valueOf(value);
            JLabel label = (JLabel) super.getTableCellRendererComponent(
                    table, formatted, isSelected, hasFocus, row, column
            );
            label.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            label.setForeground(TEXT_PRIMARY);
            if (isSelected) {
                label.setBackground(SELECTION_BG);
            } else {
                label.setBackground(row % 2 == 0 ? Color.WHITE : ZEBRA_ALT);
            }
            return label;
        }
    }
}
