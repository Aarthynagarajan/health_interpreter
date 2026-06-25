package com.health.interpreter.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.interpreter.dto.AnalysisResult;
import com.health.interpreter.entity.AiReferenceCache;
import com.health.interpreter.repository.AiReferenceCacheRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AiFallbackAnalysisService {

    @Autowired
    private GeminiAiService geminiAiService;

    @Autowired
    private AiReferenceCacheRepository aiReferenceCacheRepository;

    @Autowired
    private SeverityEngineService severityEngineService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public AnalysisResult analyzeUnknownTest(String testName, Double value, String unit, Integer age, String gender) {
        // 1. Check AI Reference Range Cache first (Issue 9)
        Optional<AiReferenceCache> cachedOpt = aiReferenceCacheRepository.findByTestNameIgnoreCase(testName);
        
        String refRange;
        String explanation;
        double confidence;

        if (cachedOpt.isPresent()) {
            AiReferenceCache cached = cachedOpt.get();
            refRange = cached.getReferenceRange();
            explanation = cached.getExplanation();
            confidence = cached.getConfidence();
        } else {
            // 2. Not found in cache: call Gemini (Issue 4)
            String prompt = String.format(
                    "Analyze the following laboratory test result for a %d-year-old %s:\n" +
                    "- Test Name: %s\n" +
                    "- Value: %s\n" +
                    "- Unit: %s\n\n" +
                    "AI SAFETY & CLINICAL RULES:\n" +
                    "1. DO NOT diagnose specific diseases or conditions.\n" +
                    "2. DO NOT prescribe medication or medical treatments.\n" +
                    "3. Use clear, simple, educational language only.\n" +
                    "4. Always explicitly recommend consulting a healthcare professional.\n" +
                    "5. If you are uncertain about the range or significance of this test, lower the confidence score.\n\n" +
                    "You must return STRICT JSON format (strictly the JSON object, no markdown wrappers, no backticks, no other text). " +
                    "The JSON object must have these exact keys:\n" +
                    "{\n" +
                    "  \"testName\": \"%s\",\n" +
                    "  \"referenceRange\": \"(String representation of the normal range, e.g. '7-55 U/L' or '< 100 mg/dL')\",\n" +
                    "  \"status\": \"(String, one of: NORMAL, HIGH, LOW)\",\n" +
                    "  \"confidence\": (Number between 0 and 100 representing your confidence in this range/analysis),\n" +
                    "  \"explanation\": \"(String plain-English simple explanation of what this test represents and what this value indicates)\"\n" +
                    "}",
                    age, gender, testName, value, unit, testName
            );

            try {
                String rawJson = geminiAiService.callGemini(prompt);
                JsonNode root = objectMapper.readTree(rawJson.trim());

                refRange = root.path("referenceRange").asText("N/A");
                confidence = root.path("confidence").asDouble(70.0);
                explanation = root.path("explanation").asText("Analyzed using AI fallback engine.");

                // Sanitize response to satisfy Issue 7 Safety Layer
                explanation = sanitizeExplanation(explanation);

                // Save to cache (Issue 9)
                AiReferenceCache cacheEntry = new AiReferenceCache(testName, refRange, explanation, confidence);
                aiReferenceCacheRepository.save(cacheEntry);

            } catch (Exception e) {
                // Graceful fallback on API failure
                refRange = "N/A";
                explanation = "Unable to determine interpretation for this test.";
                confidence = 0.0;
            }
        }

        // 3. Classify status, severity and deviations based on the reference range bounds
        Double minVal = null;
        Double maxVal = null;
        try {
            String cleanRange = refRange.replaceAll("[a-zA-Z/\\s%]", "");
            if (cleanRange.contains("-")) {
                String[] parts = cleanRange.split("-");
                if (parts.length >= 2) {
                    minVal = tryParseDouble(parts[0]);
                    maxVal = tryParseDouble(parts[1]);
                }
            } else if (cleanRange.startsWith("<")) {
                maxVal = tryParseDouble(cleanRange.replace("<", ""));
            } else if (cleanRange.startsWith(">")) {
                minVal = tryParseDouble(cleanRange.replace(">", ""));
            }
        } catch (Exception e) {
            // Ignore format errors
        }

        String status = "NORMAL";
        String severity = severityEngineService.classifySeverity(value, minVal, maxVal);
        if (severity.contains("HIGH")) {
            status = "HIGH";
        } else if (severity.contains("LOW")) {
            status = "LOW";
        }

        return new AnalysisResult(
                testName,
                value,
                unit,
                status,
                severity,
                refRange,
                confidence,
                explanation,
                "AI"
        );
    }

    private String sanitizeExplanation(String text) {
        if (text == null) return "";
        String lower = text.toLowerCase();
        
        // Safety Layer checks (Issue 7)
        if (lower.contains("you have cancer") || 
            lower.contains("you have thyroid disease") || 
            lower.contains("you should take medication") || 
            lower.contains("diagnose") || 
            lower.contains("prescription") || 
            lower.contains("prescribe")) {
            return "This result may warrant discussion with a healthcare professional.";
        }
        return text;
    }

    private Double tryParseDouble(String str) {
        try {
            return Double.parseDouble(str.trim());
        } catch (Exception e) {
            return null;
        }
    }
}
