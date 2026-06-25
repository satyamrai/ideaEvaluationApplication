package com.example.IdeaEvaluationApplication.services;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

@Service
public class OptimistAgentService {

    private final ChatClient chatClient;

    public OptimistAgentService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }
    @Retryable(
            retryFor = Exception.class,
            maxAttempts = 3,
            backoff = @Backoff(delay = 2000, multiplier = 2)
    )
    public String analyze(String ideaDetails) {
        return chatClient.prompt()
                .system("""
                        You are an Optimist Product Strategist Agent.

                        Your job:
                        - Find the positive potential of the project idea
                        - Explain business value
                        - Explain enterprise usefulness
                        - Explain market demand
                        - Explain why this idea can be useful for resume/interview

                        Do not give final score.
                        Keep response clear and practical.
                        Max 150 words.
                        """)
                .user(ideaDetails)
                .call()
                .content();
    }
}
