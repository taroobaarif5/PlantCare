package com.plantcare.model;

import java.sql.Timestamp;

public class GrowthRecord {
    private int id;
    private int userId;
    private int plantId;
    private String plantName;
    private double heightCm;
    private String notes;
    private String healthStatus;
    private Timestamp recordedAt;

    public GrowthRecord() {}

    public GrowthRecord(int id, int userId, int plantId, String plantName, double heightCm,
                        String notes, String healthStatus, Timestamp recordedAt) {
        this.id = id;
        this.userId = userId;
        this.plantId = plantId;
        this.plantName = plantName;
        this.heightCm = heightCm;
        this.notes = notes;
        this.healthStatus = healthStatus;
        this.recordedAt = recordedAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getPlantId() { return plantId; }
    public void setPlantId(int plantId) { this.plantId = plantId; }

    public String getPlantName() { return plantName; }
    public void setPlantName(String plantName) { this.plantName = plantName; }

    public double getHeightCm() { return heightCm; }
    public void setHeightCm(double heightCm) { this.heightCm = heightCm; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getHealthStatus() { return healthStatus; }
    public void setHealthStatus(String healthStatus) { this.healthStatus = healthStatus; }

    public Timestamp getRecordedAt() { return recordedAt; }
    public void setRecordedAt(Timestamp recordedAt) { this.recordedAt = recordedAt; }
}
