package com.inventory.ui.dialogs;

import com.inventory.ui.components.SoftButton;
import com.inventory.ui.theme.AppTheme;
import com.inventory.ui.theme.VectorIcons;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.Window;
import java.awt.event.KeyEvent;

/**
 * Helper dialog modal bergaya Soft Modern UI terskala otomatis untuk konfirmasi hapus, peringatan belum disimpan, dan notifikasi.
 */
public final class SoftConfirmDialog {

    public enum SaveChoice {
        SAVE_AND_EXIT,
        EXIT_WITHOUT_SAVING,
        CANCEL
    }

    private SoftConfirmDialog() {
    }

    public static void showSuccess(Component parent, String title, String message) {
        showMessageDialog(parent, title, message,
                VectorIcons.checkCircle(36, AppTheme.STATUS_AMAN_FG, AppTheme.STATUS_AMAN_BG),
                "Oke");
    }

    public static void showError(Component parent, String title, String message) {
        showMessageDialog(parent, title, message,
                VectorIcons.alertTriangle(34, AppTheme.STATUS_HABIS_FG),
                "Tutup");
    }

    public static boolean confirmDelete(Component parent, String itemLabel) {
        Window owner = SwingUtilities.getWindowAncestor(parent);
        final boolean[] confirmed = {false};

        JDialog dialog = createBaseDialog(owner, "Konfirmasi Hapus Barang");
        JPanel body = createBodyPanel(
                VectorIcons.alertTriangle(36, AppTheme.STATUS_HABIS_FG),
                "Hapus Barang dari Inventaris?",
                "Data barang berikut akan dihapus permanen dari daftar aktif:\n" + itemLabel
        );

        JPanel footer = createFooterPanel();
        SoftButton btnCancel = new SoftButton("Batal", SoftButton.Variant.SECONDARY);
        SoftButton btnDelete = new SoftButton("Ya, Hapus", SoftButton.Variant.SOLID_DANGER,
                VectorIcons.trash(16, AppTheme.PRIMARY_TEXT));
        btnCancel.setBaseHeight(42);
        btnDelete.setBaseHeight(42);

        btnCancel.addActionListener(e -> dialog.dispose());
        btnDelete.addActionListener(e -> {
            confirmed[0] = true;
            dialog.dispose();
        });

        footer.add(btnCancel);
        footer.add(btnDelete);

        finishDialog(dialog, body, footer, btnCancel, owner, 480);
        return confirmed[0];
    }

    public static SaveChoice confirmUnsavedChanges(Component parent) {
        Window owner = SwingUtilities.getWindowAncestor(parent);
        final SaveChoice[] choice = {SaveChoice.CANCEL};

        JDialog dialog = createBaseDialog(owner, "Perubahan Belum Disimpan");
        JPanel body = createBodyPanel(
                VectorIcons.alertTriangle(36, AppTheme.STATUS_MENIPIS_FG),
                "Simpan perubahan sebelum keluar?",
                "Terdapat perubahan data inventaris yang belum disimpan ke file data/inventory.csv."
        );

        JPanel footer = createFooterPanel();
        SoftButton btnCancel = new SoftButton("Batal", SoftButton.Variant.SECONDARY);
        SoftButton btnDiscard = new SoftButton("Keluar Tanpa Simpan", SoftButton.Variant.SOFT_DANGER);
        SoftButton btnSave = new SoftButton("Simpan & Keluar", SoftButton.Variant.PRIMARY,
                VectorIcons.save(16, AppTheme.PRIMARY_TEXT));
        btnCancel.setBaseHeight(42);
        btnDiscard.setBaseHeight(42);
        btnSave.setBaseHeight(42);

        btnCancel.addActionListener(e -> {
            choice[0] = SaveChoice.CANCEL;
            dialog.dispose();
        });
        btnDiscard.addActionListener(e -> {
            choice[0] = SaveChoice.EXIT_WITHOUT_SAVING;
            dialog.dispose();
        });
        btnSave.addActionListener(e -> {
            choice[0] = SaveChoice.SAVE_AND_EXIT;
            dialog.dispose();
        });

        footer.add(btnCancel);
        footer.add(btnDiscard);
        footer.add(btnSave);

        finishDialog(dialog, body, footer, btnSave, owner, 540);
        return choice[0];
    }

    private static void showMessageDialog(Component parent, String title, String message, Icon icon, String okText) {
        Window owner = SwingUtilities.getWindowAncestor(parent);
        JDialog dialog = createBaseDialog(owner, title);
        JPanel body = createBodyPanel(icon, title, message);

        JPanel footer = createFooterPanel();
        SoftButton btnOk = new SoftButton(okText, SoftButton.Variant.PRIMARY);
        btnOk.setBaseHeight(42);
        btnOk.addActionListener(e -> dialog.dispose());
        footer.add(btnOk);

        finishDialog(dialog, body, footer, btnOk, owner, 470);
    }

    private static JDialog createBaseDialog(Window owner, String title) {
        JDialog dialog = new JDialog(owner, title, JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setResizable(false);
        dialog.getContentPane().setBackground(AppTheme.BG_CARD);
        dialog.setLayout(new BorderLayout());
        dialog.getRootPane().registerKeyboardAction(
                e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );
        return dialog;
    }

    private static JPanel createBodyPanel(Icon icon, String heading, String message) {
        JPanel body = new JPanel(new BorderLayout(AppTheme.s(18), 0));
        body.setBackground(AppTheme.BG_CARD);
        body.setBorder(BorderFactory.createEmptyBorder(AppTheme.s(26), AppTheme.s(28), AppTheme.s(24), AppTheme.s(28)));

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setVerticalAlignment(JLabel.TOP);
        body.add(iconLabel, BorderLayout.WEST);

        JPanel textCol = new JPanel();
        textCol.setOpaque(false);
        textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));

        JLabel lblHeading = new JLabel(heading);
        lblHeading.setFont(AppTheme.FONT_SECTION_TITLE);
        lblHeading.setForeground(AppTheme.TEXT_PRIMARY);
        lblHeading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextArea txtMsg = new JTextArea(message);
        txtMsg.setFont(AppTheme.FONT_BODY);
        txtMsg.setForeground(AppTheme.TEXT_SECONDARY);
        txtMsg.setOpaque(false);
        txtMsg.setEditable(false);
        txtMsg.setFocusable(false);
        txtMsg.setLineWrap(true);
        txtMsg.setWrapStyleWord(true);
        txtMsg.setBorder(BorderFactory.createEmptyBorder());
        txtMsg.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtMsg.setColumns(34);

        textCol.add(lblHeading);
        textCol.add(Box.createVerticalStrut(AppTheme.s(10)));
        textCol.add(txtMsg);
        body.add(textCol, BorderLayout.CENTER);
        return body;
    }

    private static JPanel createFooterPanel() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, AppTheme.s(10), 0));
        footer.setBackground(AppTheme.BG_SURFACE_SUBTLE);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, AppTheme.BORDER_HAIRLINE),
                BorderFactory.createEmptyBorder(AppTheme.s(16), AppTheme.s(24), AppTheme.s(16), AppTheme.s(24))
        ));
        return footer;
    }

    private static void finishDialog(JDialog dialog, JPanel body, JPanel footer,
                                     SoftButton defaultBtn, Window owner, int baseMinWidth) {
        dialog.add(body, BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.getRootPane().setDefaultButton(defaultBtn);
        dialog.pack();

        int targetW = Math.max(dialog.getWidth(), AppTheme.s(baseMinWidth));
        int targetH = dialog.getHeight();
        if (!GraphicsEnvironment.isHeadless()) {
            Rectangle maxBounds = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
            targetW = Math.min(targetW, (int) (maxBounds.width * 0.88));
            targetH = Math.min(targetH, (int) (maxBounds.height * 0.85));
        }

        dialog.setSize(new Dimension(targetW, targetH));
        dialog.setMinimumSize(new Dimension(targetW, targetH));
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
    }
}
