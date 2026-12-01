package com.plantcare.model;

import java.sql.Timestamp;

public class Plant {
    private int id;
    private int userId;
    private String plantName;
    private String scientificName;
    private String speciesId;
    private String notes;
    private Timestamp createdAt;

    public Plant() {}

    public Plant(int id, int userId, String plantName, String scientificName, String speciesId, String notes, Timestamp createdAt) {
        this.id = id;
        this.userId = userId;
        this.plantName = plantName;
        this.scientificName = scientificName;
        this.speciesId = speciesId;
        this.notes = notes;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getPlantName() { return plantName; }
    public void setPlantName(String plantName) { this.plantName = plantName; }

    public String getScientificName() { return scientificName; }
    public void setScientificName(String scientificName) { this.scientificName = scientificName; }

    public String getSpeciesId() { return speciesId; }
    public void setSpeciesId(String speciesId) { this.speciesId = speciesId; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return plantName + (scientificName != null && !scientificName.isEmpty() ? " (" + scientificName + ")" : "");
    }
}
