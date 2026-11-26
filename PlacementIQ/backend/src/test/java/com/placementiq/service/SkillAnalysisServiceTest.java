package com.placementiq.service;

import com.placementiq.exception.InvalidInputException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SkillAnalysisServiceTest {

    private final SkillAnalysisService service = new SkillAnalysisService();

    private static final String JD = """
            Job Title: Java Developer
            We need Java, Spring Boot, MySQL, REST APIs, Docker and Git.
            """;

    private static final String RESUME = """
            Education: B.Tech, Chennai
            Skills: Java, Spring Boot, MySQL, Git
            Projects: Built a library system using Java and Spring Boot with MySQL.
            Internship: Developed REST APIs and used Git for version control.
            """;

    @Test
    void matchesAndMissesSkills() {
        EvaluationResult r = service.evaluate(RESUME, JD);
        assertEquals("Java Developer", r.jobRole());
        assertTrue(r.matchedSkills().containsAll(java.util.List.of("Java", "Spring Boot", "MySQL", "REST APIs", "Git")));
        assertEquals(java.util.List.of("Docker"), r.missingSkills());
        assertEquals(83.3, r.skillMatchPercentage(), 0.05);
    }

    @Test
    void scoreIsDeterministicAndInRange() {
        EvaluationResult a = service.evaluate(RESUME, JD);
        EvaluationResult b = service.evaluate(RESUME, JD);
        assertEquals(a.readinessScore(), b.readinessScore());
        assertTrue(a.readinessScore() > 60 && a.readinessScore() <= 100);
    }

    @Test
    void emptyOverlapScoresLow() {
        EvaluationResult r = service.evaluate("I like cooking and painting. Hobbies only.", JD);
        assertTrue(r.matchedSkills().isEmpty());
        assertTrue(r.readinessScore() < 40);
    }

    @Test
    void javascriptIsNotJava() {
        EvaluationResult r = service.evaluate("Skills: JavaScript, React.js", "We need Java and JavaScript.");
        assertEquals(java.util.List.of("JavaScript"), r.matchedSkills());
        assertEquals(java.util.List.of("Java"), r.missingSkills());
    }

    @Test
    void jobDescriptionWithoutSkillsIsRejected() {
        assertThrows(InvalidInputException.class,
                () -> service.evaluate(RESUME, "We want a friendly and hard working person."));
    }
}
