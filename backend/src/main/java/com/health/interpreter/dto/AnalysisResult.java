package com.health.interpreter.dto;

public class AnalysisResult {
    private String testName;
    private Double value;
    private String unit;
    private String status;
    private String severity;
    private String referenceRange;
    private Double confidence;
    private String explanation;
    private String source; // DATABASE, AI
    
    // Calculated fields (Issue 14)
    private Double differenceFromRange = 0.0;
    private Double percentageDeviation = 0.0;
    private String severityReason = "Normal";

    public AnalysisResult() {}

    public AnalysisResult(String testName, Double value, String unit, String status, String severity, 
                          String referenceRange, Double confidence, String explanation, String source) {
        this.testName = testName;
        this.value = value;
        this.unit = unit;
        this.status = status;
        this.severity = severity;
        this.referenceRange = referenceRange;
        this.confidence = confidence;
        this.explanation = explanation;
        this.source = source;
        calculateCalculatedFields();
    }

    private void calculateCalculatedFields() {
        this.differenceFromRange = 0.0;
        this.percentageDeviation = 0.0;
        
        // Map severity to severityReason
        if (this.severity != null) {
            String sev = this.severity.toUpperCase();
            switch (sev) {
                case "NORMAL": this.severityReason = "Normal"; break;
                case "MILDLY_LOW": this.severityReason = "Mildly Low"; break;
                case "MODERATELY_LOW": this.severityReason = "Moderately Low"; break;
                case "SEVERELY_LOW": this.severityReason = "Severely Low"; break;
                case "MILDLY_HIGH": this.severityReason = "Mildly High"; break;
                case "MODERATELY_HIGH": this.severityReason = "Moderately High"; break;
                case "SEVERELY_HIGH": this.severityReason = "Severely High"; break;
                default: 
                    String[] parts = sev.toLowerCase().split("_");
                    StringBuilder sb = new StringBuilder();
                    for (String part : parts) {
                        if (part.length() > 0) {
                            sb.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1)).append(" ");
                        }
                    }
                    this.severityReason = sb.toString().trim();
            }
        } else {
            this.severityReason = "Normal";
        }

        if (this.value == null || this.referenceRange == null || "N/A".equalsIgnoreCase(this.referenceRange)) {
            return;
        }

        Double minVal = null;
        Double maxVal = null;
        try {
            String cleanRange = this.referenceRange.replaceAll("[a-zA-Z/\\s%]", "");
            if (cleanRange.contains("-")) {
                String[] parts = cleanRange.split("-");
                if (parts.length >= 2) {
                    minVal = Double.parseDouble(parts[0].trim());
                    maxVal = Double.parseDouble(parts[1].trim());
                }
            } else if (cleanRange.startsWith("<")) {
                maxVal = Double.parseDouble(cleanRange.replace("<", "").trim());
            } else if (cleanRange.startsWith(">")) {
                minVal = Double.parseDouble(cleanRange.replace(">", "").trim());
            }
        } catch (Exception e) {
            return;
        }

        if (minVal != null && this.value < minVal) {
            this.differenceFromRange = Math.round((minVal - this.value) * 100.0) / 100.0;
            this.percentageDeviation = Math.round(((minVal - this.value) / minVal) * 10000.0) / 100.0;
        } else if (maxVal != null && this.value > maxVal) {
            this.differenceFromRange = Math.round((this.value - maxVal) * 100.0) / 100.0;
            this.percentageDeviation = Math.round(((this.value - maxVal) / maxVal) * 10000.0) / 100.0;
        }
    }

    // Getters and Setters
    public String getTestName() { return testName; }
    public void setTestName(String testName) { this.testName = testName; }

    public Double getValue() { return value; }
    public void setValue(Double value) { this.value = value; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }

    public String getReferenceRange() { return referenceRange; }
    public void setReferenceRange(String referenceRange) { this.referenceRange = referenceRange; }

    public Double getConfidence() { return confidence; }
    public void setConfidence(Double confidence) { this.confidence = confidence; }

    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public Double getDifferenceFromRange() { return differenceFromRange; }
    public void setDifferenceFromRange(Double differenceFromRange) { this.differenceFromRange = differenceFromRange; }

    public Double getPercentageDeviation() { return percentageDeviation; }
    public void setPercentageDeviation(Double percentageDeviation) { this.percentageDeviation = percentageDeviation; }

    public String getSeverityReason() { return severityReason; }
    public void setSeverityReason(String severityReason) { this.severityReason = severityReason; }
}
