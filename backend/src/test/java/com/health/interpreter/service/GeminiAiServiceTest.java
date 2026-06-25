package com.health.interpreter.service;

import com.health.interpreter.entity.TestResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.when;

public class GeminiAiServiceTest {

    @InjectMocks
    private GeminiAiService geminiAiService;

    @Mock
    private PatternDetectionService patternDetectionService;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testGenerateMockAnalysisWithNoAbnormals() {
        List<TestResult> results = new ArrayList<>();
        
        TestResult tr = new TestResult();
        tr.setTestName("Hemoglobin");
        tr.setValue(14.0);
        tr.setUnit("g/dL");
        tr.setSeverity("NORMAL");
        results.add(tr);

        when(patternDetectionService.detectPatterns(any())).thenReturn(new ArrayList<>());

        Map<String, Object> analysis = geminiAiService.analyzeReportWithAI(results, "ALL", 30);
        String explanation = (String) analysis.get("explanation");

        assertNotNull(explanation);
        assertTrue(explanation.contains("0 abnormal biomarkers"));
        assertTrue(explanation.contains("Your core lab values look excellent and fall well within the normal healthy reference ranges."));
    }

    @Test
    public void testGenerateMockAnalysisWithAbnormals() {
        List<TestResult> results = new ArrayList<>();
        
        TestResult tr = new TestResult();
        tr.setTestName("Hemoglobin");
        tr.setValue(10.0);
        tr.setUnit("g/dL");
        tr.setSeverity("LOW");
        results.add(tr);

        when(patternDetectionService.detectPatterns(any())).thenReturn(new ArrayList<>());

        Map<String, Object> analysis = geminiAiService.analyzeReportWithAI(results, "ALL", 30);
        String explanation = (String) analysis.get("explanation");

        assertNotNull(explanation);
        assertTrue(explanation.contains("1 abnormal biomarkers"));
        assertTrue(explanation.contains("Low Hemoglobin"));
        assertFalse(explanation.contains("Your core lab values look excellent"));
    }
}
