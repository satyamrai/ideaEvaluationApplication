package com.example.IdeaEvaluationApplication.repositories;

import com.example.IdeaEvaluationApplication.entities.ScoreCard;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ScoreCardRepository extends JpaRepository<ScoreCard, Long> {
}
