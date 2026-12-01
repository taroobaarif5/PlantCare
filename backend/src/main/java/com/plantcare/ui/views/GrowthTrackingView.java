package com.plantcare.ui.views;

import com.plantcare.config.Theme;
import com.plantcare.db.ActivityDao;
import com.plantcare.db.GrowthDao;
import com.plantcare.db.PlantDao;
import com.plantcare.model.GrowthRecord;
import com.plantcare.model.Plant;
import com.plantcare.model.User;
import com.plantcare.service.BotanicalKnowledgeBase;
import com.plantcare.ui.components.BotanicalButton;
import com.plantcare.ui.components.BotanicalCard;
import com.plantcare.ui.components.BotanicalIcons;
import com.plantcare.ui.components.GrowthChartPanel;
import java.awt.*;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * GrowthTrackingView allows users to track and plot actual plant height
 * measurements over time. Never generates fabricated data.
 */
public class GrowthTrackingView extends JPanel {

    private final PlantDao plantDao;
    private final GrowthDao growthDao;
    private final ActivityDao activityDao;
    private User currentUser;

    // UI elements
    private final JComboBox<PlantWrapper> plantComboBox;
    private final GrowthChartPanel growthChartPanel;
    private final JTable historyTable;
    private final DefaultTableModel tableModel;

    // Form inputs
    private final JTextField heightField;
    private final JComboBox<String> statusCombo;
    private final JTextField notesField;
    private final JLabel formStatusLabel;

    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm a");

    private static class PlantWrapper {
        final Plant plant;
        PlantWrapper(Plant p) { this.plant = p; }
        @Override
        public String toString() {
            return plant == null ? "Select a Plant..." : plant.getPlantName() + (plant.getScientificName() != null && !plant.getScientificName().isEmpty() ? " (" + plant.getScientificName() + ")" : "");
        }
    }

    public GrowthTrackingView() {
        this.plantDao = new PlantDao();
        this.growthDao = new GrowthDao();
        this.activityDao = new ActivityDao();

        setLayout(new BorderLayout(0, 16));
        setOpaque(false);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        // 1. Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel titleLbl = new JLabel("🌱 Plant Growth Progress Tracker");
        titleLbl.setFont(Theme.FONT_TITLE);
        titleLbl.setForeground(Theme.FOREST_GREEN);

        JLabel subLbl = new JLabel("Record physical height measurements over time to generate your plant's authentic growth trajectory curve");
        subLbl.setFont(Theme.FONT_BODY);
        subLbl.setForeground(Theme.TEXT_MUTED);

        JPanel titles = new JPanel(new GridLayout(2, 1, 2, 2));
        titles.setOpaque(false);
        titles.add(titleLbl);
        titles.add(subLbl);
        headerPanel.add(titles, BorderLayout.WEST);

        BotanicalButton addPlantBtn = new BotanicalButton("➕ Register New Plant", BotanicalButton.Style.SECONDARY);
        addPlantBtn.addActionListener(e -> showRegisterPlantDialog());
        headerPanel.add(addPlantBtn, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // Content
        JPanel mainContent = new JPanel();
        mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
        mainContent.setOpaque(false);

        // 2. Active Plant Selector Bar Card
        BotanicalCard plantBar = new BotanicalCard(new BorderLayout(12, 6), Theme.WARM_IVORY_CARD);
        plantBar.setBorder(new EmptyBorder(12, 16, 12, 16));

        JPanel selectorRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        selectorRow.setOpaque(false);

        JLabel selectLbl = new JLabel("Tracking Plant:");
        selectLbl.setFont(Theme.FONT_BODY_BOLD);
        selectLbl.setForeground(Theme.FOREST_GREEN);

        plantComboBox = new JComboBox<>();
        plantComboBox.setFont(Theme.FONT_BODY);
        plantComboBox.setPreferredSize(new Dimension(300, 32));
        plantComboBox.addActionListener(e -> reloadPlantData());

        selectorRow.add(selectLbl);
        selectorRow.add(plantComboBox);
        plantBar.add(selectorRow, BorderLayout.CENTER);

        mainContent.add(plantBar);
        mainContent.add(Box.createVerticalStrut(14));

        // 3. Two-Column Row: Left (Growth Chart) / Right (Add Measurement Form)
        JPanel chartAndFormRow = new JPanel(new GridLayout(1, 2, 16, 0));
        chartAndFormRow.setOpaque(false);
        chartAndFormRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));

        // Growth Chart Card
        BotanicalCard chartCard = new BotanicalCard(new BorderLayout(0, 8), Theme.WARM_IVORY_CARD);
        chartCard.setBorder(new EmptyBorder(12, 14, 12, 14));
        growthChartPanel = new GrowthChartPanel();
        chartCard.add(growthChartPanel, BorderLayout.CENTER);
        chartAndFormRow.add(chartCard);

        // Add Measurement Card
        BotanicalCard formCard = new BotanicalCard(new BorderLayout(0, 10), Theme.WARM_IVORY_CARD);
        formCard.setBorder(new EmptyBorder(16, 18, 16, 18));

        JLabel formTitle = new JLabel("📏 Log New Height Measurement");
        formTitle.setFont(Theme.FONT_SECTION);
        formTitle.setForeground(Theme.FOREST_GREEN);
        formCard.add(formTitle, BorderLayout.NORTH);

        JPanel formGrid = new JPanel();
        formGrid.setLayout(new BoxLayout(formGrid, BoxLayout.Y_AXIS));
        formGrid.setOpaque(false);

        // Height Field
        heightField = new JTextField();
        formGrid.add(createInputRow("Height in cm (e.g., 24.5):", heightField));

        // Health Status Combo
        String[] statuses = {"Healthy & Thriving", "Normal Growth", "Slow Growth / Dormant", "Recovering", "Signs of Stress"};
        statusCombo = new JComboBox<>(statuses);
        formGrid.add(createInputRow("Current Health Condition:", statusCombo));

        // Notes Field
        notesField = new JTextField();
        formGrid.add(createInputRow("Care Notes / Observations:", notesField));

        formStatusLabel = new JLabel("Enter height and click 'Save Measurement'");
        formStatusLabel.setFont(Theme.FONT_SMALL);
        formStatusLabel.setForeground(Theme.TEXT_MUTED);

        BotanicalButton saveMeasurementBtn = new BotanicalButton("Save Measurement", BotanicalButton.Style.PRIMARY);
        saveMeasurementBtn.addActionListener(e -> saveMeasurement());

        JPanel formBottom = new JPanel(new BorderLayout(0, 6));
        formBottom.setOpaque(false);
        formBottom.add(saveMeasurementBtn, BorderLayout.NORTH);
        formBottom.add(formStatusLabel, BorderLayout.SOUTH);

        formCard.add(formGrid, BorderLayout.CENTER);
        formCard.add(formBottom, BorderLayout.SOUTH);
        chartAndFormRow.add(formCard);

        mainContent.add(chartAndFormRow);
        mainContent.add(Box.createVerticalStrut(18));

        // 4. Growth Log History Table
        BotanicalCard tableCard = new BotanicalCard(new BorderLayout(0, 8), Theme.WARM_IVORY_CARD);
        tableCard.setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel tableHeader = new JPanel(new BorderLayout());
        tableHeader.setOpaque(false);
        JLabel tableTitle = new JLabel("📋 Measurement Records History");
        tableTitle.setFont(Theme.FONT_SECTION);
        tableTitle.setForeground(Theme.FOREST_GREEN);

        BotanicalButton deleteBtn = new BotanicalButton("Delete Selected Record", BotanicalButton.Style.OUTLINE);
        deleteBtn.setFont(Theme.FONT_SMALL_BOLD);
        deleteBtn.addActionListener(e -> deleteSelectedRecord());

        tableHeader.add(tableTitle, BorderLayout.WEST);
        tableHeader.add(deleteBtn, BorderLayout.EAST);
        tableCard.add(tableHeader, BorderLayout.NORTH);

        String[] cols = {"Record ID", "Date & Time", "Height (cm)", "Condition", "Care Notes"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        historyTable = new JTable(tableModel);
        historyTable.setFont(Theme.FONT_BODY);
        historyTable.setRowHeight(26);
        historyTable.getTableHeader().setFont(Theme.FONT_BODY_BOLD);
        historyTable.getTableHeader().setBackground(Theme.PASTEL_GREEN_BG);
        historyTable.getTableHeader().setForeground(Theme.FOREST_GREEN);
        historyTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Center align numerical ID and height
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        historyTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        historyTable.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);

        JScrollPane tableScroll = new JScrollPane(historyTable);
        tableScroll.setPreferredSize(new Dimension(Integer.MAX_VALUE, 160));
        tableScroll.setBorder(BorderFactory.createLineBorder(Theme.CARD_BORDER, 1));
        tableCard.add(tableScroll, BorderLayout.CENTER);

        mainContent.add(tableCard);

        JScrollPane overallScroll = new JScrollPane(mainContent);
        overallScroll.setBorder(null);
        overallScroll.setOpaque(false);
        overallScroll.getViewport().setOpaque(false);
        overallScroll.getVerticalScrollBar().setUnitIncrement(16);

        add(overallScroll, BorderLayout.CENTER);
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
        refreshPlantsList();
    }

    public void refreshPlantsList() {
        plantComboBox.removeAllItems();
        if (currentUser == null) return;

        List<Plant> plants = plantDao.getPlantsForUser(currentUser.getId());
        if (plants.isEmpty()) {
            plantComboBox.addItem(new PlantWrapper(null));
        } else {
            for (Plant p : plants) {
                plantComboBox.addItem(new PlantWrapper(p));
            }
        }
        reloadPlantData();
    }

    private void reloadPlantData() {
        tableModel.setRowCount(0);
        PlantWrapper wrapper = (PlantWrapper) plantComboBox.getSelectedItem();
        if (wrapper == null || wrapper.plant == null || currentUser == null) {
            growthChartPanel.setRecords(null);
            return;
        }

        List<GrowthRecord> records = growthDao.getGrowthRecordsForPlant(wrapper.plant.getId(), currentUser.getId());
        growthChartPanel.setRecords(records);

        for (GrowthRecord r : records) {
            tableModel.addRow(new Object[]{
                r.getId(),
                r.getRecordedAt() != null ? dateFormat.format(r.getRecordedAt()) : "N/A",
                String.format("%.1f cm", r.getHeightCm()),
                r.getHealthStatus(),
                r.getNotes()
            });
        }
    }

    private void saveMeasurement() {
        if (currentUser == null) return;
        PlantWrapper wrapper = (PlantWrapper) plantComboBox.getSelectedItem();
        if (wrapper == null || wrapper.plant == null) {
            JOptionPane.showMessageDialog(this, "Please register or select a plant first.", "No Plant Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String hStr = heightField.getText().trim();
        if (hStr.isEmpty()) {
            formStatusLabel.setText("Please enter the height in cm.");
            return;
        }

        try {
            double height = Double.parseDouble(hStr);
            if (height <= 0 || height > 2000) {
                formStatusLabel.setText("Please enter a realistic height (1 - 2000 cm).");
                return;
            }

            String status = (String) statusCombo.getSelectedItem();
            String notes = notesField.getText().trim();

            GrowthRecord record = new GrowthRecord();
            record.setUserId(currentUser.getId());
            record.setPlantId(wrapper.plant.getId());
            record.setHeightCm(height);
            record.setHealthStatus(status);
            record.setNotes(notes);

            growthDao.addGrowthRecord(record);
            activityDao.log(currentUser.getId(), "GROWTH_LOGGED", "Logged " + height + " cm for " + wrapper.plant.getPlantName());

            heightField.setText("");
            notesField.setText("");
            formStatusLabel.setText("Measurement saved successfully!");
            reloadPlantData();
        } catch (NumberFormatException e) {
            formStatusLabel.setText("Invalid number format. Please enter a number (e.g. 18.5).");
        } catch (SQLException e) {
            formStatusLabel.setText("Database error: " + e.getMessage());
        }
    }

    private void deleteSelectedRecord() {
        int row = historyTable.getSelectedRow();
        if (row < 0 || currentUser == null) {
            JOptionPane.showMessageDialog(this, "Please select a record in the table to delete.", "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int recordId = (int) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this measurement?", "Confirm Deletion", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            growthDao.deleteGrowthRecord(recordId, currentUser.getId());
            reloadPlantData();
        }
    }

    private void showRegisterPlantDialog() {
        if (currentUser == null) return;

        JTextField nameField = new JTextField();
        JComboBox<String> speciesDropdown = new JComboBox<>();
        speciesDropdown.addItem("monstera|Monstera Deliciosa");
        speciesDropdown.addItem("snake_plant|Snake Plant");
        speciesDropdown.addItem("peace_lily|Peace Lily");
        speciesDropdown.addItem("golden_pothos|Golden Pothos");
        speciesDropdown.addItem("rose|Garden Rose");
        speciesDropdown.addItem("sweet_basil|Sweet Basil");
        speciesDropdown.addItem("fiddle_leaf_fig|Fiddle Leaf Fig");
        speciesDropdown.addItem("spider_plant|Spider Plant");
        speciesDropdown.addItem("tomato|Tomato Plant");
        speciesDropdown.addItem("lavender|English Lavender");
        speciesDropdown.addItem("succulent|Echeveria Succulent");
        speciesDropdown.addItem("boston_fern|Boston Fern");
        speciesDropdown.addItem("hibiscus|Tropical Hibiscus");
        speciesDropdown.addItem("orchid|Moth Orchid");
        speciesDropdown.addItem("other|Other / Custom Plant");

        JTextField notesField = new JTextField();

        JPanel panel = new JPanel(new GridLayout(3, 2, 8, 8));
        panel.add(new JLabel("Plant Nickname:"));
        panel.add(nameField);
        panel.add(new JLabel("Botanical Species:"));
        panel.add(speciesDropdown);
        panel.add(new JLabel("Initial Notes / Pot Location:"));
        panel.add(notesField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Register New Plant", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a nickname for your plant.", "Name Required", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String selectedItem = (String) speciesDropdown.getSelectedItem();
            String speciesId = selectedItem.split("\\|")[0];
            String speciesName = selectedItem.split("\\|")[1];

            Plant plant = new Plant();
            plant.setUserId(currentUser.getId());
            plant.setPlantName(name);
            plant.setScientificName(speciesName);
            plant.setSpeciesId(speciesId);
            plant.setNotes(notesField.getText().trim());

            try {
                plantDao.addPlant(plant);
                activityDao.log(currentUser.getId(), "PLANT_ADDED", "Registered plant: " + name + " (" + speciesName + ")");
                refreshPlantsList();
                // Select newly added plant
                for (int i = 0; i < plantComboBox.getItemCount(); i++) {
                    PlantWrapper pw = plantComboBox.getItemAt(i);
                    if (pw.plant != null && pw.plant.getPlantName().equals(name)) {
                        plantComboBox.setSelectedIndex(i);
                        break;
                    }
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error saving plant: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private JPanel createInputRow(String labelText, JComponent input) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel l = new JLabel(labelText);
        l.setFont(Theme.FONT_SMALL_BOLD);
        l.setForeground(Theme.TEXT_DARK);
        p.add(l, BorderLayout.NORTH);
        p.add(input, BorderLayout.CENTER);
        return p;
    }
}
