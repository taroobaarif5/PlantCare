package com.plantcare.ui.components;

import com.plantcare.config.Theme;
import com.plantcare.model.PlantProfile;
import java.awt.*;
import java.awt.geom.Arc2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * CareGaugePanel renders an attractive, readable botanical care dashboard
 * with visual gauges for Sunlight, Watering, Soil, Temperature, and Humidity.
 */
public class CareGaugePanel extends JPanel {

    private PlantProfile currentProfile;
    private final JPanel cardsGrid;
    private final JLabel headerTitle;
    private final JLabel headerSubtitle;

    public CareGaugePanel() {
        setLayout(new BorderLayout(0, 12));
        setOpaque(false);

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout(8, 4));
        headerPanel.setOpaque(false);

        headerTitle = new JLabel("🌿 Botanical Care Requirements Dashboard");
        headerTitle.setFont(Theme.FONT_SUBTITLE);
        headerTitle.setForeground(Theme.FOREST_GREEN);

        headerSubtitle = new JLabel("Species-specific optimal environmental conditions and watering schedule");
        headerSubtitle.setFont(Theme.FONT_SMALL);
        headerSubtitle.setForeground(Theme.TEXT_MUTED);

        headerPanel.add(headerTitle, BorderLayout.NORTH);
        headerPanel.add(headerSubtitle, BorderLayout.SOUTH);
        add(headerPanel, BorderLayout.NORTH);

        // Cards container (2 rows of clean metric cards)
        cardsGrid = new JPanel(new GridLayout(2, 3, 12, 12));
        cardsGrid.setOpaque(false);
        add(cardsGrid, BorderLayout.CENTER);

        // Ethical botanical disclaimer banner
        BotanicalCard disclaimerCard = new BotanicalCard(new BorderLayout(), Theme.PASTEL_GREEN_BG);
        disclaimerCard.setBorder(new EmptyBorder(8, 12, 8, 12));
        disclaimerCard.setBorderColor(Theme.SAGE_GREEN_LIGHT);

        JLabel disclaimerText = new JLabel(
            "<html><b>Species Reference Profile:</b> The indicators above show established horticultural requirements for this species. Camera images cannot measure soil moisture or room temperature. Always check your actual soil before watering.</html>"
        );
        disclaimerText.setFont(Theme.FONT_SMALL);
        disclaimerText.setForeground(Theme.FOREST_GREEN);
        disclaimerCard.add(disclaimerText, BorderLayout.CENTER);

        add(disclaimerCard, BorderLayout.SOUTH);
    }

    public void setPlantProfile(PlantProfile profile) {
        this.currentProfile = profile;
        cardsGrid.removeAll();

        if (profile == null) {
            headerTitle.setText("🌿 Botanical Care Requirements Dashboard");
            headerSubtitle.setText("Select a plant or analyze an image to view species care requirements.");
            BotanicalCard emptyCard = new BotanicalCard(new BorderLayout(), Theme.WARM_IVORY_CARD);
            JLabel emptyLabel = new JLabel("No plant selected. Please choose a plant species above.", JLabel.CENTER);
            emptyLabel.setFont(Theme.FONT_BODY);
            emptyLabel.setForeground(Theme.TEXT_MUTED);
            emptyCard.add(emptyLabel, BorderLayout.CENTER);
            cardsGrid.setLayout(new BorderLayout());
            cardsGrid.add(emptyCard, BorderLayout.CENTER);
            revalidate();
            repaint();
            return;
        }

        cardsGrid.setLayout(new GridLayout(2, 3, 12, 12));
        headerTitle.setText("🌿 Care Profile: " + profile.getCommonName() + " (" + profile.getScientificName() + ")");
        headerSubtitle.setText("Category: " + profile.getCategory() + "  |  Difficulty: " + profile.getCareDifficulty());

        // 1. Sunlight Card
        cardsGrid.add(createSunlightCard(profile));

        // 2. Watering Card
        cardsGrid.add(createWateringCard(profile));

        // 3. Soil Moisture & Drainage Card
        cardsGrid.add(createSoilCard(profile));

        // 4. Temperature Card
        cardsGrid.add(createTempCard(profile));

        // 5. Ambient Humidity Card
        cardsGrid.add(createHumidityCard(profile));

        // 6. Care Difficulty & Summary Card
        cardsGrid.add(createSummaryCard(profile));

        revalidate();
        repaint();
    }

    private JPanel createSunlightCard(PlantProfile p) {
        BotanicalCard card = new BotanicalCard(new BorderLayout(6, 6));
        card.setBorder(new EmptyBorder(12, 14, 12, 14));

        JLabel title = new JLabel("Sunlight Need", BotanicalIcons.createSunIcon(18, Theme.WARNING_AMBER), JLabel.LEFT);
        title.setFont(Theme.FONT_BODY_BOLD);
        title.setForeground(Theme.FOREST_GREEN);

        JPanel centerPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();

                // Draw sunlight hours bar (0 to 12 hours)
                int barY = h / 2 - 6;
                int barH = 12;
                g2.setColor(Theme.PASTEL_GREEN_BG);
                g2.fillRoundRect(0, barY, w, barH, 10, 10);

                int fillW = (int) (w * (Math.min(12, p.getSunlightHours()) / 12.0));
                g2.setColor(Theme.WARNING_AMBER);
                g2.fillRoundRect(0, barY, fillW, barH, 10, 10);
                g2.dispose();
            }
        };
        centerPanel.setOpaque(false);
        centerPanel.setPreferredSize(new Dimension(100, 24));

        JLabel value = new JLabel(p.getSunlightHours() + " Hours / Day  •  " + p.getLightType());
        value.setFont(Theme.FONT_SMALL_BOLD);
        value.setForeground(Theme.TEXT_DARK);

        JLabel hint = new JLabel("Direct or bright indirect window lighting");
        hint.setFont(Theme.FONT_SMALL);
        hint.setForeground(Theme.TEXT_MUTED);

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 2, 2));
        textPanel.setOpaque(false);
        textPanel.add(value);
        textPanel.add(hint);

        card.add(title, BorderLayout.NORTH);
        card.add(centerPanel, BorderLayout.CENTER);
        card.add(textPanel, BorderLayout.SOUTH);
        return card;
    }

    private JPanel createWateringCard(PlantProfile p) {
        BotanicalCard card = new BotanicalCard(new BorderLayout(6, 6));
        card.setBorder(new EmptyBorder(12, 14, 12, 14));

        JLabel title = new JLabel("Watering Routine", BotanicalIcons.createWaterDropIcon(18, Theme.SAGE_GREEN), JLabel.LEFT);
        title.setFont(Theme.FONT_BODY_BOLD);
        title.setForeground(Theme.FOREST_GREEN);

        JPanel centerPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();

                int barY = h / 2 - 6;
                int barH = 12;
                g2.setColor(Theme.PASTEL_GREEN_BG);
                g2.fillRoundRect(0, barY, w, barH, 10, 10);

                // Inverse: shorter interval = higher thirst frequency
                double factor = Math.max(0.15, 1.0 - (p.getWateringIntervalDays() / 16.0));
                int fillW = (int) (w * factor);
                g2.setColor(Theme.SAGE_GREEN);
                g2.fillRoundRect(0, barY, fillW, barH, 10, 10);
                g2.dispose();
            }
        };
        centerPanel.setOpaque(false);
        centerPanel.setPreferredSize(new Dimension(100, 24));

        JLabel value = new JLabel("Every " + p.getWateringIntervalDays() + " Days");
        value.setFont(Theme.FONT_SMALL_BOLD);
        value.setForeground(Theme.TEXT_DARK);

        JLabel guide = new JLabel(p.getWateringGuide());
        guide.setFont(Theme.FONT_SMALL);
        guide.setForeground(Theme.TEXT_MUTED);

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 2, 2));
        textPanel.setOpaque(false);
        textPanel.add(value);
        textPanel.add(guide);

        card.add(title, BorderLayout.NORTH);
        card.add(centerPanel, BorderLayout.CENTER);
        card.add(textPanel, BorderLayout.SOUTH);
        return card;
    }

    private JPanel createSoilCard(PlantProfile p) {
        BotanicalCard card = new BotanicalCard(new BorderLayout(6, 6));
        card.setBorder(new EmptyBorder(12, 14, 12, 14));

        JLabel title = new JLabel("Soil & Drainage", BotanicalIcons.createLeafIcon(18, Theme.FOREST_GREEN), JLabel.LEFT);
        title.setFont(Theme.FONT_BODY_BOLD);
        title.setForeground(Theme.FOREST_GREEN);

        JLabel moistureType = new JLabel("<html><b>Moisture Rule:</b> " + p.getSoilMoisture() + "</html>");
        moistureType.setFont(Theme.FONT_SMALL);
        moistureType.setForeground(Theme.TEXT_DARK);

        JLabel substrate = new JLabel("<html><font color='#56705c'>Ensure container has bottom drainage holes to prevent anaerobic root rot.</font></html>");
        substrate.setFont(Theme.FONT_SMALL);

        card.add(title, BorderLayout.NORTH);
        card.add(moistureType, BorderLayout.CENTER);
        card.add(substrate, BorderLayout.SOUTH);
        return card;
    }

    private JPanel createTempCard(PlantProfile p) {
        BotanicalCard card = new BotanicalCard(new BorderLayout(6, 6));
        card.setBorder(new EmptyBorder(12, 14, 12, 14));

        JLabel title = new JLabel("Temperature", BotanicalIcons.createThermometerIcon(18, Theme.FLORAL_PINK), JLabel.LEFT);
        title.setFont(Theme.FONT_BODY_BOLD);
        title.setForeground(Theme.FOREST_GREEN);

        JPanel centerPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();

                int barY = h / 2 - 6;
                int barH = 12;
                g2.setColor(Theme.PASTEL_GREEN_BG);
                g2.fillRoundRect(0, barY, w, barH, 10, 10);

                // Range mapping 10C - 35C
                int startX = (int) (w * ((p.getMinTempC() - 10) / 25.0));
                int endX = (int) (w * ((p.getMaxTempC() - 10) / 25.0));
                startX = Math.max(0, startX);
                endX = Math.min(w, endX);

                g2.setColor(Theme.FLORAL_PINK);
                g2.fillRoundRect(startX, barY, Math.max(15, endX - startX), barH, 10, 10);
                g2.dispose();
            }
        };
        centerPanel.setOpaque(false);
        centerPanel.setPreferredSize(new Dimension(100, 24));

        JLabel range = new JLabel(p.getMinTempC() + "°C – " + p.getMaxTempC() + "°C (Optimal)");
        range.setFont(Theme.FONT_SMALL_BOLD);
        range.setForeground(Theme.TEXT_DARK);

        JLabel caution = new JLabel("Protect from cold window drafts (<12°C)");
        caution.setFont(Theme.FONT_SMALL);
        caution.setForeground(Theme.TEXT_MUTED);

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 2, 2));
        textPanel.setOpaque(false);
        textPanel.add(range);
        textPanel.add(caution);

        card.add(title, BorderLayout.NORTH);
        card.add(centerPanel, BorderLayout.CENTER);
        card.add(textPanel, BorderLayout.SOUTH);
        return card;
    }

    private JPanel createHumidityCard(PlantProfile p) {
        BotanicalCard card = new BotanicalCard(new BorderLayout(6, 6));
        card.setBorder(new EmptyBorder(12, 14, 12, 14));

        JLabel title = new JLabel("Ambient Humidity", BotanicalIcons.createWaterDropIcon(18, Theme.SAGE_GREEN_LIGHT), JLabel.LEFT);
        title.setFont(Theme.FONT_BODY_BOLD);
        title.setForeground(Theme.FOREST_GREEN);

        JPanel centerPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();

                int barY = h / 2 - 6;
                int barH = 12;
                g2.setColor(Theme.PASTEL_GREEN_BG);
                g2.fillRoundRect(0, barY, w, barH, 10, 10);

                int fillW = (int) (w * (p.getHumidityPercent() / 100.0));
                g2.setColor(Theme.SAGE_GREEN_LIGHT);
                g2.fillRoundRect(0, barY, fillW, barH, 10, 10);
                g2.dispose();
            }
        };
        centerPanel.setOpaque(false);
        centerPanel.setPreferredSize(new Dimension(100, 24));

        JLabel value = new JLabel("Target: " + p.getHumidityPercent() + "% Relative Humidity");
        value.setFont(Theme.FONT_SMALL_BOLD);
        value.setForeground(Theme.TEXT_DARK);

        JLabel tip = new JLabel(p.getHumidityPercent() >= 60 ? "Use a pebble tray or humidifier" : "Tolerates standard home humidity");
        tip.setFont(Theme.FONT_SMALL);
        tip.setForeground(Theme.TEXT_MUTED);

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 2, 2));
        textPanel.setOpaque(false);
        textPanel.add(value);
        textPanel.add(tip);

        card.add(title, BorderLayout.NORTH);
        card.add(centerPanel, BorderLayout.CENTER);
        card.add(textPanel, BorderLayout.SOUTH);
        return card;
    }

    private JPanel createSummaryCard(PlantProfile p) {
        BotanicalCard card = new BotanicalCard(new BorderLayout(6, 6));
        card.setBorder(new EmptyBorder(12, 14, 12, 14));

        JLabel title = new JLabel("Care Assessment", BotanicalIcons.createFlowerIcon(18, Theme.FLORAL_PINK), JLabel.LEFT);
        title.setFont(Theme.FONT_BODY_BOLD);
        title.setForeground(Theme.FOREST_GREEN);

        JLabel diff = new JLabel("<html><b>Difficulty:</b> " + p.getCareDifficulty() + "</html>");
        diff.setFont(Theme.FONT_SMALL);
        diff.setForeground(Theme.TEXT_DARK);

        JLabel desc = new JLabel("<html><font color='#56705c'>" + p.getDescription() + "</font></html>");
        desc.setFont(Theme.FONT_SMALL);

        card.add(title, BorderLayout.NORTH);
        card.add(diff, BorderLayout.CENTER);
        card.add(desc, BorderLayout.SOUTH);
        return card;
    }
}
