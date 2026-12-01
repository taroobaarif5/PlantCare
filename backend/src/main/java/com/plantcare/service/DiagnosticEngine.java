package com.plantcare.service;

import com.plantcare.db.ActivityDao;
import com.plantcare.db.ScanDao;
import com.plantcare.model.DiagnosisResult;
import com.plantcare.model.ScanRecord;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * Transparent Botanical Diagnostic Engine.
 * Analyzes uploaded plant photos using image color metrics,
 * cross-references user-reported botanical symptoms, and produces
 * bilingual diagnosis and treatment recommendations.
 */
public class DiagnosticEngine {

    public static class ImageMetrics {
        public int width;
        public int height;
        public double greenRatio;
        public double yellowRatio;
        public double brownRatio;
        public double brightness;
        public String dominantColorCategory;

        @Override
        public String toString() {
            return String.format(
                "Image: %dx%d px | Green Vigor: %.1f%% | Chlorosis/Yellow: %.1f%% | Necrotic/Brown: %.1f%%",
                width, height, greenRatio * 100, yellowRatio * 100, brownRatio * 100
            );
        }
    }

    private final ScanDao scanDao;
    private final ActivityDao activityDao;

    public DiagnosticEngine() {
        this.scanDao = new ScanDao();
        this.activityDao = new ActivityDao();
    }

    /**
     * Inspects actual pixels of uploaded image file to calculate color metrics.
     */
    public ImageMetrics analyzeImage(File imageFile) throws IOException {
        if (imageFile == null || !imageFile.exists()) {
            throw new IOException("Image file not found.");
        }
        BufferedImage img = ImageIO.read(imageFile);
        if (img == null) {
            throw new IOException("The selected file is not a supported or readable image format.");
        }

        ImageMetrics metrics = new ImageMetrics();
        metrics.width = img.getWidth();
        metrics.height = img.getHeight();

        long totalPixels = (long) metrics.width * metrics.height;
        long sampleStep = Math.max(1, totalPixels / 50000); // Sample up to 50k pixels for instant responsiveness

        long greenCount = 0;
        long yellowCount = 0;
        long brownCount = 0;
        double totalBrightness = 0;
        long sampledPixels = 0;

        for (int y = 0; y < metrics.height; y += (int) Math.sqrt(sampleStep)) {
            for (int x = 0; x < metrics.width; x += (int) Math.sqrt(sampleStep)) {
                int rgb = img.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;

                sampledPixels++;
                double lum = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0;
                totalBrightness += lum;

                // Check Green foliage dominance
                if (g > r && g > b && g > 60) {
                    greenCount++;
                }
                // Check Yellowing (Chlorosis): R and G high, B low
                else if (r > 130 && g > 130 && Math.abs(r - g) < 45 && b < 100) {
                    yellowCount++;
                }
                // Check Brown/Necrotic spots: R > G > B, darker tone
                else if (r > g && g > b && r < 180 && r > 50 && b < 90) {
                    brownCount++;
                }
            }
        }

        if (sampledPixels == 0) sampledPixels = 1;
        metrics.greenRatio = (double) greenCount / sampledPixels;
        metrics.yellowRatio = (double) yellowCount / sampledPixels;
        metrics.brownRatio = (double) brownCount / sampledPixels;
        metrics.brightness = totalBrightness / sampledPixels;

        if (metrics.greenRatio > 0.4) {
            metrics.dominantColorCategory = "Lush Foliage (Green)";
        } else if (metrics.yellowRatio > 0.15) {
            metrics.dominantColorCategory = "Chlorotic (Yellowing)";
        } else if (metrics.brownRatio > 0.12) {
            metrics.dominantColorCategory = "Necrotic / Browning";
        } else {
            metrics.dominantColorCategory = "Mixed Botanical Pigment";
        }

        return metrics;
    }

    /**
     * Synthesizes image metrics and botanical symptom flags to determine diagnosis.
     */
    public DiagnosisResult diagnose(String plantSpecies, List<String> reportedSymptoms, ImageMetrics metrics) {
        String diagnosisKey = null;

        // If user provided symptoms, match accurately with botanical rules
        if (reportedSymptoms != null && !reportedSymptoms.isEmpty()) {
            for (String symptom : reportedSymptoms) {
                if (symptom == null) continue;
                String s = symptom.toLowerCase().trim();
                if (s.isEmpty() || s.equals("healthy foliage") || s.equals("healthy") || s.equals("none")) {
                    continue; // Skip pseudo-symptoms so image metrics can decide
                }
                if (s.contains("yellow") || s.contains("chlorosis")) {
                    diagnosisKey = "yellow_leaves";
                    break;
                } else if (s.contains("brown spot") || s.contains("dark spot") || s.contains("leaf spot")) {
                    diagnosisKey = "brown_spots";
                    break;
                } else if (s.contains("wilt") || s.contains("droop")) {
                    diagnosisKey = "wilting";
                    break;
                } else if (s.contains("rot") || s.contains("soggy") || s.contains("sour odor")) {
                    diagnosisKey = "root_rot";
                    break;
                } else if (s.contains("white powder") || s.contains("mildew") || s.contains("fungus")) {
                    diagnosisKey = "powdery_mildew";
                    break;
                } else if (s.contains("insect") || s.contains("pest") || s.contains("web") || s.contains("aphid") || s.contains("mite")) {
                    diagnosisKey = "pest_damage";
                    break;
                } else if (s.contains("crispy") || s.contains("dry edge") || s.contains("underwater")) {
                    diagnosisKey = "underwatering";
                    break;
                } else if (s.contains("pale") || s.contains("nutrient") || s.contains("stunted")) {
                    diagnosisKey = "nutrient_deficiency";
                    break;
                }
            }
        }

        // If symptoms did not match any known disease rule, deduce transparently from genuine image color ratios
        if (diagnosisKey == null) {
            if (metrics != null) {
                if (metrics.brownRatio > 0.15) {
                    diagnosisKey = "brown_spots";
                } else if (metrics.yellowRatio > 0.12) {
                    diagnosisKey = "yellow_leaves";
                } else if (metrics.greenRatio < 0.25 && metrics.brightness < 0.4 && metrics.brightness > 0) {
                    diagnosisKey = "wilting";
                } else {
                    diagnosisKey = "healthy";
                }
            } else {
                diagnosisKey = "healthy";
            }
        }

        DiagnosisResult result = BotanicalKnowledgeBase.getDiagnosis(diagnosisKey);
        if (result == null) {
            result = BotanicalKnowledgeBase.getDiagnosis("healthy");
        }
        if (result != null) {
            result.setSource("fallback");
            if (result.getDetectedSpecies() == null || result.getDetectedSpecies().isEmpty()) {
                result.setDetectedSpecies(plantSpecies != null && !plantSpecies.isEmpty() ? plantSpecies : "Unknown");
            }
        }
        return result;
    }

    /**
     * Saves the diagnostic scan to user history and records application activity.
     */
    public ScanRecord saveDiagnosisToHistory(int userId, String plantSpecies, String imagePath, DiagnosisResult result) throws SQLException {
        ScanRecord record = new ScanRecord();
        record.setUserId(userId);
        record.setPlantSpecies(plantSpecies != null && !plantSpecies.isEmpty() ? plantSpecies : "General Plant");
        record.setImagePath(imagePath != null ? imagePath : "");
        record.setProblemEn(result.getProblemEn());
        record.setProblemUr(result.getProblemUr());
        record.setDiagnosisEn(result.getExplanationEn());
        record.setDiagnosisUr(result.getExplanationUr());
        record.setCausesEn(String.join("; ", result.getCausesEn()));
        record.setCausesUr(String.join("؛ ", result.getCausesUr()));
        record.setRemedyEn(String.join("; ", result.getRemediesEn()));
        record.setRemedyUr(String.join("؛ ", result.getRemediesUr()));
        record.setPreventionEn(String.join("; ", result.getPreventionEn()));
        record.setPreventionUr(String.join("؛ ", result.getPreventionUr()));

        ScanRecord saved = scanDao.saveScan(record);

        // Automatically log activity for user's persistent usage history
        activityDao.log(
            userId,
            "SCAN",
            "Scanned " + record.getPlantSpecies() + ": Diagnosed '" + result.getProblemEn() + "' (" + result.getProblemUr() + ")"
        );

        return saved;
    }
}
