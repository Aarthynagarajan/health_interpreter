package com.health.interpreter.dto;

public record DoctorQuestionResponse(
    Long id,
    String questionText,
    String explanation
) {}
