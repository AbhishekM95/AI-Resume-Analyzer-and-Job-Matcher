package com.resumeanalyzer.backend.dto;

import java.util.List;
import java.util.Map;

public class JobMatchResult {

    private Long resumeId;
    private Long jobDescriptionId;

    private List<String> matchedSkills;
    private List<String> missingSkills;
    private List<String> additionalSkills;

    private double matchPercentage;

    private Map<String, String> recommendations;

    public Long getResumeId() {
        return resumeId;
    }

    public void setResumeId(Long resumeId) {
        this.resumeId = resumeId;
    }

    public Long getJobDescriptionId() {
        return jobDescriptionId;
    }

    public void setJobDescriptionId(Long jobDescriptionId) {
        this.jobDescriptionId = jobDescriptionId;
    }

    public List<String> getMatchedSkills() {
        return matchedSkills;
    }

    public void setMatchedSkills(List<String> matchedSkills) {
        this.matchedSkills = matchedSkills;
    }

    public List<String> getMissingSkills() {
        return missingSkills;
    }

    public void setMissingSkills(List<String> missingSkills) {
        this.missingSkills = missingSkills;
    }

    public List<String> getAdditionalSkills() {
        return additionalSkills;
    }

    public void setAdditionalSkills(List<String> additionalSkills) {
        this.additionalSkills = additionalSkills;
    }

    public double getMatchPercentage() {
        return matchPercentage;
    }

    public void setMatchPercentage(double matchPercentage) {
        this.matchPercentage = matchPercentage;
    }

    public Map<String, String> getRecommendations() {
        return recommendations;
    }

    public void setRecommendations(Map<String, String> recommendations) {
        this.recommendations = recommendations;
    }
}