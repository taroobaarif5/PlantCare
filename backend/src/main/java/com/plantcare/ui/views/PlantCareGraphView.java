package com.plantcare.ui.views;

import com.plantcare.config.Theme;
import com.plantcare.model.PlantProfile;
import com.plantcare.service.BotanicalKnowledgeBase;
import com.plantcare.ui.components.BotanicalButton;
import com.plantcare.ui.components.BotanicalCard;
import com.plantcare.ui.components.CareGaugePanel;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * PlantCareGraphView provides a dedicated botanical care graph explorer.
 * Allows users to choose any supported plant species and examine its
 * accurate species-specific sunlight, watering, temperature, soil, and humidity profiles.
 */
public class PlantCareGraphView extends JPanel {

    private final JComboBox<PlantProfileWrapper> speciesCombo;
    private final CareGaugePanel careGaugePanel;
    private final JLabel descriptionLabel;

    private static class PlantProfileWrapper {
        final PlantProfile profile;
        PlantProfileWrapper(PlantProfile p) { this.profile = p; }
        @Override
        public String toString() {
            return profile.getCommonName() + " (" + profile.getScientificName() + ") — " + profile.getCategory();
        }
    }

    public PlantCareGraphView() {
        setLayout(new BorderLayout(0, 16));
        setOpaque(false);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout(0, 4));
        headerPanel.setOpaque(false);

        JLabel titleLbl = new JLabel("📊 Plant-Specific Care Graph Explorer");
        titleLbl.setFont(Theme.FONT_TITLE);
        titleLbl.setForeground(Theme.FOREST_GREEN);

        JLabel subLbl = new JLabel("Explore precise horticultural sunlight, watering, soil, temperature, and humidity profiles across botanical species");
        subLbl.setFont(Theme.FONT_BODY);
        subLbl.setForeground(Theme.TEXT_MUTED);

        headerPanel.add(titleLbl, BorderLayout.NORTH);
        headerPanel.add(subLbl, BorderLayout.SOUTH);
        add(headerPanel, BorderLayout.NORTH);

        // Content
        JPanel mainContent = new JPanel();
        mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
        mainContent.setOpaque(false);

        // Selector Bar Card
        BotanicalCard selectorCard = new BotanicalCard(new BorderLayout(14, 8), Theme.WARM_IVORY_CARD);
        selectorCard.setBorder(new EmptyBorder(14, 18, 14, 18));

        JPanel selectorInner = new JPanel(new BorderLayout(10, 0));
        selectorInner.setOpaque(false);

        JLabel chooseLbl = new JLabel("Choose Botanical Species:");
        chooseLbl.setFont(Theme.FONT_BODY_BOLD);
        chooseLbl.setForeground(Theme.FOREST_GREEN);

        speciesCombo = new JComboBox<>();
        speciesCombo.setFont(Theme.FONT_BODY);
        List<PlantProfile> profiles = BotanicalKnowledgeBase.getAllPlantProfiles();
        for (PlantProfile p : profiles) {
            speciesCombo.addItem(new PlantProfileWrapper(p));
        }
        speciesCombo.addActionListener(e -> updateProfileDisplay());

        selectorInner.add(chooseLbl, BorderLayout.WEST);
        selectorInner.add(speciesCombo, BorderLayout.CENTER);
        selectorCard.add(selectorInner, BorderLayout.CENTER);

        descriptionLabel = new JLabel("");
        descriptionLabel.setFont(Theme.FONT_SMALL);
        descriptionLabel.setForeground(Theme.TEXT_MUTED);
        selectorCard.add(descriptionLabel, BorderLayout.SOUTH);

        mainContent.add(selectorCard);
        mainContent.add(Box.createVerticalStrut(16));

        // Care Gauge Panel
        careGaugePanel = new CareGaugePanel();
        mainContent.add(careGaugePanel);

        JScrollPane scroll = new JScrollPane(mainContent);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        add(scroll, BorderLayout.CENTER);

        // Initialize with first profile
        if (!profiles.isEmpty()) {
            speciesCombo.setSelectedIndex(0);
            updateProfileDisplay();
        }
    }

    private void updateProfileDisplay() {
        PlantProfileWrapper wrapper = (PlantProfileWrapper) speciesCombo.getSelectedItem();
        if (wrapper != null && wrapper.profile != null) {
            careGaugePanel.setPlantProfile(wrapper.profile);
            descriptionLabel.setText("Overview: " + wrapper.profile.getDescription());
        }
    }
}
