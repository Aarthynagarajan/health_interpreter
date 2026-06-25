package com.health.interpreter.service;

import com.health.interpreter.dto.ParsedLabValue;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class LabValueExtractionService {

    @Autowired
    private GeminiAiService geminiAiService;

    // Precompiled Regex Patterns for Core Biomarkers
    private static final Map<String, Pattern[]> BIOMARKER_PATTERNS = new HashMap<>();
    private static final Map<String, String> DEFAULT_UNITS = new HashMap<>();

    static {
        // Hemoglobin
        BIOMARKER_PATTERNS.put("Hemoglobin", new Pattern[]{
                Pattern.compile("(?i)hemoglobin\\s*[:\\-]?\\s*([0-9]+(?:\\.[0-9]+)?)\\s*(g/dL|g/l)?"),
                Pattern.compile("(?i)hgb\\s*[:\\-]?\\s*([0-9]+(?:\\.[0-9]+)?)\\s*(g/dL|g/l)?")
        });
        DEFAULT_UNITS.put("Hemoglobin", "g/dL");

        // Ferritin
        BIOMARKER_PATTERNS.put("Ferritin", new Pattern[]{
                Pattern.compile("(?i)ferritin\\s*[:\\-]?\\s*([0-9]+(?:\\.[0-9]+)?)\\s*(ng/mL|ug/L)?")
        });
        DEFAULT_UNITS.put("Ferritin", "ng/mL");

        // TSH
        BIOMARKER_PATTERNS.put("TSH", new Pattern[]{
                Pattern.compile("(?i)tsh\\s*(?:sensitive)?\\s*[:\\-]?\\s*([0-9]+(?:\\.[0-9]+)?)\\s*(uIU/mL|mIU/L)?")
        });
        DEFAULT_UNITS.put("TSH", "mIU/L");

        // Vitamin D
        BIOMARKER_PATTERNS.put("Vitamin D", new Pattern[]{
                Pattern.compile("(?i)vitamin\\s*d(?:\\s*\\(25-oh\\))?\\s*[:\\-]?\\s*([0-9]+(?:\\.[0-9]+)?)\\s*(ng/mL)?"),
                Pattern.compile("(?i)25-hydroxyvitamin\\s*d\\s*[:\\-]?\\s*([0-9]+(?:\\.[0-9]+)?)\\s*(ng/mL)?")
        });
        DEFAULT_UNITS.put("Vitamin D", "ng/mL");

        // Vitamin B12
        BIOMARKER_PATTERNS.put("Vitamin B12", new Pattern[]{
                Pattern.compile("(?i)vitamin\\s*b12\\s*[:\\-]?\\s*([0-9]+(?:\\.[0-9]+)?)\\s*(pg/mL)?"),
                Pattern.compile("(?i)cobalamin\\s*[:\\-]?\\s*([0-9]+(?:\\.[0-9]+)?)\\s*(pg/mL)?")
        });
        DEFAULT_UNITS.put("Vitamin B12", "pg/mL");

        // Glucose
        BIOMARKER_PATTERNS.put("Glucose", new Pattern[]{
                Pattern.compile("(?i)glucose\\s*(?:fasting|f)?\\s*[:\\-]?\\s*([0-9]+(?:\\.[0-9]+)?)\\s*(mg/dL|mmol/L)?")
        });
        DEFAULT_UNITS.put("Glucose", "mg/dL");

        // HbA1c
        BIOMARKER_PATTERNS.put("HbA1c", new Pattern[]{
                Pattern.compile("(?i)hba1c\\s*[:\\-]?\\s*([0-9]+(?:\\.[0-9]+)?)\\s*(%)?"),
                Pattern.compile("(?i)hemoglobin\\s*a1c\\s*[:\\-]?\\s*([0-9]+(?:\\.[0-9]+)?)\\s*(%)?")
        });
        DEFAULT_UNITS.put("HbA1c", "%");

        // Creatinine
        BIOMARKER_PATTERNS.put("Creatinine", new Pattern[]{
                Pattern.compile("(?i)creatinine\\s*[:\\-]?\\s*([0-9]+(?:\\.[0-9]+)?)\\s*(mg/dL)?")
        });
        DEFAULT_UNITS.put("Creatinine", "mg/dL");

        // eGFR
        BIOMARKER_PATTERNS.put("eGFR", new Pattern[]{
                Pattern.compile("(?i)egfr\\s*(?:non-aa|af-am)?\\s*[:\\-]?\\s*([0-9]+(?:\\.[0-9]+)?)\\s*(mL/min/1\\.73m2|mL/min)?"),
                Pattern.compile("(?i)glomerular\\s*filtration\\s*rate\\s*[:\\-]?\\s*([0-9]+(?:\\.[0-9]+)?)\\s*(mL/min/1\\.73m2)?")
        });
        DEFAULT_UNITS.put("eGFR", "mL/min/1.73m2");

        // Cholesterol
        BIOMARKER_PATTERNS.put("Cholesterol", new Pattern[]{
                Pattern.compile("(?i)cholesterol\\s*(?:total)?\\s*[:\\-]?\\s*([0-9]+(?:\\.[0-9]+)?)\\s*(mg/dL)?")
        });
        DEFAULT_UNITS.put("Cholesterol", "mg/dL");

        // HDL
        BIOMARKER_PATTERNS.put("HDL", new Pattern[]{
                Pattern.compile("(?i)hdl\\s*(?:cholesterol)?\\s*[:\\-]?\\s*([0-9]+(?:\\.[0-9]+)?)\\s*(mg/dL)?")
        });
        DEFAULT_UNITS.put("HDL", "mg/dL");

        // LDL
        BIOMARKER_PATTERNS.put("LDL", new Pattern[]{
                Pattern.compile("(?i)ldl\\s*(?:cholesterol)?\\s*[:\\-]?\\s*([0-9]+(?:\\.[0-9]+)?)\\s*(mg/dL)?")
        });
        DEFAULT_UNITS.put("LDL", "mg/dL");

        // Triglycerides
        BIOMARKER_PATTERNS.put("Triglycerides", new Pattern[]{
                Pattern.compile("(?i)triglycerides\\s*[:\\-]?\\s*([0-9]+(?:\\.[0-9]+)?)\\s*(mg/dL)?")
        });
        DEFAULT_UNITS.put("Triglycerides", "mg/dL");

        // WBC
        BIOMARKER_PATTERNS.put("WBC", new Pattern[]{
                Pattern.compile("(?i)wbc\\s*(?:count)?\\s*[:\\-]?\\s*([0-9]+(?:\\.[0-9]+)?)\\s*(x10\\^3/uL|k/uL)?"),
                Pattern.compile("(?i)white\\s*blood\\s*cell\\s*(?:count)?\\s*[:\\-]?\\s*([0-9]+(?:\\.[0-9]+)?)\\s*(x10\\^3/uL)?")
        });
        DEFAULT_UNITS.put("WBC", "x10^3/uL");

        // RBC
        BIOMARKER_PATTERNS.put("RBC", new Pattern[]{
                Pattern.compile("(?i)rbc\\s*(?:count)?\\s*[:\\-]?\\s*([0-9]+(?:\\.[0-9]+)?)\\s*(x10\\^6/uL|M/uL)?"),
                Pattern.compile("(?i)red\\s*blood\\s*cell\\s*(?:count)?\\s*[:\\-]?\\s*([0-9]+(?:\\.[0-9]+)?)\\s*(x10\\^6/uL)?")
        });
        DEFAULT_UNITS.put("RBC", "x10^6/uL");

        // Platelets
        BIOMARKER_PATTERNS.put("Platelets", new Pattern[]{
                Pattern.compile("(?i)platelets\\s*(?:count)?\\s*[:\\-]?\\s*([0-9]+(?:\\.[0-9]+)?)\\s*(x10\\^3/uL|k/uL)?"),
                Pattern.compile("(?i)plt\\s*[:\\-]?\\s*([0-9]+(?:\\.[0-9]+)?)\\s*(x10\\^3/uL|k/uL)?")
        });
        DEFAULT_UNITS.put("Platelets", "x10^3/uL");
    }

    public List<ParsedLabValue> extractValues(String text) {
        List<ParsedLabValue> results = new ArrayList<>();

        // 1. Run rule-based regex extraction
        for (Map.Entry<String, Pattern[]> entry : BIOMARKER_PATTERNS.entrySet()) {
            String testName = entry.getKey();
            for (Pattern pattern : entry.getValue()) {
                Matcher matcher = pattern.matcher(text);
                if (matcher.find()) {
                    try {
                        double val = Double.parseDouble(matcher.group(1));
                        String unit = matcher.group(2) != null ? matcher.group(2).trim() : DEFAULT_UNITS.get(testName);
                        results.add(new ParsedLabValue(testName, val, unit, 95.0));
                        break; // Stop at first regex match for this biomarker
                    } catch (NumberFormatException e) {
                        // ignore
                    }
                }
            }
        }

        // 2. AI-assisted extraction to fill in gaps or verify details
        try {
            List<ParsedLabValue> aiResults = geminiAiService.extractBiomarkersWithAI(text);
            for (ParsedLabValue aiVal : aiResults) {
                // If regex didn't extract this biomarker, or if AI found it with higher precision, we merge it
                boolean exists = results.stream().anyMatch(r -> r.testName().equalsIgnoreCase(aiVal.testName()));
                if (!exists && aiVal.value() != null) {
                    results.add(aiVal);
                }
            }
        } catch (Exception e) {
            // Log fallback error, continue with regex results only
        }

        return results;
    }
}
