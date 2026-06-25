package com.health.interpreter.dto;

public record ParsedLabValue(
    String testName,
    Double value,
    String unit,
    Double confidence
) {}
