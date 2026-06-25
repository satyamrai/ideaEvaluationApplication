package com.example.IdeaEvaluationApplication.dto;

import jakarta.validation.constraints.NotBlank;

public record IdeaEvaluationRequest(
        @NotBlank String title,
        @NotBlank String problemStatement,
        String targetUsers,
        String techStack,
        String expectedBenefit
) {}