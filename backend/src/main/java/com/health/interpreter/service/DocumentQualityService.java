package com.health.interpreter.service;

import org.springframework.stereotype.Service;

@Service
public class DocumentQualityService {

    public static record QualityResult(
            int score,
            String label,
            double confidence,
            int biomarkerCount,
            boolean ocrSuccess
    ) {}

    public QualityResult calculateQuality(
            boolean isMedicalReport,
            boolean ocrSuccess,
            int biomarkerCount,
            double confidence
    ) {
        int score = 100;

        if (!isMedicalReport) {
            score -= 50;
        }

        if (!ocrSuccess) {
            score -= 30;
        }

        if (biomarkerCount < 5) {
            score -= 15;
        }
        if (biomarkerCount < 10) {
            score -= 5;
        }

        if (confidence < 90) {
            score -= 10;
        }
        if (confidence < 75) {
            score -= 10;
        }

        // Clamp between 0 and 100
        score = Math.max(0, Math.min(100, score));

        String label;
        if (score >= 90) {
            label = "Excellent";
        } else if (score >= 75) {
            label = "Good";
        } else if (score >= 60) {
            label = "Fair";
        } else {
            label = "Poor";
        }

        return new QualityResult(score, label, confidence, biomarkerCount, ocrSuccess);
    }
}
