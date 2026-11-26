package com.example.JfA.dto;

import java.util.List;

public record AnalysisResult(
        int totalApplications,
        int noResponse,
        int rejectedBeforeInterview,
        int pending,
        List<FunnelStep> funnel,
        String bottleneck,
        String insight,
        List<String> suggestions) { }
