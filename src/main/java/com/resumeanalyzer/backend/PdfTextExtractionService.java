
package com.resumeanalyzer.backend;

import com.resumeanalyzer.backend.entity.Resume;
import com.resumeanalyzer.backend.repository.ResumeRepository;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class PdfTextExtractionService {

    private static final String DB_PREFIX = "db://";

    private final FileStorageService fileStorageService;
    private final ResumeRepository resumeRepository;

    public PdfTextExtractionService(
            FileStorageService fileStorageService,
            ResumeRepository resumeRepository) {

        this.fileStorageService = fileStorageService;
        this.resumeRepository = resumeRepository;
    }

    public String extractText(String filePath) throws IOException {

        byte[] pdfBytes;

        // Read PDF from MySQL database
        if (filePath != null && filePath.startsWith(DB_PREFIX)) {

            String storedFileName =
                    filePath.substring(DB_PREFIX.length());

            // Validate stored filename
            if (storedFileName.isBlank()
                    || storedFileName.contains("/")
                    || storedFileName.contains("\\")
                    || storedFileName.contains("..")) {

                throw new IOException("Invalid resume reference");
            }

            Resume resume = resumeRepository
                    .findByStoredFileName(storedFileName)
                    .orElseThrow(() ->
                            new IOException("Resume not found in database"));

            pdfBytes = resume.getFileData();

            if (pdfBytes == null || pdfBytes.length == 0) {
                throw new IOException(
                        "Resume PDF data is missing from database");
            }

        } else {

            // Read PDF from existing local storage
            pdfBytes = fileStorageService.readLocalFile(filePath);
        }

        // Extract PDF text
        try (PDDocument document = Loader.loadPDF(pdfBytes)) {

            PDFTextStripper textStripper = new PDFTextStripper();

            return textStripper.getText(document);
        }
    }
}
