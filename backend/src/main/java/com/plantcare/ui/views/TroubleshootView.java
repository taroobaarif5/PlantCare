package com.plantcare.ui.views;

import com.plantcare.config.Theme;
import com.plantcare.model.TroubleShootItem;
import com.plantcare.service.BotanicalKnowledgeBase;
import com.plantcare.ui.components.BotanicalButton;
import com.plantcare.ui.components.BotanicalCard;
import com.plantcare.ui.components.UrduSupport;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * TroubleshootView provides a bilingual interactive encyclopedia of common
 * plant symptoms, causes, organic home remedies, and prevention techniques.
 */
public class TroubleshootView extends JPanel {

    private final JPanel cardsContainer;
    private final JTextField searchField;

    public TroubleshootView() {
        setLayout(new BorderLayout(0, 16));
        setOpaque(false);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel titleLbl = new JLabel("🩺 Plant Care Troubleshoot Assistant");
        titleLbl.setFont(Theme.FONT_TITLE);
        titleLbl.setForeground(Theme.FOREST_GREEN);

        JLabel subLbl = new JLabel("Interactive bilingual diagnostic solutions, remedies, and care fixes for everyday plant distress");
        subLbl.setFont(Theme.FONT_BODY);
        subLbl.setForeground(Theme.TEXT_MUTED);

        JPanel titles = new JPanel(new GridLayout(2, 1, 2, 2));
        titles.setOpaque(false);
        titles.add(titleLbl);
        titles.add(subLbl);
        headerPanel.add(titles, BorderLayout.WEST);

        // Search Bar in Header
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchBar.setOpaque(false);

        searchField = new JTextField(18);
        searchField.setFont(Theme.FONT_BODY);
        searchField.addActionListener(e -> filterCards());

        BotanicalButton searchBtn = new BotanicalButton("Filter Problems", BotanicalButton.Style.SECONDARY);
        searchBtn.addActionListener(e -> filterCards());

        searchBar.add(new JLabel("Search Troubles:"));
        searchBar.add(searchField);
        searchBar.add(searchBtn);
        headerPanel.add(searchBar, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // Content
        cardsContainer = new JPanel();
        cardsContainer.setLayout(new BoxLayout(cardsContainer, BoxLayout.Y_AXIS));
        cardsContainer.setOpaque(false);

        JScrollPane scrollPane = new JScrollPane(cardsContainer);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(scrollPane, BorderLayout.CENTER);

        // Render all items initially
        filterCards();
    }

    private void filterCards() {
        cardsContainer.removeAll();
        String query = searchField.getText().trim().toLowerCase();

        List<TroubleShootItem> items = BotanicalKnowledgeBase.getAllTroubleshootItems();
        int count = 0;

        for (TroubleShootItem item : items) {
            boolean match = query.isEmpty() ||
                item.getTitleEn().toLowerCase().contains(query) ||
                item.getTitleUr().toLowerCase().contains(query) ||
                item.getCategory().toLowerCase().contains(query) ||
                item.getSummaryEn().toLowerCase().contains(query);

            if (match) {
                cardsContainer.add(createTroubleCard(item));
                cardsContainer.add(Box.createVerticalStrut(16));
                count++;
            }
        }

        if (count == 0) {
            BotanicalCard emptyCard = new BotanicalCard(new BorderLayout(), Theme.WARM_IVORY_CARD);
            JLabel emptyLbl = new JLabel("No matching plant problems found for '" + query + "'. Try another keyword.", JLabel.CENTER);
            emptyLbl.setFont(Theme.FONT_BODY);
            emptyLbl.setForeground(Theme.TEXT_MUTED);
            emptyCard.add(emptyLbl, BorderLayout.CENTER);
            cardsContainer.add(emptyCard);
        }

        cardsContainer.revalidate();
        cardsContainer.repaint();
    }

    private JPanel createTroubleCard(TroubleShootItem item) {
        BotanicalCard card = new BotanicalCard(new BorderLayout(0, 10), Theme.WARM_IVORY_CARD);
        card.setBorder(new EmptyBorder(16, 20, 16, 20));

        // Title Bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JLabel enTitle = new JLabel("❓ " + item.getTitleEn());
        enTitle.setFont(Theme.FONT_SUBTITLE);
        enTitle.setForeground(Theme.FOREST_GREEN);

        JLabel urTitle = UrduSupport.createUrduLabel(item.getTitleUr(), true, 16);
        urTitle.setForeground(Theme.FOREST_GREEN_DARK);

        JPanel titleStack = new JPanel(new GridLayout(2, 1, 2, 2));
        titleStack.setOpaque(false);
        titleStack.add(enTitle);
        titleStack.add(urTitle);

        JLabel categoryBadge = new JLabel("  " + item.getCategory() + "  ");
        categoryBadge.setFont(Theme.FONT_SMALL_BOLD);
        categoryBadge.setOpaque(true);
        categoryBadge.setBackground(Theme.PASTEL_GREEN_BG);
        categoryBadge.setForeground(Theme.FOREST_GREEN);
        categoryBadge.setBorder(BorderFactory.createLineBorder(Theme.SAGE_GREEN_LIGHT, 1, true));

        topBar.add(titleStack, BorderLayout.WEST);
        topBar.add(categoryBadge, BorderLayout.EAST);
        card.add(topBar, BorderLayout.NORTH);

        // Body: Two Columns (English on left, Urdu on right)
        JPanel twoCols = new JPanel(new GridLayout(1, 2, 16, 0));
        twoCols.setOpaque(false);

        // Left Column: English
        JPanel enCol = new JPanel();
        enCol.setLayout(new BoxLayout(enCol, BoxLayout.Y_AXIS));
        enCol.setOpaque(false);

        enCol.add(createSectionHeader("Summary"));
        enCol.add(createBodyText(item.getSummaryEn()));
        enCol.add(Box.createVerticalStrut(6));

        enCol.add(createSectionHeader("Likely Causes"));
        enCol.add(createBodyText(bullets(item.getCausesEn())));
        enCol.add(Box.createVerticalStrut(6));

        enCol.add(createSectionHeader("Step-by-Step Remedies"));
        enCol.add(createBodyText(bullets(item.getRemediesEn())));
        enCol.add(Box.createVerticalStrut(6));

        enCol.add(createSectionHeader("Prevention"));
        enCol.add(createBodyText(bullets(item.getPreventionEn())));

        twoCols.add(enCol);

        // Right Column: Urdu
        JPanel urCol = new JPanel();
        urCol.setLayout(new BoxLayout(urCol, BoxLayout.Y_AXIS));
        urCol.setOpaque(false);

        urCol.add(createUrduSectionHeader("خلاصہ"));
        urCol.add(UrduSupport.createUrduTextArea(item.getSummaryUr(), 13));
        urCol.add(Box.createVerticalStrut(6));

        urCol.add(createUrduSectionHeader("ممکنہ وجوہات"));
        urCol.add(UrduSupport.createUrduTextArea(urduBullets(item.getCausesUr()), 13));
        urCol.add(Box.createVerticalStrut(6));

        urCol.add(createUrduSectionHeader("گھریلو علاج اور تجاویز"));
        urCol.add(UrduSupport.createUrduTextArea(urduBullets(item.getRemediesUr()), 13));
        urCol.add(Box.createVerticalStrut(6));

        urCol.add(createUrduSectionHeader("بچاؤ کی تدابیر"));
        urCol.add(UrduSupport.createUrduTextArea(urduBullets(item.getPreventionUr()), 13));

        twoCols.add(urCol);

        card.add(twoCols, BorderLayout.CENTER);
        return card;
    }

    private JLabel createSectionHeader(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.FONT_SMALL_BOLD);
        l.setForeground(Theme.SAGE_GREEN);
        return l;
    }

    private JLabel createUrduSectionHeader(String text) {
        JLabel l = UrduSupport.createUrduLabel(text, true, 13);
        l.setForeground(Theme.SAGE_GREEN);
        return l;
    }

    private JTextArea createBodyText(String text) {
        JTextArea a = new JTextArea(text);
        a.setFont(Theme.FONT_BODY);
        a.setForeground(Theme.TEXT_DARK);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setEditable(false);
        a.setOpaque(false);
        return a;
    }

    private String bullets(List<String> list) {
        if (list == null) return "";
        StringBuilder sb = new StringBuilder();
        for (String s : list) sb.append("• ").append(s).append("\n");
        return sb.toString().trim();
    }

    private String urduBullets(List<String> list) {
        if (list == null) return "";
        StringBuilder sb = new StringBuilder();
        for (String s : list) sb.append("• ").append(s).append("\n");
        return sb.toString().trim();
    }
}
