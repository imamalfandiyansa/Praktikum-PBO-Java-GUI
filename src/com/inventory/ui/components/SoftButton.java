package com.inventory.ui.components;

import com.inventory.ui.theme.AppTheme;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.SwingConstants;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Tombol custom flat/rounded Pure JDK terskala otomatis dengan berbagai varian visual dan state hover/pressed halus.
 */
public class SoftButton extends JButton {

    public enum Variant {
        PRIMARY,
        SECONDARY,
        SOFT_DANGER,
        SOLID_DANGER,
        PILL_TAB,
        SIDEBAR_NAV,
        SIDEBAR_ACTION
    }

    private final Variant variant;
    private boolean activeState;
    private Icon defaultIcon;
    private Icon activeIcon;
    private int badgeCount;
    private int customBaseHeight = -1;

    public SoftButton(String text, Variant variant) {
        this(text, variant, null, null);
    }

    public SoftButton(String text, Variant variant, Icon icon) {
        this(text, variant, icon, icon);
    }

    public SoftButton(String text, Variant variant, Icon defaultIcon, Icon activeIcon) {
        super(text);
        this.variant = variant;
        this.defaultIcon = defaultIcon;
        this.activeIcon = activeIcon != null ? activeIcon : defaultIcon;

        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setRolloverEnabled(true);
        setIconTextGap(AppTheme.s(8));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        applyVariantDefaults();
    }

    public void setBaseHeight(int baseHeight) {
        this.customBaseHeight = baseHeight;
        revalidate();
        repaint();
    }

    private void applyVariantDefaults() {
        switch (variant) {
            case PRIMARY:
            case SOLID_DANGER:
                setFont(AppTheme.FONT_BODY_BOLD);
                setBorder(BorderFactory.createEmptyBorder(0, AppTheme.s(18), 0, AppTheme.s(18)));
                break;
            case SECONDARY:
            case SOFT_DANGER:
                setFont(AppTheme.FONT_BODY_BOLD);
                setBorder(BorderFactory.createEmptyBorder(0, AppTheme.s(16), 0, AppTheme.s(16)));
                break;
            case PILL_TAB:
                setFont(AppTheme.FONT_BADGE);
                setBorder(BorderFactory.createEmptyBorder(0, AppTheme.s(16), 0, AppTheme.s(16)));
                break;
            case SIDEBAR_NAV:
            case SIDEBAR_ACTION:
                setHorizontalAlignment(SwingConstants.LEFT);
                setIconTextGap(AppTheme.s(12));
                setFont(AppTheme.FONT_SIDEBAR_ITEM);
                setBorder(BorderFactory.createEmptyBorder(0, AppTheme.s(16), 0, AppTheme.s(14)));
                break;
            default:
                break;
        }
        syncForegroundAndIcon();
    }

    public void setActiveState(boolean active) {
        this.activeState = active;
        if (variant == Variant.SIDEBAR_NAV) {
            setFont(active ? AppTheme.FONT_SIDEBAR_ITEM_ACTIVE : AppTheme.FONT_SIDEBAR_ITEM);
        }
        syncForegroundAndIcon();
        repaint();
    }

    public boolean isActiveState() {
        return activeState;
    }

    public void setBadgeCount(int count) {
        this.badgeCount = Math.max(0, count);
        repaint();
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        setCursor(enabled
                ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                : Cursor.getDefaultCursor());
        syncForegroundAndIcon();
        repaint();
    }

    private void syncForegroundAndIcon() {
        if (!isEnabled()) {
            setForeground(AppTheme.TEXT_MUTED);
            setIcon(defaultIcon);
            return;
        }
        switch (variant) {
            case PRIMARY:
            case SOLID_DANGER:
                setForeground(AppTheme.PRIMARY_TEXT);
                setIcon(defaultIcon);
                break;
            case SECONDARY:
                setForeground(AppTheme.SECONDARY_TEXT);
                setIcon(defaultIcon);
                break;
            case SOFT_DANGER:
                setForeground(AppTheme.DANGER_SOFT_TEXT);
                setIcon(defaultIcon);
                break;
            case PILL_TAB:
                setForeground(activeState ? AppTheme.PRIMARY_TEXT : AppTheme.TEXT_SECONDARY);
                setIcon(activeState ? activeIcon : defaultIcon);
                break;
            case SIDEBAR_NAV:
                setForeground(activeState ? AppTheme.SIDEBAR_ACTIVE_TEXT : AppTheme.SIDEBAR_TEXT_INACTIVE);
                setIcon(activeState ? activeIcon : defaultIcon);
                break;
            case SIDEBAR_ACTION:
                setForeground(AppTheme.SIDEBAR_TEXT_INACTIVE);
                setIcon(defaultIcon);
                break;
            default:
                break;
        }
    }

    private int resolveScaledHeight() {
        if (customBaseHeight > 0) {
            return AppTheme.s(customBaseHeight);
        }
        switch (variant) {
            case PILL_TAB:
                return AppTheme.s(38);
            case SIDEBAR_NAV:
                return AppTheme.s(44);
            case SIDEBAR_ACTION:
                return AppTheme.s(40);
            default:
                return AppTheme.buttonHeight();
        }
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension base = super.getPreferredSize();
        int targetHeight = resolveScaledHeight();
        return new Dimension(base.width, Math.max(base.height, targetHeight));
    }

    @Override
    public Dimension getMinimumSize() {
        Dimension pref = getPreferredSize();
        return new Dimension(pref.width, resolveScaledHeight());
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            AppTheme.applyRenderingHints(g2);
            int w = getWidth();
            int h = getHeight();
            double arc = resolveCornerArc(h);
            float strokeW = Math.max(1.0f, AppTheme.sf(1.0f));
            double inset = strokeW / 2.0;

            Color bg = resolveBackgroundColor();
            Color border = resolveBorderColor();

            if (bg != null) {
                g2.setColor(bg);
                g2.fill(new RoundRectangle2D.Double(inset, inset, w - strokeW, h - strokeW, arc, arc));
            }
            if (border != null) {
                g2.setColor(border);
                g2.setStroke(new BasicStroke(strokeW));
                g2.draw(new RoundRectangle2D.Double(inset, inset, w - strokeW - 0.5, h - strokeW - 0.5, arc, arc));
            }

            // Badge angka stok kritis di kanan item sidebar
            if (variant == Variant.SIDEBAR_NAV && badgeCount > 0) {
                String badgeText = badgeCount > 99 ? "99+" : String.valueOf(badgeCount);
                g2.setFont(AppTheme.FONT_HELPER_BOLD);
                FontMetrics fm = g2.getFontMetrics();
                int bw = Math.max(AppTheme.s(26), fm.stringWidth(badgeText) + AppTheme.s(14));
                int bh = AppTheme.s(24);
                int bx = w - bw - AppTheme.s(12);
                int by = (h - bh) / 2;

                g2.setColor(activeState ? AppTheme.SIDEBAR_ACTIVE_TEXT : AppTheme.STATUS_HABIS_BAR);
                g2.fill(new RoundRectangle2D.Double(bx, by, bw, bh, bh, bh));

                g2.setColor(activeState ? AppTheme.SIDEBAR_ACTIVE_BG : Color.WHITE);
                int tx = bx + (bw - fm.stringWidth(badgeText)) / 2;
                int ty = by + (bh - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(badgeText, tx, ty);
            }
        } finally {
            g2.dispose();
        }
        super.paintComponent(g);
    }

    private double resolveCornerArc(int height) {
        if (variant == Variant.PILL_TAB || variant == Variant.SIDEBAR_NAV) {
            return height;
        }
        return AppTheme.controlRadius() * 2.0;
    }

    private Color resolveBackgroundColor() {
        boolean hovered = getModel().isRollover();
        boolean pressed = getModel().isPressed();

        if (!isEnabled()) {
            if (variant == Variant.SIDEBAR_NAV || variant == Variant.SIDEBAR_ACTION) {
                return null;
            }
            return AppTheme.BG_SURFACE_SUBTLE;
        }

        switch (variant) {
            case PRIMARY:
                if (pressed) {
                    return AppTheme.PRIMARY_PRESSED;
                }
                return hovered ? AppTheme.PRIMARY_HOVER : AppTheme.PRIMARY_BG;
            case SOLID_DANGER:
                return (pressed || hovered) ? AppTheme.DANGER_SOLID_HOVER : AppTheme.DANGER_SOLID;
            case SECONDARY:
                if (pressed) {
                    return AppTheme.SECONDARY_PRESSED;
                }
                return hovered ? AppTheme.SECONDARY_HOVER : AppTheme.SECONDARY_BG;
            case SOFT_DANGER:
                return (pressed || hovered) ? AppTheme.DANGER_SOFT_HOVER : AppTheme.DANGER_SOFT_BG;
            case PILL_TAB:
                if (activeState) {
                    return hovered ? AppTheme.PRIMARY_HOVER : AppTheme.PRIMARY_BG;
                }
                return hovered ? AppTheme.PILL_INACTIVE_HOVER : AppTheme.PILL_INACTIVE_BG;
            case SIDEBAR_NAV:
                if (activeState) {
                    return AppTheme.SIDEBAR_ACTIVE_BG;
                }
                return hovered ? AppTheme.SIDEBAR_HOVER_BG : null;
            case SIDEBAR_ACTION:
                return hovered ? AppTheme.SIDEBAR_HOVER_BG : null;
            default:
                return null;
        }
    }

    private Color resolveBorderColor() {
        if (!isEnabled()) {
            if (variant == Variant.SECONDARY || variant == Variant.SOFT_DANGER) {
                return AppTheme.BORDER_HAIRLINE;
            }
            return null;
        }
        switch (variant) {
            case SECONDARY:
                return AppTheme.BORDER_INPUT;
            case SOFT_DANGER:
                return AppTheme.DANGER_SOFT_BORDER;
            default:
                return null;
        }
    }
}
