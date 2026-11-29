package com.inventory.ui;

import com.inventory.exception.DuplicateSkuException;
import com.inventory.exception.InvalidInventoryDataException;
import com.inventory.io.CsvInventoryStorage;
import com.inventory.model.InventoryItem;
import com.inventory.service.InventoryManager;
import com.inventory.ui.components.SoftButton;
import com.inventory.ui.dialogs.ItemFormDialog;
import com.inventory.ui.dialogs.SoftConfirmDialog;
import com.inventory.ui.theme.AppTheme;
import com.inventory.ui.theme.VectorIcons;
import com.inventory.ui.views.CategorySummaryView;
import com.inventory.ui.views.CriticalStockView;
import com.inventory.ui.views.InventoryView;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;

/**
 * Jendela utama Mini Inventory Manager V2 dengan Adaptive HiDPI Scaling, Sidebar Muted Slate-Teal, dan CardLayout 3 View.
 */
public class MainFrame extends JFrame {

    private static final Path DEFAULT_CSV_PATH = Paths.get("data", "inventory.csv");

    private static final String VIEW_INVENTARIS = "VIEW_INVENTARIS";
    private static final String VIEW_RINGKASAN = "VIEW_RINGKASAN";
    private static final String VIEW_STOK_KRITIS = "VIEW_STOK_KRITIS";

    private final InventoryManager manager = new InventoryManager();
    private final CsvInventoryStorage storage = new CsvInventoryStorage();

    // Navigasi & Views
    private CardLayout contentCardLayout;
    private JPanel contentPanel;
    private SoftButton navInventaris;
    private SoftButton navRingkasan;
    private SoftButton navStokKritis;

    private InventoryView inventoryView;
    private CategorySummaryView categorySummaryView;
    private CriticalStockView criticalStockView;

    // State File & Sinkronisasi
    private Path activeFilePath = DEFAULT_CSV_PATH;
    private boolean hasUnsavedChanges;
    private String lastStatusMessage = "Siap.";

    public MainFrame() {
        initializeWindow();
        buildShell();
        loadInitialData();
    }

    private void initializeWindow() {
        setTitle("Mini Inventory Manager — Manajemen Stok & Inventaris Barang");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        int defaultW = AppTheme.s(1280);
        int defaultH = AppTheme.s(800);
        int minW = AppTheme.s(1060);
        int minH = AppTheme.s(680);

        if (!GraphicsEnvironment.isHeadless()) {
            Rectangle workArea = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
            int maxW = (int) Math.round(workArea.width * 0.95);
            int maxH = (int) Math.round(workArea.height * 0.95);

            int propW = (int) Math.round(workArea.width * 0.84);
            int propH = (int) Math.round(workArea.height * 0.86);

            minW = Math.min(minW, (int) Math.round(workArea.width * 0.90));
            minH = Math.min(minH, (int) Math.round(workArea.height * 0.90));

            defaultW = Math.max(minW, Math.min(propW, maxW));
            defaultH = Math.max(minH, Math.min(propH, maxH));
        }

        setSize(defaultW, defaultH);
        setMinimumSize(new Dimension(minW, minH));
        setLocationRelativeTo(null);
        getContentPane().setBackground(AppTheme.BG_CANVAS);
        setLayout(new BorderLayout(0, 0));

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                handleWindowClose();
            }
        });
    }

    private void buildShell() {
        add(createSidebar(), BorderLayout.WEST);

        contentCardLayout = new CardLayout();
        contentPanel = new JPanel(contentCardLayout);
        contentPanel.setBackground(AppTheme.BG_CANVAS);

        inventoryView = new InventoryView(
                manager,
                this::handleAddItem,
                this::handleEditItem,
                this::handleDeleteItem,
                this::handleSaveDefaultCsv,
                this::handleImportCsv,
                this::handleExportCsv
        );

        categorySummaryView = new CategorySummaryView(
                manager,
                this::handleSaveDefaultCsv,
                this::jumpToCategoryInInventory
        );

        criticalStockView = new CriticalStockView(
                manager,
                this::handleAddItem,
                this::handleEditItem,
                this::handleDeleteItem
        );

        contentPanel.add(wrapWithMaxWidth(inventoryView), VIEW_INVENTARIS);
        contentPanel.add(wrapWithMaxWidth(categorySummaryView), VIEW_RINGKASAN);
        contentPanel.add(wrapWithMaxWidth(criticalStockView), VIEW_STOK_KRITIS);

        add(contentPanel, BorderLayout.CENTER);
        switchView(VIEW_INVENTARIS);
    }

    /**
     * Pembungkus konten responsif: mengisi 100% ruang hingga batas lebar nyaman s(1520), lalu memusatkan konten di layar ultrawide/full screen.
     */
    private JPanel wrapWithMaxWidth(Component child) {
        JPanel wrapper = new JPanel(null) {
            @Override
            public void doLayout() {
                int w = getWidth();
                int h = getHeight();
                int maxContentW = AppTheme.s(AppTheme.BASE_CONTENT_MAX_WIDTH);
                int childW = Math.min(w, maxContentW);
                int childX = (w - childW) / 2;
                for (Component c : getComponents()) {
                    c.setBounds(childX, 0, childW, h);
                }
            }
        };
        wrapper.setBackground(AppTheme.BG_CANVAS);
        wrapper.add(child);
        return wrapper;
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(AppTheme.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(AppTheme.sidebarWidth(), 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(AppTheme.s(24), AppTheme.s(16), AppTheme.s(20), AppTheme.s(16)));

        // 1. Brand Header
        JPanel brandPanel = new JPanel(new BorderLayout(AppTheme.s(12), 0));
        brandPanel.setOpaque(false);
        brandPanel.setBorder(BorderFactory.createEmptyBorder(0, AppTheme.s(4), AppTheme.s(22), AppTheme.s(4)));

        JLabel logoLabel = new JLabel(VectorIcons.cubeLogo(40, AppTheme.SIDEBAR_ACTIVE_BG));
        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));

        JLabel lblBrand = new JLabel("Mini Inventory");
        lblBrand.setFont(AppTheme.FONT_SIDEBAR_BRAND);
        lblBrand.setForeground(Color.WHITE);

        JLabel lblSubBrand = new JLabel("Manajemen Stok");
        lblSubBrand.setFont(AppTheme.FONT_HELPER);
        lblSubBrand.setForeground(AppTheme.SIDEBAR_TEXT_MUTED);

        brandText.add(lblBrand);
        brandText.add(Box.createVerticalStrut(AppTheme.s(2)));
        brandText.add(lblSubBrand);

        brandPanel.add(logoLabel, BorderLayout.WEST);
        brandPanel.add(brandText, BorderLayout.CENTER);

        // 2. Menu Navigasi & Aksi CSV
        JPanel menuStack = new JPanel();
        menuStack.setOpaque(false);
        menuStack.setLayout(new BoxLayout(menuStack, BoxLayout.Y_AXIS));

        menuStack.add(createSidebarSectionLabel("MENU UTAMA"));
        menuStack.add(Box.createVerticalStrut(AppTheme.s(8)));

        navInventaris = createNavButton(
                "Inventaris",
                VectorIcons.gridInventory(18, AppTheme.SIDEBAR_TEXT_INACTIVE),
                VectorIcons.gridInventory(18, AppTheme.SIDEBAR_ACTIVE_TEXT),
                () -> switchView(VIEW_INVENTARIS)
        );
        navRingkasan = createNavButton(
                "Ringkasan Kategori",
                VectorIcons.pieChart(18, AppTheme.SIDEBAR_TEXT_INACTIVE),
                VectorIcons.pieChart(18, AppTheme.SIDEBAR_ACTIVE_TEXT),
                () -> switchView(VIEW_RINGKASAN)
        );
        navStokKritis = createNavButton(
                "Stok Kritis",
                VectorIcons.alertTriangle(18, AppTheme.SIDEBAR_TEXT_INACTIVE),
                VectorIcons.alertTriangle(18, AppTheme.SIDEBAR_ACTIVE_TEXT),
                () -> switchView(VIEW_STOK_KRITIS)
        );

        menuStack.add(navInventaris);
        menuStack.add(Box.createVerticalStrut(AppTheme.s(6)));
        menuStack.add(navRingkasan);
        menuStack.add(Box.createVerticalStrut(AppTheme.s(6)));
        menuStack.add(navStokKritis);

        menuStack.add(Box.createVerticalStrut(AppTheme.s(22)));
        menuStack.add(createSidebarDivider());
        menuStack.add(Box.createVerticalStrut(AppTheme.s(18)));

        menuStack.add(createSidebarSectionLabel("DATA CSV"));
        menuStack.add(Box.createVerticalStrut(AppTheme.s(8)));

        SoftButton btnSideSave = createSidebarActionButton(
                "Simpan CSV", VectorIcons.save(17, AppTheme.SIDEBAR_TEXT_INACTIVE), this::handleSaveDefaultCsv
        );
        SoftButton btnSideImport = createSidebarActionButton(
                "Import CSV...", VectorIcons.importCsv(17, AppTheme.SIDEBAR_TEXT_INACTIVE), this::handleImportCsv
        );
        SoftButton btnSideExport = createSidebarActionButton(
                "Export CSV...", VectorIcons.exportCsv(17, AppTheme.SIDEBAR_TEXT_INACTIVE), this::handleExportCsv
        );

        menuStack.add(btnSideSave);
        menuStack.add(Box.createVerticalStrut(AppTheme.s(5)));
        menuStack.add(btnSideImport);
        menuStack.add(Box.createVerticalStrut(AppTheme.s(5)));
        menuStack.add(btnSideExport);
        menuStack.add(Box.createVerticalGlue());

        // 3. Kartu Identitas Mahasiswa di Bawah Sidebar
        JPanel userCard = new JPanel(new BorderLayout(AppTheme.s(10), 0));
        userCard.setOpaque(false);
        userCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, AppTheme.SIDEBAR_DIVIDER),
                BorderFactory.createEmptyBorder(AppTheme.s(16), AppTheme.s(4), AppTheme.s(2), AppTheme.s(4))
        ));

        JLabel avatar = new JLabel(VectorIcons.avatarBadge(40, "IA", AppTheme.SIDEBAR_HOVER_BG, AppTheme.SIDEBAR_ACTIVE_BG));
        JPanel userText = new JPanel();
        userText.setOpaque(false);
        userText.setLayout(new BoxLayout(userText, BoxLayout.Y_AXIS));

        JLabel lblName = new JLabel("Imam Alfandiyansa");
        lblName.setFont(AppTheme.FONT_BODY_BOLD);
        lblName.setForeground(Color.WHITE);

        JLabel lblNim = new JLabel("L0125047");
        lblNim.setFont(AppTheme.FONT_HELPER);
        lblNim.setForeground(AppTheme.SIDEBAR_TEXT_MUTED);

        userText.add(lblName);
        userText.add(Box.createVerticalStrut(AppTheme.s(2)));
        userText.add(lblNim);

        userCard.add(avatar, BorderLayout.WEST);
        userCard.add(userText, BorderLayout.CENTER);

        sidebar.add(brandPanel, BorderLayout.NORTH);
        sidebar.add(menuStack, BorderLayout.CENTER);
        sidebar.add(userCard, BorderLayout.SOUTH);
        return sidebar;
    }

    private JLabel createSidebarSectionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(AppTheme.FONT_HELPER_BOLD);
        label.setForeground(AppTheme.SIDEBAR_TEXT_MUTED);
        label.setBorder(BorderFactory.createEmptyBorder(0, AppTheme.s(12), 0, 0));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JPanel createSidebarDivider() {
        JPanel line = new JPanel();
        line.setBackground(AppTheme.SIDEBAR_DIVIDER);
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        line.setPreferredSize(new Dimension(AppTheme.s(200), 1));
        line.setAlignmentX(Component.LEFT_ALIGNMENT);
        return line;
    }

    private SoftButton createNavButton(String text, Icon normalIcon, Icon activeIcon, Runnable action) {
        SoftButton btn = new SoftButton(text, SoftButton.Variant.SIDEBAR_NAV, normalIcon, activeIcon);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, AppTheme.s(44)));
        btn.addActionListener(e -> action.run());
        return btn;
    }

    private SoftButton createSidebarActionButton(String text, Icon icon, Runnable action) {
        SoftButton btn = new SoftButton(text, SoftButton.Variant.SIDEBAR_ACTION, icon);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, AppTheme.s(40)));
        btn.addActionListener(e -> action.run());
        return btn;
    }

    private void switchView(String viewName) {
        contentCardLayout.show(contentPanel, viewName);
        navInventaris.setActiveState(VIEW_INVENTARIS.equals(viewName));
        navRingkasan.setActiveState(VIEW_RINGKASAN.equals(viewName));
        navStokKritis.setActiveState(VIEW_STOK_KRITIS.equals(viewName));
    }

    private void jumpToCategoryInInventory(String kategori) {
        inventoryView.selectCategoryFilter(kategori);
        switchView(VIEW_INVENTARIS);
    }

    private void loadInitialData() {
        try {
            storage.ensureParentDirectory(DEFAULT_CSV_PATH);
            List<InventoryItem> loaded = Files.exists(DEFAULT_CSV_PATH)
                    ? storage.load(DEFAULT_CSV_PATH)
                    : java.util.Collections.emptyList();

            if (!loaded.isEmpty()) {
                manager.replaceAll(loaded);
                activeFilePath = DEFAULT_CSV_PATH;
                hasUnsavedChanges = false;
                lastStatusMessage = "Tersimpan di " + DEFAULT_CSV_PATH + " (" + loaded.size() + " barang)";
            } else {
                List<InventoryItem> defaultSeeds = InventoryManager.createDefaultSeedItems();
                manager.replaceAll(defaultSeeds);
                storage.save(DEFAULT_CSV_PATH, manager.getAllItems());
                activeFilePath = DEFAULT_CSV_PATH;
                hasUnsavedChanges = false;
                lastStatusMessage = "Data awal dibuat di " + DEFAULT_CSV_PATH + " (" + defaultSeeds.size() + " barang)";
            }
            refreshAllViews();
        } catch (IOException | InvalidInventoryDataException | DuplicateSkuException ex) {
            hasUnsavedChanges = false;
            lastStatusMessage = "Gagal memuat data awal dari " + DEFAULT_CSV_PATH;
            refreshAllViews();
            SoftConfirmDialog.showError(this, "Gagal Memuat Data Awal",
                    "Terjadi kesalahan saat membaca " + DEFAULT_CSV_PATH + ":\n" + ex.getMessage());
        }
    }

    private void handleAddItem() {
        InventoryItem created = ItemFormDialog.showCreateDialog(this, manager);
        if (created != null) {
            hasUnsavedChanges = true;
            lastStatusMessage = "Barang '" + created.getSku() + " - " + created.getNamaBarang() + "' ditambahkan";
            refreshAllViews();
        }
    }

    private void handleEditItem(InventoryItem item) {
        if (item == null) {
            return;
        }
        InventoryItem updated = ItemFormDialog.showEditDialog(this, manager, item);
        if (updated != null) {
            hasUnsavedChanges = true;
            lastStatusMessage = "Barang '" + updated.getSku() + " - " + updated.getNamaBarang() + "' diperbarui";
            refreshAllViews();
        }
    }

    private void handleDeleteItem(InventoryItem item) {
        if (item == null) {
            return;
        }
        String label = item.getSku() + " — " + item.getNamaBarang();
        if (SoftConfirmDialog.confirmDelete(this, label)) {
            if (manager.deleteItem(item.getSku())) {
                hasUnsavedChanges = true;
                lastStatusMessage = "Barang '" + label + "' dihapus";
                refreshAllViews();
            }
        }
    }

    private boolean saveDefaultCsvInternal(boolean showDialog) {
        try {
            storage.save(DEFAULT_CSV_PATH, manager.getAllItems());
            activeFilePath = DEFAULT_CSV_PATH;
            hasUnsavedChanges = false;
            lastStatusMessage = "Tersimpan di " + DEFAULT_CSV_PATH + " (" + manager.getTotalJenisBarang() + " barang)";
            refreshAllViews();
            if (showDialog) {
                SoftConfirmDialog.showSuccess(this, "Simpan CSV Berhasil",
                        "Berhasil menyimpan " + manager.getTotalJenisBarang() + " barang ke:\n"
                                + DEFAULT_CSV_PATH.toAbsolutePath());
            }
            return true;
        } catch (IOException ex) {
            SoftConfirmDialog.showError(this, "Gagal Menyimpan CSV",
                    "Tidak dapat menulis file CSV:\n" + ex.getMessage());
            return false;
        }
    }

    private void handleSaveDefaultCsv() {
        saveDefaultCsvInternal(true);
    }

    private void handleExportCsv() {
        JFileChooser chooser = createCsvFileChooser("Export Data Inventaris ke CSV");
        chooser.setSelectedFile(new File("inventory-export.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        Path targetPath = ensureCsvExtension(chooser.getSelectedFile().toPath());
        try {
            storage.save(targetPath, manager.getAllItems());
            lastStatusMessage = "Berhasil export " + manager.getTotalJenisBarang() + " barang ke " + targetPath.getFileName();
            inventoryView.updateSaveStatus(hasUnsavedChanges, lastStatusMessage);
            SoftConfirmDialog.showSuccess(this, "Export CSV Berhasil",
                    "Data inventaris berhasil di-export ke:\n" + targetPath.toAbsolutePath());
        } catch (IOException ex) {
            SoftConfirmDialog.showError(this, "Gagal Export CSV",
                    "Terjadi kesalahan saat menulis file:\n" + ex.getMessage());
        }
    }

    private void handleImportCsv() {
        JFileChooser chooser = createCsvFileChooser("Import Data Inventaris dari CSV");
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        Path sourcePath = chooser.getSelectedFile().toPath();
        try {
            List<InventoryItem> imported = storage.load(sourcePath);
            manager.replaceAll(imported);
            activeFilePath = sourcePath;
            hasUnsavedChanges = !sourcePath.toAbsolutePath().normalize()
                    .equals(DEFAULT_CSV_PATH.toAbsolutePath().normalize());
            lastStatusMessage = "Berhasil import " + imported.size() + " barang dari " + sourcePath.getFileName();
            refreshAllViews();
            SoftConfirmDialog.showSuccess(this, "Import CSV Berhasil",
                    "Berhasil memuat " + imported.size() + " barang dari:\n" + sourcePath.toAbsolutePath());
        } catch (IOException ex) {
            SoftConfirmDialog.showError(this, "Gagal Membaca File CSV",
                    "File tidak dapat dibuka atau dibaca:\n" + ex.getMessage());
        } catch (InvalidInventoryDataException | DuplicateSkuException ex) {
            SoftConfirmDialog.showError(this, "Isi File CSV Tidak Valid",
                    "Import dibatalkan agar data saat ini tetap aman.\nDetail: " + ex.getMessage());
        }
    }

    private void handleWindowClose() {
        if (!hasUnsavedChanges) {
            dispose();
            System.exit(0);
            return;
        }
        SoftConfirmDialog.SaveChoice choice = SoftConfirmDialog.confirmUnsavedChanges(this);
        if (choice == SoftConfirmDialog.SaveChoice.SAVE_AND_EXIT) {
            if (saveDefaultCsvInternal(false)) {
                dispose();
                System.exit(0);
            }
        } else if (choice == SoftConfirmDialog.SaveChoice.EXIT_WITHOUT_SAVING) {
            dispose();
            System.exit(0);
        }
    }

    private void refreshAllViews() {
        String sourceLabel = activeFilePath.toString();
        inventoryView.refreshData(sourceLabel, hasUnsavedChanges, lastStatusMessage);
        categorySummaryView.refreshData();
        criticalStockView.refreshData();
        navStokKritis.setBadgeCount(manager.getJumlahMenipisAtauHabis());
    }

    private JFileChooser createCsvFileChooser(String title) {
        Path parent = activeFilePath.toAbsolutePath().getParent();
        JFileChooser chooser = new JFileChooser(parent != null ? parent.toFile() : new File("."));
        chooser.setDialogTitle(title);
        chooser.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));
        return chooser;
    }

    private Path ensureCsvExtension(Path path) {
        String name = path.getFileName().toString();
        if (!name.toLowerCase(Locale.ROOT).endsWith(".csv")) {
            return path.resolveSibling(name + ".csv");
        }
        return path;
    }
}
