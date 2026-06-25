package com.example.IdeaEvaluationApplication.dto;

public record ScoreCardResponse(
        int businessValue,
        int technicalFeasibility,
        int marketDemand,
        int enterpriseUsefulness,
        int aiFit,
        int resumeValue,
        int riskScore
) {}
