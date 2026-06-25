package com.example.IdeaEvaluationApplication.repositories;

import com.example.IdeaEvaluationApplication.entities.IdeaEvaluation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IdeaEvaluationRepository extends JpaRepository<IdeaEvaluation, Long> {
}