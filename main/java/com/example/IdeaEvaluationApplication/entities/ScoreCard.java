package com.example.IdeaEvaluationApplication.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Data
@Table(name = "score_cards")
public class ScoreCard {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long evaluationId;
    private Integer businessValue;
    private Integer technicalFeasibility;
    private Integer marketDemand;
    private Integer enterpriseUsefulness;
    private Integer aiFit;
    private Integer resumeValue;
    private Integer riskScore;
}
