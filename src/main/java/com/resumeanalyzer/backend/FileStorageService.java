
package com.resumeanalyzer.backend;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class FileStorageService {

    private final Path storageLocation;
    private final boolean databaseStorage;

    public FileStorageService(
            @Value("${app.upload.dir}") String uploadDir,
            @Value("${app.storage.type:local}") String storageType) {

        this.storageLocation = Paths.get(uploadDir)
                .toAbsolutePath()
                .normalize();

        this.databaseStorage =
                "database".equalsIgnoreCase(storageType);
    }

    // Store uploaded PDF
    public String storeFile(MultipartFile file) throws IOException {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }

        String originalFileName = file.getOriginalFilename();

        if (originalFileName == null ||
                !originalFileName.toLowerCase().endsWith(".pdf")) {

            throw new IllegalArgumentException(
                    "Only PDF files are allowed");
        }

        byte[] content = file.getBytes();

        // Verify PDF signature
        if (content.length < 5 ||
                content[0] != '%' ||
                content[1] != 'P' ||
                content[2] != 'D' ||
                content[3] != 'F' ||
                content[4] != '-') {

            throw new IllegalArgumentException("Invalid PDF file");
        }

        String storedFileName = UUID.randomUUID() + ".pdf";

        // Database storage: PDF will be saved by ResumeService
        if (databaseStorage) {
            return storedFileName;
        }

        // Local Windows storage
        Files.createDirectories(storageLocation);

        Path destination = storageLocation
                .resolve(storedFileName)
                .normalize();

        if (!destination.startsWith(storageLocation)) {
            throw new IOException("Invalid file storage path");
        }

        Files.write(destination, content);

        return storedFileName;
    }

    // Generate database or local storage reference
    public String getStorageReference(String storedFileName) {

        if (storedFileName == null ||
                storedFileName.isBlank() ||
                storedFileName.contains("/") ||
                storedFileName.contains("\\") ||
                storedFileName.contains("..")) {

            throw new IllegalArgumentException(
                    "Invalid stored filename");
        }

        if (databaseStorage) {
            return "db://" + storedFileName;
        }

        return storageLocation
                .resolve(storedFileName)
                .normalize()
                .toString();
    }

    // Check storage mode
    public boolean isDatabaseStorage() {
        return databaseStorage;
    }

    // Read PDF from local storage
    public byte[] readLocalFile(String filePath) throws IOException {

        if (filePath == null || filePath.isBlank()) {
            throw new IOException("File path is missing");
        }

        Path requestedPath = Paths.get(filePath)
                .toAbsolutePath()
                .normalize();

        if (!requestedPath.startsWith(storageLocation)) {
            throw new IOException("Invalid file storage path");
        }

        if (!Files.isRegularFile(requestedPath)) {
            throw new IOException("Resume file not found");
        }

        return Files.readAllBytes(requestedPath);
    }
}
