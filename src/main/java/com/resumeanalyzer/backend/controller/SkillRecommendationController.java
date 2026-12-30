package com.resumeanalyzer.backend.controller;

import com.resumeanalyzer.backend.analysis.SkillRecommendationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/recommendations")
public class SkillRecommendationController {

    private final SkillRecommendationService skillRecommendationService;

    public SkillRecommendationController(
            SkillRecommendationService skillRecommendationService) {

        this.skillRecommendationService = skillRecommendationService;
    }

    @PostMapping("/skills")
    public Map<String, String> getSkillRecommendations(
            @RequestBody List<String> missingSkills) {

        return skillRecommendationService.getRecommendations(missingSkills);
    }
}