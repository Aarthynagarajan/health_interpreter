package com.health.interpreter.service;

import com.health.interpreter.entity.*;
import com.health.interpreter.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TrendAnalysisService {

    @Autowired
    private ReportRepository reportRepository;

    @Autowired
    private TestResultRepository testResultRepository;

    @Autowired
    private UserRepository userRepository;

    public record TrendDataPoint(String date, Double value, String unit) {}
    public record BiomarkerTrend(String testName, List<TrendDataPoint> dataPoints, String trend, String explanation) {}

    public List<BiomarkerTrend> compareReports(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Fetch all reports sorted by date ascending
        List<Report> reports = reportRepository.findByUserOrderByCreatedAtDesc(user);
        Collections.reverse(reports); // chronological order

        if (reports.size() < 2) {
            // Not enough reports for trends, but let's return data points with "Stable"
            return buildSingleReportTrends(reports);
        }

        // Map of testName -> list of results
        Map<String, List<TestResult>> resultsByMarker = new HashMap<>();
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MMM yyyy");

        for (Report r : reports) {
            List<TestResult> results = testResultRepository.findByReport(r);
            String dateStr = r.getCreatedAt().format(dateFormatter);

            for (TestResult tr : results) {
                String key = tr.getTestName();
                // Normalize names to match (e.g. Vitamin D, Ferritin, TSH, etc.)
                String normalizedKey = normalizeMarkerName(key);
                resultsByMarker.computeIfAbsent(normalizedKey, k -> new ArrayList<>()).add(tr);
            }
        }

        List<BiomarkerTrend> trends = new ArrayList<>();

        for (Map.Entry<String, List<TestResult>> entry : resultsByMarker.entrySet()) {
            String markerName = entry.getKey();
            List<TestResult> markerResults = entry.getValue();

            // Build data points
            List<TrendDataPoint> dataPoints = markerResults.stream()
                    .map(tr -> {
                        String dateStr = tr.getReport().getCreatedAt().format(dateFormatter);
                        return new TrendDataPoint(dateStr, tr.getValue(), tr.getUnit());
                    })
                    .collect(Collectors.toList());

            if (markerResults.size() < 2) {
                trends.add(new BiomarkerTrend(markerName, dataPoints, "Stable", "Only one data point available."));
                continue;
            }

            // Calculate trend using the last two values
            TestResult prevResult = markerResults.get(markerResults.size() - 2);
            TestResult currResult = markerResults.get(markerResults.size() - 1);

            double prevDev = calculateDeviation(prevResult);
            double currDev = calculateDeviation(currResult);

            String trendStatus;
            String explanation;

            if (currDev < prevDev) {
                trendStatus = "Improving";
                explanation = String.format("Your %s levels are showing improvement, moving closer to the optimal reference range.", markerName);
            } else if (currDev > prevDev) {
                trendStatus = "Declining";
                explanation = String.format("Your %s levels have moved further away from the optimal reference range since your last test.", markerName);
            } else {
                trendStatus = "Stable";
                explanation = String.format("Your %s levels have remained stable and consistent since your last test.", markerName);
            }

            trends.add(new BiomarkerTrend(markerName, dataPoints, trendStatus, explanation));
        }

        return trends;
    }

    private List<BiomarkerTrend> buildSingleReportTrends(List<Report> reports) {
        List<BiomarkerTrend> trends = new ArrayList<>();
        if (reports.isEmpty()) return trends;

        Report report = reports.get(0);
        List<TestResult> results = testResultRepository.findByReport(report);
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MMM yyyy");
        String dateStr = report.getCreatedAt().format(dateFormatter);

        for (TestResult tr : results) {
            String markerName = normalizeMarkerName(tr.getTestName());
            List<TrendDataPoint> pts = List.of(new TrendDataPoint(dateStr, tr.getValue(), tr.getUnit()));
            trends.add(new BiomarkerTrend(markerName, pts, "Stable", "Upload more reports to see trend analysis."));
        }
        return trends;
    }

    private double calculateDeviation(TestResult r) {
        Double val = r.getValue();
        if (val == null) return 0.0;

        Double min = null;
        Double max = null;

        if (r.getReferenceRangeStr() != null && !r.getReferenceRangeStr().isEmpty()) {
            try {
                String clean = r.getReferenceRangeStr().replaceAll("[a-zA-Z/\\s%]", "");
                if (clean.contains("-")) {
                    String[] parts = clean.split("-");
                    min = Double.parseDouble(parts[0].trim());
                    max = Double.parseDouble(parts[1].trim());
                } else if (clean.startsWith("<")) {
                    max = Double.parseDouble(clean.replace("<", "").trim());
                } else if (clean.startsWith(">")) {
                    min = Double.parseDouble(clean.replace(">", "").trim());
                }
            } catch (Exception e) {}
        } else if (r.getReferenceRange() != null) {
            min = r.getReferenceRange().getMinValue();
            max = r.getReferenceRange().getMaxValue();
        }

        if (min == null && max == null) return 0.0;

        if (min != null && val < min) {
            return (min - val) / min;
        }
        if (max != null && val > max) {
            return (val - max) / max;
        }

        return 0.0; // Normal range = 0 deviation
    }

    private String normalizeMarkerName(String rawName) {
        String name = rawName.trim().toLowerCase();
        if (name.equalsIgnoreCase("hgb") || name.equalsIgnoreCase("hemoglobin")) {
            return "Hemoglobin";
        }
        if (name.equalsIgnoreCase("ferritin")) {
            return "Ferritin";
        }
        if (name.equalsIgnoreCase("tsh") || name.contains("thyroid stimulating")) {
            return "TSH";
        }
        if (name.contains("vitamin d") || name.contains("25-oh")) {
            return "Vitamin D";
        }
        if (name.equalsIgnoreCase("glucose") || name.contains("blood sugar")) {
            return "Glucose";
        }
        if (name.equalsIgnoreCase("hba1c")) {
            return "HbA1c";
        }
        if (name.equalsIgnoreCase("cholesterol") || name.equalsIgnoreCase("total cholesterol")) {
            return "Cholesterol";
        }
        // Capitalize first letter as fallback
        return Character.toUpperCase(rawName.charAt(0)) + rawName.substring(1);
    }
}
