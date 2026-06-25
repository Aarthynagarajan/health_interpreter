package com.health.interpreter.service;

import com.health.interpreter.exception.BadRequestException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import static org.junit.jupiter.api.Assertions.assertThrows;

public class PdfExtractionServiceTest {

    private PdfExtractionService pdfExtractionService;

    @BeforeEach
    public void setUp() {
        pdfExtractionService = new PdfExtractionService();
    }

    @Test
    public void testEmptyFileThrowsException() {
        MockMultipartFile emptyFile = new MockMultipartFile("file", "test.pdf", "application/pdf", new byte[0]);
        assertThrows(BadRequestException.class, () -> {
            pdfExtractionService.extractText(emptyFile);
        });
    }

    @Test
    public void testNonPdfFileThrowsException() {
        MockMultipartFile textFile = new MockMultipartFile("file", "test.txt", "text/plain", "Hello".getBytes());
        assertThrows(BadRequestException.class, () -> {
            pdfExtractionService.extractText(textFile);
        });
    }
}
