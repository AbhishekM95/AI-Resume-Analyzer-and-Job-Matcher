package com.resumeanalyzer.backend.controller;

import com.resumeanalyzer.backend.analysis.JobMatchingService;
import com.resumeanalyzer.backend.dto.JobMatchRequest;
import com.resumeanalyzer.backend.dto.JobMatchResult;
import com.resumeanalyzer.backend.entity.Resume;
import com.resumeanalyzer.backend.entity.User;
import com.resumeanalyzer.backend.repository.ResumeRepository;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/api/matching")
public class JobMatchController {

    private final JobMatchingService jobMatchingService;
    private final ResumeRepository resumeRepository;

    public JobMatchController(
            JobMatchingService jobMatchingService,
            ResumeRepository resumeRepository) {

        this.jobMatchingService = jobMatchingService;
        this.resumeRepository = resumeRepository;
    }

    @PostMapping("/analyze")
    public JobMatchResult matchResumeWithJob(
            @RequestBody JobMatchRequest request,
            @AuthenticationPrincipal User user) throws IOException {

        Resume resume = resumeRepository.findById(request.getResumeId())
                .orElseThrow(() ->
                        new RuntimeException("Resume not found"));

        // Verify that the resume belongs to the logged-in user
        if (!resume.getUser().getId().equals(user.getId())) {
            throw new RuntimeException(
                    "You are not authorized to access this resume");
        }

        return jobMatchingService.matchResumeWithJob(
                request.getResumeId(),
                request.getJobDescriptionId()
        );
    }
}