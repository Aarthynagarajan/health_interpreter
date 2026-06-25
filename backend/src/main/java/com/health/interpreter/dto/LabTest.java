package com.health.interpreter.dto;

public class LabTest {
    private String testName;
    private Double value;
    private String unit;

    public LabTest() {}

    public LabTest(String testName, Double value, String unit) {
        this.testName = testName;
        this.value = value;
        this.unit = unit;
    }

    public String getTestName() { return testName; }
    public void setTestName(String testName) { this.testName = testName; }

    public Double getValue() { return value; }
    public void setValue(Double value) { this.value = value; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
}
