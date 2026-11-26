package com.placementiq.dto;

import com.placementiq.entity.ResumeAnalysis;

import java.time.LocalDateTime;
import java.util.List;

public record AnalysisResponse(
        Long id,
        String studentName,
        String jobRole,
        int readinessScore,
        String readinessLevel,
        double skillMatchPercentage,
        List<String> matchedSkills,
        List<String> missingSkills,
        List<String> strengths,
        List<String> improvements,
        List<String> recommendations,
        LocalDateTime createdAt) {

    public static AnalysisResponse from(ResumeAnalysis a, String level) {
        return new AnalysisResponse(a.getId(), a.getStudentName(), a.getJobRole(), a.getReadinessScore(), level,
                a.getSkillMatchPercentage(), a.getMatchedSkills(), a.getMissingSkills(), a.getStrengths(),
                a.getImprovements(), a.getRecommendations(), a.getCreatedAt());
    }
}
