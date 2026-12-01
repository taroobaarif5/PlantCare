package com.plantcare.model;

/**
 * PlantProfile represents an organized botanical care profile
 * for a supported plant or flower species.
 */
public class PlantProfile {
    private String speciesId;
    private String commonName;
    private String scientificName;
    private String category; // Indoor, Outdoor, Flowering, Herb, Succulent
    private int sunlightHours;
    private String lightType; // "Full Sun", "Bright Indirect", "Partial Shade", "Low Light"
    private int wateringIntervalDays;
    private String wateringGuide;
    private String soilMoisture; // "Dry between waterings", "Consistently moist", "Well-draining porous"
    private int minTempC;
    private int maxTempC;
    private int humidityPercent;
    private String careDifficulty; // "Easy", "Moderate", "Expert"
    private String description;

    public PlantProfile(String speciesId, String commonName, String scientificName, String category,
                        int sunlightHours, String lightType, int wateringIntervalDays,
                        String wateringGuide, String soilMoisture, int minTempC, int maxTempC,
                        int humidityPercent, String careDifficulty, String description) {
        this.speciesId = speciesId;
        this.commonName = commonName;
        this.scientificName = scientificName;
        this.category = category;
        this.sunlightHours = sunlightHours;
        this.lightType = lightType;
        this.wateringIntervalDays = wateringIntervalDays;
        this.wateringGuide = wateringGuide;
        this.soilMoisture = soilMoisture;
        this.minTempC = minTempC;
        this.maxTempC = maxTempC;
        this.humidityPercent = humidityPercent;
        this.careDifficulty = careDifficulty;
        this.description = description;
    }

    public String getSpeciesId() { return speciesId; }
    public String getCommonName() { return commonName; }
    public String getScientificName() { return scientificName; }
    public String getCategory() { return category; }
    public int getSunlightHours() { return sunlightHours; }
    public String getLightType() { return lightType; }
    public int getWateringIntervalDays() { return wateringIntervalDays; }
    public String getWateringGuide() { return wateringGuide; }
    public String getSoilMoisture() { return soilMoisture; }
    public int getMinTempC() { return minTempC; }
    public int getMaxTempC() { return maxTempC; }
    public int getHumidityPercent() { return humidityPercent; }
    public String getCareDifficulty() { return careDifficulty; }
    public String getDescription() { return description; }

    @Override
    public String toString() {
        return commonName + " (" + scientificName + ")";
    }
}
