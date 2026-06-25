package com.example.IdeaEvaluationApplication.controllers;

import com.example.IdeaEvaluationApplication.dto.IdeaEvaluationRequest;
import com.example.IdeaEvaluationApplication.dto.IdeaEvaluationResponse;
import com.example.IdeaEvaluationApplication.services.IdeaEvaluationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ideas")
@CrossOrigin(origins = "*")
public class IdeaEvaluationController {

    private final IdeaEvaluationService ideaEvaluationService;

    public IdeaEvaluationController(IdeaEvaluationService ideaEvaluationService) {
        this.ideaEvaluationService = ideaEvaluationService;
    }

    @PostMapping("/evaluate")
    public IdeaEvaluationResponse evaluateIdea(
            @Valid @RequestBody IdeaEvaluationRequest request
    ) {
        return ideaEvaluationService.createAndEvaluate(request);
    }
}