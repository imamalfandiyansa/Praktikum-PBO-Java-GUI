package com.inventory.ui.components;

import com.inventory.ui.theme.AppTheme;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Widget bar horizontal tersegmen terskala otomatis untuk memvisualisasikan proporsi stok Aman / Menipis / Habis.
 */
public class SegmentedStockBar extends JComponent {

    private int amanCount;
    private int menipisCount;
    private int habisCount;

    public SegmentedStockBar() {
        setOpaque(false);
        setPreferredSize(AppTheme.dim(380, 58));
        setMinimumSize(AppTheme.dim(240, 58));
    }

    public void setCounts(int amanCount, int menipisCount, int habisCount) {
        this.amanCount = Math.max(0, amanCount);
        this.menipisCount = Math.max(0, menipisCount);
        this.habisCount = Math.max(0, habisCount);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            AppTheme.applyRenderingHints(g2);
            int width = getWidth();
            int barHeight = AppTheme.s(14);
            int barY = AppTheme.s(4);

            Shape trackClip = new RoundRectangle2D.Double(0, barY, width, barHeight, barHeight, barHeight);
            int total = amanCount + menipisCount + habisCount;

            if (total == 0) {
                g2.setColor(AppTheme.CAT_LAINNYA_SURFACE);
                g2.fill(trackClip);
            } else {
                Shape oldClip = g2.getClip();
                g2.clip(trackClip);

                int[] counts = {amanCount, menipisCount, habisCount};
                Color[] colors = {
                        AppTheme.STATUS_AMAN_BAR,
                        AppTheme.STATUS_MENIPIS_BAR,
                        AppTheme.STATUS_HABIS_BAR
                };

                int activeSegments = 0;
                for (int c : counts) {
                    if (c > 0) {
                        activeSegments++;
                    }
                }

                double gap = activeSegments > 1 ? AppTheme.sf(3.0f) : 0.0;
                double usableWidth = Math.max(0, width - gap * (activeSegments - 1));
                double currentX = 0.0;
                int drawn = 0;

                for (int i = 0; i < counts.length; i++) {
                    if (counts[i] <= 0) {
                        continue;
                    }
                    drawn++;
                    double segWidth;
                    if (drawn == activeSegments) {
                        segWidth = Math.max(AppTheme.sf(4.0f), width - currentX);
                    } else {
                        segWidth = Math.max(AppTheme.sf(8.0f), usableWidth * ((double) counts[i] / total));
                    }
                    g2.setColor(colors[i]);
                    g2.fill(new Rectangle2D.Double(currentX, barY, segWidth, barHeight));
                    currentX += segWidth + gap;
                }

                g2.setClip(oldClip);
            }

            // Legend ber-titik warna di bawah bar
            int legendY = barY + barHeight + AppTheme.s(24);
            int gapBetween = AppTheme.s(20);
            int cursorX = 0;
            cursorX = drawLegendItem(g2, cursorX, legendY, AppTheme.STATUS_AMAN_BAR, "Aman", amanCount);
            cursorX = drawLegendItem(g2, cursorX + gapBetween, legendY, AppTheme.STATUS_MENIPIS_BAR, "Menipis", menipisCount);
            drawLegendItem(g2, cursorX + gapBetween, legendY, AppTheme.STATUS_HABIS_BAR, "Habis", habisCount);
        } finally {
            g2.dispose();
        }
    }

    private int drawLegendItem(Graphics2D g2, int x, int baselineY, Color dotColor, String label, int count) {
        int dotSize = AppTheme.s(9);
        g2.setColor(dotColor);
        g2.fill(new Ellipse2D.Double(x, baselineY - dotSize, dotSize, dotSize));

        int textX = x + dotSize + AppTheme.s(7);
        g2.setFont(AppTheme.FONT_HELPER);
        g2.setColor(AppTheme.TEXT_SECONDARY);
        String prefix = label + " ";
        g2.drawString(prefix, textX, baselineY);
        FontMetrics fmRegular = g2.getFontMetrics();
        int countX = textX + fmRegular.stringWidth(prefix);

        g2.setFont(AppTheme.FONT_HELPER_BOLD);
        g2.setColor(AppTheme.TEXT_PRIMARY);
        String countStr = "(" + count + ")";
        g2.drawString(countStr, countX, baselineY);
        FontMetrics fmBold = g2.getFontMetrics();
        return countX + fmBold.stringWidth(countStr);
    }
}
