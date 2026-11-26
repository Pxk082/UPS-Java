package com.placementiq.service;

import com.placementiq.dto.AnalysisRequest;
import com.placementiq.dto.AnalysisResponse;
import com.placementiq.dto.DashboardResponse;
import com.placementiq.dto.DashboardResponse.SkillStat;
import com.placementiq.entity.ResumeAnalysis;
import com.placementiq.entity.Student;
import com.placementiq.exception.AnalysisNotFoundException;
import com.placementiq.repository.ResumeAnalysisRepository;
import com.placementiq.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Orchestrates evaluation, persistence and dashboard statistics. */
@Service
public class AnalysisService {

    private final ResumeEvaluator evaluator;
    private final ResumeAnalysisRepository analysisRepository;
    private final StudentRepository studentRepository;

    public AnalysisService(ResumeEvaluator evaluator, ResumeAnalysisRepository analysisRepository,
                           StudentRepository studentRepository) {
        this.evaluator = evaluator;
        this.analysisRepository = analysisRepository;
        this.studentRepository = studentRepository;
    }

    @Transactional
    public AnalysisResponse analyze(AnalysisRequest request) {
        EvaluationResult result = evaluator.evaluate(request.resumeText(), request.jobDescription());

        String name = request.studentName().trim();
        Student student = studentRepository.findFirstByNameIgnoreCase(name)
                .orElseGet(() -> new Student(name, null));
        if (request.email() != null && !request.email().isBlank()) {
            student.setEmail(request.email().trim());
        }
        student = studentRepository.save(student);

        ResumeAnalysis analysis = new ResumeAnalysis();
        analysis.setStudent(student);
        analysis.setStudentName(name);
        analysis.setJobRole(result.jobRole());
        analysis.setReadinessScore(result.readinessScore());
        analysis.setSkillMatchPercentage(result.skillMatchPercentage());
        analysis.setMatchedSkills(result.matchedSkills());
        analysis.setMissingSkills(result.missingSkills());
        analysis.setStrengths(result.strengths());
        analysis.setImprovements(result.improvements());
        analysis.setRecommendations(result.recommendations());
        return toResponse(analysisRepository.save(analysis));
    }

    @Transactional(readOnly = true)
    public List<AnalysisResponse> history() {
        return analysisRepository.findAllByOrderByCreatedAtDesc().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public AnalysisResponse getById(Long id) {
        return analysisRepository.findById(id).map(this::toResponse)
                .orElseThrow(() -> new AnalysisNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public DashboardResponse dashboard() {
        List<ResumeAnalysis> all = analysisRepository.findAll();
        if (all.isEmpty()) {
            return new DashboardResponse(0, 0, 0, 0, List.of(), List.of());
        }
        double avgReadiness = all.stream().mapToInt(ResumeAnalysis::getReadinessScore).average().orElse(0);
        double avgMatch = all.stream().mapToDouble(ResumeAnalysis::getSkillMatchPercentage).average().orElse(0);
        double avgMissing = all.stream().mapToInt(a -> a.getMissingSkills().size()).average().orElse(0);

        // Count how often each skill was matched vs missing
        Map<String, long[]> counts = new TreeMap<>();
        for (ResumeAnalysis a : all) {
            a.getMatchedSkills().forEach(s -> counts.computeIfAbsent(s, k -> new long[2])[0]++);
            a.getMissingSkills().forEach(s -> counts.computeIfAbsent(s, k -> new long[2])[1]++);
        }
        List<SkillStat> distribution = counts.entrySet().stream()
                .map(e -> new SkillStat(e.getKey(), e.getValue()[0], e.getValue()[1]))
                .sorted(Comparator.comparingLong((SkillStat s) -> s.matched() + s.missing()).reversed())
                .limit(8)
                .toList();

        List<AnalysisResponse> recent = analysisRepository.findTop5ByOrderByCreatedAtDesc().stream()
                .map(this::toResponse).toList();

        return new DashboardResponse(all.size(), round1(avgReadiness), round1(avgMatch), round1(avgMissing),
                distribution, recent);
    }

    private AnalysisResponse toResponse(ResumeAnalysis a) {
        return AnalysisResponse.from(a, SkillAnalysisService.levelFor(a.getReadinessScore()));
    }

    private static double round1(double v) {
        return Math.round(v * 10.0) / 10.0;
    }
}
