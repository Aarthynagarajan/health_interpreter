package com.health.interpreter.service;

import com.health.interpreter.exception.BadRequestException;
import com.health.interpreter.service.DocumentValidationService.ValidationResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

public class DocumentValidationServiceTest {

    @InjectMocks
    private DocumentValidationService validationService;

    @Mock
    private GeminiAiService geminiAiService;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        when(geminiAiService.isMockConfigured()).thenReturn(true);
    }

    @Test
    public void test1MedicalLabReport() {
        // Contains Hemoglobin, Ferritin, TSH, Vitamin D, Vitamin B12, Glucose etc. (>= 5 keywords)
        String medicalText = "LABORATORY TEST REPORT\nHemoglobin: 14.5\nFerritin: 50\nTSH: 2.1\nVitamin D: 32\nVitamin B12: 400\nGlucose: 90\n";
        
        ValidationResult result = validationService.validateDocument(medicalText);
        
        assertEquals("MEDICAL_REPORT", result.documentType());
        assertTrue(result.confidence() > 95.0);
    }

    @Test
    public void test2DigitalMarketingLabRecord() {
        // Contains AIM, PROCEDURE, RESULT, INTERPOLATION, Website Preview, Poster Design
        String academicText = "Digital Marketing Lab Record\nAIM\nPROCEDURE\nRESULT\nINTERPOLATION\nWebsite Preview\nPoster Design";
        
        BadRequestException exception = assertThrows(BadRequestException.class, () -> {
            validationService.validateDocument(academicText);
        });
        
        assertTrue(exception.getMessage().contains("Detected Type: Academic Report"), 
                "Expected error message to contain Detected Type: Academic Report, but was: " + exception.getMessage());
    }

    @Test
    public void test2AcademicReportRuleBasedBypass() {
        // Contains >= 5 academic keywords to bypass Gemini
        String academicText = "Lab Record\nAIM: To design a poster\nOBJECTIVE: Study marketing\nPROCEDURE: Draft layout\nRESULT: Beautiful poster\nINTERPOLATION: Analyzing data";
        
        BadRequestException exception = assertThrows(BadRequestException.class, () -> {
            validationService.validateDocument(academicText);
        });
        
        assertTrue(exception.getMessage().contains("Detected Type: Academic Report"), 
                "Expected error message to contain Detected Type: Academic Report, but was: " + exception.getMessage());
    }

    @Test
    public void test3Resume() {
        // Contains Resume/CV details
        String resumeText = "John Doe Resume\nEducation:\nBS in Computer Science\nSkills: Java, React, SQL\nExperience:\nSoftware Engineer Intern";
        
        BadRequestException exception = assertThrows(BadRequestException.class, () -> {
            validationService.validateDocument(resumeText);
        });
        
        assertTrue(exception.getMessage().contains("Detected Type: Resume"), 
                "Expected error message to contain Detected Type: Resume, but was: " + exception.getMessage());
    }

    @Test
    public void test4Invoice() {
        // Contains Invoice/payment details
        String invoiceText = "Invoice Number: INV-2026-001\nAmount Due: $150.00\nGST: $15.00\nPayment Method: Credit Card";
        
        BadRequestException exception = assertThrows(BadRequestException.class, () -> {
            validationService.validateDocument(invoiceText);
        });
        
        assertTrue(exception.getMessage().contains("Detected Type: Invoice"), 
                "Expected error message to contain Detected Type: Invoice, but was: " + exception.getMessage());
    }
}
