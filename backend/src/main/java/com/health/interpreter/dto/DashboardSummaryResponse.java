package com.health.interpreter.dto;

public record DashboardSummaryResponse(
    long totalReports,
    long abnormalResultsCount,
    long patternsCount,
    long questionsCount,
    int averageHealthScore
) {}
