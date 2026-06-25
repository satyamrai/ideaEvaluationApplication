package com.example.IdeaEvaluationApplication.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Data
@Table(name = "idea_evaluations")
public class IdeaEvaluation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long ideaId;
    @Column(columnDefinition = "TEXT")
    private String optimistResponse;
    @Column(columnDefinition = "TEXT")
    private String criticResponse;
    @Column(columnDefinition = "TEXT")
    private String judgeResponse;
    private Double worthinessScore;
    private String finalVerdict;
    private LocalDateTime createdAt;

    @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
