
package com.resumeanalyzer.backend.analysis;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class ResumeAnalysisService {

    private final Map<String, List<String>> sectionKeywords =
            new LinkedHashMap<>();

    public ResumeAnalysisService() {

        sectionKeywords.put("Contact Information", List.of(
                "email", "phone", "contact", "linkedin"));

        sectionKeywords.put("Summary", List.of(
                "summary", "professional summary", "objective",
                "career objective", "profile"));

        sectionKeywords.put("Education", List.of(
                "education", "academic background", "qualification"));

        sectionKeywords.put("Skills", List.of(
                "skills", "technical skills", "key skills"));

        sectionKeywords.put("Projects", List.of(
                "projects", "personal projects", "academic projects"));

        sectionKeywords.put("Experience", List.of(
                "experience", "work experience", "internship",
                "employment history"));

        sectionKeywords.put("Certifications", List.of(
                "certifications", "certificates", "courses",
                "achievements"));
    }

    public Map<String, Object> analyzeResume(String resumeText) {

        Map<String, Object> analysis = new LinkedHashMap<>();

        if (resumeText == null || resumeText.isBlank()) {
            analysis.put("error", "Resume text is empty");
            return analysis;
        }

        String normalizedText = resumeText.toLowerCase();

        // 1. Word count
        String[] words = resumeText.trim().split("\\s+");
        int wordCount = words.length;

        // 2. Detect resume sections
        List<String> detectedSections = new ArrayList<>();

        for (Map.Entry<String, List<String>> entry
                : sectionKeywords.entrySet()) {

            for (String keyword : entry.getValue()) {

                if (containsSection(normalizedText, keyword)) {
                    detectedSections.add(entry.getKey());
                    break;
                }
            }
        }

        // 3. Identify missing sections
        List<String> missingSections = new ArrayList<>();

        for (String section : sectionKeywords.keySet()) {

            if (!detectedSections.contains(section)) {
                missingSections.add(section);
            }
        }

        // 4. Count quantified achievements
        int quantifiedAchievements =
                countQuantifiedAchievements(resumeText);

        // 5. Count action verbs
        int actionVerbCount = countActionVerbs(normalizedText);

        // 6. Calculate section completeness
        int totalSections = sectionKeywords.size();

        int sectionScore = (int) Math.round(
                (detectedSections.size() * 100.0) / totalSections);

        // 7. Calculate word count score
        int wordScore;

        if (wordCount >= 300 && wordCount <= 800) {
            wordScore = 100;
        } else if (wordCount >= 200 && wordCount < 300) {
            wordScore = 70;
        } else if (wordCount > 800 && wordCount <= 1000) {
            wordScore = 70;
        } else if (wordCount >= 100 && wordCount < 200) {
            wordScore = 40;
        } else {
            wordScore = 20;
        }

        // 8. Achievement score
        int achievementScore = Math.min(
                quantifiedAchievements * 20, 100);

        // 9. Action verb score
        int actionScore = Math.min(
                actionVerbCount * 10, 100);

        // 10. Overall resume score
        int overallScore = (int) Math.round(
                (sectionScore * 0.40)
                        + (wordScore * 0.25)
                        + (achievementScore * 0.20)
                        + (actionScore * 0.15));

        // 11. Strengths
        List<String> strengths = new ArrayList<>();

        if (detectedSections.size() >= 5) {
            strengths.add(
                    "Resume contains several important sections");
        }

        if (wordCount >= 300 && wordCount <= 800) {
            strengths.add(
                    "Resume has a reasonable amount of content");
        }

        if (quantifiedAchievements >= 2) {
            strengths.add(
                    "Resume includes measurable achievements");
        }

        if (actionVerbCount >= 5) {
            strengths.add(
                    "Resume uses action-oriented language");
        }

        if (detectedSections.contains("Projects")) {
            strengths.add(
                    "Projects section is present");
        }

        // 12. Weaknesses
        List<String> weaknesses = new ArrayList<>();

        if (wordCount < 300) {
            weaknesses.add(
                    "Resume content may be too short");
        }

        if (wordCount > 800) {
            weaknesses.add(
                    "Resume may be unnecessarily lengthy");
        }

        if (missingSections.contains("Skills")) {
            weaknesses.add(
                    "Skills section is missing");
        }

        if (missingSections.contains("Projects")) {
            weaknesses.add(
                    "Projects section is missing");
        }

        if (missingSections.contains("Experience")) {
            weaknesses.add(
                    "Experience section is missing");
        }

        if (quantifiedAchievements == 0) {
            weaknesses.add(
                    "No measurable achievements were detected");
        }

        if (actionVerbCount < 3) {
            weaknesses.add(
                    "Resume could benefit from stronger action verbs");
        }

        // 13. Recommendations
        List<String> recommendations = new ArrayList<>();

        if (missingSections.contains("Summary")) {
            recommendations.add(
                    "Add a professional summary or career objective");
        }

        if (missingSections.contains("Skills")) {
            recommendations.add(
                    "Add a dedicated technical skills section");
        }

        if (missingSections.contains("Projects")) {
            recommendations.add(
                    "Include projects with technologies used and results achieved");
        }

        if (missingSections.contains("Education")) {
            recommendations.add(
                    "Add your education details");
        }

        if (quantifiedAchievements < 2) {
            recommendations.add(
                    "Add measurable results such as percentages, " +
                            "numbers, time saved or performance improvements");
        }

        if (actionVerbCount < 5) {
            recommendations.add(
                    "Use action verbs such as developed, implemented, " +
                            "designed, optimized and analyzed");
        }

        // 14. Return analysis
        analysis.put("wordCount", wordCount);
        analysis.put("detectedSections", detectedSections);
        analysis.put("missingSections", missingSections);
        analysis.put("sectionCompletenessScore", sectionScore);
        analysis.put("quantifiedAchievements", quantifiedAchievements);
        analysis.put("actionVerbCount", actionVerbCount);
        analysis.put("wordCountScore", wordScore);
        analysis.put("achievementScore", achievementScore);
        analysis.put("actionVerbScore", actionScore);
        analysis.put("overallScore", overallScore);
        analysis.put("strengths", strengths);
        analysis.put("weaknesses", weaknesses);
        analysis.put("recommendations", recommendations);

        return analysis;
    }

    // Detect section heading in resume text
    private boolean containsSection(String text, String keyword) {

        Pattern pattern = Pattern.compile(
                "(?m)^\\s*" + Pattern.quote(keyword) +
                        "\\s*[:\\-]?\\s*$");

        Matcher matcher = pattern.matcher(text);

        if (matcher.find()) {
            return true;
        }

        // Also check headings that appear with surrounding text
        return text.contains(keyword);
    }

    // Count numbers and percentage-based achievements
    private int countQuantifiedAchievements(String text) {

        Pattern pattern = Pattern.compile(
                "\\b\\d+(?:\\.\\d+)?\\s*(%|percent|users|projects|" +
                        "clients|hours|days|months|years|k|m)\\b",
                Pattern.CASE_INSENSITIVE);

        Matcher matcher = pattern.matcher(text);

        int count = 0;

        while (matcher.find()) {
            count++;
        }

        return count;
    }

    // Count action verbs
    private int countActionVerbs(String text) {

        List<String> actionVerbs = List.of(
                "developed", "designed", "implemented",
                "created", "built", "managed", "led",
                "improved", "optimized", "analyzed",
                "automated", "achieved", "delivered",
                "tested", "maintained", "deployed",
                "engineered", "configured", "integrated",
                "organized", "solved", "reduced",
                "increased", "enhanced", "established");

        int count = 0;

        for (String verb : actionVerbs) {

            Pattern pattern = Pattern.compile(
                    "\\b" + Pattern.quote(verb) + "\\b");

            Matcher matcher = pattern.matcher(text);

            while (matcher.find()) {
                count++;
            }
        }

        return count;
    }
}
