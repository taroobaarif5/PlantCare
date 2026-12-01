package com.plantcare.model;

import java.sql.Timestamp;

public class ScanRecord {
    private int id;
    private int userId;
    private String plantSpecies;
    private String imagePath;
    private String problemEn;
    private String problemUr;
    private String diagnosisEn;
    private String diagnosisUr;
    private String causesEn;
    private String causesUr;
    private String remedyEn;
    private String remedyUr;
    private String preventionEn;
    private String preventionUr;
    private Timestamp scannedAt;

    public ScanRecord() {}

    public ScanRecord(int id, int userId, String plantSpecies, String imagePath,
                      String problemEn, String problemUr, String diagnosisEn, String diagnosisUr,
                      String causesEn, String causesUr, String remedyEn, String remedyUr,
                      String preventionEn, String preventionUr, Timestamp scannedAt) {
        this.id = id;
        this.userId = userId;
        this.plantSpecies = plantSpecies;
        this.imagePath = imagePath;
        this.problemEn = problemEn;
        this.problemUr = problemUr;
        this.diagnosisEn = diagnosisEn;
        this.diagnosisUr = diagnosisUr;
        this.causesEn = causesEn;
        this.causesUr = causesUr;
        this.remedyEn = remedyEn;
        this.remedyUr = remedyUr;
        this.preventionEn = preventionEn;
        this.preventionUr = preventionUr;
        this.scannedAt = scannedAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getPlantSpecies() { return plantSpecies; }
    public void setPlantSpecies(String plantSpecies) { this.plantSpecies = plantSpecies; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public String getProblemEn() { return problemEn; }
    public void setProblemEn(String problemEn) { this.problemEn = problemEn; }

    public String getProblemUr() { return problemUr; }
    public void setProblemUr(String problemUr) { this.problemUr = problemUr; }

    public String getDiagnosisEn() { return diagnosisEn; }
    public void setDiagnosisEn(String diagnosisEn) { this.diagnosisEn = diagnosisEn; }

    public String getDiagnosisUr() { return diagnosisUr; }
    public void setDiagnosisUr(String diagnosisUr) { this.diagnosisUr = diagnosisUr; }

    public String getCausesEn() { return causesEn; }
    public void setCausesEn(String causesEn) { this.causesEn = causesEn; }

    public String getCausesUr() { return causesUr; }
    public void setCausesUr(String causesUr) { this.causesUr = causesUr; }

    public String getRemedyEn() { return remedyEn; }
    public void setRemedyEn(String remedyEn) { this.remedyEn = remedyEn; }

    public String getRemedyUr() { return remedyUr; }
    public void setRemedyUr(String remedyUr) { this.remedyUr = remedyUr; }

    public String getPreventionEn() { return preventionEn; }
    public void setPreventionEn(String preventionEn) { this.preventionEn = preventionEn; }

    public String getPreventionUr() { return preventionUr; }
    public void setPreventionUr(String preventionUr) { this.preventionUr = preventionUr; }

    public Timestamp getScannedAt() { return scannedAt; }
    public void setScannedAt(Timestamp scannedAt) { this.scannedAt = scannedAt; }
}
