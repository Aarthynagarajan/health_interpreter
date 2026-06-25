package com.health.interpreter.service;

import com.health.interpreter.dto.AnalysisResult;
import com.health.interpreter.entity.HealthPattern;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PatternDetectionService {

    public List<HealthPattern> detectPatterns(List<AnalysisResult> results) {
        List<HealthPattern> patterns = new ArrayList<>();

        // Find abnormal count
        long abnormalCount = results.stream()
                .filter(r -> r.getSeverity() != null && !r.getSeverity().equalsIgnoreCase("NORMAL"))
                .count();

        if (abnormalCount == 0) {
            HealthPattern hp = new HealthPattern();
            hp.setPatternName("Optimal Health Profile");
            hp.setDescription("No significant abnormal patterns detected. Biomarkers indicate stable homeostasis.");
            hp.setConfidence(95.0);
            hp.setSeverity("NORMAL");
            patterns.add(hp);
            return patterns;
        }

        // Rule 1: Kidney Function Pattern
        boolean creatinineHigh = results.stream().anyMatch(r -> r.getTestName().equalsIgnoreCase("Creatinine") && r.getSeverity().toUpperCase().contains("HIGH"));
        boolean egfrLow = results.stream().anyMatch(r -> r.getTestName().equalsIgnoreCase("eGFR") && r.getSeverity().toUpperCase().contains("LOW"));
        if (creatinineHigh || egfrLow) {
            HealthPattern hp = new HealthPattern();
            hp.setPatternName("Reduced Kidney Function");
            hp.setDescription("Elevated creatinine together with reduced eGFR suggests decreased kidney filtration.");
            hp.setSeverity("MODERATE");
            hp.setConfidence(94.0);
            patterns.add(hp);
        }

        // Rule 2: Mild Anemia
        boolean hemoglobinLow = results.stream().anyMatch(r -> r.getTestName().equalsIgnoreCase("Hemoglobin") && r.getSeverity().toUpperCase().contains("LOW"));
        if (hemoglobinLow) {
            HealthPattern hp = new HealthPattern();
            hp.setPatternName("Possible Mild Anemia");
            hp.setDescription("Low hemoglobin may reduce oxygen carrying capacity.");
            hp.setSeverity("MILD");
            hp.setConfidence(90.0);
            patterns.add(hp);
        }

        // Rule 3: Liver Function Pattern
        boolean altHigh = results.stream().anyMatch(r -> r.getTestName().equalsIgnoreCase("ALT") && r.getSeverity().toUpperCase().contains("HIGH"));
        boolean astHigh = results.stream().anyMatch(r -> r.getTestName().equalsIgnoreCase("AST") && r.getSeverity().toUpperCase().contains("HIGH"));
        boolean alpHigh = results.stream().anyMatch(r -> r.getTestName().equalsIgnoreCase("ALP") && r.getSeverity().toUpperCase().contains("HIGH"));
        if (altHigh || astHigh || alpHigh) {
            HealthPattern hp = new HealthPattern();
            hp.setPatternName("Possible Liver Function Abnormality");
            hp.setDescription("Elevated liver enzymes (ALT, AST, or ALP) may suggest liver stress or irritation.");
            hp.setSeverity("MODERATE");
            hp.setConfidence(88.0);
            patterns.add(hp);
        }

        // Rule 4: Dyslipidemia Pattern
        boolean ldlHigh = results.stream().anyMatch(r -> r.getTestName().equalsIgnoreCase("LDL") && r.getSeverity().toUpperCase().contains("HIGH"));
        boolean cholHigh = results.stream().anyMatch(r -> r.getTestName().equalsIgnoreCase("Cholesterol") && r.getSeverity().toUpperCase().contains("HIGH"));
        boolean trigHigh = results.stream().anyMatch(r -> r.getTestName().equalsIgnoreCase("Triglycerides") && r.getSeverity().toUpperCase().contains("HIGH"));
        if (ldlHigh || cholHigh || trigHigh) {
            HealthPattern hp = new HealthPattern();
            hp.setPatternName("Dyslipidemia Pattern");
            hp.setDescription("Elevated cholesterol, LDL, or triglycerides suggests altered lipid metabolism and cardiovascular risk factors.");
            hp.setSeverity("MILD");
            hp.setConfidence(85.0);
            patterns.add(hp);
        }

        // Rule 5: Thyroid Pattern
        boolean tshHigh = results.stream().anyMatch(r -> r.getTestName().equalsIgnoreCase("TSH") && r.getSeverity().toUpperCase().contains("HIGH"));
        boolean t3Abnormal = results.stream().anyMatch(r -> r.getTestName().equalsIgnoreCase("T3") && (r.getSeverity().toUpperCase().contains("LOW") || r.getSeverity().toUpperCase().contains("HIGH")));
        boolean t4Abnormal = results.stream().anyMatch(r -> r.getTestName().equalsIgnoreCase("T4") && (r.getSeverity().toUpperCase().contains("LOW") || r.getSeverity().toUpperCase().contains("HIGH")));
        if (tshHigh || t3Abnormal || t4Abnormal) {
            HealthPattern hp = new HealthPattern();
            hp.setPatternName("Thyroid Dysfunction Pattern");
            hp.setDescription("Abnormal TSH, T3, or T4 thyroid levels indicate potential thyroid gland stress or dysfunction.");
            hp.setSeverity("MILD");
            hp.setConfidence(88.0);
            patterns.add(hp);
        }

        // Rule 6: Diabetes Pattern
        boolean glucoseHigh = results.stream().anyMatch(r -> r.getTestName().equalsIgnoreCase("Glucose") && r.getSeverity().toUpperCase().contains("HIGH"));
        boolean hba1cHigh = results.stream().anyMatch(r -> r.getTestName().equalsIgnoreCase("HbA1c") && r.getSeverity().toUpperCase().contains("HIGH"));
        if (glucoseHigh || hba1cHigh) {
            HealthPattern hp = new HealthPattern();
            hp.setPatternName("Diabetes Risk Pattern");
            hp.setDescription("Elevated glucose or HbA1c suggests impaired glucose tolerance or potential insulin resistance.");
            hp.setSeverity("MODERATE");
            hp.setConfidence(85.0);
            patterns.add(hp);
        }

        // Rule 7: Vitamin Deficiency Pattern
        boolean vitdLow = results.stream().anyMatch(r -> r.getTestName().equalsIgnoreCase("Vitamin D") && r.getSeverity().toUpperCase().contains("LOW"));
        boolean vitb12Low = results.stream().anyMatch(r -> r.getTestName().equalsIgnoreCase("Vitamin B12") && r.getSeverity().toUpperCase().contains("LOW"));
        if (vitdLow || vitb12Low) {
            HealthPattern hp = new HealthPattern();
            hp.setPatternName("Vitamin Deficiency Pattern");
            hp.setDescription("Insufficient levels of key vitamins (Vitamin D or Vitamin B12) can impact bone density, energy production, and nerve health.");
            hp.setSeverity("MILD");
            hp.setConfidence(92.0);
            patterns.add(hp);
        }

        // Rule 8: Iron Deficiency Pattern
        boolean ferritinLow = results.stream().anyMatch(r -> r.getTestName().equalsIgnoreCase("Ferritin") && r.getSeverity().toUpperCase().contains("LOW"));
        if (ferritinLow) {
            HealthPattern hp = new HealthPattern();
            hp.setPatternName("Iron Deficiency Pattern");
            hp.setDescription("Low Ferritin indicates depleted iron stores, which is a common precursor to iron deficiency anemia.");
            hp.setSeverity("MODERATE");
            hp.setConfidence(90.0);
            patterns.add(hp);
        }

        return patterns;
    }
}
