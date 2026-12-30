package com.resumeanalyzer.backend.repository;

import com.resumeanalyzer.backend.entity.JobMatchHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface JobMatchHistoryRepository
        extends JpaRepository<JobMatchHistory, Long> {

    List<JobMatchHistory> findAllByUserIdOrderByAnalyzedAtDesc(Long userId);

    Optional<JobMatchHistory> findByIdAndUserId(Long id, Long userId);
}