package com.health.interpreter.service;

import com.health.interpreter.dto.DashboardSummaryResponse;
import com.health.interpreter.dto.ParsedLabValue;
import com.health.interpreter.dto.AnalysisResult;
import com.health.interpreter.entity.*;
import com.health.interpreter.exception.BadRequestException;
import com.health.interpreter.exception.ResourceNotFoundException;
import com.health.interpreter.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class ReportService {

    @Autowired
    private ReportRepository reportRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TestResultRepository testResultRepository;

    @Autowired
    private ReferenceRangeRepository referenceRangeRepository;

    @Autowired
    private HealthPatternRepository healthPatternRepository;

    @Autowired
    private DoctorQuestionRepository doctorQuestionRepository;

    @Autowired
    private AnalysisHistoryRepository analysisHistoryRepository;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Autowired
    private PdfExtractionService pdfExtractionService;

    @Autowired
    private LabValueExtractionService labValueExtractionService;

    @Autowired
    private ReferenceRangeService referenceRangeService;

    @Autowired
    private SeverityEngineService severityEngineService;

    @Autowired
    private GeminiAiService geminiAiService;

    @Autowired
    private HybridAnalysisService hybridAnalysisService;

    @Autowired
    private DocumentValidationService documentValidationService;

    @Autowired
    private DocumentQualityService documentQualityService;

    @Transactional
    public Report uploadAndProcessReport(MultipartFile file, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        // 1. Create Report Placeholder
        Report report = new Report();
        report.setUser(user);
        report.setFileName(file.getOriginalFilename());
        report.setFileSize(file.getSize());
        report.setFileType(file.getContentType());
        report.setStatus("UPLOADED");
        report = reportRepository.save(report);

        // Audit & History logging
        auditLogRepository.save(new AuditLog(user.getId(), "REPORT_UPLOAD", "Uploaded file: " + file.getOriginalFilename(), null));
        AnalysisHistory step1 = analysisHistoryRepository.save(new AnalysisHistory(report, "PDF_EXTRACTION", "RUNNING", null));

        String extractedText;
        try {
            // 2. Extract PDF Text
            extractedText = pdfExtractionService.extractText(file);
            
            // Validate document (Issue 1)
            DocumentValidationService.ValidationResult validation = documentValidationService.validateDocument(extractedText);
            
            report.setRawText(extractedText);
            report.setDocumentType(validation.displayType());
            report.setClassificationConfidence(validation.confidence());
            report.setStatus("EXTRACTED");
            reportRepository.save(report);
            
            step1.setStatus("SUCCESS");
            analysisHistoryRepository.save(step1);
        } catch (BadRequestException e) {
            step1.setStatus("FAILED");
            step1.setErrorMessage(e.getMessage());
            analysisHistoryRepository.save(step1);
            
            report.setStatus("FAILED");
            reportRepository.save(report);
            throw e;
        } catch (Exception e) {
            step1.setStatus("FAILED");
            step1.setErrorMessage(e.getMessage());
            analysisHistoryRepository.save(step1);
            
            report.setStatus("FAILED");
            reportRepository.save(report);
            throw new BadRequestException("PDF extraction failed: " + e.getMessage());
        }

        // 3. Parse Biomarker Values
        AnalysisHistory step2 = analysisHistoryRepository.save(new AnalysisHistory(report, "VALUE_PARSING", "RUNNING", null));
        List<ParsedLabValue> parsedValues;
        try {
            parsedValues = labValueExtractionService.extractValues(extractedText);
            step2.setStatus("SUCCESS");
            analysisHistoryRepository.save(step2);
        } catch (Exception e) {
            step2.setStatus("FAILED");
            step2.setErrorMessage(e.getMessage());
            analysisHistoryRepository.save(step2);
            
            report.setStatus("FAILED");
            reportRepository.save(report);
            throw new BadRequestException("Biomarker parsing failed: " + e.getMessage());
        }

        // 4. Resolve ranges and compute severity
        List<TestResult> results = new ArrayList<>();
        int deductionSum = 0;
        
        // Hardcode a default profile for demo purposes (e.g. ALL, age 30)
        String gender = "ALL"; 
        int age = 30;

        for (ParsedLabValue pv : parsedValues) {
            AnalysisResult ar = hybridAnalysisService.analyzeTest(pv.testName(), pv.value(), pv.unit(), age, gender);

            TestResult tr = new TestResult();
            tr.setReport(report);
            tr.setTestName(ar.getTestName());
            tr.setValue(ar.getValue());
            tr.setUnit(ar.getUnit());
            tr.setSeverity(ar.getSeverity());
            tr.setConfidence(ar.getConfidence());
            tr.setSource(ar.getSource());
            tr.setExplanation(ar.getExplanation());
            tr.setReferenceRangeStr(ar.getReferenceRange());

            ReferenceRange range = referenceRangeService.findRange(ar.getTestName(), gender, age);
            tr.setReferenceRange(range);

            String severity = ar.getSeverity();
            switch (severity) {
                case "MILDLY_LOW", "MILDLY_HIGH" -> deductionSum += 2;
                case "MODERATELY_LOW", "MODERATELY_HIGH" -> deductionSum += 5;
                case "SEVERELY_LOW", "SEVERELY_HIGH" -> deductionSum += 10;
            }

            results.add(testResultRepository.save(tr));
        }

        // Compute Health Score (capped between 0 and 100)
        int finalScore = Math.max(0, 100 - deductionSum);
        report.setHealthScore(finalScore);
        
        // Compute Quality Score using DocumentQualityService
        boolean isMedical = "MEDICAL_REPORT".equals(report.getDocumentType()) || "Medical Report".equalsIgnoreCase(report.getDocumentType());
        boolean ocrSuccess = (extractedText != null && !extractedText.trim().isEmpty());
        double avgBiomarkerConf = parsedValues.stream()
                .mapToDouble(ParsedLabValue::confidence)
                .average()
                .orElse(100.0);

        DocumentQualityService.QualityResult qr = documentQualityService.calculateQuality(
                isMedical,
                ocrSuccess,
                parsedValues.size(),
                avgBiomarkerConf
        );

        report.setQualityScore(qr.score());

        report.setStatus("PARSED");
        reportRepository.save(report);

        // 5. AI Interpretation (Explanation, patterns, doctor questions)
        AnalysisHistory step3 = analysisHistoryRepository.save(new AnalysisHistory(report, "AI_INTERPRETATION", "RUNNING", null));
        try {
            Map<String, Object> aiResult = geminiAiService.analyzeReportWithAI(results, gender, age);

            // Save health patterns
            List<Map<String, Object>> patterns = (List<Map<String, Object>>) aiResult.get("patterns");
            if (patterns != null) {
                for (Map<String, Object> p : patterns) {
                    HealthPattern hp = new HealthPattern();
                    hp.setReport(report);
                    hp.setPatternName((String) p.get("patternName"));
                    hp.setDescription((String) p.get("description"));
                    hp.setConfidence((Double) p.get("confidence"));
                    hp.setSeverity((String) p.get("severity"));
                    healthPatternRepository.save(hp);
                }
            }

            // Save doctor questions
            List<Map<String, String>> questions = (List<Map<String, String>>) aiResult.get("doctorQuestions");
            if (questions != null) {
                for (Map<String, String> q : questions) {
                    DoctorQuestion dq = new DoctorQuestion();
                    dq.setReport(report);
                    dq.setQuestionText(q.get("questionText"));
                    dq.setExplanation(q.get("explanation"));
                    doctorQuestionRepository.save(dq);
                }
            }

            // Save risk summary as text in report context if required (or we can inject it into a general response)
            // For simplicity, we append it or use the explanation
            String explanation = (String) aiResult.get("explanation");
            String riskSummary = (String) aiResult.get("riskSummary");
            
            // We append the medical disclaimer safely to rawText or return it dynamically
            report.setRawText(explanation + "\n\n--- AI DISCLAIMER ---\n" + riskSummary);
            report.setStatus("ANALYZED");
            reportRepository.save(report);

            step3.setStatus("SUCCESS");
            analysisHistoryRepository.save(step3);
        } catch (Exception e) {
            step3.setStatus("FAILED");
            step3.setErrorMessage(e.getMessage());
            analysisHistoryRepository.save(step3);
            
            // Still mark parsed reports as readable even if AI summary step fails
            report.setStatus("PARSED");
            reportRepository.save(report);
        }

        return report;
    }

    @Transactional(readOnly = true)
    public List<Report> getUserReports(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return reportRepository.findByUserOrderByCreatedAtDesc(user);
    }

    @Transactional(readOnly = true)
    public Report getReportDetails(Long id, String username) {
        Report report = reportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found: " + id));
        if (!report.getUser().getUsername().equals(username)) {
            throw new BadRequestException("Unauthorized access to this report");
        }
        return report;
    }

    @Transactional
    public void deleteReport(Long id, String username) {
        Report report = getReportDetails(id, username);
        reportRepository.delete(report);
    }

    @Transactional(readOnly = true)
    public DashboardSummaryResponse getDashboardSummary(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        List<Report> reports = reportRepository.findByUser(user);
        if (reports.isEmpty()) {
            return new DashboardSummaryResponse(0, 0, 0, 0, 100);
        }

        long totalReports = reports.size();
        long abnormalResults = 0;
        long patternsCount = 0;
        long questionsCount = 0;
        int healthScoreSum = 0;

        for (Report r : reports) {
            healthScoreSum += r.getHealthScore();
            abnormalResults += testResultRepository.findByReport(r).stream()
                    .filter(t -> !t.getSeverity().equals("NORMAL")).count();
            patternsCount += healthPatternRepository.findByReport(r).size();
            questionsCount += doctorQuestionRepository.findByReport(r).size();
        }

        int avgHealthScore = healthScoreSum / reports.size();

        return new DashboardSummaryResponse(
                totalReports,
                abnormalResults,
                patternsCount,
                questionsCount,
                avgHealthScore
        );
    }
}
