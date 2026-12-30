
package com.resumeanalyzer.backend.repository;

import com.resumeanalyzer.backend.entity.Resume;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ResumeRepository extends JpaRepository<Resume, Long> {

    // Find latest resume uploaded by a user
    Optional<Resume> findFirstByUser_IdOrderByUploadedAtDesc(Long userId);

    // Find resume using its unique stored filename
    Optional<Resume> findByStoredFileName(String storedFileName);
}
