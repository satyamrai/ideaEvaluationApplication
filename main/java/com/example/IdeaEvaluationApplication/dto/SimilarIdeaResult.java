package com.example.IdeaEvaluationApplication.dto;

public record SimilarIdeaResult(
        Long ideaId,
        String title,
        String problemStatement,
        String techStack
) {}
