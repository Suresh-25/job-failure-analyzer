package com.example.JfA.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.JfA.dto.AnalysisResult;
import com.example.JfA.dto.FunnelStep;
import com.example.JfA.model.JobApplication;
import com.example.JfA.model.Outcome;
import com.example.JfA.model.Stage;
import com.example.JfA.repository.JobApplicationRepository;

@Service
public class AnalyzerService {

    private static final int MIN_SAMPLE = 3;

    private final JobApplicationRepository repository;

    public AnalyzerService(JobApplicationRepository repository) {
        this.repository = repository;
    }

    public AnalysisResult analyze() {
        List<JobApplication> all = repository.findAll();
        int total = all.size();

        int noResponse = countExactly(all, Stage.APPLIED, Outcome.NO_RESPONSE);
        int rejectedBefore = countExactly(all, Stage.APPLIED, Outcome.REJECTED);
        int pending = countExactly(all, Stage.APPLIED, Outcome.PENDING);

        Stage[] stages = Stage.values();
        int[] reached = new int[stages.length];
        for (int i = 0; i < stages.length; i++) {
            reached[i] = countReached(all, stages[i]);
        }

        List<FunnelStep> funnel = new ArrayList<>();
        funnel.add(new FunnelStep(stages[0].getLabel(), reached[0], 100.0));

        int worstIndex = -1;
        double worstRate = Double.MAX_VALUE;

        for (int i = 1; i < stages.length; i++) {
            int from = (i == 1) ? reached[0] - pending : reached[i - 1];
            double rate = from == 0 ? 0 : reached[i] * 100.0 / from;
            rate = Math.round(rate * 10) / 10.0;
            funnel.add(new FunnelStep(stages[i].getLabel(), reached[i], rate));

            if (from >= MIN_SAMPLE && rate < worstRate) {
                worstRate = rate;
                worstIndex = i;
            }
        }

        if (total < 5 || worstIndex == -1) {
            return new AnalysisResult(total, noResponse, rejectedBefore, pending, funnel,
                    "Not enough data",
                    "Add at least 5 applications (and update their stages) to get a useful analysis.",
                    List.of());
        }

        return new AnalysisResult(total, noResponse, rejectedBefore, pending, funnel,
                stages[worstIndex].getLabel(),
                buildInsight(stages[worstIndex], worstRate),
                buildSuggestions(stages[worstIndex]));
    }

    private String buildInsight(Stage failedToReach, double rate) {
        return switch (failedToReach) {
            case SCREENING -> "Your biggest bottleneck is getting interview calls (only " + rate + "% convert).";
            case TECHNICAL -> "You get calls, but few turn into technical interviews (" + rate + "%). Screening is the problem.";
            case FINAL_ROUND -> "You struggle to pass technical interviews (" + rate + "% reach the final round).";
            case OFFER -> "You reach the final round but rarely get offers (" + rate + "%).";
            default -> "No clear bottleneck found.";
        };
    }

    private List<String> buildSuggestions(Stage failedToReach) {
        return switch (failedToReach) {
            case SCREENING -> List.of(
                    "Tailor your resume to each job description (use its keywords).",
                    "Keep the resume to 1 page with measurable results.",
                    "Apply to roles that match your skills better, and use referrals.");
            case TECHNICAL -> List.of(
                    "Prepare a clear 60-second self introduction.",
                    "Research the company before each call.",
                    "Be ready to explain your projects and salary expectations.");
            case FINAL_ROUND -> List.of(
                    "Practice coding/DSA problems and core Java/Spring concepts.",
                    "Do mock technical interviews.",
                    "Revise system design basics.");
            case OFFER -> List.of(
                    "Prepare behavioural answers (STAR method).",
                    "Show interest in the company and ask good questions.",
                    "Ask for feedback after each final round.");
            default -> List.of();
        };
    }

    private int countExactly(List<JobApplication> list, Stage stage, Outcome outcome) {
        int count = 0;
        for (JobApplication a : list) {
            if (a.getStageReached() == stage && a.getOutcome() == outcome) {
                count++;
            }
        }
        return count;
    }

    private int countReached(List<JobApplication> list, Stage stage) {
        int count = 0;
        for (JobApplication a : list) {
            if (a.getStageReached().ordinal() >= stage.ordinal()) {
                count++;
            }
        }
        return count;
    }
}
