package com.health.interpreter.controller;

import com.health.interpreter.dto.DashboardSummaryResponse;
import com.health.interpreter.dto.ReportResponse;
import com.health.interpreter.entity.Report;
import com.health.interpreter.service.ReportService;
import com.health.interpreter.service.PDFExportService;
import com.health.interpreter.exception.BadRequestException;
import com.health.interpreter.entity.TestResult;
import com.health.interpreter.repository.TestResultRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    @Autowired
    private ReportService reportService;

    @Autowired
    private TestResultRepository testResultRepository;

    @Autowired
    private PDFExportService pdfExportService;

    @PostMapping("/upload")
    public ResponseEntity<ReportResponse> uploadReport(@RequestParam("file") MultipartFile file) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Report report = reportService.uploadAndProcessReport(file, username);
        return new ResponseEntity<>(mapToResponse(report), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<ReportResponse>> getReports() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        List<ReportResponse> reports = reportService.getUserReports(username).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(reports);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReportResponse> getReportById(@PathVariable("id") Long id) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Report report = reportService.getReportDetails(id, username);
        return ResponseEntity.ok(mapToResponse(report));
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> downloadReport(@PathVariable("id") Long id) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Report report = reportService.getReportDetails(id, username);
        try {
            byte[] pdfBytes = pdfExportService.exportReportToPDF(report);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "Health_Report_Interpretation_" + id + ".pdf");
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(pdfBytes);
        } catch (Exception e) {
            throw new BadRequestException("Failed to generate PDF report: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReport(@PathVariable("id") Long id) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        reportService.deleteReport(id, username);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardSummaryResponse> getDashboardSummary() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        DashboardSummaryResponse summary = reportService.getDashboardSummary(username);
        return ResponseEntity.ok(summary);
    }

    private ReportResponse mapToResponse(Report r) {
        List<TestResult> results = testResultRepository.findByReport(r);
        List<String> categories = new ArrayList<>();
        boolean hasCbc = false;
        boolean hasIron = false;
        boolean hasLipid = false;
        boolean hasThyroid = false;
        boolean hasKidney = false;
        boolean hasVitamin = false;

        for (TestResult tr : results) {
            String name = tr.getTestName().toLowerCase();
            if (name.contains("hemoglobin") || name.contains("platelet") || name.contains("wbc") || name.contains("rbc") || name.contains("hgb") || name.contains("plt")) {
                hasCbc = true;
            }
            if (name.contains("ferritin") || name.contains("iron") || name.contains("tibc") || name.contains("transferrin")) {
                hasIron = true;
            }
            if (name.contains("cholesterol") || name.contains("hdl") || name.contains("ldl") || name.contains("triglyceride")) {
                hasLipid = true;
            }
            if (name.contains("tsh") || name.contains("t3") || name.contains("t4") || name.contains("thyroid")) {
                hasThyroid = true;
            }
            if (name.contains("creatinine") || name.contains("egfr") || name.contains("bun") || name.contains("urea") || name.contains("kidney")) {
                hasKidney = true;
            }
            if (name.contains("vitamin") || name.contains("folate") || name.contains("b12") || name.contains("cobalamin")) {
                hasVitamin = true;
            }
        }

        if (hasCbc) categories.add("CBC");
        if (hasIron) categories.add("Iron Profile");
        if (hasLipid) categories.add("Lipid Profile");
        if (hasThyroid) categories.add("Thyroid Profile");
        if (hasKidney) categories.add("Kidney Function");
        if (hasVitamin) categories.add("Vitamin Profile");

        return new ReportResponse(
                r.getId(),
                r.getFileName(),
                r.getFileSize(),
                r.getFileType(),
                r.getStatus(),
                r.getHealthScore(),
                r.getCreatedAt(),
                r.getDocumentType(),
                r.getQualityScore(),
                r.getClassificationConfidence(),
                categories
        );
    }
}
