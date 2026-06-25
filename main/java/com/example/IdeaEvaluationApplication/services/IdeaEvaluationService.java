package com.example.IdeaEvaluationApplication.services;

import com.example.IdeaEvaluationApplication.dto.IdeaEvaluationRequest;
import com.example.IdeaEvaluationApplication.dto.IdeaEvaluationResponse;
import com.example.IdeaEvaluationApplication.dto.ScoreCardResponse;
import com.example.IdeaEvaluationApplication.entities.IdeaEvaluation;
import com.example.IdeaEvaluationApplication.entities.ProjectIdea;
import com.example.IdeaEvaluationApplication.entities.ScoreCard;
import com.example.IdeaEvaluationApplication.repositories.IdeaEvaluationRepository;
import com.example.IdeaEvaluationApplication.repositories.ProjectIdeaRepository;
import com.example.IdeaEvaluationApplication.repositories.ScoreCardRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class IdeaEvaluationService {

    private final ProjectIdeaRepository projectIdeaRepository;
    private final IdeaEvaluationRepository ideaEvaluationRepository;
    private final ScoreCardRepository scoreCardRepository;
    private final OptimistAgentService optimistAgentService;
    private final CriticAgentService criticAgentService;
    private final JudgeAgentService judgeAgentService;

    public IdeaEvaluationService(
            ProjectIdeaRepository projectIdeaRepository,
            IdeaEvaluationRepository ideaEvaluationRepository,
            ScoreCardRepository scoreCardRepository,
            OptimistAgentService optimistAgentService,
            CriticAgentService criticAgentService,
            JudgeAgentService judgeAgentService
    ) {
        this.projectIdeaRepository = projectIdeaRepository;
        this.ideaEvaluationRepository = ideaEvaluationRepository;
        this.scoreCardRepository = scoreCardRepository;
        this.optimistAgentService = optimistAgentService;
        this.criticAgentService = criticAgentService;
        this.judgeAgentService = judgeAgentService;
    }

    @Transactional
    public IdeaEvaluationResponse createAndEvaluate(IdeaEvaluationRequest request) {

        ProjectIdea idea = saveIdea(request);

        String ideaDetails = buildIdeaDetails(idea);

        String optimistResponse = optimistAgentService.analyze(ideaDetails);

        String criticResponse = criticAgentService.analyze(ideaDetails, optimistResponse);

        String judgeResponse = judgeAgentService.judge(
                ideaDetails,
                optimistResponse,
                criticResponse
        );

        ScoreCardResponse scoreCardResponse = judgeAgentService.generateScoreCard(
                ideaDetails,
                optimistResponse,
                criticResponse,
                judgeResponse
        );

        double worthinessScore = calculateWorthinessScore(scoreCardResponse);
        String finalVerdict = calculateFinalVerdict(worthinessScore, scoreCardResponse.riskScore());

        IdeaEvaluation evaluation = saveEvaluation(
                idea.getId(),
                optimistResponse,
                criticResponse,
                judgeResponse,
                worthinessScore,
                finalVerdict
        );

        saveScoreCard(evaluation.getId(), scoreCardResponse);

        idea.setStatus("EVALUATED");

        return new IdeaEvaluationResponse(
                idea.getId(),
                evaluation.getId(),
                optimistResponse,
                criticResponse,
                judgeResponse,
                scoreCardResponse,
                worthinessScore,
                finalVerdict
        );
    }

    private ProjectIdea saveIdea(IdeaEvaluationRequest request) {
        ProjectIdea idea = new ProjectIdea();
        idea.setTitle(request.title());
        idea.setProblemStatement(request.problemStatement());
        idea.setTargetUsers(request.targetUsers());
        idea.setTechStack(request.techStack());
        idea.setExpectedBenefit(request.expectedBenefit());
        idea.setStatus("CREATED");

        return projectIdeaRepository.save(idea);
    }

    private String buildIdeaDetails(ProjectIdea idea) {
        return """
                Title: %s
                Problem Statement: %s
                Target Users: %s
                Tech Stack: %s
                Expected Benefit: %s
                """.formatted(
                idea.getTitle(),
                idea.getProblemStatement(),
                idea.getTargetUsers(),
                idea.getTechStack(),
                idea.getExpectedBenefit()
        );
    }

    private IdeaEvaluation saveEvaluation(
            Long ideaId,
            String optimistResponse,
            String criticResponse,
            String judgeResponse,
            double worthinessScore,
            String finalVerdict
    ) {
        IdeaEvaluation evaluation = new IdeaEvaluation();
        evaluation.setIdeaId(ideaId);
        evaluation.setOptimistResponse(optimistResponse);
        evaluation.setCriticResponse(criticResponse);
        evaluation.setJudgeResponse(judgeResponse);
        evaluation.setWorthinessScore(worthinessScore);
        evaluation.setFinalVerdict(finalVerdict);

        return ideaEvaluationRepository.save(evaluation);
    }

    private void saveScoreCard(Long evaluationId, ScoreCardResponse response) {
        ScoreCard scoreCard = new ScoreCard();
        scoreCard.setEvaluationId(evaluationId);
        scoreCard.setBusinessValue(response.businessValue());
        scoreCard.setTechnicalFeasibility(response.technicalFeasibility());
        scoreCard.setMarketDemand(response.marketDemand());
        scoreCard.setEnterpriseUsefulness(response.enterpriseUsefulness());
        scoreCard.setAiFit(response.aiFit());
        scoreCard.setResumeValue(response.resumeValue());
        scoreCard.setRiskScore(response.riskScore());

        scoreCardRepository.save(scoreCard);
    }

    private double calculateWorthinessScore(ScoreCardResponse scoreCard) {
        double score =
                scoreCard.businessValue() * 0.20
                        + scoreCard.technicalFeasibility() * 0.20
                        + scoreCard.marketDemand() * 0.15
                        + scoreCard.enterpriseUsefulness() * 0.20
                        + scoreCard.aiFit() * 0.10
                        + scoreCard.resumeValue() * 0.10
                        + (10 - scoreCard.riskScore()) * 0.05;

        return Math.round(score * 10.0) / 10.0;
    }

    private String calculateFinalVerdict(double worthinessScore, int riskScore) {
        if (worthinessScore >= 8 && riskScore <= 6) {
            return "Recommended";
        }
        if (worthinessScore >= 6) {
            return "Can Be Improved";
        }
        return "Not Recommended";
    }
}
