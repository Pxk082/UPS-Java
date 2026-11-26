package com.placementiq.service;

/**
 * Contract for anything that can score a resume against a job description.
 * SkillAnalysisService is the rule-based implementation. An LLM-based evaluator
 * can implement this interface later without changing controllers or storage.
 */
public interface ResumeEvaluator {
    EvaluationResult evaluate(String resumeText, String jobDescription);
}
