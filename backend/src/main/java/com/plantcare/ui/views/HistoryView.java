package com.plantcare.ui.views;

import com.plantcare.config.Theme;
import com.plantcare.db.ActivityDao;
import com.plantcare.db.ScanDao;
import com.plantcare.model.ActivityLog;
import com.plantcare.model.ScanRecord;
import com.plantcare.model.User;
import com.plantcare.ui.components.BotanicalButton;
import com.plantcare.ui.components.BotanicalCard;
import com.plantcare.ui.components.UrduSupport;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * HistoryView provides a persistent, searchable audit trail of daily application usage,
 * account events, plant scans, and care activities. Strictly isolated per user.
 */
public class HistoryView extends JPanel {

    private final ActivityDao activityDao;
    private final ScanDao scanDao;
    private User currentUser;

    // Tabs
    private final JTabbedPane tabbedPane;

    // Activity Log Tab
    private final DefaultTableModel activityTableModel;
    private final JTable activityTable;
    private final JTextField activitySearchField;
    private final JComboBox<String> activityFilterCombo;

    // Scan History Tab
    private final DefaultTableModel scanTableModel;
    private final JTable scanTable;
    private List<ScanRecord> cachedScans;

    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd  hh:mm:ss a");

    public HistoryView() {
        this.activityDao = new ActivityDao();
        this.scanDao = new ScanDao();

        setLayout(new BorderLayout(0, 16));
        setOpaque(false);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel titleLbl = new JLabel("🕒 Daily Activity & Care History");
        titleLbl.setFont(Theme.FONT_TITLE);
        titleLbl.setForeground(Theme.FOREST_GREEN);

        JLabel subLbl = new JLabel("Persistent log of your plant scans, treatments, logins, and care activities");
        subLbl.setFont(Theme.FONT_BODY);
        subLbl.setForeground(Theme.TEXT_MUTED);

        JPanel titles = new JPanel(new GridLayout(2, 1, 2, 2));
        titles.setOpaque(false);
        titles.add(titleLbl);
        titles.add(subLbl);
        headerPanel.add(titles, BorderLayout.WEST);

        BotanicalButton refreshBtn = new BotanicalButton("🔄 Refresh Records", BotanicalButton.Style.OUTLINE);
        refreshBtn.addActionListener(e -> reloadData());
        headerPanel.add(refreshBtn, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // Tabbed Pane
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(Theme.FONT_BODY_BOLD);

        // Tab 1: Daily Usage Logs
        JPanel activityTab = new JPanel(new BorderLayout(0, 12));
        activityTab.setOpaque(false);
        activityTab.setBorder(new EmptyBorder(12, 4, 4, 4));

        // Filter / Search Toolbar
        BotanicalCard filterCard = new BotanicalCard(new FlowLayout(FlowLayout.LEFT, 12, 6), Theme.WARM_IVORY_CARD);
        filterCard.setBorder(new EmptyBorder(8, 12, 8, 12));

        JLabel filterLbl = new JLabel("Event Type:");
        filterLbl.setFont(Theme.FONT_SMALL_BOLD);
        filterLbl.setForeground(Theme.TEXT_DARK);

        String[] filters = {"ALL", "SCAN", "LOGIN", "LOGOUT", "GROWTH_LOGGED", "PLANT_ADDED", "REGISTER"};
        activityFilterCombo = new JComboBox<>(filters);
        activityFilterCombo.setFont(Theme.FONT_SMALL);
        activityFilterCombo.addActionListener(e -> filterActivities());

        JLabel searchLbl = new JLabel("Search Description:");
        searchLbl.setFont(Theme.FONT_SMALL_BOLD);
        searchLbl.setForeground(Theme.TEXT_DARK);

        activitySearchField = new JTextField(18);
        activitySearchField.setFont(Theme.FONT_SMALL);
        activitySearchField.addActionListener(e -> filterActivities());

        BotanicalButton searchBtn = new BotanicalButton("Search", BotanicalButton.Style.SECONDARY);
        searchBtn.setFont(Theme.FONT_SMALL_BOLD);
        searchBtn.addActionListener(e -> filterActivities());

        filterCard.add(filterLbl);
        filterCard.add(activityFilterCombo);
        filterCard.add(Box.createHorizontalStrut(12));
        filterCard.add(searchLbl);
        filterCard.add(activitySearchField);
        filterCard.add(searchBtn);

        activityTab.add(filterCard, BorderLayout.NORTH);

        // Activity Table
        String[] actCols = {"Record #", "Timestamp", "Event Category", "Detailed Activity Description"};
        activityTableModel = new DefaultTableModel(actCols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        activityTable = new JTable(activityTableModel);
        activityTable.setFont(Theme.FONT_BODY);
        activityTable.setRowHeight(28);
        activityTable.getTableHeader().setFont(Theme.FONT_BODY_BOLD);
        activityTable.getTableHeader().setBackground(Theme.PASTEL_GREEN_BG);
        activityTable.getTableHeader().setForeground(Theme.FOREST_GREEN);

        // Alignments
        DefaultTableCellRenderer centerRender = new DefaultTableCellRenderer();
        centerRender.setHorizontalAlignment(JLabel.CENTER);
        activityTable.getColumnModel().getColumn(0).setPreferredWidth(60);
        activityTable.getColumnModel().getColumn(0).setCellRenderer(centerRender);
        activityTable.getColumnModel().getColumn(1).setPreferredWidth(180);
        activityTable.getColumnModel().getColumn(2).setPreferredWidth(140);
        activityTable.getColumnModel().getColumn(3).setPreferredWidth(500);

        JScrollPane actScroll = new JScrollPane(activityTable);
        actScroll.setBorder(BorderFactory.createLineBorder(Theme.CARD_BORDER, 1));
        activityTab.add(actScroll, BorderLayout.CENTER);

        tabbedPane.addTab("📜 Daily Activity Logs", activityTab);

        // Tab 2: Plant Scans & Diagnoses History
        JPanel scanTab = new JPanel(new BorderLayout(0, 12));
        scanTab.setOpaque(false);
        scanTab.setBorder(new EmptyBorder(12, 4, 4, 4));

        JPanel scanTop = new JPanel(new BorderLayout());
        scanTop.setOpaque(false);
        JLabel scanHint = new JLabel("Double-click or select a row to view full bilingual diagnosis and treatment details:");
        scanHint.setFont(Theme.FONT_SMALL);
        scanHint.setForeground(Theme.TEXT_MUTED);

        BotanicalButton viewScanBtn = new BotanicalButton("🔍 View Full Scan Details", BotanicalButton.Style.PRIMARY);
        viewScanBtn.setFont(Theme.FONT_SMALL_BOLD);
        viewScanBtn.addActionListener(e -> showScanDetailsModal());

        scanTop.add(scanHint, BorderLayout.WEST);
        scanTop.add(viewScanBtn, BorderLayout.EAST);
        scanTab.add(scanTop, BorderLayout.NORTH);

        String[] scanCols = {"Scan ID", "Date Scanned", "Plant Species", "Diagnosis (English)", "تشخیص (Urdu)", "Remedy Summary"};
        scanTableModel = new DefaultTableModel(scanCols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        scanTable = new JTable(scanTableModel);
        scanTable.setFont(Theme.FONT_BODY);
        scanTable.setRowHeight(28);
        scanTable.getTableHeader().setFont(Theme.FONT_BODY_BOLD);
        scanTable.getTableHeader().setBackground(Theme.PASTEL_GREEN_BG);
        scanTable.getTableHeader().setForeground(Theme.FOREST_GREEN);
        scanTable.getColumnModel().getColumn(0).setPreferredWidth(60);
        scanTable.getColumnModel().getColumn(0).setCellRenderer(centerRender);
        scanTable.getColumnModel().getColumn(1).setPreferredWidth(160);
        scanTable.getColumnModel().getColumn(2).setPreferredWidth(140);
        scanTable.getColumnModel().getColumn(3).setPreferredWidth(180);
        scanTable.getColumnModel().getColumn(4).setPreferredWidth(180);
        scanTable.getColumnModel().getColumn(5).setPreferredWidth(300);

        JScrollPane scanScroll = new JScrollPane(scanTable);
        scanScroll.setBorder(BorderFactory.createLineBorder(Theme.CARD_BORDER, 1));
        scanTab.add(scanScroll, BorderLayout.CENTER);

        tabbedPane.addTab("🔬 Plant Scans & Diagnoses", scanTab);

        add(tabbedPane, BorderLayout.CENTER);
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
        reloadData();
    }

    public void reloadData() {
        if (currentUser == null) return;
        filterActivities();
        loadScans();
    }

    private void filterActivities() {
        activityTableModel.setRowCount(0);
        if (currentUser == null) return;

        String query = activitySearchField.getText().trim();
        String filter = (String) activityFilterCombo.getSelectedItem();

        List<ActivityLog> logs = activityDao.searchActivities(currentUser.getId(), query, filter);
        for (ActivityLog log : logs) {
            activityTableModel.addRow(new Object[]{
                log.getId(),
                log.getTimestamp() != null ? dateFormat.format(log.getTimestamp()) : "N/A",
                log.getActivityType(),
                log.getDescription()
            });
        }
    }

    private void loadScans() {
        scanTableModel.setRowCount(0);
        if (currentUser == null) return;

        this.cachedScans = scanDao.getScansForUser(currentUser.getId());
        for (ScanRecord s : cachedScans) {
            scanTableModel.addRow(new Object[]{
                s.getId(),
                s.getScannedAt() != null ? dateFormat.format(s.getScannedAt()) : "N/A",
                s.getPlantSpecies(),
                s.getProblemEn(),
                s.getProblemUr(),
                s.getRemedyEn()
            });
        }
    }

    private void showScanDetailsModal() {
        int row = scanTable.getSelectedRow();
        if (row < 0 || cachedScans == null || row >= cachedScans.size()) {
            JOptionPane.showMessageDialog(this, "Please select a scan record to view its full details.", "No Row Selected", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        ScanRecord r = cachedScans.get(row);

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Plant Scan Details: " + r.getPlantSpecies(), true);
        dialog.setLayout(new BorderLayout(0, 12));
        dialog.setSize(620, 520);
        dialog.setLocationRelativeTo(this);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(16, 20, 16, 20));
        content.setBackground(Theme.CREAM_BG);

        // Header
        JLabel plantLbl = new JLabel(r.getPlantSpecies() + " — " + (r.getScannedAt() != null ? dateFormat.format(r.getScannedAt()) : ""));
        plantLbl.setFont(Theme.FONT_SUBTITLE);
        plantLbl.setForeground(Theme.FOREST_GREEN);
        content.add(plantLbl);
        content.add(Box.createVerticalStrut(10));

        // Problem Name EN & UR
        content.add(createModalSection("Problem Name (English)", r.getProblemEn(), false));
        content.add(createModalSection("تشخیص (Urdu)", r.getProblemUr(), true));
        content.add(Box.createVerticalStrut(8));

        // Diagnosis / Explanation
        content.add(createModalSection("Explanation (English)", r.getDiagnosisEn(), false));
        content.add(createModalSection("وضاحت (Urdu)", r.getDiagnosisUr(), true));
        content.add(Box.createVerticalStrut(8));

        // Causes
        content.add(createModalSection("Possible Causes (English)", r.getCausesEn(), false));
        content.add(createModalSection("ممکنہ وجوہات (Urdu)", r.getCausesUr(), true));
        content.add(Box.createVerticalStrut(8));

        // Remedies
        content.add(createModalSection("Recommended Treatment (English)", r.getRemedyEn(), false));
        content.add(createModalSection("گھریلو علاج اور طریقہ کار (Urdu)", r.getRemedyUr(), true));
        content.add(Box.createVerticalStrut(8));

        // Prevention
        content.add(createModalSection("Prevention (English)", r.getPreventionEn(), false));
        content.add(createModalSection("بچاؤ کی تدابیر (Urdu)", r.getPreventionUr(), true));

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        dialog.add(scroll, BorderLayout.CENTER);

        JPanel closePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        closePanel.setBackground(Theme.CREAM_BG);
        BotanicalButton closeBtn = new BotanicalButton("Close", BotanicalButton.Style.SECONDARY);
        closeBtn.addActionListener(e -> dialog.dispose());
        closePanel.add(closeBtn);
        dialog.add(closePanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    private JPanel createModalSection(String title, String body, boolean isUrdu) {
        JPanel p = new JPanel(new BorderLayout(0, 2));
        p.setOpaque(false);
        JLabel t = new JLabel(title);
        t.setFont(Theme.FONT_SMALL_BOLD);
        t.setForeground(Theme.FOREST_GREEN);
        p.add(t, BorderLayout.NORTH);

        JTextArea a = isUrdu ? UrduSupport.createUrduTextArea(body != null ? body : "", 13) : new JTextArea(body != null ? body : "");
        if (!isUrdu) {
            a.setFont(Theme.FONT_BODY);
            a.setForeground(Theme.TEXT_DARK);
            a.setLineWrap(true);
            a.setWrapStyleWord(true);
            a.setEditable(false);
            a.setOpaque(false);
        }
        p.add(a, BorderLayout.CENTER);
        return p;
    }
}
