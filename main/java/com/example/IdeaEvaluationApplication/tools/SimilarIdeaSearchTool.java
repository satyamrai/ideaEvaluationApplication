package com.example.IdeaEvaluationApplication.tools;

import com.example.IdeaEvaluationApplication.dto.SimilarIdeaResult;
import com.example.IdeaEvaluationApplication.repositories.ProjectIdeaRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SimilarIdeaSearchTool {

    private final ProjectIdeaRepository projectIdeaRepository;

    public SimilarIdeaSearchTool(ProjectIdeaRepository projectIdeaRepository) {
        this.projectIdeaRepository = projectIdeaRepository;
    }

    @Tool(
            name = "similarIdeaSearchTool",
            description = """
                    Search previously submitted project ideas from the database.
                    Use this tool when checking whether a new idea is duplicate,
                    similar, or already evaluated earlier.
                    """
    )
    public List<SimilarIdeaResult> searchSimilarIdeas(
            @ToolParam(description = "Main keyword, project title, or domain from the new project idea")
            String keyword
    ) {
        return projectIdeaRepository.searchSimilarIdeas(keyword, PageRequest.of(0, 5))
                .stream()
                .map(idea -> new SimilarIdeaResult(
                        idea.getId(),
                        idea.getTitle(),
                        idea.getProblemStatement(),
                        idea.getTechStack()
                ))
                .toList();
    }
}
