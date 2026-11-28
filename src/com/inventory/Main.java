package com.inventory;

import com.inventory.ui.MainFrame;
import com.inventory.ui.theme.AppTheme;

import javax.swing.SwingUtilities;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsEnvironment;

/**
 * Entry point aplikasi desktop Mini Inventory Manager (V2 — Soft Modern UI Pure JDK dengan Adaptive HiDPI Scaling).
 */
public class Main {

    public static void main(String[] args) {
        // Aktifkan font anti-aliasing sebelum inisialisasi komponen Swing/AWT apa pun
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        GraphicsConfiguration gc = null;
        if (!GraphicsEnvironment.isHeadless()) {
            gc = GraphicsEnvironment.getLocalGraphicsEnvironment()
                    .getDefaultScreenDevice()
                    .getDefaultConfiguration();
        }

        AppTheme.initScale(gc);
        AppTheme.installGlobalLookAndFeel();

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
