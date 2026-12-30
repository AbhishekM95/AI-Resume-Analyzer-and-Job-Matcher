package com.resumeanalyzer.backend.analysis;

import com.resumeanalyzer.backend.entity.JobDescription;
import com.resumeanalyzer.backend.repository.JobDescriptionRepository;

import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class JobDescriptionAnalysisService {

    private final SkillExtractionService skillExtractionService;
    private final JobDescriptionRepository jobDescriptionRepository;

    public JobDescriptionAnalysisService(
            SkillExtractionService skillExtractionService,
            JobDescriptionRepository jobDescriptionRepository) {

        this.skillExtractionService = skillExtractionService;
        this.jobDescriptionRepository = jobDescriptionRepository;
    }

    public Map<String, Object> analyzeJobDescription(
            String jobTitle,
            String companyName,
            String description) {

        Map<String, Object> result = new LinkedHashMap<>();

        List<String> extractedSkills =
                skillExtractionService.extractSkills(description);

        // Save job description to database
        JobDescription jobDescription = new JobDescription(
                jobTitle, companyName, description
        );

        JobDescription savedJobDescription =
                jobDescriptionRepository.save(jobDescription);

        result.put("jobDescriptionId", savedJobDescription.getId());
        result.put("jobTitle", jobTitle);
        result.put("companyName", companyName);
        result.put("descriptionWordCount", description.split("\\s+").length);
        result.put("requiredSkills", extractedSkills);
        result.put("description", description);

        return result;
    }
}