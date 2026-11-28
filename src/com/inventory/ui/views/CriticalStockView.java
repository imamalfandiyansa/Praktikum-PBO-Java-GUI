package com.inventory.ui.views;

import com.inventory.model.InventoryItem;
import com.inventory.service.InventoryManager;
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
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.Consumer;

/**
 * Halaman Stok Kritis terskala otomatis: fokus pada barang Habis (0) dan Menipis (1-5) untuk pemantauan & restock cepat.
 */
public class CriticalStockView extends JPanel {

    private static final String CARD_TABLE = "TABLE";
    private static final String CARD_EMPTY = "EMPTY";

    private final InventoryManager manager;
    private final Runnable onAddRequested;
    private final Consumer<InventoryItem> onRestockRequested;
    private final Consumer<InventoryItem> onDeleteRequested;

    private JLabel lblHabisCount;
    private JLabel lblMenipisCount;
    private JLabel lblTableCount;

    private final ModernTableHelper.InventoryTableModel tableModel = new ModernTableHelper.InventoryTableModel();
    private JTable criticalTable;
    private SoftButton btnRestock;
    private SoftButton btnDelete;

    private CardLayout contentCardLayout;
    private JPanel contentCardHolder;

    public CriticalStockView(InventoryManager manager,
                             Runnable onAddRequested,
                             Consumer<InventoryItem> onRestockRequested,
                             Consumer<InventoryItem> onDeleteRequested) {
        this.manager = manager;
        this.onAddRequested = onAddRequested;
        this.onRestockRequested = onRestockRequested;
        this.onDeleteRequested = onDeleteRequested;

        setBackground(AppTheme.BG_CANVAS);
        setLayout(new BorderLayout(0, AppTheme.s(18)));
        setBorder(BorderFactory.createEmptyBorder(AppTheme.s(28), AppTheme.s(32), AppTheme.s(26), AppTheme.s(32)));

        JPanel topStack = new JPanel();
        topStack.setOpaque(false);
        topStack.setLayout(new BoxLayout(topStack, BoxLayout.Y_AXIS));
        topStack.add(createHeader());
        topStack.add(Box.createVerticalStrut(AppTheme.s(20)));
        topStack.add(createPriorityCards());

        add(topStack, BorderLayout.NORTH);
        add(createMainContentCard(), BorderLayout.CENTER);
        registerListeners();
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(AppTheme.s(16), 0));
        header.setOpaque(false);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel titleCol = new JPanel();
        titleCol.setOpaque(false);
        titleCol.setLayout(new BoxLayout(titleCol, BoxLayout.Y_AXIS));

        JLabel lblTitle = new JLabel("Stok Kritis & Prioritas Restock");
        lblTitle.setFont(AppTheme.FONT_PAGE_TITLE);
        lblTitle.setForeground(AppTheme.TEXT_PRIMARY);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSubtitle = new JLabel("Daftar barang berstatus Habis (0 unit) dan Menipis (1–5 unit), diurutkan dari stok terendah.");
        lblSubtitle.setFont(AppTheme.FONT_SUBTITLE);
        lblSubtitle.setForeground(AppTheme.TEXT_SECONDARY);
        lblSubtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        titleCol.add(lblTitle);
        titleCol.add(Box.createVerticalStrut(AppTheme.s(4)));
        titleCol.add(lblSubtitle);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, AppTheme.s(4)));
        actions.setOpaque(false);
        SoftButton btnAdd = new SoftButton("Tambah Barang", SoftButton.Variant.PRIMARY,
                VectorIcons.plus(16, AppTheme.PRIMARY_TEXT));
        btnAdd.addActionListener(e -> onAddRequested.run());
        actions.add(btnAdd);

        header.add(titleCol, BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);
        return header;
    }

    private JPanel createPriorityCards() {
        JPanel grid = new JPanel(new GridLayout(1, 2, AppTheme.s(18), 0));
        grid.setOpaque(false);
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblHabisCount = new JLabel("0 Barang");
        lblMenipisCount = new JLabel("0 Barang");

        grid.add(createStatusSummaryCard(
                "Stok Habis (0 Unit)",
                "Prioritas tertinggi — segera lakukan pengadaan ulang.",
                lblHabisCount,
                AppTheme.STATUS_HABIS_BG,
                AppTheme.STATUS_HABIS_FG
        ));
        grid.add(createStatusSummaryCard(
                "Stok Menipis (1–5 Unit)",
                "Persediaan hampir habis — pantau dan jadwalkan restock.",
                lblMenipisCount,
                AppTheme.STATUS_MENIPIS_BG,
                AppTheme.STATUS_MENIPIS_FG
        ));
        return grid;
    }

    private RoundedPanel createStatusSummaryCard(String title, String subtitle, JLabel countLabel,
                                                 Color badgeBg, Color badgeFg) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(AppTheme.s(16), 0));
        card.setBorder(BorderFactory.createEmptyBorder(AppTheme.s(20), AppTheme.s(24), AppTheme.s(20), AppTheme.s(24)));

        JPanel textCol = new JPanel();
        textCol.setOpaque(false);
        textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));

        RoundedPanel pill = new RoundedPanel(10, badgeBg, null);
        pill.setLayout(new FlowLayout(FlowLayout.LEFT, AppTheme.s(11), AppTheme.s(5)));
        JLabel lblPill = new JLabel(title, VectorIcons.statusDot(8, badgeFg), JLabel.LEFT);
        lblPill.setIconTextGap(AppTheme.s(7));
        lblPill.setFont(AppTheme.FONT_BADGE);
        lblPill.setForeground(badgeFg);
        pill.add(lblPill);

        JPanel pillWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pillWrap.setOpaque(false);
        pillWrap.setAlignmentX(Component.LEFT_ALIGNMENT);
        pillWrap.add(pill);

        countLabel.setFont(AppTheme.FONT_KPI_VALUE);
        countLabel.setForeground(AppTheme.TEXT_PRIMARY);
        countLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSub = new JLabel(subtitle);
        lblSub.setFont(AppTheme.FONT_HELPER);
        lblSub.setForeground(AppTheme.TEXT_SECONDARY);
        lblSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        textCol.add(pillWrap);
        textCol.add(Box.createVerticalStrut(AppTheme.s(10)));
        textCol.add(countLabel);
        textCol.add(Box.createVerticalStrut(AppTheme.s(4)));
        textCol.add(lblSub);

        card.add(textCol, BorderLayout.CENTER);
        return card;
    }

    private RoundedPanel createMainContentCard() {
        RoundedPanel card = new RoundedPanel(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(AppTheme.s(18), AppTheme.s(20), AppTheme.s(16), AppTheme.s(20)));

        contentCardLayout = new CardLayout();
        contentCardHolder = new JPanel(contentCardLayout);
        contentCardHolder.setOpaque(false);

        // State 1: Tabel Stok Kritis
        JPanel tableState = new JPanel(new BorderLayout(0, AppTheme.s(14)));
        tableState.setOpaque(false);

        JPanel toolbar = new JPanel(new BorderLayout(AppTheme.s(12), 0));
        toolbar.setOpaque(false);

        lblTableCount = new JLabel("0 Barang Memerlukan Restock");
        lblTableCount.setFont(AppTheme.FONT_SECTION_TITLE);
        lblTableCount.setForeground(AppTheme.TEXT_PRIMARY);

        JPanel rightButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, AppTheme.s(10), 0));
        rightButtons.setOpaque(false);

        btnRestock = new SoftButton("Restock / Edit", SoftButton.Variant.PRIMARY,
                VectorIcons.editPencil(16, AppTheme.PRIMARY_TEXT));
        btnDelete = new SoftButton("Hapus", SoftButton.Variant.SOFT_DANGER,
                VectorIcons.trash(16, AppTheme.DANGER_SOFT_TEXT));
        btnRestock.setEnabled(false);
        btnDelete.setEnabled(false);

        rightButtons.add(btnRestock);
        rightButtons.add(btnDelete);

        toolbar.add(lblTableCount, BorderLayout.WEST);
        toolbar.add(rightButtons, BorderLayout.EAST);

        criticalTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(criticalTable);
        ModernTableHelper.applyModernStyling(criticalTable, scrollPane);

        JLabel lblHint = new JLabel("Tip: Klik ganda (double-click) baris barang untuk langsung memperbarui jumlah stok.");
        lblHint.setFont(AppTheme.FONT_FOOTER);
        lblHint.setForeground(AppTheme.TEXT_MUTED);
        lblHint.setBorder(BorderFactory.createEmptyBorder(AppTheme.s(6), AppTheme.s(4), 0, 0));

        tableState.add(toolbar, BorderLayout.NORTH);
        tableState.add(scrollPane, BorderLayout.CENTER);
        tableState.add(lblHint, BorderLayout.SOUTH);

        // State 2: Empty State Tenang
        JPanel emptyState = new JPanel();
        emptyState.setOpaque(false);
        emptyState.setLayout(new BoxLayout(emptyState, BoxLayout.Y_AXIS));

        JLabel iconLabel = new JLabel(VectorIcons.checkCircle(58, AppTheme.STATUS_AMAN_FG, AppTheme.STATUS_AMAN_BG));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblEmptyTitle = new JLabel("Semua Stok dalam Kondisi Aman");
        lblEmptyTitle.setFont(AppTheme.FONT_DIALOG_TITLE);
        lblEmptyTitle.setForeground(AppTheme.TEXT_PRIMARY);
        lblEmptyTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblEmptySub = new JLabel("Tidak ada barang berstatus Habis atau Menipis yang memerlukan restock saat ini.");
        lblEmptySub.setFont(AppTheme.FONT_BODY);
        lblEmptySub.setForeground(AppTheme.TEXT_SECONDARY);
        lblEmptySub.setAlignmentX(Component.CENTER_ALIGNMENT);

        emptyState.add(Box.createVerticalGlue());
        emptyState.add(iconLabel);
        emptyState.add(Box.createVerticalStrut(AppTheme.s(16)));
        emptyState.add(lblEmptyTitle);
        emptyState.add(Box.createVerticalStrut(AppTheme.s(6)));
        emptyState.add(lblEmptySub);
        emptyState.add(Box.createVerticalGlue());

        contentCardHolder.add(tableState, CARD_TABLE);
        contentCardHolder.add(emptyState, CARD_EMPTY);

        card.add(contentCardHolder, BorderLayout.CENTER);
        return card;
    }

    private void registerListeners() {
        criticalTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                boolean hasSelection = getSelectedItem() != null;
                btnRestock.setEnabled(hasSelection);
                btnDelete.setEnabled(hasSelection);
            }
        });

        btnRestock.addActionListener(e -> {
            InventoryItem selected = getSelectedItem();
            if (selected != null) {
                onRestockRequested.accept(selected);
            }
        });

        btnDelete.addActionListener(e -> {
            InventoryItem selected = getSelectedItem();
            if (selected != null) {
                onDeleteRequested.accept(selected);
            }
        });

        criticalTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
                    int row = criticalTable.rowAtPoint(e.getPoint());
                    if (row >= 0) {
                        criticalTable.setRowSelectionInterval(row, row);
                        InventoryItem selected = getSelectedItem();
                        if (selected != null) {
                            onRestockRequested.accept(selected);
                        }
                    }
                }
            }
        });
    }

    public void refreshData() {
        int habis = manager.countByStatus(InventoryItem.STATUS_HABIS);
        int menipis = manager.countByStatus(InventoryItem.STATUS_MENIPIS);
        List<InventoryItem> criticalItems = manager.getCriticalStockItems();

        lblHabisCount.setText(AppTheme.formatInteger(habis) + " Barang");
        lblMenipisCount.setText(AppTheme.formatInteger(menipis) + " Barang");
        lblTableCount.setText(AppTheme.formatInteger(criticalItems.size()) + " Barang Memerlukan Restock");

        tableModel.setItems(criticalItems);
        btnRestock.setEnabled(false);
        btnDelete.setEnabled(false);

        contentCardLayout.show(contentCardHolder, criticalItems.isEmpty() ? CARD_EMPTY : CARD_TABLE);
    }

    private InventoryItem getSelectedItem() {
        int viewRow = criticalTable.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        int modelRow = criticalTable.convertRowIndexToModel(viewRow);
        return tableModel.getItemAt(modelRow);
    }
}
