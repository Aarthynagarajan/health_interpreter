package com.health.interpreter.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "test_results")
public class TestResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "report_id", nullable = false)
    private Report report;

    @Column(name = "test_name", nullable = false, length = 100)
    private String testName;

    @Column(name = "result_value", nullable = false)
    private Double value;

    @Column(nullable = false, length = 30)
    private String unit;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "reference_range_id")
    private ReferenceRange referenceRange;

    @Column(nullable = false, length = 50)
    private String severity; // NORMAL, MILDLY_LOW, MODERATELY_LOW, SEVERELY_LOW, MILDLY_HIGH, MODERATELY_HIGH, SEVERELY_HIGH

    @Column(nullable = false)
    private Double confidence;

    @Column(length = 20)
    private String source = "DATABASE";

    @Column(name = "reference_range_str", length = 100)
    private String referenceRangeStr;

    @Column(columnDefinition = "TEXT")
    private String explanation;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public TestResult() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Report getReport() { return report; }
    public void setReport(Report report) { this.report = report; }

    public String getTestName() { return testName; }
    public void setTestName(String testName) { this.testName = testName; }

    public Double getValue() { return value; }
    public void setValue(Double value) { this.value = value; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public ReferenceRange getReferenceRange() { return referenceRange; }
    public void setReferenceRange(ReferenceRange referenceRange) { this.referenceRange = referenceRange; }

    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }

    public Double getConfidence() { return confidence; }
    public void setConfidence(Double confidence) { this.confidence = confidence; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }

    public String getReferenceRangeStr() { return referenceRangeStr; }
    public void setReferenceRangeStr(String referenceRangeStr) { this.referenceRangeStr = referenceRangeStr; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
