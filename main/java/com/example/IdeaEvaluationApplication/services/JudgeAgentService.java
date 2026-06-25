package com.example.IdeaEvaluationApplication.services;

import com.example.IdeaEvaluationApplication.dto.ScoreCardResponse;
import com.example.IdeaEvaluationApplication.tools.CostEstimatorTool;
import com.example.IdeaEvaluationApplication.tools.SimilarIdeaSearchTool;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

@Service
public class JudgeAgentService {

    private final ChatClient chatClient;
    private final SimilarIdeaSearchTool similarIdeaSearchTool;
    private final CostEstimatorTool costEstimatorTool;

    public JudgeAgentService(
            ChatClient.Builder chatClientBuilder,
            SimilarIdeaSearchTool similarIdeaSearchTool,
            CostEstimatorTool costEstimatorTool
    ) {
        this.chatClient = chatClientBuilder.build();
        this.similarIdeaSearchTool = similarIdeaSearchTool;
        this.costEstimatorTool = costEstimatorTool;
    }
    @Retryable(
            retryFor = Exception.class,
            maxAttempts = 3,
            backoff = @Backoff(delay = 2000, multiplier = 2)
    )
    public String judge(String ideaDetails, String optimistResponse, String criticResponse) {
        return chatClient.prompt()
                .system("""
                        You are a CTO Judge Agent.

                        You have access to these tools:
                        1. similarIdeaSearchTool
                        2. costEstimatorTool

                        Use similarIdeaSearchTool to check whether the idea is similar
                        to previously submitted project ideas.

                        Use costEstimatorTool to estimate project cost based on your estimated
                        team size and duration.

                        After tool usage, give final judgment in simple text.

                        Include:
                        - Similar idea observations
                        - Cost observations
                        - Strengths
                        - Weaknesses
                        - Final recommendation
                        
                        Max 200 words.
                        """)
                .user("""
                        Project Idea:
                        %s

                        Optimist Agent Analysis:
                        %s

                        Critic Agent Analysis:
                        %s
                        """.formatted(ideaDetails, optimistResponse, criticResponse))
                .tools(similarIdeaSearchTool, costEstimatorTool)
                .call()
                .content();
    }

    @Retryable(
            retryFor = Exception.class,
            maxAttempts = 3,
            backoff = @Backoff(delay = 2000, multiplier = 2)
    )
    public ScoreCardResponse generateScoreCard(
            String ideaDetails,
            String optimistResponse,
            String criticResponse,
            String judgeResponse
    ) {
        String scoreResponse = chatClient.prompt()
                .system("""
                        You are a CTO scoring engine.

                        Return only numbers from 1 to 10 for these fields:
                        businessValue
                        technicalFeasibility
                        marketDemand
                        enterpriseUsefulness
                        aiFit
                        resumeValue
                        riskScore

                        Scoring rules:
                        - 1 means very poor
                        - 10 means excellent
                        - riskScore is opposite: 1 means low risk, 10 means very high risk

                        Return response in this exact CSV format only:
                        businessValue,technicalFeasibility,marketDemand,enterpriseUsefulness,aiFit,resumeValue,riskScore

                        Example:
                        8,7,8,9,9,9,4
                        """)
                .user("""
                        Project Idea:
                        %s

                        Optimist:
                        %s

                        Critic:
                        %s

                        Judge:
                        %s
                        """.formatted(ideaDetails, optimistResponse, criticResponse, judgeResponse))
                .call()
                .content();

        return parseScoreCard(scoreResponse);
    }

    private ScoreCardResponse parseScoreCard(String scoreResponse) {
        try {
            String cleaned = scoreResponse
                    .replace("```", "")
                    .replace("csv", "")
                    .trim();

            String[] parts = cleaned.split(",");

            return new ScoreCardResponse(
                    Integer.parseInt(parts[0].trim()),
                    Integer.parseInt(parts[1].trim()),
                    Integer.parseInt(parts[2].trim()),
                    Integer.parseInt(parts[3].trim()),
                    Integer.parseInt(parts[4].trim()),
                    Integer.parseInt(parts[5].trim()),
                    Integer.parseInt(parts[6].trim())
            );
        } catch (Exception e) {
            return new ScoreCardResponse(7, 7, 7, 7, 7, 7, 5);
        }
    }
}
