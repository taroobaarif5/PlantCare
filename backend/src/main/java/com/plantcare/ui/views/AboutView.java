package com.plantcare.ui.views;

import com.plantcare.config.Theme;
import com.plantcare.ui.components.BotanicalCard;
import com.plantcare.ui.components.BotanicalIcons;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * AboutView presents the application purpose, architecture,
 * university DSA project features, and botanical design philosophy.
 */
public class AboutView extends JPanel {

    public AboutView() {
        setLayout(new BorderLayout(0, 16));
        setOpaque(false);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout(0, 4));
        headerPanel.setOpaque(false);

        JLabel titleLbl = new JLabel("🌿 About PlantCare Desktop Application");
        titleLbl.setFont(Theme.FONT_TITLE);
        titleLbl.setForeground(Theme.FOREST_GREEN);

        JLabel subLbl = new JLabel("A cute, smart, and professional plant care platform built entirely in Java Swing & SQLite");
        subLbl.setFont(Theme.FONT_BODY);
        subLbl.setForeground(Theme.TEXT_MUTED);

        headerPanel.add(titleLbl, BorderLayout.NORTH);
        headerPanel.add(subLbl, BorderLayout.SOUTH);
        add(headerPanel, BorderLayout.NORTH);

        // Content
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        // Mission Card
        BotanicalCard missionCard = new BotanicalCard(new BorderLayout(12, 10), Theme.WARM_IVORY_CARD);
        missionCard.setBorder(new EmptyBorder(18, 22, 18, 22));

        JLabel mTitle = new JLabel("🌸 Application Purpose & Design Philosophy", BotanicalIcons.createLeafIcon(22, Theme.FOREST_GREEN), JLabel.LEFT);
        mTitle.setFont(Theme.FONT_SUBTITLE);
        mTitle.setForeground(Theme.FOREST_GREEN);

        JLabel mText = new JLabel(
            "<html><p style='line-height: 1.5;'>" +
            "PlantCare was crafted to bring a calming, aesthetic, and scientifically grounded plant-care experience " +
            "to beginner indoor gardeners and plant enthusiasts alike. Combining a soft botanical color palette " +
            "(sage green, forest green, warm ivory, and subtle floral pink accents) with strict data integrity, " +
            "PlantCare provides trustworthy plant health assistance without overwhelming the user or fabricating measurements." +
            "</p></html>"
        );
        mText.setFont(Theme.FONT_BODY);
        mText.setForeground(Theme.TEXT_DARK);

        missionCard.add(mTitle, BorderLayout.NORTH);
        missionCard.add(mText, BorderLayout.CENTER);
        content.add(missionCard);
        content.add(Box.createVerticalStrut(16));

        // Architecture & DSA Features Card
        BotanicalCard techCard = new BotanicalCard(new BorderLayout(12, 10), Theme.WARM_IVORY_CARD);
        techCard.setBorder(new EmptyBorder(18, 22, 18, 22));

        JLabel tTitle = new JLabel("⚙️ University DSA Project Architecture & Highlights", BotanicalIcons.createChartIcon(22, Theme.SAGE_GREEN), JLabel.LEFT);
        tTitle.setFont(Theme.FONT_SUBTITLE);
        tTitle.setForeground(Theme.FOREST_GREEN);

        String techDetails =
            "<html><ul style='line-height: 1.6; margin-left: -15px;'>" +
            "<li><b>Relational SQLite Persistence:</b> Multi-table normalized schema (Users, Plants, Scans, Activity Logs, Growth Records) utilizing prepared statements, foreign key cascades, and indexing for strict per-user privacy.</li>" +
            "<li><b>Cryptographic Security:</b> Salted PBKDF2WithHmacSHA256 password hashing with 65,536 iterations and SecureRandom salts. Zero plaintext credentials.</li>" +
            "<li><b>Transparent Botanical Diagnostic Engine:</b> Real pixel-level RGB/HSV statistical metric sampling (chlorosis yellow ratios, necrotic brown patches, and green foliage vigor) combined with expert botanical symptom rules. Transparently explains limitations rather than making false AI claims.</li>" +
            "<li><b>Mathematical 2D Curve Interpolation:</b> Custom Java 2D vector charting for Growth Tracking and Care Requirement gauges with zero third-party chart dependencies.</li>" +
            "<li><b>Full Bilingual Internationalization:</b> Simultaneous English and Urdu (اردو) typography support with proper font fallbacks and right-to-left layout rendering.</li>" +
            "<li><b>Strict Zero-Subscription Execution:</b> Completely free and offline on Windows. Zero Node.js, Python, or paid cloud APIs.</li>" +
            "</ul></html>";

        JLabel tText = new JLabel(techDetails);
        tText.setFont(Theme.FONT_BODY);
        tText.setForeground(Theme.TEXT_DARK);

        techCard.add(tTitle, BorderLayout.NORTH);
        techCard.add(tText, BorderLayout.CENTER);
        content.add(techCard);
        content.add(Box.createVerticalStrut(16));

        // Diagnostic Integrity Card
        BotanicalCard ethicalCard = new BotanicalCard(new BorderLayout(12, 8), Theme.PASTEL_GREEN_BG);
        ethicalCard.setBorder(new EmptyBorder(16, 20, 16, 20));
        ethicalCard.setBorderColor(Theme.SAGE_GREEN_LIGHT);

        JLabel eTitle = new JLabel("🛡️ Scientific & Diagnostic Integrity Pledge");
        eTitle.setFont(Theme.FONT_SECTION);
        eTitle.setForeground(Theme.FOREST_GREEN);

        JLabel eText = new JLabel(
            "<html><p style='line-height: 1.4;'>" +
            "In strict adherence to ethical software engineering, PlantCare never generates random or fake statistics. " +
            "An ordinary camera lens cannot measure soil moisture, room humidity, or subsurface root bacteria. " +
            "Our diagnostic system honestly presents symptom correlations as possibilities and prompts the user to verify soil conditions." +
            "</p></html>"
        );
        eText.setFont(Theme.FONT_BODY);
        eText.setForeground(Theme.FOREST_GREEN_DARK);

        ethicalCard.add(eTitle, BorderLayout.NORTH);
        ethicalCard.add(eText, BorderLayout.CENTER);
        content.add(ethicalCard);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        add(scroll, BorderLayout.CENTER);
    }
}
