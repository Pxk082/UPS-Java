package com.placementiq.repository;

import com.placementiq.entity.ResumeAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ResumeAnalysisRepository extends JpaRepository<ResumeAnalysis, Long> {
    List<ResumeAnalysis> findAllByOrderByCreatedAtDesc();
    List<ResumeAnalysis> findTop5ByOrderByCreatedAtDesc();
}
