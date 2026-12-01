package com.plantcare.ui.views;

import com.plantcare.config.Theme;
import com.plantcare.model.ActivityLog;
import com.plantcare.model.User;
import com.plantcare.service.ActivityService;
import com.plantcare.ui.components.BotanicalButton;
import com.plantcare.ui.components.BotanicalCard;
import com.plantcare.ui.components.BotanicalIcons;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * DashboardView provides the personalized botanical home screen.
 * Displays user's actual saved name, live database statistics, quick actions,
 * daily plant care tips, and recent persistent activity history.
 */
public class DashboardView extends JPanel {

    private final ActivityService activityService;
    private final Consumer<String> navigationHandler;
    private User currentUser;

    // UI elements to update dynamically on load
    private final JLabel welcomeLabel;
    private final JLabel scansStatLabel;
    private final JLabel plantsStatLabel;
    private final JLabel growthStatLabel;
    private final JLabel activityStatLabel;
    private final JPanel recentActivityList;

    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy  hh:mm a");

    public DashboardView(ActivityService activityService, Consumer<String> navigationHandler) {
        this.activityService = activityService;
        this.navigationHandler = navigationHandler;

        setLayout(new BorderLayout(0, 20));
        setOpaque(false);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        // 1. Top Botanical Welcome Banner
        BotanicalCard welcomeCard = new BotanicalCard(new BorderLayout(16, 8), Theme.WARM_IVORY_CARD);
        welcomeCard.setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel welcomeTextPanel = new JPanel();
        welcomeTextPanel.setLayout(new BoxLayout(welcomeTextPanel, BoxLayout.Y_AXIS));
        welcomeTextPanel.setOpaque(false);

        welcomeLabel = new JLabel("Hello, Plant Lover!");
        welcomeLabel.setFont(Theme.FONT_TITLE);
        welcomeLabel.setForeground(Theme.FOREST_GREEN);

        JLabel welcomeSub = new JLabel("Welcome back to your peaceful botanical sanctuary. Here is your garden overview.");
        welcomeSub.setFont(Theme.FONT_BODY);
        welcomeSub.setForeground(Theme.TEXT_MUTED);

        welcomeTextPanel.add(welcomeLabel);
        welcomeTextPanel.add(Box.createVerticalStrut(4));
        welcomeTextPanel.add(welcomeSub);

        welcomeCard.add(welcomeTextPanel, BorderLayout.CENTER);

        BotanicalButton quickScanBtn = new BotanicalButton("🌿 Scan a Plant", BotanicalButton.Style.ACCENT);
        quickScanBtn.addActionListener(e -> navigateTo("SCANNER"));
        welcomeCard.add(quickScanBtn, BorderLayout.EAST);

        add(welcomeCard, BorderLayout.NORTH);

        // Center Content Area (Scrollable if needed)
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setOpaque(false);

        // 2. Real Live Statistics Grid (4 Cards)
        JPanel statsGrid = new JPanel(new GridLayout(1, 4, 16, 0));
        statsGrid.setOpaque(false);
        statsGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        scansStatLabel = new JLabel("0", JLabel.CENTER);
        plantsStatLabel = new JLabel("0", JLabel.CENTER);
        growthStatLabel = new JLabel("0", JLabel.CENTER);
        activityStatLabel = new JLabel("0", JLabel.CENTER);

        statsGrid.add(createStatCard("Total Scans", scansStatLabel, Theme.FOREST_GREEN, BotanicalIcons.createScanIcon(22, Theme.FOREST_GREEN)));
        statsGrid.add(createStatCard("My Plants", plantsStatLabel, Theme.SAGE_GREEN, BotanicalIcons.createLeafIcon(22, Theme.SAGE_GREEN)));
        statsGrid.add(createStatCard("Growth Logs", growthStatLabel, Theme.FLORAL_PINK, BotanicalIcons.createChartIcon(22, Theme.FLORAL_PINK)));
        statsGrid.add(createStatCard("Activities", activityStatLabel, Theme.WARNING_AMBER, BotanicalIcons.createHistoryIcon(22, Theme.WARNING_AMBER)));

        centerPanel.add(statsGrid);
        centerPanel.add(Box.createVerticalStrut(20));

        // 3. Quick Actions Cards Row
        JPanel quickActionsSection = new JPanel(new BorderLayout(0, 10));
        quickActionsSection.setOpaque(false);
        quickActionsSection.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));

        JLabel actionsHeader = new JLabel("🌱 Quick Actions");
        actionsHeader.setFont(Theme.FONT_SUBTITLE);
        actionsHeader.setForeground(Theme.FOREST_GREEN);
        quickActionsSection.add(actionsHeader, BorderLayout.NORTH);

        JPanel actionCardsGrid = new JPanel(new GridLayout(1, 4, 14, 0));
        actionCardsGrid.setOpaque(false);

        actionCardsGrid.add(createActionCard("Scan & Diagnose", "Detect plant health & treatments", "SCANNER", Theme.PASTEL_GREEN_BG));
        actionCardsGrid.add(createActionCard("Care Graphs", "Species sunlight & water gauges", "CARE_GRAPH", Theme.WARM_IVORY_CARD));
        actionCardsGrid.add(createActionCard("Growth Tracker", "Record height & see growth curve", "GROWTH", Theme.WARM_IVORY_CARD));
        actionCardsGrid.add(createActionCard("Troubleshoot", "Bilingual plant problem encyclopedia", "TROUBLESHOOT", Theme.PASTEL_GREEN_BG));

        quickActionsSection.add(actionCardsGrid, BorderLayout.CENTER);
        centerPanel.add(quickActionsSection);
        centerPanel.add(Box.createVerticalStrut(20));

        // 4. Two-Column Row: Tip of the Day & Recent Activity
        JPanel bottomRow = new JPanel(new GridLayout(1, 2, 16, 0));
        bottomRow.setOpaque(false);

        // Daily Tip Card
        BotanicalCard tipCard = new BotanicalCard(new BorderLayout(10, 10), Theme.PASTEL_GREEN_CARD);
        tipCard.setBorder(new EmptyBorder(16, 18, 16, 18));
        JLabel tipHeader = new JLabel("🌼 Plant Care Tip of the Day", BotanicalIcons.createFlowerIcon(20, Theme.FLORAL_PINK), JLabel.LEFT);
        tipHeader.setFont(Theme.FONT_SECTION);
        tipHeader.setForeground(Theme.FOREST_GREEN);

        JLabel tipBody = new JLabel(
            "<html><p style='line-height: 1.4;'>" +
            "<b>The Golden Rule of Watering:</b> Always feel the soil before reaching for the watering can! " +
            "Insert your finger 5 cm (2 inches) into the potting soil. If it feels cool and moist, give it another 2–3 days. " +
            "Most houseplants thrive better with slightly drier roots than waterlogged soil." +
            "</p></html>"
        );
        tipBody.setFont(Theme.FONT_BODY);
        tipBody.setForeground(Theme.TEXT_DARK);

        tipCard.add(tipHeader, BorderLayout.NORTH);
        tipCard.add(tipBody, BorderLayout.CENTER);
        bottomRow.add(tipCard);

        // Recent Activity Card
        BotanicalCard activityCard = new BotanicalCard(new BorderLayout(10, 8), Theme.WARM_IVORY_CARD);
        activityCard.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel actHeaderPanel = new JPanel(new BorderLayout());
        actHeaderPanel.setOpaque(false);
        JLabel actHeader = new JLabel("🕒 Recent Activity", BotanicalIcons.createHistoryIcon(20, Theme.FOREST_GREEN), JLabel.LEFT);
        actHeader.setFont(Theme.FONT_SECTION);
        actHeader.setForeground(Theme.FOREST_GREEN);

        JButton viewAllBtn = new JButton("View All History →");
        viewAllBtn.setFont(Theme.FONT_SMALL_BOLD);
        viewAllBtn.setForeground(Theme.SAGE_GREEN);
        viewAllBtn.setContentAreaFilled(false);
        viewAllBtn.setBorderPainted(false);
        viewAllBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        viewAllBtn.addActionListener(e -> navigateTo("HISTORY"));

        actHeaderPanel.add(actHeader, BorderLayout.WEST);
        actHeaderPanel.add(viewAllBtn, BorderLayout.EAST);

        recentActivityList = new JPanel();
        recentActivityList.setLayout(new BoxLayout(recentActivityList, BoxLayout.Y_AXIS));
        recentActivityList.setOpaque(false);

        activityCard.add(actHeaderPanel, BorderLayout.NORTH);
        activityCard.add(recentActivityList, BorderLayout.CENTER);
        bottomRow.add(activityCard);

        centerPanel.add(bottomRow);

        JScrollPane scrollPane = new JScrollPane(centerPanel);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel createStatCard(String title, JLabel valueLabel, Color accentColor, Icon icon) {
        BotanicalCard card = new BotanicalCard(new BorderLayout(8, 6), Theme.WARM_IVORY_CARD);
        card.setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.FONT_SMALL_BOLD);
        titleLabel.setForeground(Theme.TEXT_MUTED);
        top.add(titleLabel, BorderLayout.WEST);
        if (icon != null) {
            top.add(new JLabel(icon), BorderLayout.EAST);
        }

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        valueLabel.setForeground(accentColor);
        valueLabel.setHorizontalAlignment(JLabel.LEFT);

        card.add(top, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel createActionCard(String title, String desc, String destination, Color bg) {
        BotanicalCard card = new BotanicalCard(new BorderLayout(6, 6), bg);
        card.setBorder(new EmptyBorder(14, 16, 14, 16));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(Theme.FONT_BODY_BOLD);
        titleLbl.setForeground(Theme.FOREST_GREEN);

        JLabel descLbl = new JLabel("<html>" + desc + "</html>");
        descLbl.setFont(Theme.FONT_SMALL);
        descLbl.setForeground(Theme.TEXT_MUTED);

        JLabel arrowLbl = new JLabel("Explore →");
        arrowLbl.setFont(Theme.FONT_SMALL_BOLD);
        arrowLbl.setForeground(Theme.SAGE_GREEN);

        card.add(titleLbl, BorderLayout.NORTH);
        card.add(descLbl, BorderLayout.CENTER);
        card.add(arrowLbl, BorderLayout.SOUTH);

        card.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                navigateTo(destination);
            }
        });

        return card;
    }

    public void refreshUserData(User user) {
        this.currentUser = user;
        if (user != null) {
            welcomeLabel.setText("Hello, " + user.getFullName() + "! 🌸");

            // Fetch live statistics
            Map<String, Integer> stats = activityService.getUserStatistics(user.getId());
            scansStatLabel.setText(String.valueOf(stats.getOrDefault("totalScans", 0)));
            plantsStatLabel.setText(String.valueOf(stats.getOrDefault("myPlants", 0)));
            growthStatLabel.setText(String.valueOf(stats.getOrDefault("growthLogs", 0)));
            activityStatLabel.setText(String.valueOf(stats.getOrDefault("totalActivities", 0)));

            // Fetch recent activities
            recentActivityList.removeAll();
            List<ActivityLog> recents = activityService.getRecentActivities(user.getId(), 4);
            if (recents.isEmpty()) {
                JLabel emptyLbl = new JLabel("No activities recorded yet. Start by scanning a plant!");
                emptyLbl.setFont(Theme.FONT_SMALL);
                emptyLbl.setForeground(Theme.TEXT_MUTED);
                recentActivityList.add(emptyLbl);
            } else {
                for (ActivityLog log : recents) {
                    JPanel item = new JPanel(new BorderLayout(8, 2));
                    item.setOpaque(false);
                    item.setBorder(new EmptyBorder(4, 0, 4, 0));

                    JLabel typeBadge = new JLabel("• " + log.getActivityType() + ": " + log.getDescription());
                    typeBadge.setFont(Theme.FONT_SMALL);
                    typeBadge.setForeground(Theme.TEXT_DARK);

                    String dateStr = log.getTimestamp() != null ? dateFormat.format(log.getTimestamp()) : "Recent";
                    JLabel dateLbl = new JLabel(dateStr);
                    dateLbl.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                    dateLbl.setForeground(Theme.TEXT_LIGHT);

                    item.add(typeBadge, BorderLayout.WEST);
                    item.add(dateLbl, BorderLayout.EAST);
                    recentActivityList.add(item);
                }
            }
            revalidate();
            repaint();
        }
    }

    private void navigateTo(String viewKey) {
        if (navigationHandler != null) {
            navigationHandler.accept(viewKey);
        }
    }
}
