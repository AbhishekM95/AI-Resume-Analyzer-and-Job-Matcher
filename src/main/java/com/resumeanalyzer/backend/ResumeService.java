
package com.resumeanalyzer.backend;

import com.resumeanalyzer.backend.entity.Resume;
import com.resumeanalyzer.backend.entity.User;
import com.resumeanalyzer.backend.repository.ResumeRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
public class ResumeService {

    private final ResumeRepository resumeRepository;
    private final FileStorageService fileStorageService;

    public ResumeService(
            ResumeRepository resumeRepository,
            FileStorageService fileStorageService) {

        this.resumeRepository = resumeRepository;
        this.fileStorageService = fileStorageService;
    }

    @Transactional
    public Resume uploadResume(
            MultipartFile file,
            User user) throws IOException {

        // Store PDF locally or generate a database reference
        String storedFileName =
                fileStorageService.storeFile(file);

        // Original filename
        String originalFileName = file.getOriginalFilename();

        // Generate local or database storage reference
        String filePath =
                fileStorageService.getStorageReference(storedFileName);

        // Create resume record
        Resume resume = new Resume(
                user,
                originalFileName,
                storedFileName,
                filePath
        );

        // Save actual PDF bytes in MySQL for Railway
        if (fileStorageService.isDatabaseStorage()) {

            resume.setFileData(file.getBytes());
        }

        // Save resume metadata and PDF data
        return resumeRepository.save(resume);
    }
}
