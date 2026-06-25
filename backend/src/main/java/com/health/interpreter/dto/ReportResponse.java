package com.health.interpreter.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ReportResponse(
    Long id,
    String fileName,
    Long fileSize,
    String fileType,
    String status,
    Integer healthScore,
    LocalDateTime createdAt,
    String documentType,
    Integer qualityScore,
    Double classificationConfidence,
    List<String> detectedCategories
) {}
