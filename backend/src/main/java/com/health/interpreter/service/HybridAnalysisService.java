package com.health.interpreter.service;

import com.health.interpreter.dto.AnalysisResult;
import com.health.interpreter.entity.ReferenceRange;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class HybridAnalysisService {

    @Autowired
    private ReferenceRangeService referenceRangeService;

    @Autowired
    private SeverityEngineService severityEngineService;

    @Autowired
    private AiFallbackAnalysisService aiFallbackAnalysisService;

    @Autowired
    private BiomarkerNormalizationService biomarkerNormalizationService;

    public AnalysisResult analyzeTest(String testName,
                                      Double value,
                                      String unit,
                                      Integer age,
                                      String gender) {

        String normalizedName = biomarkerNormalizationService.normalize(testName);

        System.out.println("\n===============================");
        System.out.println("Original Test : " + testName);
        System.out.println("Normalized    : " + normalizedName);
        System.out.println("Value         : " + value);
        System.out.println("Unit          : " + unit);
        System.out.println("Gender        : " + gender);
        System.out.println("Age           : " + age);

        ReferenceRange range =
                referenceRangeService.findRange(normalizedName, gender, age);

        if (range != null) {

            System.out.println("DATABASE RANGE FOUND");
            System.out.println("Min : " + range.getMinValue());
            System.out.println("Max : " + range.getMaxValue());
            System.out.println("Source : " + range.getSource());

            String severity =
                    severityEngineService.classifySeverity(value, range);

            String status = "NORMAL";

            if (severity.contains("LOW")) {
                status = "LOW";
            } else if (severity.contains("HIGH")) {
                status = "HIGH";
            }

            String refRange =
                    (range.getMinValue() != null ? range.getMinValue() : "-")
                    + " - "
                    + (range.getMaxValue() != null ? range.getMaxValue() : "-");

            return new AnalysisResult(
                    normalizedName,
                    value,
                    unit,
                    status,
                    severity,
                    refRange,
                    100.0,
                    "Compared against database reference range.",
                    "DATABASE"
            );
        }

        System.out.println("NO DATABASE RANGE FOUND");
        System.out.println("FALLING BACK TO AI");

        return aiFallbackAnalysisService.analyzeUnknownTest(
                normalizedName,
                value,
                unit,
                age,
                gender
        );
    }
}