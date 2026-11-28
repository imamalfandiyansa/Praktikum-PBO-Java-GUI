package com.inventory.ui.dialogs;

import com.inventory.exception.DuplicateSkuException;
import com.inventory.exception.InvalidInventoryDataException;
import com.inventory.model.InventoryItem;
import com.inventory.service.InventoryManager;
import com.inventory.ui.components.RoundedPanel;
import com.inventory.ui.components.SoftButton;
import com.inventory.ui.components.SoftComboBox;
import com.inventory.ui.components.SoftTextField;
import com.inventory.ui.theme.AppTheme;
import com.inventory.ui.theme.VectorIcons;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.Window;
import java.awt.event.KeyEvent;

/**
 * Dialog modal CRUD modern yang lapang (basis 660x620px terskala) untuk Tambah Barang Baru dan Edit / Restock Barang.
 */
public class ItemFormDialog extends JDialog {

    private static final int BASE_DIALOG_WIDTH = 660;
    private static final int BASE_DIALOG_HEIGHT = 620;

    private final InventoryManager manager;
    private final InventoryItem existingItem;
    private InventoryItem savedItem;

    private SoftTextField txtSku;
    private SoftTextField txtNamaBarang;
    private SoftComboBox<String> cmbKategori;
    private SoftTextField txtStok;
    private SoftTextField txtHargaSatuan;

    private RoundedPanel errorBanner;
    private JTextArea txtErrorMessage;

    private ItemFormDialog(Window owner, InventoryManager manager, InventoryItem existingItem) {
        super(owner,
                existingItem == null ? "Tambah Barang Baru" : "Edit Barang — " + existingItem.getSku(),
                ModalityType.APPLICATION_MODAL);
        this.manager = manager;
        this.existingItem = existingItem;

        buildUI();
        populateIfEdit();
        registerShortcuts();
        applyResponsiveDialogBounds(owner);
    }

    public static InventoryItem showCreateDialog(Window owner, InventoryManager manager) {
        ItemFormDialog dialog = new ItemFormDialog(owner, manager, null);
        dialog.setVisible(true);
        return dialog.savedItem;
    }

    public static InventoryItem showEditDialog(Window owner, InventoryManager manager, InventoryItem item) {
        ItemFormDialog dialog = new ItemFormDialog(owner, manager, item);
        dialog.setVisible(true);
        return dialog.savedItem;
    }

    private void buildUI() {
        getContentPane().setBackground(AppTheme.BG_CARD);
        setLayout(new BorderLayout());

        // 1. Header Dialog lega
        JPanel header = new JPanel();
        header.setBackground(AppTheme.BG_CARD);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, AppTheme.BORDER_HAIRLINE),
                BorderFactory.createEmptyBorder(AppTheme.s(24), AppTheme.s(28), AppTheme.s(18), AppTheme.s(28))
        ));

        JLabel lblTitle = new JLabel(existingItem == null
                ? "Tambah Barang Baru"
                : "Edit Barang — " + existingItem.getSku());
        lblTitle.setFont(AppTheme.FONT_DIALOG_TITLE);
        lblTitle.setForeground(AppTheme.TEXT_PRIMARY);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSubtitle = new JLabel(existingItem == null
                ? "Lengkapi informasi barang di bawah ini. Status stok dihitung otomatis oleh sistem."
                : "Perbarui detail stok, harga, kategori, atau kode SKU barang terpilih.");
        lblSubtitle.setFont(AppTheme.FONT_SUBTITLE);
        lblSubtitle.setForeground(AppTheme.TEXT_SECONDARY);
        lblSubtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        header.add(lblTitle);
        header.add(Box.createVerticalStrut(AppTheme.s(5)));
        header.add(lblSubtitle);

        // 2. Form Body (Vertical Stack lega dengan tinggi input & dropdown seragam)
        JPanel formBody = new JPanel(new GridBagLayout());
        formBody.setBackground(AppTheme.BG_CARD);
        formBody.setBorder(BorderFactory.createEmptyBorder(AppTheme.s(22), AppTheme.s(28), AppTheme.s(22), AppTheme.s(28)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Error Banner (wrap rapi tanpa pemotongan)
        errorBanner = new RoundedPanel(10, AppTheme.STATUS_HABIS_BG, AppTheme.DANGER_SOFT_BORDER);
        errorBanner.setLayout(new BorderLayout(AppTheme.s(10), 0));
        errorBanner.setBorder(BorderFactory.createEmptyBorder(AppTheme.s(12), AppTheme.s(14), AppTheme.s(12), AppTheme.s(14)));
        errorBanner.setVisible(false);

        JLabel errorIcon = new JLabel(VectorIcons.alertTriangle(18, AppTheme.STATUS_HABIS_FG));
        errorIcon.setVerticalAlignment(JLabel.TOP);

        txtErrorMessage = new JTextArea();
        txtErrorMessage.setFont(AppTheme.FONT_HELPER_BOLD);
        txtErrorMessage.setForeground(AppTheme.STATUS_HABIS_FG);
        txtErrorMessage.setOpaque(false);
        txtErrorMessage.setEditable(false);
        txtErrorMessage.setFocusable(false);
        txtErrorMessage.setLineWrap(true);
        txtErrorMessage.setWrapStyleWord(true);
        txtErrorMessage.setBorder(BorderFactory.createEmptyBorder());

        errorBanner.add(errorIcon, BorderLayout.WEST);
        errorBanner.add(txtErrorMessage, BorderLayout.CENTER);

        int y = 0;
        gbc.gridy = y++;
        gbc.insets = AppTheme.insets(0, 0, 14, 0);
        formBody.add(errorBanner, gbc);

        // Field 1: Kode SKU + Auto SKU sejajar tinggi s(44)
        txtSku = new SoftTextField("Contoh: ELK-004");
        SoftButton btnAutoSku = new SoftButton("Auto SKU", SoftButton.Variant.SECONDARY,
                VectorIcons.sparkle(16, AppTheme.PRIMARY_BG));
        btnAutoSku.setBaseHeight(AppTheme.BASE_FIELD_HEIGHT);
        btnAutoSku.setToolTipText("Buat kode SKU unik otomatis berdasarkan kategori terpilih");
        btnAutoSku.addActionListener(e -> {
            String kategori = (String) cmbKategori.getSelectedItem();
            txtSku.setText(manager.generateAutoSku(kategori));
            hideError();
            txtNamaBarang.requestFocusInWindow();
        });

        JPanel skuRow = new JPanel(new BorderLayout(AppTheme.s(10), 0));
        skuRow.setOpaque(false);
        skuRow.add(txtSku, BorderLayout.CENTER);
        skuRow.add(btnAutoSku, BorderLayout.EAST);

        y = addFormGroup(formBody, gbc, y, "Kode SKU *", skuRow);

        // Field 2: Nama Barang
        txtNamaBarang = new SoftTextField("Contoh: Mouse Wireless Logitech M331");
        y = addFormGroup(formBody, gbc, y, "Nama Barang *", txtNamaBarang);

        // Field 3: Kategori (SoftComboBox tinggi persis sama s(44) dengan SoftTextField)
        cmbKategori = new SoftComboBox<>(InventoryItem.KATEGORI_OPTIONS);
        y = addFormGroup(formBody, gbc, y, "Kategori *", cmbKategori);

        // Field 4: Jumlah Stok & Harga Satuan sejajar 2 kolom
        JPanel numericRow = new JPanel(new GridLayout(1, 2, AppTheme.s(16), 0));
        numericRow.setOpaque(false);

        txtStok = new SoftTextField("Contoh: 15");
        txtHargaSatuan = new SoftTextField("Contoh: 250000");

        numericRow.add(createVerticalField("Jumlah Stok (>= 0) *", txtStok));
        numericRow.add(createVerticalField("Harga Satuan (Rp, > 0) *", txtHargaSatuan));

        gbc.gridy = y++;
        gbc.insets = AppTheme.insets(0, 0, 18, 0);
        formBody.add(numericRow, gbc);

        // Field 5: Kotak Informasi Aturan Status Stok Otomatis (2 baris native — anti-terpotong!)
        RoundedPanel infoBox = new RoundedPanel(12, AppTheme.BG_SURFACE_SUBTLE, AppTheme.BORDER_HAIRLINE);
        infoBox.setLayout(new BoxLayout(infoBox, BoxLayout.Y_AXIS));
        infoBox.setBorder(BorderFactory.createEmptyBorder(AppTheme.s(13), AppTheme.s(16), AppTheme.s(13), AppTheme.s(16)));

        JLabel lblInfoHeading = new JLabel("Aturan Status Stok Otomatis:");
        lblInfoHeading.setFont(AppTheme.FONT_HELPER_BOLD);
        lblInfoHeading.setForeground(AppTheme.TEXT_SECONDARY);
        lblInfoHeading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel statusRow = new JPanel(new FlowLayout(FlowLayout.LEFT, AppTheme.s(20), 0));
        statusRow.setOpaque(false);
        statusRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        // Kompensasi hgap kiri FlowLayout agar rata kiri persis dengan judul di atasnya
        statusRow.setBorder(BorderFactory.createEmptyBorder(0, -AppTheme.s(20), 0, 0));

        statusRow.add(createStatusRuleItem("Habis (0 unit)", AppTheme.STATUS_HABIS_FG));
        statusRow.add(createStatusRuleItem("Menipis (1–5 unit)", AppTheme.STATUS_MENIPIS_FG));
        statusRow.add(createStatusRuleItem("Aman (> 5 unit)", AppTheme.STATUS_AMAN_FG));

        infoBox.add(lblInfoHeading);
        infoBox.add(Box.createVerticalStrut(AppTheme.s(8)));
        infoBox.add(statusRow);

        gbc.gridy = y;
        gbc.insets = AppTheme.insets(2, 0, 0, 0);
        formBody.add(infoBox, gbc);

        // 3. Footer Tombol Aksi
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, AppTheme.s(12), 0));
        footer.setBackground(AppTheme.BG_SURFACE_SUBTLE);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, AppTheme.BORDER_HAIRLINE),
                BorderFactory.createEmptyBorder(AppTheme.s(16), AppTheme.s(28), AppTheme.s(16), AppTheme.s(28))
        ));

        SoftButton btnCancel = new SoftButton("Batal", SoftButton.Variant.SECONDARY);
        SoftButton btnSubmit = new SoftButton(
                existingItem == null ? "Tambah Barang" : "Simpan Perubahan",
                SoftButton.Variant.PRIMARY,
                existingItem == null
                        ? VectorIcons.plus(16, AppTheme.PRIMARY_TEXT)
                        : VectorIcons.save(16, AppTheme.PRIMARY_TEXT)
        );
        btnCancel.setBaseHeight(AppTheme.BASE_FIELD_HEIGHT);
        btnSubmit.setBaseHeight(AppTheme.BASE_FIELD_HEIGHT);

        btnCancel.addActionListener(e -> dispose());
        btnSubmit.addActionListener(e -> handleSubmit());

        footer.add(btnCancel);
        footer.add(btnSubmit);

        add(header, BorderLayout.NORTH);
        add(formBody, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(btnSubmit);
    }

    private JLabel createStatusRuleItem(String text, Color accentColor) {
        JLabel item = new JLabel(text, VectorIcons.statusDot(8, accentColor), JLabel.LEFT);
        item.setIconTextGap(AppTheme.s(7));
        item.setFont(AppTheme.FONT_HELPER_BOLD);
        item.setForeground(accentColor);
        return item;
    }

    private int addFormGroup(JPanel container, GridBagConstraints gbc, int startY, String labelText, Component input) {
        JLabel label = new JLabel(labelText);
        label.setFont(AppTheme.FONT_BODY_BOLD);
        label.setForeground(AppTheme.TEXT_PRIMARY);

        gbc.gridy = startY;
        gbc.insets = AppTheme.insets(0, 0, 7, 0);
        container.add(label, gbc);

        gbc.gridy = startY + 1;
        gbc.insets = AppTheme.insets(0, 0, 16, 0);
        container.add(input, gbc);
        return startY + 2;
    }

    private JPanel createVerticalField(String labelText, Component input) {
        JPanel panel = new JPanel(new BorderLayout(0, AppTheme.s(7)));
        panel.setOpaque(false);
        JLabel label = new JLabel(labelText);
        label.setFont(AppTheme.FONT_BODY_BOLD);
        label.setForeground(AppTheme.TEXT_PRIMARY);
        panel.add(label, BorderLayout.NORTH);
        panel.add(input, BorderLayout.CENTER);
        return panel;
    }

    private void populateIfEdit() {
        if (existingItem == null) {
            return;
        }
        txtSku.setText(existingItem.getSku());
        txtNamaBarang.setText(existingItem.getNamaBarang());
        selectOrAddCategory(existingItem.getKategori());
        txtStok.setText(String.valueOf(existingItem.getStok()));
        txtHargaSatuan.setText(AppTheme.formatPlainNumber(existingItem.getHargaSatuan()));
    }

    private void selectOrAddCategory(String kategori) {
        for (int i = 0; i < cmbKategori.getItemCount(); i++) {
            if (cmbKategori.getItemAt(i).equalsIgnoreCase(kategori)) {
                cmbKategori.setSelectedIndex(i);
                return;
            }
        }
        cmbKategori.addItem(kategori);
        cmbKategori.setSelectedItem(kategori);
    }

    private void registerShortcuts() {
        getRootPane().registerKeyboardAction(
                e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );
    }

    private void applyResponsiveDialogBounds(Window owner) {
        pack();
        int targetW = Math.max(getWidth(), AppTheme.s(BASE_DIALOG_WIDTH));
        int targetH = Math.max(getHeight(), AppTheme.s(BASE_DIALOG_HEIGHT));

        if (!GraphicsEnvironment.isHeadless()) {
            Rectangle maxBounds = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
            targetW = Math.min(targetW, (int) (maxBounds.width * 0.90));
            targetH = Math.min(targetH, (int) (maxBounds.height * 0.90));
        }

        setSize(new Dimension(targetW, targetH));
        setMinimumSize(new Dimension(targetW, targetH));
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private void handleSubmit() {
        hideError();
        try {
            String sku = txtSku.getText();
            String nama = txtNamaBarang.getText();
            String kategori = (String) cmbKategori.getSelectedItem();
            String stokText = txtStok.getText().trim();
            String hargaText = txtHargaSatuan.getText().trim();

            if (stokText.isEmpty()) {
                throw new InvalidInventoryDataException("Kolom Jumlah Stok tidak boleh kosong.");
            }
            if (hargaText.isEmpty()) {
                throw new InvalidInventoryDataException("Kolom Harga Satuan tidak boleh kosong.");
            }

            int stok = Integer.parseInt(stokText);
            double harga = Double.parseDouble(hargaText);

            if (existingItem == null) {
                savedItem = manager.addItem(sku, nama, kategori, stok, harga);
            } else {
                savedItem = manager.updateItem(existingItem.getSku(), sku, nama, kategori, stok, harga);
            }
            dispose();
        } catch (NumberFormatException ex) {
            showError("Format angka tidak valid. Pastikan Stok berupa bilangan bulat dan Harga Satuan berupa angka (contoh: 150000).");
        } catch (InvalidInventoryDataException | DuplicateSkuException ex) {
            showError(ex.getMessage());
        }
    }

    private void showError(String message) {
        txtErrorMessage.setText(message);
        errorBanner.setVisible(true);
        revalidate();
        pack();
        int targetW = Math.max(getWidth(), AppTheme.s(BASE_DIALOG_WIDTH));
        int targetH = Math.max(getHeight(), AppTheme.s(BASE_DIALOG_HEIGHT));
        if (!GraphicsEnvironment.isHeadless()) {
            Rectangle maxBounds = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
            targetW = Math.min(targetW, (int) (maxBounds.width * 0.90));
            targetH = Math.min(targetH, (int) (maxBounds.height * 0.90));
        }
        setSize(new Dimension(targetW, targetH));
    }

    private void hideError() {
        if (errorBanner.isVisible()) {
            errorBanner.setVisible(false);
            revalidate();
        }
    }
}
