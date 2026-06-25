package com.health.interpreter.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class BiomarkerNormalizationServiceTest {

    private BiomarkerNormalizationService normalizationService;

    @BeforeEach
    public void setUp() {
        normalizationService = new BiomarkerNormalizationService();
    }

    @Test
    public void testNormalizeHemoglobin() {
        assertEquals("Hemoglobin", normalizationService.normalize("Hemoglobin (Hb)"));
        assertEquals("Hemoglobin", normalizationService.normalize("hb"));
        assertEquals("Hemoglobin", normalizationService.normalize("Hemoglobin"));
    }

    @Test
    public void testNormalizeWbc() {
        assertEquals("WBC", normalizationService.normalize("White Blood Cell Count (WBC)"));
        assertEquals("WBC", normalizationService.normalize("wbc"));
    }

    @Test
    public void testNormalizeRbc() {
        assertEquals("RBC", normalizationService.normalize("Red Blood Cell Count (RBC)"));
        assertEquals("RBC", normalizationService.normalize("rbc"));
    }

    @Test
    public void testNormalizeHdlLdl() {
        assertEquals("HDL", normalizationService.normalize("HDL Cholesterol"));
        assertEquals("LDL", normalizationService.normalize("LDL Cholesterol"));
    }

    @Test
    public void testNormalizeGlucose() {
        assertEquals("Glucose", normalizationService.normalize("Fasting Blood Glucose"));
        assertEquals("Glucose", normalizationService.normalize("Glucose"));
    }

    @Test
    public void testNormalizeUnknown() {
        assertEquals("ALT", normalizationService.normalize("ALT"));
        assertEquals("AST", normalizationService.normalize("AST"));
    }
}
