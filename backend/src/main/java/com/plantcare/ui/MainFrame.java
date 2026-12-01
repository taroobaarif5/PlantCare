package com.plantcare.ui;

import com.plantcare.config.Theme;
import com.plantcare.model.User;
import com.plantcare.service.ActivityService;
import com.plantcare.service.AuthService;
import com.plantcare.service.DiagnosticEngine;
import com.plantcare.ui.components.BotanicalButton;
import com.plantcare.ui.components.BotanicalCard;
import com.plantcare.ui.components.BotanicalIcons;
import com.plantcare.ui.views.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * MainFrame serves as the primary application window shell.
 * Features an aesthetic botanical sidebar navigation, active indicator pills,
 * user session badge, view switcher, and logout functionality.
 */
public class MainFrame extends JFrame {

    private final AuthService authService;
    private final ActivityService activityService;
    private final DiagnosticEngine diagnosticEngine;

    // View containers
    private final JPanel rootCardContainer;
    private final CardLayout rootCardLayout;

    // Authenticated App Shell Components
    private final JPanel appShell;
    private final JPanel viewsCardPanel;
    private final CardLayout viewsCardLayout;

    // Sidebar
    private final JPanel sidebar;
    private final Map<String, JButton> navButtons = new HashMap<>();
    private String currentActiveView = "DASHBOARD";

    // Header user info badge
    private final JLabel headerTitleLbl;
    private final JLabel headerUserBadge;
    private final JLabel sidebarUserName;
    private final JLabel sidebarUserEmail;

    // Views
    private AuthView authView;
    private DashboardView dashboardView;
    private ScannerView scannerView;
    private PlantCareGraphView careGraphView;
    private GrowthTrackingView growthView;
    private HistoryView historyView;
    private TroubleshootView troubleshootView;
    private AboutView aboutView;

    public MainFrame() {
        super("PlantCare — Botanical Plant Care Assistant");
        this.authService = new AuthService();
        this.activityService = new ActivityService();
        this.diagnosticEngine = new DiagnosticEngine();

        this.sidebarUserName = new JLabel("User");
        this.sidebarUserEmail = new JLabel("user@example.com");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1240, 800);
        setMinimumSize(new Dimension(1040, 680));
        setLocationRelativeTo(null);

        // Root container with CardLayout (Switches between AUTH and APP_SHELL)
        rootCardLayout = new CardLayout();
        rootCardContainer = new JPanel(rootCardLayout);
        rootCardContainer.setBackground(Theme.CREAM_BG);

        // 1. Build Auth View
        authView = new AuthView(authService, this::onUserAuthenticated);
        rootCardContainer.add(authView, "AUTH");

        // 2. Build App Shell
        appShell = new JPanel(new BorderLayout());
        appShell.setBackground(Theme.CREAM_BG);

        // Sidebar
        sidebar = buildSidebar();
        appShell.add(sidebar, BorderLayout.WEST);

        // Main Center Area (Header + Views)
        JPanel mainArea = new JPanel(new BorderLayout());
        mainArea.setOpaque(false);

        // Header Bar
        JPanel headerBar = new JPanel(new BorderLayout());
        headerBar.setOpaque(false);
        headerBar.setBorder(new EmptyBorder(16, 28, 12, 28));

        headerTitleLbl = new JLabel("Home Dashboard");
        headerTitleLbl.setFont(Theme.FONT_SUBTITLE);
        headerTitleLbl.setForeground(Theme.FOREST_GREEN);

        headerUserBadge = new JLabel("🌿 Gardener: Tarooba");
        headerUserBadge.setFont(Theme.FONT_SMALL_BOLD);
        headerUserBadge.setForeground(Theme.FOREST_GREEN);
        headerUserBadge.setOpaque(true);
        headerUserBadge.setBackground(Theme.PASTEL_GREEN_BG);
        headerUserBadge.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.SAGE_GREEN_LIGHT, 1, true),
            new EmptyBorder(6, 12, 6, 12)
        ));

        headerBar.add(headerTitleLbl, BorderLayout.WEST);
        headerBar.add(headerUserBadge, BorderLayout.EAST);
        mainArea.add(headerBar, BorderLayout.NORTH);

        // Views Container CardLayout
        viewsCardLayout = new CardLayout();
        viewsCardPanel = new JPanel(viewsCardLayout);
        viewsCardPanel.setOpaque(false);

        // Instantiate Views
        dashboardView = new DashboardView(activityService, this::navigateTo);
        scannerView = new ScannerView(diagnosticEngine);
        careGraphView = new PlantCareGraphView();
        growthView = new GrowthTrackingView();
        historyView = new HistoryView();
        troubleshootView = new TroubleshootView();
        aboutView = new AboutView();

        viewsCardPanel.add(dashboardView, "DASHBOARD");
        viewsCardPanel.add(scannerView, "SCANNER");
        viewsCardPanel.add(careGraphView, "CARE_GRAPH");
        viewsCardPanel.add(growthView, "GROWTH");
        viewsCardPanel.add(historyView, "HISTORY");
        viewsCardPanel.add(troubleshootView, "TROUBLESHOOT");
        viewsCardPanel.add(aboutView, "ABOUT");

        mainArea.add(viewsCardPanel, BorderLayout.CENTER);
        appShell.add(mainArea, BorderLayout.CENTER);

        // Add App Shell to Root Container
        rootCardContainer.add(appShell, "APP_SHELL");
        setContentPane(rootCardContainer);

        // Initial state is AUTH
        rootCardLayout.show(rootCardContainer, "AUTH");
    }

    private JPanel buildSidebar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setPreferredSize(new Dimension(230, 800));
        bar.setBackground(Theme.WARM_IVORY_CARD);
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.CARD_BORDER));

        // Top Brand Logo
        JPanel brandPanel = new JPanel();
        brandPanel.setLayout(new BoxLayout(brandPanel, BoxLayout.Y_AXIS));
        brandPanel.setOpaque(false);
        brandPanel.setBorder(new EmptyBorder(24, 20, 20, 20));

        JPanel brandTitleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        brandTitleRow.setOpaque(false);
        brandTitleRow.add(new JLabel(BotanicalIcons.createLeafIcon(26, Theme.FOREST_GREEN)));

        JLabel brandName = new JLabel("PlantCare");
        brandName.setFont(new Font("Segoe UI", Font.BOLD, 20));
        brandName.setForeground(Theme.FOREST_GREEN);
        brandTitleRow.add(brandName);

        JLabel brandSub = new JLabel("Botanical Sanctuary");
        brandSub.setFont(Theme.FONT_SMALL);
        brandSub.setForeground(Theme.TEXT_MUTED);
        brandSub.setBorder(new EmptyBorder(4, 34, 0, 0));

        brandPanel.add(brandTitleRow);
        brandPanel.add(brandSub);
        bar.add(brandPanel, BorderLayout.NORTH);

        // Center Nav Items List
        JPanel navList = new JPanel();
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));
        navList.setOpaque(false);
        navList.setBorder(new EmptyBorder(10, 12, 10, 12));

        addNavItem(navList, "Home Dashboard", "DASHBOARD", BotanicalIcons.createLeafIcon(18, Theme.FOREST_GREEN));
        addNavItem(navList, "Scan Your Plant", "SCANNER", BotanicalIcons.createScanIcon(18, Theme.FOREST_GREEN));
        addNavItem(navList, "Care Graphs", "CARE_GRAPH", BotanicalIcons.createSunIcon(18, Theme.FOREST_GREEN));
        addNavItem(navList, "Growth Progress", "GROWTH", BotanicalIcons.createChartIcon(18, Theme.FOREST_GREEN));
        addNavItem(navList, "Care History", "HISTORY", BotanicalIcons.createHistoryIcon(18, Theme.FOREST_GREEN));
        addNavItem(navList, "Troubleshoot", "TROUBLESHOOT", BotanicalIcons.createTroubleshootIcon(18, Theme.FOREST_GREEN));
        addNavItem(navList, "About", "ABOUT", BotanicalIcons.createInfoIcon(18, Theme.FOREST_GREEN));

        bar.add(navList, BorderLayout.CENTER);

        // Bottom User Profile & Logout Box
        BotanicalCard userBox = new BotanicalCard(new BorderLayout(8, 6), Theme.PASTEL_GREEN_BG);
        userBox.setBorder(new EmptyBorder(12, 14, 12, 14));
        userBox.setBorderColor(Theme.SAGE_GREEN_LIGHT);

        JPanel userDetails = new JPanel();
        userDetails.setLayout(new BoxLayout(userDetails, BoxLayout.Y_AXIS));
        userDetails.setOpaque(false);

        sidebarUserName.setFont(Theme.FONT_BODY_BOLD);
        sidebarUserName.setForeground(Theme.FOREST_GREEN);
        sidebarUserEmail.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        sidebarUserEmail.setForeground(Theme.TEXT_MUTED);

        userDetails.add(sidebarUserName);
        userDetails.add(sidebarUserEmail);

        BotanicalButton logoutBtn = new BotanicalButton("Logout", BotanicalButton.Style.OUTLINE);
        logoutBtn.setFont(Theme.FONT_SMALL_BOLD);
        logoutBtn.setCornerRadius(12);
        logoutBtn.addActionListener(e -> handleLogout());

        userBox.add(userDetails, BorderLayout.CENTER);
        userBox.add(logoutBtn, BorderLayout.SOUTH);

        JPanel bottomWrap = new JPanel(new BorderLayout());
        bottomWrap.setOpaque(false);
        bottomWrap.setBorder(new EmptyBorder(10, 12, 16, 12));
        bottomWrap.add(userBox, BorderLayout.CENTER);

        bar.add(bottomWrap, BorderLayout.SOUTH);
        return bar;
    }

    private void addNavItem(JPanel container, String text, String viewKey, Icon icon) {
        JButton btn = new JButton(text, icon);
        btn.setFont(Theme.FONT_BODY);
        btn.setForeground(Theme.TEXT_DARK);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setIconTextGap(10);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 12, 8, 12));

        btn.addActionListener(e -> navigateTo(viewKey));

        navButtons.put(viewKey, btn);
        container.add(btn);
        container.add(Box.createVerticalStrut(4));
    }

    public void navigateTo(String viewKey) {
        this.currentActiveView = viewKey;
        viewsCardLayout.show(viewsCardPanel, viewKey);

        // Update nav buttons styling
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            JButton btn = entry.getValue();
            if (entry.getKey().equals(viewKey)) {
                btn.setOpaque(true);
                btn.setBackground(Theme.PASTEL_GREEN_BG);
                btn.setForeground(Theme.FOREST_GREEN);
                btn.setFont(Theme.FONT_BODY_BOLD);
            } else {
                btn.setOpaque(false);
                btn.setForeground(Theme.TEXT_DARK);
                btn.setFont(Theme.FONT_BODY);
            }
        }

        // Update Header Title
        switch (viewKey) {
            case "DASHBOARD":
                headerTitleLbl.setText("Home Dashboard");
                dashboardView.refreshUserData(authService.getCurrentUser());
                break;
            case "SCANNER":
                headerTitleLbl.setText("Plant & Flower Scanner");
                break;
            case "CARE_GRAPH":
                headerTitleLbl.setText("Botanical Care Requirements Graph");
                break;
            case "GROWTH":
                headerTitleLbl.setText("Plant Growth Tracker");
                growthView.refreshPlantsList();
                break;
            case "HISTORY":
                headerTitleLbl.setText("Daily Usage & Care History");
                historyView.reloadData();
                break;
            case "TROUBLESHOOT":
                headerTitleLbl.setText("Care Troubleshoot Assistant");
                break;
            case "ABOUT":
                headerTitleLbl.setText("About PlantCare");
                break;
        }

        sidebar.revalidate();
        sidebar.repaint();
    }

    private void onUserAuthenticated(User user) {
        if (user != null) {
            sidebarUserName.setText(user.getFullName());
            sidebarUserEmail.setText(user.getEmail());
            headerUserBadge.setText("🌸 Gardener: " + user.getFullName());

            // Propagate user to views
            dashboardView.refreshUserData(user);
            scannerView.setCurrentUser(user);
            growthView.setCurrentUser(user);
            historyView.setCurrentUser(user);

            // Switch to App Shell & navigate to Dashboard
            rootCardLayout.show(rootCardContainer, "APP_SHELL");
            navigateTo("DASHBOARD");
        }
    }

    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to log out of PlantCare?",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        if (confirm == JOptionPane.YES_OPTION) {
            authService.logout();
            authView.setLoginMode(true);
            rootCardLayout.show(rootCardContainer, "AUTH");
        }
    }
}
