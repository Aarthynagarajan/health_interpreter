package com.health.interpreter.dto;

public record TestResultResponse(
    Long id,
    String testName,
    Double value,
    String unit,
    Double minRange,
    Double maxRange,
    String severity,
    Double confidence
) {}
