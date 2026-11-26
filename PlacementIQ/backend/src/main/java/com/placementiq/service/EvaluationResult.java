package com.placementiq.service;

import java.util.List;

/** Output of a resume evaluation. Plain data, no framework dependencies. */
public record EvaluationResult(
        String jobRole,
        int readinessScore,
        String readinessLevel,
        double skillMatchPercentage,
        List<String> matchedSkills,
        List<String> missingSkills,
        List<String> strengths,
        List<String> improvements,
        List<String> recommendations) {
}
