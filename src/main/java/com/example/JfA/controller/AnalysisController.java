package com.example.JfA.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.JfA.dto.AnalysisResult;
import com.example.JfA.service.AnalyzerService;

@RestController
@RequestMapping("/api/analysis")
public class AnalysisController {

    private final AnalyzerService analyzerService;

    public AnalysisController(AnalyzerService analyzerService) {
        this.analyzerService = analyzerService;
    }

    @GetMapping
    public AnalysisResult analyze() {
        return analyzerService.analyze();
    }
}
