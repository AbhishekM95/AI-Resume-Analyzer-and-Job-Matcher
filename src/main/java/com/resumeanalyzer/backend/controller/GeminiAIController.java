package com.resumeanalyzer.backend.controller;

import com.resumeanalyzer.backend.analysis.GeminiAIService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class GeminiAIController {

    private final GeminiAIService geminiAIService;

    public GeminiAIController(GeminiAIService geminiAIService) {
        this.geminiAIService = geminiAIService;
    }

    @PostMapping("/ask")
    public Map<String, String> askAI(@RequestBody Map<String, String> request) {

        String prompt = request.get("prompt");

        if (prompt == null || prompt.isBlank()) {
            return Map.of("error", "Prompt cannot be empty");
        }

        String response = geminiAIService.generateResponse(prompt);

        return Map.of("response", response);
    }
}