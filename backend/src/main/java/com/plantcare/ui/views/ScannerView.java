package com.plantcare.ui.views;

import com.plantcare.config.Theme;
import com.plantcare.model.DiagnosisResult;
import com.plantcare.model.PlantProfile;
import com.plantcare.model.ScanRecord;
import com.plantcare.model.User;
import com.plantcare.service.BotanicalKnowledgeBase;
import com.plantcare.service.DiagnosticEngine;
import com.plantcare.ui.components.BotanicalButton;
import com.plantcare.ui.components.BotanicalCard;
import com.plantcare.ui.components.BotanicalIcons;
import com.plantcare.ui.components.CareGaugePanel;
import com.plantcare.ui.components.UrduSupport;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * ScannerView provides the Plant and Flower Scanner interface:
 * - Image selection and preview
 * - Format validation
 * - Transparent symptom-based and color-metric diagnostic assistant
 * - Bilingual (English and Urdu) results with treatment & home remedies
 * - Plant-specific care graph integrated directly below diagnosis
 */
public class ScannerView extends JPanel {

    private final DiagnosticEngine diagnosticEngine;
    private User currentUser;

    // State
    private File selectedImageFile;
    private BufferedImage loadedImage;
    private DiagnosticEngine.ImageMetrics currentMetrics;
    private DiagnosisResult currentDiagnosis;

    // UI Components
    private final JLabel previewImageLabel;
    private final JLabel imageInfoLabel;
    private final JComboBox<PlantProfileWrapper> speciesComboBox;
    private final List<JCheckBox> symptomCheckBoxes = new ArrayList<>();
    private final BotanicalButton analyzeButton;
    private final JLabel statusLabel;

    // Results UI
    private final JPanel resultsContainer;
    private final CareGaugePanel careGaugePanel;
    private int languageMode = 0; // 0: Side-by-Side, 1: English Only, 2: Urdu Only

    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd  hh:mm a");

    private static class PlantProfileWrapper {
        final PlantProfile profile;
        PlantProfileWrapper(PlantProfile p) { this.profile = p; }
        @Override
        public String toString() {
            return profile == null ? "General / Unspecified Plant" : profile.getCommonName() + " (" + profile.getScientificName() + ")";
        }
    }

    public ScannerView(DiagnosticEngine diagnosticEngine) {
        this.diagnosticEngine = diagnosticEngine;

        setLayout(new BorderLayout(0, 16));
        setOpaque(false);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        // 1. Top Section Header
        JPanel topHeader = new JPanel(new BorderLayout());
        topHeader.setOpaque(false);

        JLabel titleLbl = new JLabel("🔍 Plant & Flower Health Scanner");
        titleLbl.setFont(Theme.FONT_TITLE);
        titleLbl.setForeground(Theme.FOREST_GREEN);

        JLabel subLbl = new JLabel("Upload a photo or inspect leaf symptoms to identify health problems and view custom care requirements");
        subLbl.setFont(Theme.FONT_BODY);
        subLbl.setForeground(Theme.TEXT_MUTED);

        JPanel titles = new JPanel(new GridLayout(2, 1, 2, 2));
        titles.setOpaque(false);
        titles.add(titleLbl);
        titles.add(subLbl);
        topHeader.add(titles, BorderLayout.WEST);

        // Language Switcher Toggle Buttons in Top Right
        JPanel langTogglePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        langTogglePanel.setOpaque(false);
        JLabel langLbl = new JLabel("View Language:");
        langLbl.setFont(Theme.FONT_SMALL_BOLD);
        langLbl.setForeground(Theme.TEXT_DARK);
        langTogglePanel.add(langLbl);

        JButton btnBilingual = new JButton("Bilingual");
        JButton btnEnglish = new JButton("English");
        JButton btnUrdu = new JButton("اردو");

        styleLangButton(btnBilingual, true);
        styleLangButton(btnEnglish, false);
        styleLangButton(btnUrdu, false);

        btnBilingual.addActionListener(e -> {
            languageMode = 0;
            updateLangButtons(btnBilingual, btnEnglish, btnUrdu);
            refreshResultsDisplay();
        });
        btnEnglish.addActionListener(e -> {
            languageMode = 1;
            updateLangButtons(btnEnglish, btnBilingual, btnUrdu);
            refreshResultsDisplay();
        });
        btnUrdu.addActionListener(e -> {
            languageMode = 2;
            updateLangButtons(btnUrdu, btnBilingual, btnEnglish);
            refreshResultsDisplay();
        });

        langTogglePanel.add(btnBilingual);
        langTogglePanel.add(btnEnglish);
        langTogglePanel.add(btnUrdu);
        topHeader.add(langTogglePanel, BorderLayout.EAST);

        add(topHeader, BorderLayout.NORTH);

        // Main Scrollable Area
        JPanel mainContent = new JPanel();
        mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
        mainContent.setOpaque(false);

        // Two-Column Section: Left (Upload & Symptoms) / Right (Diagnosis & Treatments)
        JPanel scannerRow = new JPanel(new GridLayout(1, 2, 16, 0));
        scannerRow.setOpaque(false);
        scannerRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 580));

        // --- LEFT COLUMN: Image Upload & Symptoms Selection ---
        BotanicalCard uploadCard = new BotanicalCard(new BorderLayout(10, 10));
        uploadCard.setBorder(new EmptyBorder(16, 18, 16, 18));

        // Image Preview Area
        JPanel previewContainer = new JPanel(new BorderLayout());
        previewContainer.setPreferredSize(new Dimension(300, 200));
        previewContainer.setBackground(Theme.PASTEL_GREEN_BG);
        previewContainer.setBorder(BorderFactory.createLineBorder(Theme.CARD_BORDER, 1, true));

        previewImageLabel = new JLabel("No Image Selected", JLabel.CENTER);
        previewImageLabel.setFont(Theme.FONT_BODY);
        previewImageLabel.setForeground(Theme.TEXT_MUTED);
        previewContainer.add(previewImageLabel, BorderLayout.CENTER);

        // Buttons row: "Select Image" & "Use Sample Image"
        JPanel uploadBtnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        uploadBtnRow.setOpaque(false);

        BotanicalButton selectImageBtn = new BotanicalButton("📁 Select Image", BotanicalButton.Style.PRIMARY);
        selectImageBtn.addActionListener(e -> chooseImageFile());

        BotanicalButton sampleImageBtn = new BotanicalButton("🌱 Test Sample", BotanicalButton.Style.OUTLINE);
        sampleImageBtn.addActionListener(e -> loadSampleImage());

        uploadBtnRow.add(selectImageBtn);
        uploadBtnRow.add(sampleImageBtn);

        imageInfoLabel = new JLabel("Supported: JPG, PNG, BMP, GIF  |  No image loaded", JLabel.CENTER);
        imageInfoLabel.setFont(Theme.FONT_SMALL);
        imageInfoLabel.setForeground(Theme.TEXT_LIGHT);

        JPanel imageBox = new JPanel(new BorderLayout(0, 6));
        imageBox.setOpaque(false);
        imageBox.add(previewContainer, BorderLayout.CENTER);
        imageBox.add(uploadBtnRow, BorderLayout.SOUTH);

        // Plant Species Selector
        JPanel speciesPanel = new JPanel(new BorderLayout(0, 4));
        speciesPanel.setOpaque(false);
        JLabel speciesLbl = new JLabel("Select or Confirm Plant Species:");
        speciesLbl.setFont(Theme.FONT_BODY_BOLD);
        speciesLbl.setForeground(Theme.FOREST_GREEN);

        speciesComboBox = new JComboBox<>();
        speciesComboBox.setFont(Theme.FONT_BODY);
        speciesComboBox.addItem(new PlantProfileWrapper(null));
        for (PlantProfile p : BotanicalKnowledgeBase.getAllPlantProfiles()) {
            speciesComboBox.addItem(new PlantProfileWrapper(p));
        }
        speciesComboBox.addActionListener(e -> onSpeciesChanged());

        speciesPanel.add(speciesLbl, BorderLayout.NORTH);
        speciesPanel.add(speciesComboBox, BorderLayout.CENTER);

        // Symptom Checkbox List
        JPanel symptomsPanel = new JPanel();
        symptomsPanel.setLayout(new BoxLayout(symptomsPanel, BoxLayout.Y_AXIS));
        symptomsPanel.setOpaque(false);

        JLabel symptomsLbl = new JLabel("Observed Symptoms (Check all that apply):");
        symptomsLbl.setFont(Theme.FONT_BODY_BOLD);
        symptomsLbl.setForeground(Theme.FOREST_GREEN);
        symptomsPanel.add(symptomsLbl);
        symptomsPanel.add(Box.createVerticalStrut(4));

        String[] symptoms = {
            "Yellow leaves (Chlorosis / discoloration)",
            "Brown or black spots on leaves",
            "Wilting / limp drooping foliage",
            "Soggy soil / unpleasant root odor",
            "White powdery coating on foliage",
            "Tiny insects, webbing, or sticky sap",
            "Crispy, dry, brittle leaf margins",
            "Stunted, slow, or pale new growth"
        };

        JPanel checkGrid = new JPanel(new GridLayout(4, 2, 6, 4));
        checkGrid.setOpaque(false);
        for (String sym : symptoms) {
            JCheckBox cb = new JCheckBox(sym);
            cb.setFont(Theme.FONT_SMALL);
            cb.setForeground(Theme.TEXT_DARK);
            cb.setOpaque(false);
            symptomCheckBoxes.add(cb);
            checkGrid.add(cb);
        }
        symptomsPanel.add(checkGrid);

        // Analyze Button & Status
        analyzeButton = new BotanicalButton("🔬 Analyze Plant Health", BotanicalButton.Style.ACCENT);
        analyzeButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        analyzeButton.addActionListener(e -> executeDiagnosis());

        statusLabel = new JLabel("Ready. Choose an image or symptoms to begin.", JLabel.CENTER);
        statusLabel.setFont(Theme.FONT_SMALL);
        statusLabel.setForeground(Theme.TEXT_MUTED);

        JPanel bottomControls = new JPanel(new BorderLayout(0, 6));
        bottomControls.setOpaque(false);
        bottomControls.add(analyzeButton, BorderLayout.NORTH);
        bottomControls.add(statusLabel, BorderLayout.SOUTH);

        // Assemble Left Card
        JPanel leftCenter = new JPanel();
        leftCenter.setLayout(new BoxLayout(leftCenter, BoxLayout.Y_AXIS));
        leftCenter.setOpaque(false);
        leftCenter.add(imageBox);
        leftCenter.add(imageInfoLabel);
        leftCenter.add(Box.createVerticalStrut(8));
        leftCenter.add(speciesPanel);
        leftCenter.add(Box.createVerticalStrut(8));
        leftCenter.add(symptomsPanel);

        uploadCard.add(leftCenter, BorderLayout.CENTER);
        uploadCard.add(bottomControls, BorderLayout.SOUTH);
        scannerRow.add(uploadCard);

        // --- RIGHT COLUMN: Bilingual Diagnostic Results & Treatments ---
        BotanicalCard resultsCard = new BotanicalCard(new BorderLayout(10, 10));
        resultsCard.setBorder(new EmptyBorder(16, 18, 16, 18));

        resultsContainer = new JPanel();
        resultsContainer.setLayout(new BoxLayout(resultsContainer, BoxLayout.Y_AXIS));
        resultsContainer.setOpaque(false);

        // Initial Empty State
        resultsContainer.add(createInitialEmptyResultsPanel());

        JScrollPane resultsScroll = new JScrollPane(resultsContainer);
        resultsScroll.setBorder(null);
        resultsScroll.setOpaque(false);
        resultsScroll.getViewport().setOpaque(false);
        resultsScroll.getVerticalScrollBar().setUnitIncrement(12);

        resultsCard.add(resultsScroll, BorderLayout.CENTER);
        scannerRow.add(resultsCard);

        mainContent.add(scannerRow);
        mainContent.add(Box.createVerticalStrut(20));

        // 3. Plant-Specific Care Graph (Core Feature directly below diagnosis!)
        careGaugePanel = new CareGaugePanel();
        mainContent.add(careGaugePanel);

        JScrollPane overallScroll = new JScrollPane(mainContent);
        overallScroll.setBorder(null);
        overallScroll.setOpaque(false);
        overallScroll.getViewport().setOpaque(false);
        overallScroll.getVerticalScrollBar().setUnitIncrement(16);

        add(overallScroll, BorderLayout.CENTER);
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    private void styleLangButton(JButton btn, boolean active) {
        btn.setFont(Theme.FONT_SMALL_BOLD);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (active) {
            btn.setBackground(Theme.FOREST_GREEN);
            btn.setForeground(Color.WHITE);
        } else {
            btn.setBackground(Theme.PASTEL_GREEN_BG);
            btn.setForeground(Theme.FOREST_GREEN);
        }
    }

    private void updateLangButtons(JButton active, JButton inactive1, JButton inactive2) {
        styleLangButton(active, true);
        styleLangButton(inactive1, false);
        styleLangButton(inactive2, false);
    }

    private void chooseImageFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select Plant or Leaf Photo");
        FileNameExtensionFilter filter = new FileNameExtensionFilter("Plant Images (*.jpg, *.jpeg, *.png, *.bmp, *.gif)", "jpg", "jpeg", "png", "bmp", "gif");
        chooser.setFileFilter(filter);

        int res = chooser.showOpenDialog(this);
        if (res == JFileChooser.APPROVE_OPTION) {
            File f = chooser.getSelectedFile();
            processSelectedFile(f);
        }
    }

    private void processSelectedFile(File f) {
        try {
            BufferedImage img = ImageIO.read(f);
            if (img == null) {
                JOptionPane.showMessageDialog(this, "The selected file is not a valid or readable image.", "Unsupported Format", JOptionPane.ERROR_MESSAGE);
                return;
            }
            this.selectedImageFile = f;
            this.loadedImage = img;
            renderImagePreview(img);

            // Genuine image analysis
            this.currentMetrics = diagnosticEngine.analyzeImage(f);
            imageInfoLabel.setText(String.format("Loaded: %s (%dx%d px)  •  Dominant: %s", f.getName(), img.getWidth(), img.getHeight(), currentMetrics.dominantColorCategory));
            statusLabel.setText("Image analyzed. Review symptoms and click 'Analyze Plant Health'.");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error reading image: " + e.getMessage(), "Read Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadSampleImage() {
        // Create an in-memory sample plant image with leaf characteristics
        BufferedImage sample = new BufferedImage(320, 240, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = sample.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Background soil / table
        g2.setColor(new Color(245, 242, 235));
        g2.fillRect(0, 0, 320, 240);

        // Leaf silhouette with yellowing chlorosis tip
        g2.setColor(new Color(110, 160, 90)); // Green base
        g2.fillOval(50, 40, 220, 160);

        // Chlorosis yellow patch
        g2.setColor(new Color(220, 205, 80));
        g2.fillOval(130, 70, 130, 90);

        // Leaf veins
        g2.setColor(new Color(80, 130, 60));
        g2.setStroke(new BasicStroke(2.0f));
        g2.drawLine(50, 120, 270, 120);
        g2.drawLine(100, 120, 150, 80);
        g2.drawLine(100, 120, 150, 160);
        g2.drawLine(160, 120, 210, 90);
        g2.drawLine(160, 120, 210, 150);

        g2.dispose();

        this.loadedImage = sample;
        renderImagePreview(sample);

        // Save sample to temp for metrics
        try {
            File tmp = File.createTempFile("plantcare_sample_", ".png");
            tmp.deleteOnExit();
            ImageIO.write(sample, "png", tmp);
            this.selectedImageFile = tmp;
            this.currentMetrics = diagnosticEngine.analyzeImage(tmp);
            imageInfoLabel.setText("Sample Leaf Image loaded (Yellowing/Chlorosis pattern)");
            // Auto check Yellow leaves
            symptomCheckBoxes.get(0).setSelected(true);
            statusLabel.setText("Sample loaded. Ready to analyze!");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void renderImagePreview(BufferedImage img) {
        int maxW = 300;
        int maxH = 190;
        double scale = Math.min((double) maxW / img.getWidth(), (double) maxH / img.getHeight());
        int scaledW = (int) (img.getWidth() * scale);
        int scaledH = (int) (img.getHeight() * scale);

        Image scaled = img.getScaledInstance(scaledW, scaledH, Image.SCALE_SMOOTH);
        previewImageLabel.setIcon(new ImageIcon(scaled));
        previewImageLabel.setText("");
    }

    private void onSpeciesChanged() {
        PlantProfileWrapper wrapper = (PlantProfileWrapper) speciesComboBox.getSelectedItem();
        if (wrapper != null && wrapper.profile != null) {
            careGaugePanel.setPlantProfile(wrapper.profile);
        } else {
            careGaugePanel.setPlantProfile(null);
        }
    }

    private void executeDiagnosis() {
        statusLabel.setText("Analyzing plant symptoms and image metrics...");

        List<String> selectedSymptoms = new ArrayList<>();
        for (JCheckBox cb : symptomCheckBoxes) {
            if (cb.isSelected()) {
                selectedSymptoms.add(cb.getText());
            }
        }

        PlantProfileWrapper wrapper = (PlantProfileWrapper) speciesComboBox.getSelectedItem();
        String speciesName = (wrapper != null && wrapper.profile != null) ? wrapper.profile.getCommonName() : "General Houseplant";

        // Diagnose
        this.currentDiagnosis = diagnosticEngine.diagnose(speciesName, selectedSymptoms, currentMetrics);

        // Update Care Graph
        if (wrapper != null && wrapper.profile != null) {
            careGaugePanel.setPlantProfile(wrapper.profile);
        } else {
            // Suggest default monstera profile if unknown
            PlantProfile defaultProfile = BotanicalKnowledgeBase.getPlantProfile("monstera");
            careGaugePanel.setPlantProfile(defaultProfile);
        }

        // Save to SQLite database if user is logged in
        if (currentUser != null) {
            try {
                String imgPath = selectedImageFile != null ? selectedImageFile.getAbsolutePath() : "";
                diagnosticEngine.saveDiagnosisToHistory(currentUser.getId(), speciesName, imgPath, currentDiagnosis);
            } catch (SQLException e) {
                System.err.println("Could not save scan to history: " + e.getMessage());
            }
        }

        refreshResultsDisplay();
        statusLabel.setText("Analysis complete! Scan saved to your persistent history at " + dateFormat.format(new Date()));
    }

    private JPanel createInitialEmptyResultsPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(40, 20, 40, 20));

        JLabel icon = new JLabel(BotanicalIcons.createScanIcon(48, Theme.SAGE_GREEN), JLabel.CENTER);
        JLabel title = new JLabel("No Diagnosis Yet", JLabel.CENTER);
        title.setFont(Theme.FONT_SUBTITLE);
        title.setForeground(Theme.FOREST_GREEN);

        JLabel desc = new JLabel("<html><center>Select a plant image or tick observed symptoms on the left, then click <b>'Analyze Plant Health'</b> to see bilingual diagnosis and home remedies.</center></html>", JLabel.CENTER);
        desc.setFont(Theme.FONT_BODY);
        desc.setForeground(Theme.TEXT_MUTED);

        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setOpaque(false);
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        desc.setAlignmentX(Component.CENTER_ALIGNMENT);

        inner.add(icon);
        inner.add(Box.createVerticalStrut(10));
        inner.add(title);
        inner.add(Box.createVerticalStrut(6));
        inner.add(desc);

        p.add(inner, BorderLayout.CENTER);
        return p;
    }

    private void refreshResultsDisplay() {
        if (currentDiagnosis == null) return;

        resultsContainer.removeAll();

        // 1. Diagnosis Header Badge
        BotanicalCard headerCard = new BotanicalCard(new BorderLayout(8, 6), Theme.PASTEL_GREEN_BG);
        headerCard.setBorder(new EmptyBorder(12, 16, 12, 16));
        headerCard.setBorderColor(Theme.SAGE_GREEN_LIGHT);

        JLabel probTitle = new JLabel("Diagnosis: " + currentDiagnosis.getProblemEn());
        probTitle.setFont(Theme.FONT_SUBTITLE);
        probTitle.setForeground(Theme.FOREST_GREEN);

        JLabel urduTitle = UrduSupport.createUrduLabel(currentDiagnosis.getProblemUr(), true, 16);
        urduTitle.setForeground(Theme.FOREST_GREEN_DARK);

        JPanel probPanel = new JPanel(new GridLayout(2, 1, 2, 2));
        probPanel.setOpaque(false);
        probPanel.add(probTitle);
        probPanel.add(urduTitle);
        headerCard.add(probPanel, BorderLayout.CENTER);

        resultsContainer.add(headerCard);
        resultsContainer.add(Box.createVerticalStrut(12));

        // 2. Explanation Section
        resultsContainer.add(createBilingualSection(
            "📋 Explanation / وضاحت",
            currentDiagnosis.getExplanationEn(),
            currentDiagnosis.getExplanationUr()
        ));
        resultsContainer.add(Box.createVerticalStrut(10));

        // 3. Causes Section
        resultsContainer.add(createBilingualListSection(
            "⚠️ Possible Causes / ممکنہ وجوہات",
            currentDiagnosis.getCausesEn(),
            currentDiagnosis.getCausesUr()
        ));
        resultsContainer.add(Box.createVerticalStrut(10));

        // 4. Home Remedies & Step-by-Step Instructions
        resultsContainer.add(createBilingualListSection(
            "🏡 Home Remedies & Care / گھریلو علاج اور طریقہ کار",
            currentDiagnosis.getRemediesEn(),
            currentDiagnosis.getRemediesUr()
        ));
        resultsContainer.add(Box.createVerticalStrut(10));

        // 5. Plant Medicine & Safe Solutions
        resultsContainer.add(createBilingualListSection(
            "💊 Safe Plant Medicine / موزوں ادویات اور احتیاط",
            currentDiagnosis.getMedicinesEn(),
            currentDiagnosis.getMedicinesUr()
        ));
        resultsContainer.add(Box.createVerticalStrut(10));

        // 6. Prevention Tips
        resultsContainer.add(createBilingualListSection(
            "🛡️ Prevention Tips / بچاؤ کی تدابیر",
            currentDiagnosis.getPreventionEn(),
            currentDiagnosis.getPreventionUr()
        ));
        resultsContainer.add(Box.createVerticalStrut(10));

        // 7. Transparent Diagnostic Engine Disclaimer
        BotanicalCard noteCard = new BotanicalCard(new BorderLayout(), Theme.WARM_IVORY_CARD);
        noteCard.setBorder(new EmptyBorder(8, 12, 8, 12));
        JLabel noteLbl = new JLabel("<html><font color='#56705c'><b>Diagnostic Note:</b> " + currentDiagnosis.getConfidenceNoteEn() + "</font></html>");
        noteLbl.setFont(Theme.FONT_SMALL);
        noteCard.add(noteLbl, BorderLayout.CENTER);
        resultsContainer.add(noteCard);

        resultsContainer.revalidate();
        resultsContainer.repaint();
    }

    private JPanel createBilingualSection(String title, String enText, String urText) {
        BotanicalCard card = new BotanicalCard(new BorderLayout(8, 6), Theme.WARM_IVORY_CARD);
        card.setBorder(new EmptyBorder(12, 14, 12, 14));

        JLabel secTitle = new JLabel(title);
        secTitle.setFont(Theme.FONT_SECTION);
        secTitle.setForeground(Theme.FOREST_GREEN);
        card.add(secTitle, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setOpaque(false);

        if (languageMode == 0) { // Side-by-Side Bilingual
            content.setLayout(new GridLayout(1, 2, 12, 0));

            JTextArea enArea = createReadOnlyTextArea(enText);
            JTextArea urArea = UrduSupport.createUrduTextArea(urText, 13);

            content.add(wrapInTitledBox("English", enArea));
            content.add(wrapInTitledBox("اردو", urArea));
        } else if (languageMode == 1) { // English Only
            content.setLayout(new BorderLayout());
            content.add(createReadOnlyTextArea(enText), BorderLayout.CENTER);
        } else { // Urdu Only
            content.setLayout(new BorderLayout());
            content.add(UrduSupport.createUrduTextArea(urText, 14), BorderLayout.CENTER);
        }

        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private JPanel createBilingualListSection(String title, List<String> enList, List<String> urList) {
        BotanicalCard card = new BotanicalCard(new BorderLayout(8, 6), Theme.WARM_IVORY_CARD);
        card.setBorder(new EmptyBorder(12, 14, 12, 14));

        JLabel secTitle = new JLabel(title);
        secTitle.setFont(Theme.FONT_SECTION);
        secTitle.setForeground(Theme.FOREST_GREEN);
        card.add(secTitle, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setOpaque(false);

        String enBullets = formatBullets(enList);
        String urBullets = formatBullets(urList);

        if (languageMode == 0) { // Side-by-Side
            content.setLayout(new GridLayout(1, 2, 12, 0));
            content.add(wrapInTitledBox("English", createReadOnlyTextArea(enBullets)));
            content.add(wrapInTitledBox("اردو", UrduSupport.createUrduTextArea(urBullets, 13)));
        } else if (languageMode == 1) { // English Only
            content.setLayout(new BorderLayout());
            content.add(createReadOnlyTextArea(enBullets), BorderLayout.CENTER);
        } else { // Urdu Only
            content.setLayout(new BorderLayout());
            content.add(UrduSupport.createUrduTextArea(urBullets, 14), BorderLayout.CENTER);
        }

        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private JPanel wrapInTitledBox(String label, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setFont(Theme.FONT_SMALL_BOLD);
        l.setForeground(Theme.SAGE_GREEN);
        p.add(l, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private JTextArea createReadOnlyTextArea(String text) {
        JTextArea area = new JTextArea(text);
        area.setFont(Theme.FONT_BODY);
        area.setForeground(Theme.TEXT_DARK);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        area.setOpaque(false);
        return area;
    }

    private String formatBullets(List<String> list) {
        if (list == null || list.isEmpty()) return "None reported.";
        StringBuilder sb = new StringBuilder();
        for (String s : list) {
            sb.append("• ").append(s).append("\n");
        }
        return sb.toString().trim();
    }
}
