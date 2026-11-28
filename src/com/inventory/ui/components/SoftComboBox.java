package com.inventory.ui.components;

import com.inventory.ui.theme.AppTheme;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JScrollPane;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;
import java.awt.BasicStroke;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Dropdown ComboBox custom flat/rounded dengan tinggi identik SoftTextField (s(44)), panah chevron vektor, dan popup lega.
 */
public class SoftComboBox<E> extends JComboBox<E> {

    private boolean focused;

    public SoftComboBox(E[] items) {
        super(items);
        init();
    }

    public SoftComboBox() {
        super();
        init();
    }

    private void init() {
        setOpaque(false);
        setFont(AppTheme.FONT_INPUT);
        setForeground(AppTheme.TEXT_PRIMARY);
        setBackground(AppTheme.BG_CARD);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(0, AppTheme.s(12), 0, AppTheme.s(6)));

        setUI(new SoftComboBoxUI());
        setRenderer(new SoftListCellRenderer());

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

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        int h = AppTheme.fieldHeight();
        return new Dimension(Math.max(d.width + AppTheme.s(16), AppTheme.s(140)), h);
    }

    @Override
    public Dimension getMinimumSize() {
        int h = AppTheme.fieldHeight();
        return new Dimension(AppTheme.s(100), h);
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
    }

    @Override
    protected void paintBorder(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            AppTheme.applyRenderingHints(g2);
            double arc = AppTheme.controlRadius() * 2.0;
            if (focused || isPopupVisible()) {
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

    private static class SoftComboBoxUI extends BasicComboBoxUI {

        @Override
        public Dimension getMinimumSize(JComponent c) {
            Dimension d = super.getMinimumSize(c);
            return new Dimension(Math.max(d.width, AppTheme.s(100)), AppTheme.fieldHeight());
        }

        @Override
        public Dimension getPreferredSize(JComponent c) {
            Dimension d = super.getPreferredSize(c);
            return new Dimension(Math.max(d.width, AppTheme.s(140)), AppTheme.fieldHeight());
        }

        @Override
        protected JButton createArrowButton() {
            JButton arrow = new JButton() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    try {
                        AppTheme.applyRenderingHints(g2);
                        double cx = getWidth() / 2.0;
                        double cy = getHeight() / 2.0;
                        double halfW = AppTheme.sf(5.0f);
                        double halfH = AppTheme.sf(2.5f);
                        g2.setColor(AppTheme.TEXT_SECONDARY);
                        g2.setStroke(new BasicStroke(Math.max(1.6f, AppTheme.sf(1.8f)),
                                BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        Path2D chevron = new Path2D.Double();
                        chevron.moveTo(cx - halfW, cy - halfH);
                        chevron.lineTo(cx, cy + halfH);
                        chevron.lineTo(cx + halfW, cy - halfH);
                        g2.draw(chevron);
                    } finally {
                        g2.dispose();
                    }
                }
            };
            arrow.setOpaque(false);
            arrow.setContentAreaFilled(false);
            arrow.setBorderPainted(false);
            arrow.setFocusPainted(false);
            arrow.setPreferredSize(new Dimension(AppTheme.s(34), AppTheme.fieldHeight()));
            return arrow;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
            // Tidak menggambar background biru bawaan agar tampilan rounded tetap bersih
        }

        @Override
        protected ComboPopup createPopup() {
            BasicComboPopup popup = new BasicComboPopup(comboBox) {
                @Override
                protected JScrollPane createScroller() {
                    JScrollPane scroller = super.createScroller();
                    ModernTableHelper.styleScrollPane(scroller, AppTheme.BG_CARD);
                    return scroller;
                }
            };
            popup.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(AppTheme.BORDER_INPUT, 1),
                    BorderFactory.createEmptyBorder(AppTheme.s(4), 0, AppTheme.s(4), 0)
            ));
            popup.setBackground(AppTheme.BG_CARD);
            return popup;
        }
    }

    private static class SoftListCellRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            label.setFont(AppTheme.FONT_INPUT);
            if (index == -1) {
                label.setOpaque(false);
                label.setForeground(AppTheme.TEXT_PRIMARY);
                label.setBorder(BorderFactory.createEmptyBorder(0, AppTheme.s(2), 0, AppTheme.s(4)));
                label.setPreferredSize(new Dimension(label.getPreferredSize().width, AppTheme.fieldHeight() - AppTheme.s(4)));
            } else {
                label.setOpaque(true);
                label.setBorder(BorderFactory.createEmptyBorder(AppTheme.s(8), AppTheme.s(14), AppTheme.s(8), AppTheme.s(14)));
                label.setPreferredSize(new Dimension(label.getPreferredSize().width, AppTheme.s(38)));
                label.setBackground(isSelected ? AppTheme.ROW_SELECTED : AppTheme.BG_CARD);
                label.setForeground(AppTheme.TEXT_PRIMARY);
            }
            return label;
        }
    }
}
