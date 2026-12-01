package com.plantcare.ui.components;

import com.plantcare.config.Theme;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.Action;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.border.EmptyBorder;

/**
 * BotanicalButton is a cute, modern rounded button
 * with botanical hover transitions and high readability.
 */
public class BotanicalButton extends JButton {

    public enum Style {
        PRIMARY,   // Forest Green
        SECONDARY, // Sage Green
        ACCENT,    // Floral Pink
        OUTLINE,   // Subtle Border on Cream
        DANGER     // Muted Rose
    }

    private final Style style;
    private boolean isHovered = false;
    private boolean isPressed = false;
    private int cornerRadius = 16;

    public BotanicalButton(String text) {
        this(text, Style.PRIMARY);
    }

    public BotanicalButton(String text, Style style) {
        super(text);
        this.style = style;
        initButton();
    }

    public BotanicalButton(String text, Icon icon, Style style) {
        super(text, icon);
        this.style = style;
        initButton();
    }

    private void initButton() {
        setFont(Theme.FONT_BODY_BOLD);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(new EmptyBorder(10, 18, 10, 18));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                isHovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                isHovered = false;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                isPressed = true;
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                isPressed = false;
                repaint();
            }
        });
    }

    public void setCornerRadius(int radius) {
        this.cornerRadius = radius;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();

        Color bg;
        Color fg;
        Color border = null;

        switch (style) {
            case PRIMARY:
                bg = isPressed ? Theme.FOREST_GREEN_DARK : (isHovered ? Theme.FOREST_GREEN : Theme.FOREST_GREEN);
                fg = Color.WHITE;
                if (isHovered) bg = new Color(0x35, 0x66, 0x40);
                break;
            case SECONDARY:
                bg = isPressed ? Theme.FOREST_GREEN : (isHovered ? Theme.FOREST_GREEN : Theme.SAGE_GREEN);
                fg = Color.WHITE;
                break;
            case ACCENT:
                bg = isPressed ? Theme.FLORAL_PINK_HOVER : (isHovered ? Theme.FLORAL_PINK_HOVER : Theme.FLORAL_PINK);
                fg = Color.WHITE;
                break;
            case DANGER:
                bg = isHovered ? new Color(0xC0, 0x3E, 0x3E) : Theme.DANGER_ROSE;
                fg = Color.WHITE;
                break;
            case OUTLINE:
            default:
                bg = isHovered ? Theme.PASTEL_GREEN_BG : Theme.WARM_IVORY_CARD;
                fg = Theme.FOREST_GREEN;
                border = isHovered ? Theme.SAGE_GREEN : Theme.CARD_BORDER;
                break;
        }

        setForeground(fg);

        // Fill background
        g2.setColor(bg);
        g2.fillRoundRect(0, 0, width - 1, height - 1, cornerRadius, cornerRadius);

        // Draw outline if OUTLINE style
        if (border != null) {
            g2.setColor(border);
            g2.setStroke(new BasicStroke(1.4f));
            g2.drawRoundRect(0, 0, width - 1, height - 1, cornerRadius, cornerRadius);
        }

        g2.dispose();
        super.paintComponent(g);
    }
}
