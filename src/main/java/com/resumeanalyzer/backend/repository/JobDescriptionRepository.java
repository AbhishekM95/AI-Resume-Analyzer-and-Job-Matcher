package com.resumeanalyzer.backend.repository;

import com.resumeanalyzer.backend.entity.JobDescription;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobDescriptionRepository
        extends JpaRepository<JobDescription, Long> {
}