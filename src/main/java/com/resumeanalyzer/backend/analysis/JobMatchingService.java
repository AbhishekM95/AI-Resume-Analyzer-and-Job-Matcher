
package com.resumeanalyzer.backend.analysis;

import com.resumeanalyzer.backend.PdfTextExtractionService;
import com.resumeanalyzer.backend.dto.JobMatchResult;
import com.resumeanalyzer.backend.entity.JobDescription;
import com.resumeanalyzer.backend.entity.Resume;
import com.resumeanalyzer.backend.repository.JobDescriptionRepository;
import com.resumeanalyzer.backend.repository.ResumeRepository;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.*;

@Service
public class JobMatchingService {

    private final ResumeRepository resumeRepository;
    private final JobDescriptionRepository jobDescriptionRepository;
    private final PdfTextExtractionService pdfTextExtractionService;
    private final SkillExtractionService skillExtractionService;
    private final SkillRecommendationService skillRecommendationService;

    public JobMatchingService(
            ResumeRepository resumeRepository,
            JobDescriptionRepository jobDescriptionRepository,
            PdfTextExtractionService pdfTextExtractionService,
            SkillExtractionService skillExtractionService,
            SkillRecommendationService skillRecommendationService) {

        this.resumeRepository = resumeRepository;
        this.jobDescriptionRepository = jobDescriptionRepository;
        this.pdfTextExtractionService = pdfTextExtractionService;
        this.skillExtractionService = skillExtractionService;
        this.skillRecommendationService = skillRecommendationService;
    }

    public JobMatchResult matchResumeWithJob(
            Long resumeId,
            Long jobDescriptionId) throws IOException {

        // 1. Retrieve resume
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() ->
                        new RuntimeException("Resume not found"));

        // 2. Retrieve job description
        JobDescription jobDescription =
                jobDescriptionRepository.findById(jobDescriptionId)
                        .orElseThrow(() ->
                                new RuntimeException("Job description not found"));

        // 3. Extract resume text
        String resumeText = pdfTextExtractionService.extractText(
                resume.getFilePath());

        // 4. Extract skills from both
        List<String> resumeSkills =
                skillExtractionService.extractSkills(resumeText);

        List<String> requiredSkills =
                skillExtractionService.extractSkills(
                        jobDescription.getDescription());

        // 5. Normalize skills for comparison
        Set<String> resumeSkillSet = new LinkedHashSet<>();

        for (String skill : resumeSkills) {
            resumeSkillSet.add(skill.trim().toLowerCase());
        }

        Set<String> requiredSkillSet = new LinkedHashSet<>();

        for (String skill : requiredSkills) {
            requiredSkillSet.add(skill.trim().toLowerCase());
        }

        // 6. Find matched skills
        List<String> matchedSkills = new ArrayList<>();

        for (String skill : requiredSkills) {
            if (resumeSkillSet.contains(skill.trim().toLowerCase())) {
                matchedSkills.add(skill);
            }
        }

        // 7. Find missing skills
        List<String> missingSkills = new ArrayList<>();

        for (String skill : requiredSkills) {
            if (!resumeSkillSet.contains(skill.trim().toLowerCase())) {
                missingSkills.add(skill);
            }
        }

        // 8. Find additional skills
        List<String> additionalSkills = new ArrayList<>();

        for (String skill : resumeSkills) {
            if (!requiredSkillSet.contains(skill.trim().toLowerCase())) {
                additionalSkills.add(skill);
            }
        }

        // 9. Calculate match percentage
        double matchPercentage = 0;

        if (!requiredSkills.isEmpty()) {
            matchPercentage =
                    (matchedSkills.size() * 100.0)
                            / requiredSkills.size();
        }

        matchPercentage = Math.round(matchPercentage * 100.0) / 100.0;

        // 10. Generate recommendations for missing skills
        Map<String, String> recommendations =
                skillRecommendationService.getRecommendations(missingSkills);

        // 11. Build response
        JobMatchResult result = new JobMatchResult();

        result.setResumeId(resume.getId());
        result.setJobDescriptionId(jobDescription.getId());
        result.setMatchedSkills(matchedSkills);
        result.setMissingSkills(missingSkills);
        result.setAdditionalSkills(additionalSkills);
        result.setMatchPercentage(matchPercentage);
        result.setRecommendations(recommendations);

        return result;
    }
}
