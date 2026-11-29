package com.inventory.ui.theme;

import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Factory ikon vektor Pure JDK berbasis Graphics2D anti-aliased dengan ukuran & ketebalan stroke terskala otomatis.
 */
public final class VectorIcons {

    private VectorIcons() {
    }

    @FunctionalInterface
    private interface VectorPainter {
        void paint(Graphics2D g2, int size);
    }

    private static Icon create(int baseSize, VectorPainter painter) {
        int scaledSize = AppTheme.s(baseSize);
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                try {
                    AppTheme.applyRenderingHints(g2);
                    g2.translate(x, y);
                    painter.paint(g2, scaledSize);
                } finally {
                    g2.dispose();
                }
            }

            @Override
            public int getIconWidth() {
                return scaledSize;
            }

            @Override
            public int getIconHeight() {
                return scaledSize;
            }
        };
    }

    private static BasicStroke scaledStroke(float baseWidth) {
        return new BasicStroke(Math.max(1.3f, AppTheme.sf(baseWidth)), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
    }

    /**
     * Logo kotak kubus isometrik untuk header sidebar Mini Inventory.
     */
    public static Icon cubeLogo(int baseSize, Color accentColor) {
        return create(baseSize, (g2, s) -> {
            double pad = s * 0.08;
            double box = s - pad * 2;
            g2.setColor(new Color(242, 218, 145, 35));
            g2.fill(new RoundRectangle2D.Double(pad, pad, box, box, s * 0.28, s * 0.28));

            g2.setColor(accentColor);
            g2.setStroke(new BasicStroke(Math.max(AppTheme.sf(1.8f), s * 0.065f),
                    BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            double cx = s * 0.5;
            double topY = s * 0.22;
            double midY = s * 0.50;
            double botY = s * 0.79;
            double leftX = s * 0.25;
            double rightX = s * 0.75;
            double upperSideY = s * 0.36;
            double lowerSideY = s * 0.65;

            Path2D hex = new Path2D.Double();
            hex.moveTo(cx, topY);
            hex.lineTo(rightX, upperSideY);
            hex.lineTo(rightX, lowerSideY);
            hex.lineTo(cx, botY);
            hex.lineTo(leftX, lowerSideY);
            hex.lineTo(leftX, upperSideY);
            hex.closePath();
            g2.draw(hex);

            g2.draw(new Line2D.Double(leftX, upperSideY, cx, midY));
            g2.draw(new Line2D.Double(rightX, upperSideY, cx, midY));
            g2.draw(new Line2D.Double(cx, midY, cx, botY));
        });
    }

    /**
     * Ikon 4 kotak grid untuk navigasi Inventaris.
     */
    public static Icon gridInventory(int baseSize, Color color) {
        return create(baseSize, (g2, s) -> {
            g2.setColor(color);
            g2.setStroke(scaledStroke(1.7f));
            double p = s * 0.14;
            double gap = s * 0.12;
            double cell = (s - p * 2 - gap) / 2.0;
            double r = s * 0.14;
            g2.draw(new RoundRectangle2D.Double(p, p, cell, cell, r, r));
            g2.draw(new RoundRectangle2D.Double(p + cell + gap, p, cell, cell, r, r));
            g2.draw(new RoundRectangle2D.Double(p, p + cell + gap, cell, cell, r, r));
            g2.draw(new RoundRectangle2D.Double(p + cell + gap, p + cell + gap, cell, cell, r, r));
        });
    }

    /**
     * Ikon pie/donut chart untuk navigasi Ringkasan Kategori.
     */
    public static Icon pieChart(int baseSize, Color color) {
        return create(baseSize, (g2, s) -> {
            g2.setColor(color);
            g2.setStroke(scaledStroke(1.7f));
            double p = s * 0.14;
            double d = s - p * 2;
            g2.draw(new Arc2D.Double(p, p, d, d, 90, 270, Arc2D.PIE));
            g2.draw(new Arc2D.Double(p + s * 0.08, p - s * 0.04, d * 0.85, d * 0.85, 0, 90, Arc2D.PIE));
        });
    }

    /**
     * Ikon segitiga peringatan untuk navigasi Stok Kritis & alert.
     */
    public static Icon alertTriangle(int baseSize, Color color) {
        return create(baseSize, (g2, s) -> {
            g2.setColor(color);
            g2.setStroke(scaledStroke(1.7f));
            Path2D tri = new Path2D.Double();
            tri.moveTo(s * 0.50, s * 0.14);
            tri.lineTo(s * 0.88, s * 0.82);
            tri.lineTo(s * 0.12, s * 0.82);
            tri.closePath();
            g2.draw(tri);

            g2.draw(new Line2D.Double(s * 0.50, s * 0.40, s * 0.50, s * 0.59));
            double dot = s * 0.10;
            g2.fill(new Ellipse2D.Double(s * 0.50 - dot / 2.0, s * 0.67, dot, dot));
        });
    }

    /**
     * Ikon tambah (+).
     */
    public static Icon plus(int baseSize, Color color) {
        return create(baseSize, (g2, s) -> {
            g2.setColor(color);
            g2.setStroke(scaledStroke(2.0f));
            double p = s * 0.22;
            g2.draw(new Line2D.Double(s * 0.5, p, s * 0.5, s - p));
            g2.draw(new Line2D.Double(p, s * 0.5, s - p, s * 0.5));
        });
    }

    /**
     * Ikon pensil untuk Edit / Restock.
     */
    public static Icon editPencil(int baseSize, Color color) {
        return create(baseSize, (g2, s) -> {
            g2.setColor(color);
            g2.setStroke(scaledStroke(1.7f));
            Path2D pen = new Path2D.Double();
            pen.moveTo(s * 0.68, s * 0.16);
            pen.lineTo(s * 0.84, s * 0.32);
            pen.lineTo(s * 0.36, s * 0.80);
            pen.lineTo(s * 0.16, s * 0.84);
            pen.lineTo(s * 0.20, s * 0.64);
            pen.closePath();
            g2.draw(pen);
            g2.draw(new Line2D.Double(s * 0.58, s * 0.26, s * 0.74, s * 0.42));
        });
    }

    /**
     * Ikon tempat sampah untuk Hapus.
     */
    public static Icon trash(int baseSize, Color color) {
        return create(baseSize, (g2, s) -> {
            g2.setColor(color);
            g2.setStroke(scaledStroke(1.7f));
            g2.draw(new Line2D.Double(s * 0.18, s * 0.28, s * 0.82, s * 0.28));
            double r = s * 0.14;
            g2.draw(new RoundRectangle2D.Double(s * 0.36, s * 0.15, s * 0.28, s * 0.13, r, r));
            Path2D body = new Path2D.Double();
            body.moveTo(s * 0.26, s * 0.28);
            body.lineTo(s * 0.31, s * 0.84);
            body.lineTo(s * 0.69, s * 0.84);
            body.lineTo(s * 0.74, s * 0.28);
            g2.draw(body);
            g2.draw(new Line2D.Double(s * 0.43, s * 0.44, s * 0.43, s * 0.69));
            g2.draw(new Line2D.Double(s * 0.57, s * 0.44, s * 0.57, s * 0.69));
        });
    }

    /**
     * Ikon simpan (diskette minimalis).
     */
    public static Icon save(int baseSize, Color color) {
        return create(baseSize, (g2, s) -> {
            g2.setColor(color);
            g2.setStroke(scaledStroke(1.7f));
            Path2D outer = new Path2D.Double();
            outer.moveTo(s * 0.18, s * 0.16);
            outer.lineTo(s * 0.70, s * 0.16);
            outer.lineTo(s * 0.84, s * 0.30);
            outer.lineTo(s * 0.84, s * 0.84);
            outer.lineTo(s * 0.18, s * 0.84);
            outer.closePath();
            g2.draw(outer);
            double r = s * 0.10;
            g2.draw(new RoundRectangle2D.Double(s * 0.32, s * 0.16, s * 0.30, s * 0.22, r, r));
            g2.draw(new RoundRectangle2D.Double(s * 0.30, s * 0.54, s * 0.40, s * 0.30, r, r));
        });
    }

    /**
     * Ikon Import CSV (panah masuk ke baki).
     */
    public static Icon importCsv(int baseSize, Color color) {
        return create(baseSize, (g2, s) -> {
            g2.setColor(color);
            g2.setStroke(scaledStroke(1.7f));
            g2.draw(new Line2D.Double(s * 0.50, s * 0.16, s * 0.50, s * 0.62));
            Path2D arrow = new Path2D.Double();
            arrow.moveTo(s * 0.34, s * 0.46);
            arrow.lineTo(s * 0.50, s * 0.63);
            arrow.lineTo(s * 0.66, s * 0.46);
            g2.draw(arrow);

            Path2D tray = new Path2D.Double();
            tray.moveTo(s * 0.18, s * 0.66);
            tray.lineTo(s * 0.18, s * 0.82);
            tray.lineTo(s * 0.82, s * 0.82);
            tray.lineTo(s * 0.82, s * 0.66);
            g2.draw(tray);
        });
    }

    /**
     * Ikon Export CSV (panah keluar dari baki).
     */
    public static Icon exportCsv(int baseSize, Color color) {
        return create(baseSize, (g2, s) -> {
            g2.setColor(color);
            g2.setStroke(scaledStroke(1.7f));
            g2.draw(new Line2D.Double(s * 0.50, s * 0.62, s * 0.50, s * 0.18));
            Path2D arrow = new Path2D.Double();
            arrow.moveTo(s * 0.34, s * 0.34);
            arrow.lineTo(s * 0.50, s * 0.17);
            arrow.lineTo(s * 0.66, s * 0.34);
            g2.draw(arrow);

            Path2D tray = new Path2D.Double();
            tray.moveTo(s * 0.18, s * 0.66);
            tray.lineTo(s * 0.18, s * 0.82);
            tray.lineTo(s * 0.82, s * 0.82);
            tray.lineTo(s * 0.82, s * 0.66);
            g2.draw(tray);
        });
    }

    /**
     * Ikon bintang 4-sisi halus untuk tombol Auto SKU.
     */
    public static Icon sparkle(int baseSize, Color color) {
        return create(baseSize, (g2, s) -> {
            g2.setColor(color);
            g2.setStroke(scaledStroke(1.6f));
            Path2D star = new Path2D.Double();
            star.moveTo(s * 0.50, s * 0.12);
            star.quadTo(s * 0.52, s * 0.48, s * 0.88, s * 0.50);
            star.quadTo(s * 0.52, s * 0.52, s * 0.50, s * 0.88);
            star.quadTo(s * 0.48, s * 0.52, s * 0.12, s * 0.50);
            star.quadTo(s * 0.48, s * 0.48, s * 0.50, s * 0.12);
            star.closePath();
            g2.draw(star);
        });
    }

    /**
     * Ikon centang dalam lingkaran untuk Empty State & konfirmasi positif.
     */
    public static Icon checkCircle(int baseSize, Color strokeColor, Color fillColor) {
        return create(baseSize, (g2, s) -> {
            double pad = s * 0.08;
            double d = s - pad * 2;
            if (fillColor != null) {
                g2.setColor(fillColor);
                g2.fill(new Ellipse2D.Double(pad, pad, d, d));
            }
            g2.setColor(strokeColor);
            g2.setStroke(new BasicStroke(Math.max(AppTheme.sf(2.0f), s * 0.065f),
                    BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(new Ellipse2D.Double(pad, pad, d, d));

            Path2D check = new Path2D.Double();
            check.moveTo(s * 0.30, s * 0.52);
            check.lineTo(s * 0.44, s * 0.66);
            check.lineTo(s * 0.72, s * 0.36);
            g2.draw(check);
        });
    }

    /**
     * Titik warna bulat untuk indikator status / legend.
     */
    public static Icon statusDot(int baseSize, Color color) {
        return create(baseSize, (g2, s) -> {
            g2.setColor(color);
            g2.fill(new Ellipse2D.Double(0, 0, s, s));
        });
    }

    /**
     * Avatar inisial bulat untuk badge identitas mahasiswa di sidebar bawah.
     */
    public static Icon avatarBadge(int baseSize, String initials, Color bgColor, Color textColor) {
        return create(baseSize, (g2, s) -> {
            g2.setColor(bgColor);
            g2.fill(new Ellipse2D.Double(0, 0, s, s));
            g2.setColor(textColor);
            g2.setFont(AppTheme.FONT_BADGE);
            FontMetrics fm = g2.getFontMetrics();
            int tw = fm.stringWidth(initials);
            int tx = (s - tw) / 2;
            int ty = (s - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(initials, tx, ty);
        });
    }
}
