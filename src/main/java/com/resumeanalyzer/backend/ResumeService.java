package com.resumeanalyzer.backend;

import com.resumeanalyzer.backend.entity.Resume;
import com.resumeanalyzer.backend.entity.User;
import com.resumeanalyzer.backend.repository.ResumeRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class ResumeService {

    private final ResumeRepository resumeRepository;
    private final FileStorageService fileStorageService;
    private final Path storageLocation;

    public ResumeService(
            ResumeRepository resumeRepository,
            FileStorageService fileStorageService,
            @Value("${app.upload.dir}") String uploadDir) {

        this.resumeRepository = resumeRepository;
        this.fileStorageService = fileStorageService;

        this.storageLocation = Paths.get(uploadDir)
                .toAbsolutePath()
                .normalize();
    }

    @Transactional
    public Resume uploadResume(MultipartFile file, User user) throws IOException {

        // Save PDF to computer
        String storedFileName = fileStorageService.storeFile(file);

        // Get original filename
        String originalFileName = file.getOriginalFilename();

        // Build file path
        String filePath = storageLocation
                .resolve(storedFileName)
                .toString();

        // Create resume database record
        Resume resume = new Resume(
                user,
                originalFileName,
                storedFileName,
                filePath
        );

        // Save resume in MySQL
        return resumeRepository.save(resume);
    }
}