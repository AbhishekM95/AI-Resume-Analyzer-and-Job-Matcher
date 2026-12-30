
package com.resumeanalyzer.backend.controller;

import com.resumeanalyzer.backend.analysis.AIResumeAnalysisService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ai/resume")
public class AIResumeAnalysisController {

    private final AIResumeAnalysisService aiResumeAnalysisService;

    public AIResumeAnalysisController(
            AIResumeAnalysisService aiResumeAnalysisService) {
        this.aiResumeAnalysisService = aiResumeAnalysisService;
    }

    @PostMapping("/analyze")
    public Map<String, String> analyzeResume(
            @RequestBody Map<String, String> request) {

        String resumeText = request.get("resumeText");

        if (resumeText == null || resumeText.isBlank()) {
            return Map.of(
                    "error",
                    "Resume text cannot be empty"
            );
        }

        String analysis = aiResumeAnalysisService.analyzeResume(resumeText);

        return Map.of("analysis", analysis);
    }
}
