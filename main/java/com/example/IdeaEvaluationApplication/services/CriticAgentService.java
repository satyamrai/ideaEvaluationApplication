package com.example.IdeaEvaluationApplication.services;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;

@Service
public class CriticAgentService {

    private final ChatClient chatClient;

    public CriticAgentService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }
    @Retryable(
            retryFor = Exception.class,
            maxAttempts = 3,
            backoff = @Backoff(delay = 2000, multiplier = 2)
    )
    public String analyze(String ideaDetails, String optimistResponse) {
        return chatClient.prompt()
                .system("""
                        You are a Critical Principal Architect Agent.

                        Your job:
                        - Challenge the idea
                        - Identify technical risks
                        - Identify scalability issues
                        - Identify security concerns
                        - Identify implementation complexity
                        - Identify why the idea may fail

                        Do not give final score.
                        Be practical, not negative without reason.
                        Max 120 words.
                        """)
                .user("""
                        Project Idea:
                        %s

                        Optimist Agent Analysis:
                        %s
                        """.formatted(ideaDetails, optimistResponse))
                .call()
                .content();
    }
}
