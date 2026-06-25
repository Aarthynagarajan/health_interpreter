package com.health.interpreter.service;

import com.health.interpreter.entity.*;
import com.health.interpreter.repository.*;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PDFExportService {

    @Autowired
    private TestResultRepository testResultRepository;

    @Autowired
    private HealthPatternRepository healthPatternRepository;

    @Autowired
    private DoctorQuestionRepository doctorQuestionRepository;

    @Autowired
    private TrendAnalysisService trendAnalysisService;

    public byte[] exportReportToPDF(Report report) throws IOException {
        List<TestResult> results = testResultRepository.findByReport(report);
        List<HealthPattern> patterns = healthPatternRepository.findByReport(report);
        List<DoctorQuestion> questions = doctorQuestionRepository.findByReport(report);
        
        // Fetch trend summary
        List<TrendAnalysisService.BiomarkerTrend> trends = trendAnalysisService.compareReports(report.getUser().getUsername());

        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);

            PDPageContentStream[] streamRef = new PDPageContentStream[1];
            streamRef[0] = new PDPageContentStream(doc, page);
            
            PDFont fontBold = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
            PDFont fontRegular = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
            PDFont fontItalic = new PDType1Font(Standard14Fonts.FontName.HELVETICA_OBLIQUE);

            float y = 800;
            float margin = 50;
            float width = PDRectangle.A4.getWidth() - (2 * margin);

            streamRef[0].beginText();
            streamRef[0].setFont(fontBold, 18);
            streamRef[0].newLineAtOffset(margin, y);
            
            // Title
            streamRef[0].showText("PERSONAL HEALTH INTERPRETATION REPORT");
            streamRef[0].newLineAtOffset(0, -25);
            y -= 25;

            // Metadata
            streamRef[0].setFont(fontRegular, 10);
            streamRef[0].showText("Patient Name: " + sanitize(report.getUser().getUsername()));
            streamRef[0].newLineAtOffset(0, -15);
            y -= 15;
            
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");
            streamRef[0].showText("Analysis Date: " + report.getCreatedAt().format(formatter));
            streamRef[0].newLineAtOffset(0, -15);
            y -= 15;

            streamRef[0].showText("Health Score: " + report.getHealthScore() + " / 100");
            streamRef[0].newLineAtOffset(0, -15);
            y -= 15;

            int qScore = report.getQualityScore() != null ? report.getQualityScore() : 100;
            String qLabel;
            if (qScore >= 90) qLabel = "Excellent";
            else if (qScore >= 75) qLabel = "Good";
            else if (qScore >= 60) qLabel = "Fair";
            else qLabel = "Poor";

            streamRef[0].showText("Document Quality: " + qScore + " / 100 (" + qLabel + ")");
            streamRef[0].newLineAtOffset(0, -25);
            y -= 25;

            // Section: Patient Summary
            streamRef[0].setFont(fontBold, 14);
            streamRef[0].showText("Clinical Explanation Summary");
            streamRef[0].newLineAtOffset(0, -20);
            y -= 20;

            streamRef[0].setFont(fontRegular, 10);
            String rawText = report.getRawText() != null ? report.getRawText() : "No summary available.";
            // If rawText contains disclaimer separator, print only the explanation part or split
            String summaryPart = rawText.split("--- AI DISCLAIMER ---")[0].trim();
            y = writeWrappedText(doc, streamRef, y, sanitize(summaryPart), width, fontRegular, 10, 15);
            
            streamRef[0].newLineAtOffset(0, -20);
            y -= 20;

            // Section: Biomarkers
            streamRef[0].setFont(fontBold, 14);
            streamRef[0].showText("Detected Biomarkers");
            streamRef[0].newLineAtOffset(0, -20);
            y -= 20;

            // Draw Biomarker Table
            float[] colWidths = {120, 80, 100, 50, 95, 50};
            String[] headers = {"Biomarker", "Result", "Reference Range", "Status", "Severity", "Source"};
            
            streamRef[0].setFont(fontBold, 9);
            streamRef[0].showText("----------------------------------------------------------------------------------------------------");
            streamRef[0].newLineAtOffset(0, -12);
            y -= 12;
            
            writeRowText(streamRef[0], headers, colWidths);
            streamRef[0].newLineAtOffset(0, -10);
            y -= 10;
            
            streamRef[0].showText("----------------------------------------------------------------------------------------------------");
            streamRef[0].newLineAtOffset(0, -12);
            y -= 12;

            streamRef[0].setFont(fontRegular, 8);
            for (TestResult r : results) {
                if (y < 80) {
                    streamRef[0].endText();
                    streamRef[0].close();
                    PDPage newPage = new PDPage(PDRectangle.A4);
                    doc.addPage(newPage);
                    streamRef[0] = new PDPageContentStream(doc, newPage);
                    streamRef[0].beginText();
                    streamRef[0].setFont(fontBold, 9);
                    streamRef[0].newLineAtOffset(margin, 800);
                    y = 800;

                    streamRef[0].showText("----------------------------------------------------------------------------------------------------");
                    streamRef[0].newLineAtOffset(0, -12);
                    y -= 12;
                    writeRowText(streamRef[0], headers, colWidths);
                    streamRef[0].newLineAtOffset(0, -10);
                    y -= 10;
                    streamRef[0].showText("----------------------------------------------------------------------------------------------------");
                    streamRef[0].newLineAtOffset(0, -12);
                    y -= 12;
                    streamRef[0].setFont(fontRegular, 8);
                }

                String rangeStr = r.getReferenceRangeStr();
                if (rangeStr == null && r.getReferenceRange() != null) {
                    rangeStr = r.getReferenceRange().getMinValue() + " - " + r.getReferenceRange().getMaxValue();
                }
                if (rangeStr == null) rangeStr = "N/A";

                String status = r.getSeverity().equals("NORMAL") ? "NORMAL" : (r.getSeverity().contains("LOW") ? "LOW" : "HIGH");
                String[] rowData = {
                    r.getTestName(),
                    r.getValue() + " " + r.getUnit(),
                    rangeStr + " " + r.getUnit(),
                    status,
                    r.getSeverity().replace("_", " "),
                    r.getSource()
                };

                writeRowText(streamRef[0], rowData, colWidths);
                streamRef[0].newLineAtOffset(0, -12);
                y -= 12;
            }

            streamRef[0].showText("----------------------------------------------------------------------------------------------------");
            streamRef[0].newLineAtOffset(0, -20);
            y -= 20;

            // Section: Health Patterns
            if (!patterns.isEmpty()) {
                streamRef[0].setFont(fontBold, 14);
                streamRef[0].showText("Detected Patterns");
                streamRef[0].newLineAtOffset(0, -20);
                y -= 20;

                streamRef[0].setFont(fontRegular, 10);
                for (HealthPattern p : patterns) {
                    String line = String.format("- %s (%s): %s", p.getPatternName(), p.getSeverity(), p.getDescription());
                    y = writeWrappedText(doc, streamRef, y, sanitize(line), width, fontRegular, 10, 15);
                }
                streamRef[0].newLineAtOffset(0, -20);
                y -= 20;
            }

            // Section: Trend Analysis
            if (!trends.isEmpty()) {
                streamRef[0].setFont(fontBold, 14);
                streamRef[0].showText("Biomarker Trends");
                streamRef[0].newLineAtOffset(0, -20);
                y -= 20;

                streamRef[0].setFont(fontRegular, 10);
                for (TrendAnalysisService.BiomarkerTrend t : trends) {
                    // find matching biomarker in results to display it
                    String pts = t.dataPoints().stream()
                            .map(dp -> dp.value() + " (" + dp.date() + ")")
                            .collect(Collectors.joining(" -> "));
                    String line = String.format("- %s: %s [Trend: %s]", t.testName(), pts, t.trend());
                    y = writeWrappedText(doc, streamRef, y, sanitize(line), width, fontRegular, 10, 15);
                }
                streamRef[0].newLineAtOffset(0, -20);
                y -= 20;
            }

            // Section: Doctor Questions
            if (!questions.isEmpty()) {
                streamRef[0].setFont(fontBold, 14);
                streamRef[0].showText("Suggested Doctor Questions");
                streamRef[0].newLineAtOffset(0, -20);
                y -= 20;

                streamRef[0].setFont(fontRegular, 10);
                for (DoctorQuestion dq : questions) {
                    y = writeWrappedText(doc, streamRef, y, "? " + sanitize(dq.getQuestionText()), width, fontBold, 10, 15);
                    y = writeWrappedText(doc, streamRef, y, "  Reason: " + sanitize(dq.getExplanation()), width - 10, fontRegular, 10, 15);
                }
                streamRef[0].newLineAtOffset(0, -20);
                y -= 20;
            }

            // Section: Disclaimer
            streamRef[0].setFont(fontBold, 11);
            streamRef[0].showText("Medical Disclaimer");
            streamRef[0].newLineAtOffset(0, -15);
            y -= 15;

            streamRef[0].setFont(fontItalic, 8);
            String disclaimer = "This report is generated using artificial intelligence and database reference ranges for educational purposes only. " +
                    "It does not constitute medical advice, diagnosis, treatment, or prescription. " +
                    "Always consult a qualified healthcare provider regarding any health condition or lab results.";
            y = writeWrappedText(doc, streamRef, y, disclaimer, width, fontItalic, 8, 11);

            streamRef[0].endText();
            streamRef[0].close();

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            doc.save(out);
            return out.toByteArray();
        }
    }

    private float writeWrappedText(PDDocument doc, PDPageContentStream[] streamRef, float y, String text, float width, PDFont font, float fontSize, float lineHeight) throws IOException {
        String[] paragraphs = text.split("\n");
        for (String paragraph : paragraphs) {
            if (paragraph.trim().isEmpty()) {
                streamRef[0].newLineAtOffset(0, -lineHeight);
                y -= lineHeight;
                continue;
            }
            List<String> wrapped = wrapLine(paragraph, font, fontSize, width);
            for (String wLine : wrapped) {
                if (y < 60) {
                    streamRef[0].endText();
                    streamRef[0].close();
                    PDPage page = new PDPage(PDRectangle.A4);
                    doc.addPage(page);
                    streamRef[0] = new PDPageContentStream(doc, page);
                    streamRef[0].beginText();
                    streamRef[0].setFont(font, fontSize);
                    streamRef[0].newLineAtOffset(50, 800);
                    y = 800;
                }
                streamRef[0].showText(wLine);
                streamRef[0].newLineAtOffset(0, -lineHeight);
                y -= lineHeight;
            }
        }
        return y;
    }

    private List<String> wrapLine(String text, PDFont font, float fontSize, float width) throws IOException {
        List<String> result = new ArrayList<>();
        String[] words = text.split(" ");
        StringBuilder line = new StringBuilder();
        for (String word : words) {
            if (word.isEmpty()) continue;
            String testLine = line.length() == 0 ? word : line + " " + word;
            float lineWidth = fontSize * font.getStringWidth(testLine) / 1000f;
            if (lineWidth > width) {
                result.add(line.toString());
                line = new StringBuilder(word);
            } else {
                line.append(line.length() == 0 ? "" : " ").append(word);
            }
        }
        if (line.length() > 0) {
            result.add(line.toString());
        }
        return result;
    }

    private void writeRowText(PDPageContentStream stream, String[] columns, float[] colWidths) throws IOException {
        float accumulated = 0;
        for (int i = 0; i < columns.length; i++) {
            stream.showText(sanitize(columns[i]));
            float offset = colWidths[i];
            stream.newLineAtOffset(offset, 0);
            accumulated += offset;
        }
        stream.newLineAtOffset(-accumulated, 0);
    }

    private String sanitize(String text) {
        if (text == null) return "";
        // Keep only basic ASCII characters that are supported by Standard 14 Fonts
        return text.replaceAll("[^\\x20-\\x7E\\n]", " ")
                .replace("\r", "");
    }
}
