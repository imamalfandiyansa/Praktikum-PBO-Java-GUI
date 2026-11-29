package com.inventory.ui.components;

import com.inventory.ui.theme.AppTheme;

import java.awt.BasicStroke;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;

/**
 * Kolom pencarian modern terskala dengan ikon kaca pembesar vektor di kiri dan tombol clear cepat di kanan.
 */
public class SearchField extends SoftTextField {

    private boolean clearHovered;

    public SearchField(String placeholder) {
        super(placeholder);
        setBaseHorizontalPadding(42, 38);

        MouseAdapter clearHandler = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                boolean over = isOverClearButton(e.getPoint());
                if (over != clearHovered) {
                    clearHovered = over;
                    setCursor(over
                            ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                            : Cursor.getPredefinedCursor(Cursor.TEXT_CURSOR));
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (clearHovered) {
                    clearHovered = false;
                    setCursor(Cursor.getPredefinedCursor(Cursor.TEXT_CURSOR));
                    repaint();
                }
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (isOverClearButton(e.getPoint())) {
                    setText("");
                    requestFocusInWindow();
                }
            }
        };
        addMouseMotionListener(clearHandler);
        addMouseListener(clearHandler);
    }

    private Rectangle getClearButtonBounds() {
        int size = AppTheme.s(22);
        int x = getWidth() - size - AppTheme.s(10);
        int y = (getHeight() - size) / 2;
        return new Rectangle(x, y, size, size);
    }

    private boolean isOverClearButton(Point p) {
        return !getText().isEmpty() && getClearButtonBounds().contains(p);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        try {
            AppTheme.applyRenderingHints(g2);

            // Ikon kaca pembesar vektor terskala di kiri
            double cy = getHeight() / 2.0;
            double lensD = AppTheme.sf(12.0f);
            double lensX = AppTheme.sf(15.0f);
            double lensY = cy - (lensD / 2.0) - AppTheme.sf(1.2f);
            g2.setColor(isFieldFocused() ? AppTheme.PRIMARY_BG : AppTheme.TEXT_MUTED);
            g2.setStroke(new BasicStroke(Math.max(1.5f, AppTheme.sf(1.8f)),
                    BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(new Ellipse2D.Double(lensX, lensY, lensD, lensD));
            g2.draw(new Line2D.Double(
                    lensX + lensD * 0.85, lensY + lensD * 0.85,
                    lensX + lensD * 1.22, lensY + lensD * 1.22
            ));

            // Tombol clear (x) vektor jika teks tidak kosong
            if (!getText().isEmpty()) {
                Rectangle b = getClearButtonBounds();
                if (clearHovered) {
                    g2.setColor(AppTheme.PILL_INACTIVE_BG);
                    g2.fill(new Ellipse2D.Double(b.x, b.y, b.width, b.height));
                }
                g2.setColor(clearHovered ? AppTheme.TEXT_PRIMARY : AppTheme.TEXT_MUTED);
                g2.setStroke(new BasicStroke(Math.max(1.4f, AppTheme.sf(1.6f)),
                        BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                double pad = b.width * 0.30;
                g2.draw(new Line2D.Double(b.x + pad, b.y + pad, b.x + b.width - pad, b.y + b.height - pad));
                g2.draw(new Line2D.Double(b.x + b.width - pad, b.y + pad, b.x + pad, b.y + b.height - pad));
            }
        } finally {
            g2.dispose();
        }
    }
}
