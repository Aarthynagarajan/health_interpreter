package com.health.interpreter.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.interpreter.exception.BadRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DocumentValidationService {

    @Autowired
    private GeminiAiService geminiAiService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public static record ValidationResult(String documentType, String displayType, double confidence) {}

    // Keywords arrays
    private static final String[] MEDICAL_KEYWORDS_1 = {
            "hemoglobin", "ferritin", "tsh", "hba1c", "creatinine", "platelet", "rbc", "wbc", "laboratory", "reference range"
    };

    private static final String[] MEDICAL_KEYWORDS_2 = {
            "hemoglobin", "ferritin", "tsh", "vitamin d", "vitamin b12", "glucose", "hba1c", "creatinine", "egfr", "hdl", "ldl", "triglycerides"
    };

    private static final String[] ACADEMIC_KEYWORDS = {
            "aim", "objective", "procedure", "result", "interpolation", "experiment", "tools used", "materials required"
    };

    private static final String[] RESUME_KEYWORDS = {
            "education", "skills", "experience", "projects", "internship", "certification"
    };

    private static final String[] RESEARCH_KEYWORDS = {
            "abstract", "methodology", "conclusion", "references"
    };

    private static final String[] INVOICE_KEYWORDS = {
            "invoice number", "amount", "gst", "payment"
    };

    public ValidationResult validateDocument(String extractedText) {
        if (extractedText == null || extractedText.trim().isEmpty()) {
            throw new BadRequestException("Invalid Document\nDetected Type: Unknown\nPlease upload a valid laboratory report.");
        }

        String lowerText = extractedText.toLowerCase();

        // 1. Keyword-based detection & count
        List<String> detectedMedical1 = Arrays.stream(MEDICAL_KEYWORDS_1).filter(lowerText::contains).collect(Collectors.toList());
        List<String> detectedMedical2 = Arrays.stream(MEDICAL_KEYWORDS_2).filter(lowerText::contains).collect(Collectors.toList());
        List<String> detectedAcademic = Arrays.stream(ACADEMIC_KEYWORDS).filter(lowerText::contains).collect(Collectors.toList());
        List<String> detectedResume = Arrays.stream(RESUME_KEYWORDS).filter(lowerText::contains).collect(Collectors.toList());
        List<String> detectedResearch = Arrays.stream(RESEARCH_KEYWORDS).filter(lowerText::contains).collect(Collectors.toList());
        List<String> detectedInvoice = Arrays.stream(INVOICE_KEYWORDS).filter(lowerText::contains).collect(Collectors.toList());

        long medicalCount1 = detectedMedical1.size();
        long medicalCount2 = detectedMedical2.size();
        long academicCount = detectedAcademic.size();
        long resumeCount = detectedResume.size();
        long researchCount = detectedResearch.size();
        long invoiceCount = detectedInvoice.size();

        String documentType = null;
        double confidence = 0.0;

        // Decision Rules: Check Medical and Academic thresholds first
        if (medicalCount1 >= 5 || medicalCount2 >= 5) {
            documentType = "MEDICAL_REPORT";
            confidence = 99.0;
        } else if (academicCount >= 5) {
            documentType = "ACADEMIC_REPORT";
            confidence = 99.0;
        }

        // 2. Call Gemini only when no category reaches threshold
        if (documentType == null) {
            boolean isMock = geminiAiService.isMockConfigured();
            if (!isMock) {
                String prompt = "Analyze the following document text and classify its document type. Return JSON only in this format:\n" +
                        "{\n" +
                        "  \"documentType\": \"MEDICAL_REPORT\",\n" +
                        "  \"confidence\": 95,\n" +
                        "  \"isMedicalReport\": true\n" +
                        "}\n" +
                        "Possible document types:\n" +
                        "MEDICAL_REPORT, ACADEMIC_REPORT, RESUME, RESEARCH_PAPER, INVOICE, BOOK, PROJECT_DOCUMENTATION, CERTIFICATE, UNKNOWN\n\n" +
                        "Document text snippet (first 3000 chars):\n" +
                        (extractedText.length() > 3000 ? extractedText.substring(0, 3000) : extractedText);

                try {
                    String rawJson = geminiAiService.callGemini(prompt);
                    String cleanJson = cleanJsonString(rawJson);
                    JsonNode root = objectMapper.readTree(cleanJson);
                    documentType = root.path("documentType").asText("UNKNOWN").toUpperCase();
                    confidence = root.path("confidence").asDouble(95.0);
                } catch (Exception e) {
                    System.err.println("Error parsing Gemini validation response: " + e.getMessage());
                    documentType = "UNKNOWN";
                    confidence = 50.0;
                }
            } else {
                // Mock classification fallback if Gemini is mock-configured
                documentType = detectMockType(lowerText, resumeCount, invoiceCount, researchCount, academicCount);
                confidence = 95.0;
            }
        }

        String displayType = getDisplayType(documentType);

        // Debug Logging (Strict compliance with output requirements)
        System.out.println("--- Document Validation Heuristic Logs ---");
        System.out.println("Detected Keywords:");
        System.out.println("  MEDICAL_REPORT (List 1): " + detectedMedical1);
        System.out.println("  MEDICAL_REPORT (List 2): " + detectedMedical2);
        System.out.println("  ACADEMIC_REPORT: " + detectedAcademic);
        System.out.println("  RESUME: " + detectedResume);
        System.out.println("  RESEARCH_PAPER: " + detectedResearch);
        System.out.println("  INVOICE: " + detectedInvoice);
        System.out.println("Keyword Counts:");
        System.out.println("  MEDICAL_REPORT (List 1): " + medicalCount1);
        System.out.println("  MEDICAL_REPORT (List 2): " + medicalCount2);
        System.out.println("  ACADEMIC_REPORT: " + academicCount);
        System.out.println("  RESUME: " + resumeCount);
        System.out.println("  RESEARCH_PAPER: " + researchCount);
        System.out.println("  INVOICE: " + invoiceCount);
        System.out.println("Final Classification: " + documentType);
        System.out.println("Confidence: " + confidence);
        System.out.println("------------------------------------------");

        if (!"MEDICAL_REPORT".equals(documentType) || confidence < 70.0) {
            throw new BadRequestException("Invalid Document\nDetected Type: " + displayType + "\nPlease upload a valid laboratory report.");
        }

        return new ValidationResult(documentType, displayType, confidence);
    }

    private String cleanJsonString(String rawJson) {
        if (rawJson == null) return "";
        String trimmed = rawJson.trim();
        if (trimmed.startsWith("```")) {
            int firstLineBreak = trimmed.indexOf('\n');
            if (firstLineBreak != -1) {
                trimmed = trimmed.substring(firstLineBreak + 1);
            } else {
                trimmed = trimmed.substring(3);
            }
            if (trimmed.endsWith("```")) {
                trimmed = trimmed.substring(0, trimmed.length() - 3);
            }
            trimmed = trimmed.trim();
        }
        return trimmed;
    }

    private String detectMockType(String lowerText, long resumeCount, long invoiceCount, long researchCount, long academicCount) {
        if (academicCount >= 3 || lowerText.contains("aim") || lowerText.contains("procedure") || lowerText.contains("interpolation")) {
            return "ACADEMIC_REPORT";
        }
        if (invoiceCount >= 2 || lowerText.contains("invoice") || lowerText.contains("bill to") || lowerText.contains("amount due")) {
            return "INVOICE";
        }
        if (researchCount >= 2 || lowerText.contains("abstract") || lowerText.contains("methodology")) {
            return "RESEARCH_PAPER";
        }
        if (lowerText.contains("documentation") || lowerText.contains("system architecture") || lowerText.contains("api design") || lowerText.contains("project documentation")) {
            return "PROJECT_DOCUMENTATION";
        }
        if (lowerText.contains("chapter") || lowerText.contains("novel") || lowerText.contains("prologue")) {
            return "BOOK";
        }
        if (lowerText.contains("certificate") || lowerText.contains("certifies") || lowerText.contains("certified")) {
            return "CERTIFICATE";
        }
        if (resumeCount >= 3 || lowerText.contains("resume") || lowerText.contains("cv ") || (lowerText.contains("experience") && lowerText.contains("education"))) {
            return "RESUME";
        }
        if (lowerText.contains("hemoglobin") || lowerText.contains("laboratory") || lowerText.contains("reference range") || lowerText.contains("blood report")) {
            return "MEDICAL_REPORT";
        }
        return "UNKNOWN";
    }

    private String getDisplayType(String docType) {
        if (docType == null) return "Unknown";
        switch (docType.toUpperCase()) {
            case "MEDICAL_REPORT": return "Medical Report";
            case "ACADEMIC_REPORT": return "Academic Report";
            case "RESUME": return "Resume";
            case "RESEARCH_PAPER": return "Research Paper";
            case "INVOICE": return "Invoice";
            case "BOOK": return "Book";
            case "PROJECT_DOCUMENTATION": return "Project Documentation";
            case "CERTIFICATE": return "Certificate";
            default: return "Unknown";
        }
    }
}
