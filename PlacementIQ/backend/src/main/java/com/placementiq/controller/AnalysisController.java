package com.placementiq.controller;

import com.placementiq.dto.AnalysisRequest;
import com.placementiq.dto.AnalysisResponse;
import com.placementiq.dto.DashboardResponse;
import com.placementiq.service.AnalysisService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/analysis")
public class AnalysisController {

    private final AnalysisService analysisService;

    public AnalysisController(AnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    @PostMapping("/analyze")
    @ResponseStatus(HttpStatus.CREATED)
    public AnalysisResponse analyze(@Valid @RequestBody AnalysisRequest request) {
        return analysisService.analyze(request);
    }

    @GetMapping("/history")
    public List<AnalysisResponse> history() {
        return analysisService.history();
    }

    @GetMapping("/dashboard")
    public DashboardResponse dashboard() {
        return analysisService.dashboard();
    }

    @GetMapping("/{id}")
    public AnalysisResponse getById(@PathVariable Long id) {
        return analysisService.getById(id);
    }
}
