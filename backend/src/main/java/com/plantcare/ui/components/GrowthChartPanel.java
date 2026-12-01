package com.plantcare.ui.components;

import com.plantcare.config.Theme;
import com.plantcare.model.GrowthRecord;
import java.awt.*;
import java.awt.geom.*;
import java.text.SimpleDateFormat;
import java.util.List;
import javax.swing.JPanel;

/**
 * GrowthChartPanel renders an interactive graphical curve/line chart
 * plotting actual saved height measurements over time.
 * Never fabricates or generates random data.
 */
public class GrowthChartPanel extends JPanel {

    private List<GrowthRecord> records;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd");

    public GrowthChartPanel() {
        setOpaque(false);
        setPreferredSize(new Dimension(500, 260));
    }

    public void setRecords(List<GrowthRecord> records) {
        this.records = records;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();

        // Background card outline
        g2.setColor(Theme.WARM_IVORY_CARD);
        g2.fillRoundRect(0, 0, width - 1, height - 1, 16, 16);
        g2.setColor(Theme.CARD_BORDER);
        g2.drawRoundRect(0, 0, width - 1, height - 1, 16, 16);

        // Empty state check
        if (records == null || records.isEmpty()) {
            g2.setColor(Theme.TEXT_MUTED);
            g2.setFont(Theme.FONT_BODY);
            String msg = "🌱 No growth measurements recorded yet.";
            String sub = "Log your plant's current height in cm to plot its true growth curve.";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(msg, (width - fm.stringWidth(msg)) / 2, height / 2 - 10);
            g2.setFont(Theme.FONT_SMALL);
            fm = g2.getFontMetrics();
            g2.drawString(sub, (width - fm.stringWidth(sub)) / 2, height / 2 + 15);
            g2.dispose();
            return;
        }

        // Padding around graph
        int padLeft = 60;
        int padRight = 40;
        int padTop = 35;
        int padBottom = 45;

        int plotW = width - padLeft - padRight;
        int plotH = height - padTop - padBottom;

        if (plotW <= 20 || plotH <= 20) {
            g2.dispose();
            return;
        }

        // Determine min and max height
        double minH = Double.MAX_VALUE;
        double maxH = Double.MIN_VALUE;
        for (GrowthRecord r : records) {
            if (r.getHeightCm() < minH) minH = r.getHeightCm();
            if (r.getHeightCm() > maxH) maxH = r.getHeightCm();
        }

        if (minH == maxH) {
            minH = Math.max(0, minH - 5);
            maxH = maxH + 5;
        } else {
            minH = Math.max(0, minH - 2);
            maxH = maxH + 2;
        }

        // Draw horizontal grid lines and Y-axis labels
        g2.setColor(new Color(230, 237, 230));
        g2.setStroke(new BasicStroke(1.0f));
        g2.setFont(Theme.FONT_SMALL);
        FontMetrics fm = g2.getFontMetrics();

        int ySteps = 4;
        for (int i = 0; i <= ySteps; i++) {
            int y = padTop + (int) (plotH * (1.0 - (double) i / ySteps));
            g2.drawLine(padLeft, y, width - padRight, y);

            double val = minH + (maxH - minH) * ((double) i / ySteps);
            String label = String.format("%.1f cm", val);
            g2.setColor(Theme.TEXT_MUTED);
            g2.drawString(label, padLeft - fm.stringWidth(label) - 8, y + 4);
            g2.setColor(new Color(230, 237, 230));
        }

        // Calculate points coordinates
        int count = records.size();
        Point2D.Double[] pts = new Point2D.Double[count];

        for (int i = 0; i < count; i++) {
            GrowthRecord r = records.get(i);
            double x = count == 1 ? padLeft + plotW / 2.0 : padLeft + (double) i / (count - 1) * plotW;
            double normY = (r.getHeightCm() - minH) / (maxH - minH);
            double y = padTop + plotH * (1.0 - normY);
            pts[i] = new Point2D.Double(x, y);
        }

        // Fill area under curve
        if (count > 1) {
            Path2D area = new Path2D.Double();
            area.moveTo(pts[0].x, padTop + plotH);
            for (Point2D.Double pt : pts) {
                area.lineTo(pt.x, pt.y);
            }
            area.lineTo(pts[count - 1].x, padTop + plotH);
            area.closePath();

            GradientPaint gradient = new GradientPaint(
                0, padTop, new Color(0x6B, 0x8F, 0x71, 90),
                0, padTop + plotH, new Color(0xE8, 0xF1, 0xE7, 20)
            );
            g2.setPaint(gradient);
            g2.fill(area);
        }

        // Draw curve / line
        g2.setColor(Theme.FOREST_GREEN);
        g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D line = new Path2D.Double();
        line.moveTo(pts[0].x, pts[0].y);
        for (int i = 1; i < count; i++) {
            line.lineTo(pts[i].x, pts[i].y);
        }
        g2.draw(line);

        // Draw points, dates, and value tags
        for (int i = 0; i < count; i++) {
            GrowthRecord r = records.get(i);
            Point2D.Double pt = pts[i];

            // Point circle
            g2.setColor(Theme.FLORAL_PINK);
            g2.fill(new Ellipse2D.Double(pt.x - 5, pt.y - 5, 10, 10));
            g2.setColor(Color.WHITE);
            g2.fill(new Ellipse2D.Double(pt.x - 2, pt.y - 2, 4, 4));

            // Value badge above point
            String valStr = String.format("%.1f cm", r.getHeightCm());
            g2.setFont(Theme.FONT_SMALL_BOLD);
            g2.setColor(Theme.FOREST_GREEN);
            FontMetrics vfm = g2.getFontMetrics();
            g2.drawString(valStr, (int) pt.x - vfm.stringWidth(valStr) / 2, (int) pt.y - 8);

            // Date below X-axis
            String dateStr = r.getRecordedAt() != null ? dateFormat.format(r.getRecordedAt()) : "Day " + (i + 1);
            g2.setFont(Theme.FONT_SMALL);
            g2.setColor(Theme.TEXT_MUTED);
            FontMetrics dfm = g2.getFontMetrics();
            g2.drawString(dateStr, (int) pt.x - dfm.stringWidth(dateStr) / 2, padTop + plotH + 20);
        }

        // Title and summary stats in header
        g2.setFont(Theme.FONT_BODY_BOLD);
        g2.setColor(Theme.FOREST_GREEN);
        g2.drawString("📈 Growth Trend Over Time", padLeft, 22);

        GrowthRecord latest = records.get(count - 1);
        GrowthRecord first = records.get(0);
        double diff = latest.getHeightCm() - first.getHeightCm();
        String summary = String.format("Current: %.1f cm  |  Net: %+.1f cm  |  Entries: %d", latest.getHeightCm(), diff, count);
        g2.setFont(Theme.FONT_SMALL_BOLD);
        g2.setColor(Theme.TEXT_MUTED);
        FontMetrics sfm = g2.getFontMetrics();
        g2.drawString(summary, width - padRight - sfm.stringWidth(summary), 22);

        g2.dispose();
    }
}
