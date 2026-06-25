package com.example.IdeaEvaluationApplication.repositories;

import com.example.IdeaEvaluationApplication.entities.ProjectIdea;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProjectIdeaRepository extends JpaRepository<ProjectIdea, Long> {

    @Query("""
        SELECT p FROM ProjectIdea p
        WHERE LOWER(p.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
           OR LOWER(p.problemStatement) LIKE LOWER(CONCAT('%', :keyword, '%'))
           OR LOWER(p.techStack) LIKE LOWER(CONCAT('%', :keyword, '%'))
        ORDER BY p.createdAt DESC
    """)
    List<ProjectIdea> searchSimilarIdeas(@Param("keyword") String keyword, Pageable pageable);
}
