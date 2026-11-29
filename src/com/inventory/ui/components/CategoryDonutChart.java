package com.inventory.ui.components;

import com.inventory.ui.theme.AppTheme;

import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Widget grafik donut/ring anti-aliased terskala otomatis dengan ujung membulat (CAP_ROUND).
 */
public class CategoryDonutChart extends JComponent {

    public static class Slice {
        private final String label;
        private final double value;
        private final Color color;

        public Slice(String label, double value, Color color) {
            this.label = label;
            this.value = Math.max(0.0, value);
            this.color = color;
        }

        public String getLabel() {
            return label;
        }

        public double getValue() {
            return value;
        }

        public Color getColor() {
            return color;
        }
    }

    private List<Slice> slices = new ArrayList<>();
    private String centerMainText = "0";
    private String centerSubText = "Kategori";

    public CategoryDonutChart() {
        setOpaque(false);
        setPreferredSize(AppTheme.dim(248, 248));
        setMinimumSize(AppTheme.dim(205, 205));
    }

    public void setSlices(List<Slice> slices, String centerMainText, String centerSubText) {
        this.slices = slices != null ? new ArrayList<>(slices) : new ArrayList<>();
        this.centerMainText = centerMainText != null ? centerMainText : "";
        this.centerSubText = centerSubText != null ? centerSubText : "";
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            AppTheme.applyRenderingHints(g2);

            int size = Math.min(getWidth(), getHeight());
            float strokeWidth = Math.max(AppTheme.sf(18f), size * 0.105f);
            double margin = strokeWidth / 2.0 + AppTheme.sf(10.0f);
            double diameter = Math.max(AppTheme.sf(40.0f), size - margin * 2.0);
            double x = (getWidth() - diameter) / 2.0;
            double y = (getHeight() - diameter) / 2.0;

            double total = 0.0;
            int activeSlices = 0;
            for (Slice slice : slices) {
                if (slice.getValue() > 0) {
                    total += slice.getValue();
                    activeSlices++;
                }
            }

            // Track dasar lembut di belakang ring
            g2.setStroke(new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(AppTheme.CAT_LAINNYA_SURFACE);
            g2.draw(new Arc2D.Double(x, y, diameter, diameter, 0, 360, Arc2D.OPEN));

            if (total > 0) {
                double gapAngle = activeSlices > 1 ? 6.0 : 0.0;
                double startAngle = 90.0;

                for (Slice slice : slices) {
                    if (slice.getValue() <= 0) {
                        continue;
                    }
                    double rawSweep = (slice.getValue() / total) * 360.0;
                    double drawnSweep = activeSlices > 1
                            ? Math.max(2.0, rawSweep - gapAngle)
                            : 359.9;

                    g2.setColor(slice.getColor());
                    g2.draw(new Arc2D.Double(
                            x, y, diameter, diameter,
                            startAngle - (gapAngle / 2.0),
                            -drawnSweep,
                            Arc2D.OPEN
                    ));
                    startAngle -= rawSweep;
                }
            }

            // Teks ringkasan di tengah donut
            double centerX = getWidth() / 2.0;
            double centerY = getHeight() / 2.0;

            Font mainFont = AppTheme.font(Font.BOLD, 22f);
            g2.setFont(mainFont);
            FontMetrics fmMain = g2.getFontMetrics();
            g2.setColor(AppTheme.TEXT_PRIMARY);
            int mainW = fmMain.stringWidth(centerMainText);
            g2.drawString(centerMainText, (float) (centerX - mainW / 2.0), (float) (centerY - AppTheme.sf(2f)));

            g2.setFont(AppTheme.FONT_HELPER);
            FontMetrics fmSub = g2.getFontMetrics();
            g2.setColor(AppTheme.TEXT_SECONDARY);
            int subW = fmSub.stringWidth(centerSubText);
            g2.drawString(centerSubText, (float) (centerX - subW / 2.0), (float) (centerY + fmSub.getHeight() + AppTheme.sf(2f)));
        } finally {
            g2.dispose();
        }
    }
}
