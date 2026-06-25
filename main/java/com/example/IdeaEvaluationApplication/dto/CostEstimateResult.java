package com.example.IdeaEvaluationApplication.dto;

public record CostEstimateResult(
        int durationInWeeks,
        int developerCount,
        int qaCount,
        int devOpsCount,
        double estimatedCostInInr,
        String costCategory,
        String explanation
) {}
