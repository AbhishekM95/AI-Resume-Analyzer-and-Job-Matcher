package com.resumeanalyzer.backend.controller;

import com.resumeanalyzer.backend.analysis.JobDescriptionAnalysisService;
import com.resumeanalyzer.backend.dto.JobDescriptionRequest;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/jobs")
public class JobDescriptionController {

    private final JobDescriptionAnalysisService jobDescriptionAnalysisService;

    public JobDescriptionController(
            JobDescriptionAnalysisService jobDescriptionAnalysisService) {

        this.jobDescriptionAnalysisService =
                jobDescriptionAnalysisService;
    }

    @PostMapping("/analyze")
    public Map<String, Object> analyzeJobDescription(
            @Valid @RequestBody JobDescriptionRequest request) {

        return jobDescriptionAnalysisService.analyzeJobDescription(
                request.getJobTitle(),
                request.getCompanyName(),
                request.getDescription()
        );
    }
}