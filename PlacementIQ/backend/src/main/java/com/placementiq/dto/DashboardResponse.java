package com.placementiq.dto;

import java.util.List;

public record DashboardResponse(
        long totalAnalyses,
        double averageReadiness,
        double averageMatchPercentage,
        double averageMissingSkills,
        List<SkillStat> skillDistribution,
        List<AnalysisResponse> recentAnalyses) {

    /** How often a skill was matched or missing across all saved analyses. */
    public record SkillStat(String skill, long matched, long missing) { }
}
