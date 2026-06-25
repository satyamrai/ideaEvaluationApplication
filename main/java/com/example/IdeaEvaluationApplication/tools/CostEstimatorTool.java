package com.example.IdeaEvaluationApplication.tools;

import com.example.IdeaEvaluationApplication.dto.CostEstimateResult;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class CostEstimatorTool {

    private static final double DEVELOPER_MONTHLY_RATE = 120000;
    private static final double QA_MONTHLY_RATE = 90000;
    private static final double DEVOPS_MONTHLY_RATE = 130000;
    private static final double BASIC_INFRA_AND_API_COST = 15000;

    @Tool(
            name = "costEstimatorTool",
            description = """
                    Estimate project development cost based on duration and team size.
                    Use this tool when judging project cost, implementation effort,
                    business feasibility, or risk.
                    """
    )
    public CostEstimateResult estimateCost(
            @ToolParam(description = "Estimated project duration in weeks")
            int durationInWeeks,

            @ToolParam(description = "Number of backend/frontend developers required")
            int developerCount,

            @ToolParam(description = "Number of QA engineers required")
            int qaCount,

            @ToolParam(description = "Number of DevOps engineers required")
            int devOpsCount
    ) {
        double months = durationInWeeks / 4.0;

        double peopleCost =
                developerCount * DEVELOPER_MONTHLY_RATE * months
                        + qaCount * QA_MONTHLY_RATE * months
                        + devOpsCount * DEVOPS_MONTHLY_RATE * months;

        double totalCost = peopleCost + BASIC_INFRA_AND_API_COST;

        String costCategory = findCostCategory(totalCost);

        return new CostEstimateResult(
                durationInWeeks,
                developerCount,
                qaCount,
                devOpsCount,
                totalCost,
                costCategory,
                "Cost includes team cost plus basic Gemini/API/infra estimate."
        );
    }

    private String findCostCategory(double totalCost) {
        if (totalCost <= 300000) {
            return "LOW";
        }
        if (totalCost <= 800000) {
            return "MEDIUM";
        }
        return "HIGH";
    }
}
