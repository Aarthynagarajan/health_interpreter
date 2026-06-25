package com.health.interpreter.service;

import org.springframework.stereotype.Service;

@Service
public class BiomarkerNormalizationService {

    public String normalize(String testName) {

        if (testName == null || testName.isBlank()) {
            return null;
        }

        String clean = testName.trim();
        String lower = clean.toLowerCase();

        // ===========================
        // CBC
        // ===========================

        if (lower.equals("hb") || lower.contains("hemoglobin"))
            return "Hemoglobin";

        if (lower.equals("wbc") || lower.contains("white blood cell"))
            return "WBC";

        if (lower.equals("rbc") || lower.contains("red blood cell"))
            return "RBC";

        if (lower.equals("hct") || lower.contains("hematocrit"))
            return "Hematocrit";

        if (lower.equals("mcv"))
            return "MCV";

        if (lower.equals("mch"))
            return "MCH";

        if (lower.equals("mchc"))
            return "MCHC";

        if (lower.equals("rdw"))
            return "RDW";

        if (lower.equals("mpv"))
            return "MPV";

        if (lower.contains("platelet"))
            return "Platelets";

        if (lower.contains("neutrophil"))
            return "Neutrophils";

        if (lower.contains("lymphocyte"))
            return "Lymphocytes";

        if (lower.contains("monocyte"))
            return "Monocytes";

        if (lower.contains("eosinophil"))
            return "Eosinophils";

        if (lower.contains("basophil"))
            return "Basophils";

        // ===========================
        // LIVER FUNCTION
        // ===========================

        if (lower.equals("alt") || lower.contains("alanine aminotransferase"))
            return "ALT";

        if (lower.equals("ast") || lower.contains("aspartate aminotransferase"))
            return "AST";

        if (lower.equals("alp") || lower.contains("alkaline phosphatase"))
            return "ALP";

        if (lower.equals("ggt") || lower.contains("gamma glutamyl"))
            return "GGT";

        if (lower.contains("total bilirubin"))
            return "Total Bilirubin";

        if (lower.contains("direct bilirubin"))
            return "Direct Bilirubin";

        if (lower.contains("indirect bilirubin"))
            return "Indirect Bilirubin";

        if (lower.contains("albumin"))
            return "Albumin";

        if (lower.contains("globulin"))
            return "Globulin";

        if (lower.contains("total protein"))
            return "Total Protein";

        if (lower.contains("a/g"))
            return "A/G Ratio";

        // ===========================
        // KIDNEY FUNCTION
        // ===========================

        if (lower.contains("creatinine"))
            return "Creatinine";

        if (lower.contains("egfr"))
            return "eGFR";

        if (lower.contains("blood urea"))
            return "Blood Urea";

        if (lower.equals("bun"))
            return "BUN";

        if (lower.contains("uric acid"))
            return "Uric Acid";

        if (lower.contains("sodium"))
            return "Sodium";

        if (lower.contains("potassium"))
            return "Potassium";

        if (lower.contains("chloride"))
            return "Chloride";

        // ===========================
        // LIPID PROFILE
        // ===========================

        if (lower.contains("non hdl"))
            return "Non HDL Cholesterol";

        if (lower.contains("hdl"))
            return "HDL";

        if (lower.contains("ldl"))
            return "LDL";

        if (lower.contains("vldl"))
            return "VLDL";

        if (lower.contains("cholesterol"))
            return "Cholesterol";

        if (lower.contains("triglyceride"))
            return "Triglycerides";

        // ===========================
        // DIABETES
        // ===========================

        if (lower.contains("hba1c") || lower.contains("glycated hemoglobin"))
            return "HbA1c";

        if (lower.contains("fasting blood sugar"))
            return "Fasting Blood Sugar";

        if (lower.contains("post prandial"))
            return "Post Prandial Glucose";

        if (lower.contains("glucose") || lower.contains("blood sugar"))
            return "Glucose";

        // ===========================
        // THYROID
        // ===========================

        if (lower.contains("tsh") || lower.contains("thyroid stimulating hormone"))
            return "TSH";

        if (lower.equals("t3"))
            return "T3";

        if (lower.equals("t4"))
            return "T4";

        if (lower.contains("free t3"))
            return "Free T3";

        if (lower.contains("free t4"))
            return "Free T4";

        // ===========================
        // IRON PROFILE
        // ===========================

        if (lower.contains("ferritin"))
            return "Ferritin";

        if (lower.equals("iron") || lower.contains("serum iron"))
            return "Iron";

        if (lower.contains("tibc"))
            return "TIBC";

        if (lower.contains("transferrin saturation"))
            return "Transferrin Saturation";

        if (lower.contains("transferrin"))
            return "Transferrin";

        // ===========================
        // VITAMINS
        // ===========================

        if (lower.contains("vitamin d"))
            return "Vitamin D";

        if (lower.contains("vitamin b12") || lower.contains("cobalamin"))
            return "Vitamin B12";

        if (lower.contains("folate"))
            return "Folate";

        // ===========================
        // INFLAMMATION
        // ===========================

        if (lower.equals("crp") || lower.contains("c-reactive"))
            return "CRP";

        if (lower.equals("esr"))
            return "ESR";

        // ===========================
        // CARDIAC
        // ===========================

        if (lower.contains("troponin"))
            return "Troponin I";

        if (lower.contains("ck-mb"))
            return "CK-MB";

        // ===========================
        // MINERALS
        // ===========================

        if (lower.contains("calcium"))
            return "Calcium";

        if (lower.contains("phosphorus"))
            return "Phosphorus";

        if (lower.contains("magnesium"))
            return "Magnesium";

        // ===========================
        // PANCREAS
        // ===========================

        if (lower.contains("amylase"))
            return "Amylase";

        if (lower.contains("lipase"))
            return "Lipase";

        // ===========================
        // COAGULATION
        // ===========================

        if (lower.equals("pt"))
            return "PT";

        if (lower.equals("inr"))
            return "INR";

        // ===========================
        // HORMONES
        // ===========================

        if (lower.contains("prolactin"))
            return "Prolactin";

        if (lower.contains("cortisol"))
            return "Cortisol";

        // ===========================
        // TUMOR MARKERS
        // ===========================

        if (lower.equals("psa") || lower.contains("prostate specific antigen"))
            return "PSA";

        if (lower.contains("ca-125"))
            return "CA-125";

        // Unknown biomarker
        return clean;
    }
}