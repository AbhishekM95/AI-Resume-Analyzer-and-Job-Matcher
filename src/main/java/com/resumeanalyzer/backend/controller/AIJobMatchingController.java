
package com.resumeanalyzer.backend.controller;

import com.resumeanalyzer.backend.analysis.AIJobMatchingService;
import com.resumeanalyzer.backend.entity.Resume;
import com.resumeanalyzer.backend.entity.User;
import com.resumeanalyzer.backend.repository.ResumeRepository;
import com.resumeanalyzer.backend.PdfTextExtractionService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/ai/job-matching")
public class AIJobMatchingController {

    private final AIJobMatchingService aiJobMatchingService;
    private final ResumeRepository resumeRepository;
    private final PdfTextExtractionService pdfTextExtractionService;

    public AIJobMatchingController(
            AIJobMatchingService aiJobMatchingService,
            ResumeRepository resumeRepository,
            PdfTextExtractionService pdfTextExtractionService) {

        this.aiJobMatchingService = aiJobMatchingService;
        this.resumeRepository = resumeRepository;
        this.pdfTextExtractionService = pdfTextExtractionService;
    }

    @PostMapping("/analyze")
    public Map<String, Object> analyzeJobMatch(
            @RequestBody Map<String, String> request,
            @AuthenticationPrincipal User user) throws IOException {

        String jobDescription = request.get("jobDescription");

        if (jobDescription == null || jobDescription.trim().length() < 50) {
            throw new RuntimeException(
                    "Please provide a complete job description."
            );
        }

        if (user == null) {
            throw new RuntimeException(
                    "User authentication required."
            );
        }

        Resume resume = resumeRepository
                .findFirstByUser_IdOrderByUploadedAtDesc(user.getId())
                .orElseThrow(() -> new RuntimeException(
                        "No resume found. Please upload a resume first."
                ));

        String resumeText =
                pdfTextExtractionService.extractText(resume.getFilePath());

        String analysis = aiJobMatchingService.analyzeJobMatch(
                resumeText,
                jobDescription,
                user.getId()
        );

        return Map.of("analysis", analysis);
    }
}
