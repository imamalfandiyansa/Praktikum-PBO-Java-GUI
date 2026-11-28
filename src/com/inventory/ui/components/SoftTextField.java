package com.inventory.ui.components;

import com.inventory.ui.theme.AppTheme;

import javax.swing.BorderFactory;
import javax.swing.JTextField;
import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Input teks rounded modern terskala otomatis (tinggi s(44)), dengan placeholder lembut dan focus ring tipis.
 */
public class SoftTextField extends JTextField {

    private String placeholder = "";
    private boolean focused;
    private int baseLeftPadding = 14;
    private int baseRightPadding = 14;

    public SoftTextField() {
        this("");
    }

    public SoftTextField(String placeholder) {
        this.placeholder = placeholder != null ? placeholder : "";
        setOpaque(false);
        setFont(AppTheme.FONT_INPUT);
        setForeground(AppTheme.TEXT_PRIMARY);
        setCaretColor(AppTheme.PRIMARY_BG);
        setSelectionColor(AppTheme.ROW_SELECTED);
        setSelectedTextColor(AppTheme.TEXT_PRIMARY);
        updatePaddingBorder();

        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                focused = true;
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                focused = false;
                repaint();
            }
        });
    }

    public void setPlaceholder(String placeholder) {
        this.placeholder = placeholder != null ? placeholder : "";
        repaint();
    }

    public String getPlaceholder() {
        return placeholder;
    }

    protected boolean isFieldFocused() {
        return focused;
    }

    protected void setBaseHorizontalPadding(int baseLeft, int baseRight) {
        this.baseLeftPadding = baseLeft;
        this.baseRightPadding = baseRight;
        updatePaddingBorder();
    }

    private void updatePaddingBorder() {
        setBorder(BorderFactory.createEmptyBorder(0, AppTheme.s(baseLeftPadding), 0, AppTheme.s(baseRightPadding)));
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        int h = AppTheme.fieldHeight();
        return new Dimension(Math.max(d.width, AppTheme.s(120)), h);
    }

    @Override
    public Dimension getMinimumSize() {
        int h = AppTheme.fieldHeight();
        return new Dimension(AppTheme.s(80), h);
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, AppTheme.fieldHeight());
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            AppTheme.applyRenderingHints(g2);
            double arc = AppTheme.controlRadius() * 2.0;
            g2.setColor(isEnabled() ? AppTheme.BG_CARD : AppTheme.BG_SURFACE_SUBTLE);
            g2.fill(new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1.0, getHeight() - 1.0, arc, arc));
        } finally {
            g2.dispose();
        }

        super.paintComponent(g);

        if (getText().isEmpty() && !placeholder.isEmpty()) {
            Graphics2D g2p = (Graphics2D) g.create();
            try {
                AppTheme.applyRenderingHints(g2p);
                g2p.setFont(getFont());
                g2p.setColor(AppTheme.TEXT_MUTED);
                FontMetrics fm = g2p.getFontMetrics();
                Insets insets = getInsets();
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2p.drawString(placeholder, insets.left, y);
            } finally {
                g2p.dispose();
            }
        }
    }

    @Override
    protected void paintBorder(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            AppTheme.applyRenderingHints(g2);
            double arc = AppTheme.controlRadius() * 2.0;
            if (focused) {
                float strokeW = Math.max(1.5f, AppTheme.sf(1.6f));
                double inset = strokeW / 2.0;
                g2.setColor(AppTheme.PRIMARY_BG);
                g2.setStroke(new BasicStroke(strokeW));
                g2.draw(new RoundRectangle2D.Double(inset, inset, getWidth() - strokeW, getHeight() - strokeW, arc, arc));
            } else {
                float strokeW = Math.max(1.0f, AppTheme.sf(1.0f));
                double inset = strokeW / 2.0;
                g2.setColor(AppTheme.BORDER_INPUT);
                g2.setStroke(new BasicStroke(strokeW));
                g2.draw(new RoundRectangle2D.Double(inset, inset, getWidth() - strokeW - 0.5, getHeight() - strokeW - 0.5, arc, arc));
            }
        } finally {
            g2.dispose();
        }
    }
}
