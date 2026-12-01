package com.plantcare.ui.components;

import com.plantcare.config.Theme;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import javax.swing.Icon;
import javax.swing.ImageIcon;

/**
 * Procedural vector icon generator using Java 2D graphics.
 * Guarantees crisp high-DPI icons with zero external asset dependencies.
 */
public class BotanicalIcons {

    public static Icon createLeafIcon(int size, Color color) {
        return createIcon(size, g2 -> {
            g2.setColor(color);
            Path2D path = new Path2D.Double();
            path.moveTo(size * 0.2, size * 0.8);
            path.curveTo(size * 0.1, size * 0.3, size * 0.4, size * 0.1, size * 0.8, size * 0.2);
            path.curveTo(size * 0.9, size * 0.6, size * 0.7, size * 0.9, size * 0.2, size * 0.8);
            path.closePath();
            g2.fill(path);
            g2.setColor(new Color(255, 255, 255, 160));
            g2.setStroke(new BasicStroke(1.5f));
            g2.draw(new Line2D.Double(size * 0.2, size * 0.8, size * 0.75, size * 0.25));
        });
    }

    public static Icon createSunIcon(int size, Color color) {
        return createIcon(size, g2 -> {
            g2.setColor(color);
            int center = size / 2;
            int radius = size / 4;
            g2.fillOval(center - radius, center - radius, radius * 2, radius * 2);

            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 0; i < 8; i++) {
                double angle = i * Math.PI / 4.0;
                int x1 = (int) (center + Math.cos(angle) * (radius + 2));
                int y1 = (int) (center + Math.sin(angle) * (radius + 2));
                int x2 = (int) (center + Math.cos(angle) * (radius + 6));
                int y2 = (int) (center + Math.sin(angle) * (radius + 6));
                g2.drawLine(x1, y1, x2, y2);
            }
        });
    }

    public static Icon createWaterDropIcon(int size, Color color) {
        return createIcon(size, g2 -> {
            g2.setColor(color);
            Path2D p = new Path2D.Double();
            p.moveTo(size * 0.5, size * 0.15);
            p.curveTo(size * 0.85, size * 0.6, size * 0.75, size * 0.85, size * 0.5, size * 0.85);
            p.curveTo(size * 0.25, size * 0.85, size * 0.15, size * 0.6, size * 0.5, size * 0.15);
            p.closePath();
            g2.fill(p);
        });
    }

    public static Icon createFlowerIcon(int size, Color color) {
        return createIcon(size, g2 -> {
            g2.setColor(color);
            int cx = size / 2;
            int cy = size / 2;
            int r = size / 5;
            for (int i = 0; i < 5; i++) {
                double angle = i * 2 * Math.PI / 5;
                int px = (int) (cx + Math.cos(angle) * r);
                int py = (int) (cy + Math.sin(angle) * r);
                g2.fillOval(px - r, py - r, r * 2, r * 2);
            }
            g2.setColor(Theme.FLORAL_PINK_LIGHT);
            g2.fillOval(cx - r/2, cy - r/2, r, r);
        });
    }

    public static Icon createThermometerIcon(int size, Color color) {
        return createIcon(size, g2 -> {
            g2.setColor(color);
            g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawRoundRect(size * 3 / 8, size / 6, size / 4, size / 2, size / 6, size / 6);
            g2.fillOval(size / 4, size / 2, size / 2, size / 2);
            g2.setColor(Theme.FLORAL_PINK);
            g2.fillOval(size * 3 / 8, size * 5 / 8, size / 4, size / 4);
        });
    }

    public static Icon createChartIcon(int size, Color color) {
        return createIcon(size, g2 -> {
            g2.setColor(color);
            g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            // Axis
            g2.drawLine(size / 6, size / 6, size / 6, size * 5 / 6);
            g2.drawLine(size / 6, size * 5 / 6, size * 5 / 6, size * 5 / 6);
            // Growth line
            Path2D p = new Path2D.Double();
            p.moveTo(size * 2 / 6, size * 4 / 6);
            p.lineTo(size * 3 / 6, size * 3 / 6);
            p.lineTo(size * 4 / 6, size * 4 / 6);
            p.lineTo(size * 5 / 6, size * 2 / 6);
            g2.setColor(Theme.FLORAL_PINK);
            g2.draw(p);
            g2.fillOval(size * 5 / 6 - 3, size * 2 / 6 - 3, 6, 6);
        });
    }

    public static Icon createScanIcon(int size, Color color) {
        return createIcon(size, g2 -> {
            g2.setColor(color);
            g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            // Corner brackets
            int pad = size / 6;
            int len = size / 4;
            // Top-left
            g2.drawLine(pad, pad + len, pad, pad);
            g2.drawLine(pad, pad, pad + len, pad);
            // Top-right
            g2.drawLine(size - pad - len, pad, size - pad, pad);
            g2.drawLine(size - pad, pad, size - pad, pad + len);
            // Bottom-left
            g2.drawLine(pad, size - pad - len, pad, size - pad);
            g2.drawLine(pad, size - pad, pad + len, size - pad);
            // Bottom-right
            g2.drawLine(size - pad - len, size - pad, size - pad, size - pad);
            g2.drawLine(size - pad, size - pad - len, size - pad, size - pad);

            // Center leaf / aperture
            g2.fillOval(size / 2 - 3, size / 2 - 3, 6, 6);
        });
    }

    public static Icon createHistoryIcon(int size, Color color) {
        return createIcon(size, g2 -> {
            g2.setColor(color);
            g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int pad = size / 6;
            g2.drawOval(pad, pad, size - pad * 2, size - pad * 2);
            // Clock hands
            int cx = size / 2;
            int cy = size / 2;
            g2.drawLine(cx, cy, cx, cy - size / 4);
            g2.drawLine(cx, cy, cx + size / 5, cy);
        });
    }

    public static Icon createTroubleshootIcon(int size, Color color) {
        return createIcon(size, g2 -> {
            g2.setColor(color);
            g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            // Magnifying glass
            int r = size / 3;
            g2.drawOval(size / 5, size / 5, r, r);
            g2.drawLine(size / 5 + r - 2, size / 5 + r - 2, size * 4 / 5, size * 4 / 5);
        });
    }

    public static Icon createInfoIcon(int size, Color color) {
        return createIcon(size, g2 -> {
            g2.setColor(color);
            g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawOval(size / 6, size / 6, size * 2 / 3, size * 2 / 3);
            g2.fillOval(size / 2 - 2, size / 3, 4, 4);
            g2.drawLine(size / 2, size / 2, size / 2, size * 2 / 3);
        });
    }

    public static Icon createUserIcon(int size, Color color) {
        return createIcon(size, g2 -> {
            g2.setColor(color);
            int cx = size / 2;
            // Head
            g2.fillOval(cx - size / 6, size / 6, size / 3, size / 3);
            // Shoulders
            g2.fillArc(size / 5, size / 2, size * 3 / 5, size / 2, 0, 180);
        });
    }

    public static Icon createLogoutIcon(int size, Color color) {
        return createIcon(size, g2 -> {
            g2.setColor(color);
            g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            // Door frame
            g2.drawLine(size / 2, size / 5, size / 4, size / 5);
            g2.drawLine(size / 4, size / 5, size / 4, size * 4 / 5);
            g2.drawLine(size / 4, size * 4 / 5, size / 2, size * 4 / 5);
            // Arrow out
            g2.drawLine(size * 2 / 5, size / 2, size * 4 / 5, size / 2);
            g2.drawLine(size * 3 / 5, size / 3, size * 4 / 5, size / 2);
            g2.drawLine(size * 3 / 5, size * 2 / 3, size * 4 / 5, size / 2);
        });
    }

    private interface Painter {
        void paint(Graphics2D g2);
    }

    private static Icon createIcon(int size, Painter painter) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        painter.paint(g2);
        g2.dispose();
        return new ImageIcon(image);
    }
}
