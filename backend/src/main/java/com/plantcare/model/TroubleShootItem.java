package com.plantcare.model;

import java.util.List;

public class TroubleShootItem {
    private String id;
    private String titleEn;
    private String titleUr;
    private String category;
    private String summaryEn;
    private String summaryUr;
    private List<String> causesEn;
    private List<String> causesUr;
    private List<String> remediesEn;
    private List<String> remediesUr;
    private List<String> preventionEn;
    private List<String> preventionUr;

    public TroubleShootItem(String id, String titleEn, String titleUr, String category,
                            String summaryEn, String summaryUr,
                            List<String> causesEn, List<String> causesUr,
                            List<String> remediesEn, List<String> remediesUr,
                            List<String> preventionEn, List<String> preventionUr) {
        this.id = id;
        this.titleEn = titleEn;
        this.titleUr = titleUr;
        this.category = category;
        this.summaryEn = summaryEn;
        this.summaryUr = summaryUr;
        this.causesEn = causesEn;
        this.causesUr = causesUr;
        this.remediesEn = remediesEn;
        this.remediesUr = remediesUr;
        this.preventionEn = preventionEn;
        this.preventionUr = preventionUr;
    }

    public String getId() { return id; }
    public String getTitleEn() { return titleEn; }
    public String getTitleUr() { return titleUr; }
    public String getCategory() { return category; }
    public String getSummaryEn() { return summaryEn; }
    public String getSummaryUr() { return summaryUr; }
    public List<String> getCausesEn() { return causesEn; }
    public List<String> getCausesUr() { return causesUr; }
    public List<String> getRemediesEn() { return remediesEn; }
    public List<String> getRemediesUr() { return remediesUr; }
    public List<String> getPreventionEn() { return preventionEn; }
    public List<String> getPreventionUr() { return preventionUr; }
}
