package com.health.interpreter.dto;

public record HealthPatternResponse(
    Long id,
    String patternName,
    String description,
    Double confidence,
    String severity
) {}
