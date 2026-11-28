package com.inventory.ui.theme;

import javax.swing.BorderFactory;
import javax.swing.UIManager;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Pusat token desain Soft Modern UI dengan sistem Adaptive HiDPI Scaling lintas OS (Linux/Windows/macOS).
 */
public final class AppTheme {

    // Permukaan & Struktur Utama
    public static final Color BG_CANVAS = new Color(245, 246, 242);        // #F5F6F2 Warm Alabaster
    public static final Color BG_CARD = new Color(255, 255, 255);          // #FFFFFF Pure Soft White
    public static final Color BG_SURFACE_SUBTLE = new Color(248, 249, 246);// #F8F9F6 Soft Alabaster Tint
    public static final Color BORDER_HAIRLINE = new Color(228, 232, 227);  // #E4E8E3 Soft Sage Gray
    public static final Color BORDER_INPUT = new Color(215, 223, 218);     // #D7DFDA Muted Border
    public static final Color ROW_DIVIDER = new Color(238, 241, 238);      // #EEF1EE Hairline Row Divider
    public static final Color ROW_SELECTED = new Color(237, 244, 242);     // #EDF4F2 Soft Mint Selection
    public static final Color ROW_HOVER = new Color(246, 249, 247);        // #F6F9F7 Whisper Tint
    public static final Color SCROLL_THUMB = new Color(203, 213, 209);     // #CBD5D1
    public static final Color SCROLL_THUMB_HOVER = new Color(166, 181, 175);

    // Sidebar Navigation (Muted Slate-Teal)
    public static final Color SIDEBAR_BG = new Color(36, 67, 80);          // #244350
    public static final Color SIDEBAR_DIVIDER = new Color(50, 85, 100);    // #325564
    public static final Color SIDEBAR_TEXT_INACTIVE = new Color(201, 216, 222); // #C9D8DE
    public static final Color SIDEBAR_TEXT_MUTED = new Color(143, 170, 181);    // #8FAAB5
    public static final Color SIDEBAR_HOVER_BG = new Color(46, 82, 97);    // #2E5261
    public static final Color SIDEBAR_ACTIVE_BG = new Color(242, 218, 145);// #F2DA91 Soft Warm Honey
    public static final Color SIDEBAR_ACTIVE_TEXT = new Color(30, 53, 64); // #1E3540

    // Aksi Interaktif
    public static final Color PRIMARY_BG = new Color(46, 94, 110);         // #2E5E6E Muted Deep Teal
    public static final Color PRIMARY_HOVER = new Color(36, 76, 89);       // #244C59
    public static final Color PRIMARY_PRESSED = new Color(29, 62, 73);     // #1D3E49
    public static final Color PRIMARY_TEXT = Color.WHITE;

    public static final Color SECONDARY_BG = Color.WHITE;
    public static final Color SECONDARY_HOVER = new Color(241, 244, 241);  // #F1F4F1
    public static final Color SECONDARY_PRESSED = new Color(229, 235, 229);
    public static final Color SECONDARY_TEXT = new Color(46, 64, 71);      // #2E4047

    public static final Color DANGER_SOLID = new Color(201, 91, 91);       // #C95B5B
    public static final Color DANGER_SOLID_HOVER = new Color(178, 72, 72);
    public static final Color DANGER_SOFT_BG = new Color(253, 236, 236);   // #FDECEC
    public static final Color DANGER_SOFT_HOVER = new Color(250, 218, 218);// #FADADA
    public static final Color DANGER_SOFT_BORDER = new Color(245, 198, 198);// #F5C6C6
    public static final Color DANGER_SOFT_TEXT = new Color(178, 62, 62);   // #B23E3E

    public static final Color PILL_INACTIVE_BG = new Color(236, 239, 233); // #ECEFE9
    public static final Color PILL_INACTIVE_HOVER = new Color(226, 231, 223);
    public static final Color SKU_BADGE_BG = new Color(241, 244, 241);

    // Hierarki Teks
    public static final Color TEXT_PRIMARY = new Color(31, 45, 51);        // #1F2D33 Soft Charcoal
    public static final Color TEXT_SECONDARY = new Color(90, 107, 114);    // #5A6B72 Muted Slate
    public static final Color TEXT_MUTED = new Color(138, 153, 160);       // #8A99A0 Soft Ash

    // Semantic Status Pills & Segmented Bar
    public static final Color STATUS_AMAN_BG = new Color(227, 244, 234);   // #E3F4EA
    public static final Color STATUS_AMAN_FG = new Color(38, 115, 77);     // #26734D
    public static final Color STATUS_AMAN_BAR = new Color(78, 159, 118);   // #4E9F76

    public static final Color STATUS_MENIPIS_BG = new Color(252, 242, 217);// #FCF2D9
    public static final Color STATUS_MENIPIS_FG = new Color(154, 104, 24); // #9A6818
    public static final Color STATUS_MENIPIS_BAR = new Color(224, 172, 79);// #E0AC4F

    public static final Color STATUS_HABIS_BG = new Color(252, 232, 232);  // #FCE8E8
    public static final Color STATUS_HABIS_FG = new Color(180, 62, 62);    // #B43E3E
    public static final Color STATUS_HABIS_BAR = new Color(212, 114, 114); // #D47272

    // Pastel Category Accents
    public static final Color CAT_ELEKTRONIK_SURFACE = new Color(223, 241, 230); // #DFF1E6
    public static final Color CAT_ELEKTRONIK_ACCENT = new Color(47, 114, 80);    // #2F7250

    public static final Color CAT_ATK_SURFACE = new Color(248, 235, 201);        // #F8EBC9
    public static final Color CAT_ATK_ACCENT = new Color(140, 101, 27);          // #8C651B

    public static final Color CAT_MAKANAN_SURFACE = new Color(232, 225, 244);    // #E8E1F4
    public static final Color CAT_MAKANAN_ACCENT = new Color(93, 74, 138);       // #5D4A8A

    public static final Color CAT_PERALATAN_SURFACE = new Color(217, 236, 240);  // #D9ECF0
    public static final Color CAT_PERALATAN_ACCENT = new Color(45, 102, 117);    // #2D6675

    public static final Color CAT_LAINNYA_SURFACE = new Color(234, 236, 232);    // #EAECE8
    public static final Color CAT_LAINNYA_ACCENT = new Color(82, 94, 92);        // #525E5C

    // Dimensi Basis (belum diskalakan; gunakan helper s(...) saat dipakai)
    public static final int BASE_SIDEBAR_WIDTH = 248;
    public static final int BASE_RADIUS_CARD = 16;
    public static final int BASE_RADIUS_CONTROL = 10;
    public static final int BASE_BUTTON_HEIGHT = 42;
    public static final int BASE_FIELD_HEIGHT = 44;
    public static final int BASE_TABLE_ROW_HEIGHT = 54;
    public static final int BASE_TABLE_HEADER_HEIGHT = 48;
    public static final int BASE_CONTENT_MAX_WIDTH = 1520;

    // Faktor Skala UI Aktif (diinisialisasi oleh initScale)
    public static double UI_SCALE = 1.0;

    // Font Family & Konstanta Tipografi Terskala
    public static final String FONT_FAMILY = resolveFontFamily();

    public static Font FONT_PAGE_TITLE;
    public static Font FONT_KPI_VALUE;
    public static Font FONT_DIALOG_TITLE;
    public static Font FONT_SECTION_TITLE;
    public static Font FONT_SIDEBAR_BRAND;
    public static Font FONT_SIDEBAR_ITEM;
    public static Font FONT_SIDEBAR_ITEM_ACTIVE;
    public static Font FONT_BODY;
    public static Font FONT_BODY_BOLD;
    public static Font FONT_INPUT;
    public static Font FONT_SUBTITLE;
    public static Font FONT_TABLE_HEADER;
    public static Font FONT_BADGE;
    public static Font FONT_HELPER;
    public static Font FONT_HELPER_BOLD;
    public static Font FONT_FOOTER;

    private static final DecimalFormatSymbols ID_SYMBOLS;

    static {
        ID_SYMBOLS = new DecimalFormatSymbols(Locale.ROOT);
        ID_SYMBOLS.setGroupingSeparator('.');
        ID_SYMBOLS.setDecimalSeparator(',');
        rebuildFonts();
    }

    private AppTheme() {
    }

    /**
     * Menghitung dan menetapkan faktor skala UI adaptif sebelum komponen Swing dibuat.
     * Mendukung override manual via -Dapp.uiScale=<angka> (rentang 0.8 s.d. 2.5).
     */
    public static void initScale(GraphicsConfiguration gc) {
        double computedScale = 1.0;
        int screenWidth = 0;
        int screenHeight = 0;
        double jvmScale = 1.0;
        boolean overridden = false;

        if (gc != null) {
            Rectangle bounds = gc.getBounds();
            screenWidth = bounds.width;
            screenHeight = bounds.height;
            jvmScale = gc.getDefaultTransform().getScaleX();
        }

        String prop = System.getProperty("app.uiScale");
        if (prop != null && !prop.trim().isEmpty()) {
            try {
                double parsed = Double.parseDouble(prop.trim());
                if (parsed >= 0.8 && parsed <= 2.5) {
                    computedScale = parsed;
                    overridden = true;
                }
            } catch (NumberFormatException ignored) {
                // Abaikan nilai properti yang tidak valid dan gunakan deteksi otomatis
            }
        }

        if (!overridden && gc != null) {
            if (jvmScale <= 1.05) {
                if (screenWidth >= 3200) {
                    computedScale = 1.80;
                } else if (screenWidth >= 2400) {
                    computedScale = 1.45;
                } else if (screenWidth >= 1900) {
                    computedScale = 1.15;
                } else {
                    computedScale = 1.0;
                }
            } else {
                // JVM sudah melakukan scaling HiDPI — hindari double-scaling
                computedScale = 1.0;
            }
        }

        UI_SCALE = computedScale;
        rebuildFonts();

        if (overridden) {
            System.out.printf(Locale.ROOT,
                    "[UI] Screen: %dx%d | JVM scale: %.2f | Manual -Dapp.uiScale -> Applied UI scale: %.2f%n",
                    screenWidth, screenHeight, jvmScale, UI_SCALE);
        } else {
            System.out.printf(Locale.ROOT,
                    "[UI] Screen: %dx%d | JVM scale: %.2f | Applied UI scale: %.2f%n",
                    screenWidth, screenHeight, jvmScale, UI_SCALE);
        }
    }

    private static void rebuildFonts() {
        FONT_PAGE_TITLE = font(Font.BOLD, 27f);
        FONT_KPI_VALUE = font(Font.BOLD, 29f);
        FONT_DIALOG_TITLE = font(Font.BOLD, 22f);
        FONT_SECTION_TITLE = font(Font.BOLD, 17.5f);
        FONT_SIDEBAR_BRAND = font(Font.BOLD, 17.5f);
        FONT_SIDEBAR_ITEM = font(Font.PLAIN, 14f);
        FONT_SIDEBAR_ITEM_ACTIVE = font(Font.BOLD, 14f);
        FONT_BODY = font(Font.PLAIN, 14f);
        FONT_BODY_BOLD = font(Font.BOLD, 14f);
        FONT_INPUT = font(Font.PLAIN, 14.5f);
        FONT_SUBTITLE = font(Font.PLAIN, 13.5f);
        FONT_TABLE_HEADER = font(Font.BOLD, 13f);
        FONT_BADGE = font(Font.BOLD, 13f);
        FONT_HELPER = font(Font.PLAIN, 13f);
        FONT_HELPER_BOLD = font(Font.BOLD, 13f);
        FONT_FOOTER = font(Font.PLAIN, 13f);
    }

    // Helper Scaling Terpusat
    public static int s(int basePx) {
        if (basePx == 0) {
            return 0;
        }
        int sign = basePx < 0 ? -1 : 1;
        return sign * Math.max(1, (int) Math.round(Math.abs(basePx) * UI_SCALE));
    }

    public static float sf(float basePx) {
        return (float) (basePx * UI_SCALE);
    }

    public static Font font(int style, float baseSize) {
        return new Font(FONT_FAMILY, style, 12).deriveFont(style, (float) (baseSize * UI_SCALE));
    }

    public static Insets insets(int top, int left, int bottom, int right) {
        return new Insets(s(top), s(left), s(bottom), s(right));
    }

    public static Dimension dim(int baseW, int baseH) {
        return new Dimension(s(baseW), s(baseH));
    }

    public static int sidebarWidth() {
        return s(BASE_SIDEBAR_WIDTH);
    }

    public static int buttonHeight() {
        return s(BASE_BUTTON_HEIGHT);
    }

    public static int fieldHeight() {
        return s(BASE_FIELD_HEIGHT);
    }

    public static int tableRowHeight() {
        return s(BASE_TABLE_ROW_HEIGHT);
    }

    public static int tableHeaderHeight() {
        return s(BASE_TABLE_HEADER_HEIGHT);
    }

    public static int cardRadius() {
        return s(BASE_RADIUS_CARD);
    }

    public static int controlRadius() {
        return s(BASE_RADIUS_CONTROL);
    }

    private static String resolveFontFamily() {
        try {
            Set<String> available = new HashSet<>(Arrays.asList(
                    GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()
            ));
            String[] preferred = {"Segoe UI", "Inter", "SF Pro Text", "Roboto", "SansSerif"};
            for (String candidate : preferred) {
                if (available.contains(candidate)) {
                    return candidate;
                }
            }
        } catch (Exception ignored) {
            // Fallback aman di lingkungan headless
        }
        return Font.SANS_SERIF;
    }

    /**
     * Menyiapkan tampilan global Swing yang bersih tanpa bevel 3D/gradient bawaan Nimbus.
     */
    public static void installGlobalLookAndFeel() {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
            // Gunakan default JVM jika gagal
        }

        UIManager.put("Panel.background", BG_CANVAS);
        UIManager.put("Label.font", FONT_BODY);
        UIManager.put("Label.foreground", TEXT_PRIMARY);
        UIManager.put("Button.font", FONT_BODY_BOLD);
        UIManager.put("TextField.font", FONT_INPUT);
        UIManager.put("ComboBox.font", FONT_INPUT);
        UIManager.put("Table.font", FONT_BODY);
        UIManager.put("TableHeader.font", FONT_TABLE_HEADER);
        UIManager.put("OptionPane.background", BG_CARD);
        UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
        UIManager.put("OptionPane.messageFont", FONT_BODY);
        UIManager.put("ToolTip.background", SIDEBAR_BG);
        UIManager.put("ToolTip.foreground", Color.WHITE);
        UIManager.put("ToolTip.font", FONT_HELPER);
        UIManager.put("ToolTip.border", BorderFactory.createEmptyBorder(s(6), s(10), s(6), s(10)));
        UIManager.put("PopupMenu.background", BG_CARD);
        UIManager.put("PopupMenu.border", BorderFactory.createLineBorder(BORDER_HAIRLINE, 1));
        UIManager.put("MenuItem.background", BG_CARD);
        UIManager.put("MenuItem.foreground", TEXT_PRIMARY);
        UIManager.put("MenuItem.selectionBackground", ROW_SELECTED);
        UIManager.put("MenuItem.selectionForeground", TEXT_PRIMARY);
        UIManager.put("MenuItem.font", FONT_BODY);
    }

    /**
     * Mengaktifkan anti-aliasing maksimal untuk bentuk dan teks pada Graphics2D.
     */
    public static void applyRenderingHints(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    public static Color getCategorySurface(String kategori) {
        if (kategori == null) {
            return CAT_LAINNYA_SURFACE;
        }
        String k = kategori.trim().toLowerCase(Locale.ROOT);
        if (k.equals("elektronik")) {
            return CAT_ELEKTRONIK_SURFACE;
        }
        if (k.equals("atk")) {
            return CAT_ATK_SURFACE;
        }
        if (k.equals("makanan & minuman")) {
            return CAT_MAKANAN_SURFACE;
        }
        if (k.equals("peralatan")) {
            return CAT_PERALATAN_SURFACE;
        }
        return CAT_LAINNYA_SURFACE;
    }

    public static Color getCategoryAccent(String kategori) {
        if (kategori == null) {
            return CAT_LAINNYA_ACCENT;
        }
        String k = kategori.trim().toLowerCase(Locale.ROOT);
        if (k.equals("elektronik")) {
            return CAT_ELEKTRONIK_ACCENT;
        }
        if (k.equals("atk")) {
            return CAT_ATK_ACCENT;
        }
        if (k.equals("makanan & minuman")) {
            return CAT_MAKANAN_ACCENT;
        }
        if (k.equals("peralatan")) {
            return CAT_PERALATAN_ACCENT;
        }
        return CAT_LAINNYA_ACCENT;
    }

    public static String formatRupiah(double value) {
        DecimalFormat df = new DecimalFormat("#,##0.##", ID_SYMBOLS);
        return "Rp " + df.format(value);
    }

    public static String formatInteger(int value) {
        DecimalFormat df = new DecimalFormat("#,##0", ID_SYMBOLS);
        return df.format(value);
    }

    public static String formatPlainNumber(double value) {
        if (value == Math.rint(value)) {
            return String.format(Locale.ROOT, "%.0f", value);
        }
        return String.format(Locale.ROOT, "%.2f", value);
    }
}
