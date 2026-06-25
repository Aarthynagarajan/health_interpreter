package com.health.interpreter.service;

import com.health.interpreter.exception.BadRequestException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
public class PdfExtractionService {

    public String extractText(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BadRequestException("Uploaded file is empty");
        }
        if (!"application/pdf".equals(file.getContentType())) {
            throw new BadRequestException("Uploaded file is not a PDF");
        }

        try (PDDocument document = Loader.loadPDF(file.getBytes())) {
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            if (text == null || text.trim().isEmpty()) {
                throw new BadRequestException("Failed to extract any text from the PDF. It may be scanned or empty.");
            }
            return text;
        } catch (IOException e) {
            throw new BadRequestException("Failed to read PDF file: " + e.getMessage());
        }
    }
}
