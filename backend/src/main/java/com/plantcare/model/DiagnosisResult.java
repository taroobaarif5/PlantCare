package com.plantcare.model;

import java.util.List;

/**
 * DiagnosisResult represents bilingual diagnostic findings and treatment recommendations.
 */
public class DiagnosisResult {
    private String problemEn;
    private String problemUr;
    private String explanationEn;
    private String explanationUr;
    private List<String> causesEn;
    private List<String> causesUr;
    private List<String> symptomsEn;
    private List<String> symptomsUr;
    private List<String> remediesEn;
    private List<String> remediesUr;
    private List<String> medicinesEn;
    private List<String> medicinesUr;
    private List<String> warningsEn;
    private List<String> warningsUr;
    private List<String> preventionEn;
    private List<String> preventionUr;
    private String confidenceNoteEn;
    private String confidenceNoteUr;
    private String detectedSpecies;
    private String confidence;
    private String source = "fallback"; // "gemini" or "fallback"
    private String fallbackReason;

    public DiagnosisResult() {}

    public DiagnosisResult(String problemEn, String problemUr,
                           String explanationEn, String explanationUr,
                           List<String> causesEn, List<String> causesUr,
                           List<String> symptomsEn, List<String> symptomsUr,
                           List<String> remediesEn, List<String> remediesUr,
                           List<String> medicinesEn, List<String> medicinesUr,
                           List<String> warningsEn, List<String> warningsUr,
                           List<String> preventionEn, List<String> preventionUr,
                           String confidenceNoteEn, String confidenceNoteUr) {
        this.problemEn = problemEn;
        this.problemUr = problemUr;
        this.explanationEn = explanationEn;
        this.explanationUr = explanationUr;
        this.causesEn = causesEn;
        this.causesUr = causesUr;
        this.symptomsEn = symptomsEn;
        this.symptomsUr = symptomsUr;
        this.remediesEn = remediesEn;
        this.remediesUr = remediesUr;
        this.medicinesEn = medicinesEn;
        this.medicinesUr = medicinesUr;
        this.warningsEn = warningsEn;
        this.warningsUr = warningsUr;
        this.preventionEn = preventionEn;
        this.preventionUr = preventionUr;
        this.confidenceNoteEn = confidenceNoteEn;
        this.confidenceNoteUr = confidenceNoteUr;
        this.source = "fallback";
    }

    public String getProblemEn() { return problemEn; }
    public void setProblemEn(String problemEn) { this.problemEn = problemEn; }

    public String getProblemUr() { return problemUr; }
    public void setProblemUr(String problemUr) { this.problemUr = problemUr; }

    public String getExplanationEn() { return explanationEn; }
    public void setExplanationEn(String explanationEn) { this.explanationEn = explanationEn; }

    public String getExplanationUr() { return explanationUr; }
    public void setExplanationUr(String explanationUr) { this.explanationUr = explanationUr; }

    public List<String> getCausesEn() { return causesEn; }
    public void setCausesEn(List<String> causesEn) { this.causesEn = causesEn; }

    public List<String> getCausesUr() { return causesUr; }
    public void setCausesUr(List<String> causesUr) { this.causesUr = causesUr; }

    public List<String> getSymptomsEn() { return symptomsEn; }
    public void setSymptomsEn(List<String> symptomsEn) { this.symptomsEn = symptomsEn; }

    public List<String> getSymptomsUr() { return symptomsUr; }
    public void setSymptomsUr(List<String> symptomsUr) { this.symptomsUr = symptomsUr; }

    public List<String> getRemediesEn() { return remediesEn; }
    public void setRemediesEn(List<String> remediesEn) { this.remediesEn = remediesEn; }

    public List<String> getRemediesUr() { return remediesUr; }
    public void setRemediesUr(List<String> remediesUr) { this.remediesUr = remediesUr; }

    public List<String> getMedicinesEn() { return medicinesEn; }
    public void setMedicinesEn(List<String> medicinesEn) { this.medicinesEn = medicinesEn; }

    public List<String> getMedicinesUr() { return medicinesUr; }
    public void setMedicinesUr(List<String> medicinesUr) { this.medicinesUr = medicinesUr; }

    public List<String> getWarningsEn() { return warningsEn; }
    public void setWarningsEn(List<String> warningsEn) { this.warningsEn = warningsEn; }

    public List<String> getWarningsUr() { return warningsUr; }
    public void setWarningsUr(List<String> warningsUr) { this.warningsUr = warningsUr; }

    public List<String> getPreventionEn() { return preventionEn; }
    public void setPreventionEn(List<String> preventionEn) { this.preventionEn = preventionEn; }

    public List<String> getPreventionUr() { return preventionUr; }
    public void setPreventionUr(List<String> preventionUr) { this.preventionUr = preventionUr; }

    public String getConfidenceNoteEn() { return confidenceNoteEn; }
    public void setConfidenceNoteEn(String confidenceNoteEn) { this.confidenceNoteEn = confidenceNoteEn; }

    public String getConfidenceNoteUr() { return confidenceNoteUr; }
    public void setConfidenceNoteUr(String confidenceNoteUr) { this.confidenceNoteUr = confidenceNoteUr; }

    public String getDetectedSpecies() { return detectedSpecies; }
    public void setDetectedSpecies(String detectedSpecies) { this.detectedSpecies = detectedSpecies; }

    public String getConfidence() { return confidence; }
    public void setConfidence(String confidence) { this.confidence = confidence; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public String getFallbackReason() { return fallbackReason; }
    public void setFallbackReason(String fallbackReason) { this.fallbackReason = fallbackReason; }
}
