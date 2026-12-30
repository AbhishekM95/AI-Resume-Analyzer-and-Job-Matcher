
package com.resumeanalyzer.backend;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileStorageService {

    private final Path storageLocation;

    public FileStorageService(@Value("${app.upload.dir}") String uploadDir) {

        this.storageLocation = Paths.get(uploadDir)
                .toAbsolutePath()
                .normalize();
    }

    public String storeFile(MultipartFile file) throws IOException {

        // Check if file is empty
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }

        // Check PDF extension
        String originalFileName = file.getOriginalFilename();

        if (originalFileName == null ||
                !originalFileName.toLowerCase().endsWith(".pdf")) {
            throw new IllegalArgumentException("Only PDF files are allowed");
        }

        // Verify PDF file signature
        byte[] header = new byte[5];

        try (InputStream inputStream = file.getInputStream()) {

            int bytesRead = inputStream.read(header);

            if (bytesRead != 5 ||
                    header[0] != '%' ||
                    header[1] != 'P' ||
                    header[2] != 'D' ||
                    header[3] != 'F' ||
                    header[4] != '-') {

                throw new IllegalArgumentException("Invalid PDF file");
            }
        }

        // Create storage directory if it doesn't exist
        Files.createDirectories(storageLocation);

        // Generate a unique filename
        String storedFileName = UUID.randomUUID() + ".pdf";

        // Create the destination path
        Path destination = storageLocation.resolve(storedFileName)
                .normalize();

        // Prevent files from being saved outside the storage folder
        if (!destination.startsWith(storageLocation)) {
            throw new IOException("Invalid file storage path");
        }

        // Save the file
        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(
                    inputStream,
                    destination,
                    StandardCopyOption.REPLACE_EXISTING
            );
        }

        return storedFileName;
    }
}
