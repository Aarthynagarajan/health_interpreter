package com.health.interpreter.controller;

import com.health.interpreter.dto.DoctorQuestionResponse;
import com.health.interpreter.dto.HealthPatternResponse;
import com.health.interpreter.dto.AnalysisResult;
import com.health.interpreter.entity.Report;
import com.health.interpreter.repository.DoctorQuestionRepository;
import com.health.interpreter.repository.HealthPatternRepository;
import com.health.interpreter.repository.TestResultRepository;
import com.health.interpreter.service.ReportService;
import com.health.interpreter.service.TrendAnalysisService;
import com.health.interpreter.service.MedicalGlossaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class AnalysisController {

    @Autowired
    private ReportService reportService;

    @Autowired
    private TestResultRepository testResultRepository;

    @Autowired
    private HealthPatternRepository healthPatternRepository;

    @Autowired
    private DoctorQuestionRepository doctorQuestionRepository;

    @Autowired
    private TrendAnalysisService trendAnalysisService;

    @Autowired
    private MedicalGlossaryService medicalGlossaryService;

    @GetMapping("/glossary/{testName}")
    public ResponseEntity<MedicalGlossaryService.GlossaryEntry> getGlossaryEntry(@PathVariable("testName") String testName) {
        MedicalGlossaryService.GlossaryEntry entry = medicalGlossaryService.getGlossaryEntry(testName);
        return ResponseEntity.ok(entry);
    }

    @GetMapping("/trends")
    public ResponseEntity<List<TrendAnalysisService.BiomarkerTrend>> getTrends() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        List<TrendAnalysisService.BiomarkerTrend> trends = trendAnalysisService.compareReports(username);
        return ResponseEntity.ok(trends);
    }

    @GetMapping("/results/{id}")
    public ResponseEntity<List<AnalysisResult>> getTestResults(@PathVariable("id") Long reportId) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Report report = reportService.getReportDetails(reportId, username); // Ownership verification

        List<AnalysisResult> responses = testResultRepository.findByReport(report).stream()
                .map(r -> {
                    String refStr = "N/A";
                    if (r.getReferenceRangeStr() != null && !r.getReferenceRangeStr().isEmpty()) {
                        refStr = r.getReferenceRangeStr();
                    } else if (r.getReferenceRange() != null) {
                        refStr = String.format("%s - %s",
                                r.getReferenceRange().getMinValue() != null ? r.getReferenceRange().getMinValue().toString() : "0",
                                r.getReferenceRange().getMaxValue() != null ? r.getReferenceRange().getMaxValue().toString() : "N/A"
                        );
                    }
                    String status = "NORMAL";
                    if (r.getSeverity().contains("HIGH")) {
                        status = "HIGH";
                    } else if (r.getSeverity().contains("LOW")) {
                        status = "LOW";
                    }

                    return new AnalysisResult(
                            r.getTestName(),
                            r.getValue(),
                            r.getUnit(),
                            status,
                            r.getSeverity(),
                            refStr,
                            r.getConfidence(),
                            r.getExplanation(),
                            r.getSource()
                    );
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    @GetMapping("/questions/{reportId}")
    public ResponseEntity<List<DoctorQuestionResponse>> getDoctorQuestions(@PathVariable("reportId") Long reportId) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Report report = reportService.getReportDetails(reportId, username); // Ownership verification

        List<DoctorQuestionResponse> responses = doctorQuestionRepository.findByReport(report).stream()
                .map(q -> new DoctorQuestionResponse(
                        q.getId(),
                        q.getQuestionText(),
                        q.getExplanation()
                ))
                .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    @GetMapping("/patterns/{reportId}")
    public ResponseEntity<List<HealthPatternResponse>> getHealthPatterns(@PathVariable("reportId") Long reportId) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Report report = reportService.getReportDetails(reportId, username); // Ownership verification

        List<HealthPatternResponse> responses = healthPatternRepository.findByReport(report).stream()
                .map(p -> new HealthPatternResponse(
                        p.getId(),
                        p.getPatternName(),
                        p.getDescription(),
                        p.getConfidence(),
                        p.getSeverity()
                ))
                .collect(Collectors.toList());

        return ResponseEntity.ok(responses);
    }

    @GetMapping("/reports/{id}/explanation")
    public ResponseEntity<String> getReportExplanation(@PathVariable("id") Long id) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Report report = reportService.getReportDetails(id, username);
        
        // rawText holds either the extracted text or the AI explanation + disclaimer
        return ResponseEntity.ok(report.getRawText());
    }
}
