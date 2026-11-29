package com.inventory.ui.components;

import com.inventory.ui.theme.AppTheme;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.geom.RoundRectangle2D;

/**
 * Panel kartu modern dengan sudut membulat (radius basis 16px terskala) dan border hairline 1px anti-aliased.
 */
public class RoundedPanel extends JPanel {

    private int baseRadius;
    private Color fillColor;
    private Color borderColor;

    public RoundedPanel() {
        this(AppTheme.BASE_RADIUS_CARD, AppTheme.BG_CARD, AppTheme.BORDER_HAIRLINE);
    }

    public RoundedPanel(LayoutManager layout) {
        this(AppTheme.BASE_RADIUS_CARD, AppTheme.BG_CARD, AppTheme.BORDER_HAIRLINE);
        setLayout(layout);
    }

    public RoundedPanel(int baseRadius, Color fillColor, Color borderColor) {
        this.baseRadius = baseRadius;
        this.fillColor = fillColor;
        this.borderColor = borderColor;
        setOpaque(false);
    }

    public void setFillColor(Color fillColor) {
        this.fillColor = fillColor;
        repaint();
    }

    public void setBorderColor(Color borderColor) {
        this.borderColor = borderColor;
        repaint();
    }

    public void setBaseRadius(int baseRadius) {
        this.baseRadius = baseRadius;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            AppTheme.applyRenderingHints(g2);
            double arc = AppTheme.s(baseRadius) * 2.0;
            double w = getWidth();
            double h = getHeight();
            float strokeW = Math.max(1.0f, AppTheme.sf(1.0f));
            double inset = strokeW / 2.0;

            if (fillColor != null) {
                g2.setColor(fillColor);
                g2.fill(new RoundRectangle2D.Double(inset, inset, w - strokeW, h - strokeW, arc, arc));
            }
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(strokeW));
                g2.draw(new RoundRectangle2D.Double(inset, inset, w - strokeW - 0.5, h - strokeW - 0.5, arc, arc));
            }
        } finally {
            g2.dispose();
        }
        super.paintComponent(g);
    }
}
