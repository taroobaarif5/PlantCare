package com.plantcare.ui.components;

import com.plantcare.config.Theme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/**
 * BotanicalCard is a cute, modern rounded card container
 * with soft botanical backgrounds and subtle borders.
 */
public class BotanicalCard extends JPanel {

    private int cornerRadius = 18;
    private Color cardBackground = Theme.WARM_IVORY_CARD;
    private Color borderColor = Theme.CARD_BORDER;
    private boolean drawBorder = true;

    public BotanicalCard() {
        this(new BorderLayout());
    }

    public BotanicalCard(LayoutManager layout) {
        super(layout);
        setOpaque(false);
        setBorder(new EmptyBorder(16, 18, 16, 18));
    }

    public BotanicalCard(LayoutManager layout, Color backgroundColor) {
        this(layout);
        this.cardBackground = backgroundColor;
    }

    public void setCornerRadius(int radius) {
        this.cornerRadius = radius;
        repaint();
    }

    public void setCardBackground(Color color) {
        this.cardBackground = color;
        repaint();
    }

    public void setBorderColor(Color color) {
        this.borderColor = color;
        repaint();
    }

    public void setDrawBorder(boolean draw) {
        this.drawBorder = draw;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();

        // Card background fill
        g2.setColor(cardBackground);
        g2.fillRoundRect(0, 0, width - 1, height - 1, cornerRadius, cornerRadius);

        // Subtle botanical outline
        if (drawBorder) {
            g2.setColor(borderColor);
            g2.drawRoundRect(0, 0, width - 1, height - 1, cornerRadius, cornerRadius);
        }

        g2.dispose();
        super.paintComponent(g);
    }
}
