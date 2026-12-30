
package com.resumeanalyzer.backend.controller;

import com.resumeanalyzer.backend.ResumeService;
import com.resumeanalyzer.backend.PdfTextExtractionService;
import com.resumeanalyzer.backend.analysis.SkillExtractionService;
import com.resumeanalyzer.backend.analysis.SkillCategorizationService;
import com.resumeanalyzer.backend.analysis.ResumeAnalysisService;
import com.resumeanalyzer.backend.analysis.AIResumeAnalysisService;
import com.resumeanalyzer.backend.entity.Resume;
import com.resumeanalyzer.backend.entity.User;
import com.resumeanalyzer.backend.repository.ResumeRepository;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.HttpStatus;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/resumes")
public class ResumeController {

    private final ResumeService resumeService;
    private final PdfTextExtractionService pdfTextExtractionService;
    private final SkillExtractionService skillExtractionService;
    private final SkillCategorizationService skillCategorizationService;
    private final ResumeAnalysisService resumeAnalysisService;
    private final AIResumeAnalysisService aiResumeAnalysisService;
    private final ResumeRepository resumeRepository;

    public ResumeController(
            ResumeService resumeService,
            PdfTextExtractionService pdfTextExtractionService,
            SkillExtractionService skillExtractionService,
            SkillCategorizationService skillCategorizationService,
            ResumeAnalysisService resumeAnalysisService,
            AIResumeAnalysisService aiResumeAnalysisService,
            ResumeRepository resumeRepository) {

        this.resumeService = resumeService;
        this.pdfTextExtractionService = pdfTextExtractionService;
        this.skillExtractionService = skillExtractionService;
        this.skillCategorizationService = skillCategorizationService;
        this.resumeAnalysisService = resumeAnalysisService;
        this.aiResumeAnalysisService = aiResumeAnalysisService;
        this.resumeRepository = resumeRepository;
    }

    // =========================
    // UPLOAD RESUME API
    // =========================
    @PostMapping("/upload")
    public Map<String, Object> uploadResume(
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal User user) throws IOException {

        Resume resume = resumeService.uploadResume(file, user);

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("message", "Resume uploaded successfully");
        response.put("resumeId", resume.getId());
        response.put("fileName", resume.getFileName());
        response.put("uploadedAt", resume.getUploadedAt());

        return response;
    }

    // =========================
    // EXTRACT PDF TEXT API
    // =========================
    @GetMapping("/{id}/extract")
    public Map<String, Object> extractResumeText(
            @PathVariable Long id,
            @AuthenticationPrincipal User user) throws IOException {

        Resume resume = getUserResume(id, user);

        String extractedText =
                pdfTextExtractionService.extractText(resume.getFilePath());

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("resumeId", resume.getId());
        response.put("fileName", resume.getFileName());
        response.put("extractedText", extractedText);

        return response;
    }

    // =========================
    // EXTRACT SKILLS API
    // =========================
    @GetMapping("/{id}/skills")
    public Map<String, Object> extractResumeSkills(
            @PathVariable Long id,
            @AuthenticationPrincipal User user) throws IOException {

        Resume resume = getUserResume(id, user);

        String extractedText =
                pdfTextExtractionService.extractText(resume.getFilePath());

        List<String> extractedSkills =
                skillExtractionService.extractSkills(extractedText);

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("resumeId", resume.getId());
        response.put("fileName", resume.getFileName());
        response.put("totalSkillsFound", extractedSkills.size());
        response.put("skills", extractedSkills);

        return response;
    }

    // =========================
    // CATEGORIZED SKILLS API
    // =========================
    @GetMapping("/{id}/categorized-skills")
    public Map<String, Object> extractCategorizedSkills(
            @PathVariable Long id,
            @AuthenticationPrincipal User user) throws IOException {

        Resume resume = getUserResume(id, user);

        String extractedText =
                pdfTextExtractionService.extractText(resume.getFilePath());

        List<String> extractedSkills =
                skillExtractionService.extractSkills(extractedText);

        Map<String, List<String>> categorizedSkills =
                skillCategorizationService.categorizeSkills(extractedSkills);

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("resumeId", resume.getId());
        response.put("fileName", resume.getFileName());
        response.put("totalSkillsFound", extractedSkills.size());
        response.put("totalCategories", categorizedSkills.size());
        response.put("categorizedSkills", categorizedSkills);

        return response;
    }

    // =========================
    // NORMAL RESUME ANALYSIS API
    // =========================
    @GetMapping("/{id}/analysis")
    public Map<String, Object> analyzeResume(
            @PathVariable Long id,
            @AuthenticationPrincipal User user) throws IOException {

        Resume resume = getUserResume(id, user);

        String extractedText =
                pdfTextExtractionService.extractText(resume.getFilePath());

        Map<String, Object> analysis =
                resumeAnalysisService.analyzeResume(extractedText);

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("resumeId", resume.getId());
        response.put("fileName", resume.getFileName());
        response.put("analysis", analysis);

        return response;
    }

    // =========================
    // AI RESUME ANALYSIS API
    // =========================
    @GetMapping("/{id}/ai-analysis")
    public Map<String, Object> analyzeResumeWithAI(
            @PathVariable Long id,
            @AuthenticationPrincipal User user) throws IOException {

        Resume resume = getUserResume(id, user);

        String extractedText =
                pdfTextExtractionService.extractText(resume.getFilePath());

        String aiAnalysis =
                aiResumeAnalysisService.analyzeResume(extractedText);

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("resumeId", resume.getId());
        response.put("fileName", resume.getFileName());
        response.put("aiAnalysis", aiAnalysis);

        return response;
    }

    // =========================
    // FIND RESUME AND VERIFY OWNER
    // =========================
    private Resume getUserResume(Long id, User user) {

        Resume resume = resumeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Resume not found"));

        if (user == null || resume.getUser() == null ||
                !resume.getUser().getId().equals(user.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Resume not found");
        }

        return resume;
    }
}
