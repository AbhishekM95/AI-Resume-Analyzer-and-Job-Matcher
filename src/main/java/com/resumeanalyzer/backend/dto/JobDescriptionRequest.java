package com.resumeanalyzer.backend.dto;

import jakarta.validation.constraints.NotBlank;

public class JobDescriptionRequest {

    @NotBlank(message = "Job title is required")
    private String jobTitle;

    private String companyName;

    @NotBlank(message = "Job description cannot be empty")
    private String description;

    public JobDescriptionRequest() {
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}