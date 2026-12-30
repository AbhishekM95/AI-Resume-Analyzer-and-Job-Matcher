
package com.resumeanalyzer.backend.controller;

import com.resumeanalyzer.backend.entity.JobMatchHistory;
import com.resumeanalyzer.backend.entity.User;
import com.resumeanalyzer.backend.repository.JobMatchHistoryRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai/job-matching")
public class JobMatchHistoryController {

    private final JobMatchHistoryRepository historyRepository;

    public JobMatchHistoryController(
            JobMatchHistoryRepository historyRepository) {
        this.historyRepository = historyRepository;
    }

    // GET ALL HISTORY FOR LOGGED-IN USER
    @GetMapping("/history")
    public ResponseEntity<?> getJobMatchHistory(
            @AuthenticationPrincipal User user) {

        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Please log in first."));
        }

        List<JobMatchHistory> history =
                historyRepository
                        .findAllByUserIdOrderByAnalyzedAtDesc(user.getId());

        return ResponseEntity.ok(history);
    }

    // GET ONE HISTORY RECORD
    @GetMapping("/history/{id}")
    public ResponseEntity<?> getJobMatchHistoryById(
            @PathVariable Long id,
            @AuthenticationPrincipal User user) {

        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Please log in first."));
        }

        return historyRepository.findByIdAndUserId(id, user.getId())
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
