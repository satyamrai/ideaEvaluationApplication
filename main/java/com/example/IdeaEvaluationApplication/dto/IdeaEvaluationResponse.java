package com.example.IdeaEvaluationApplication.dto;

public record IdeaEvaluationResponse(
        Long ideaId,
        Long evaluationId,
        String optimistResponse,
        String criticResponse,
        String judgeResponse,
        ScoreCardResponse scoreCard,
        double worthinessScore,
        String finalVerdict
) {}
