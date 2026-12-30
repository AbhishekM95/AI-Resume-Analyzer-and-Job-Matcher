
package com.resumeanalyzer.backend;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;

@Service
public class PdfTextExtractionService {

    public String extractText(String filePath) throws IOException {

        // Open the PDF file
        File file = new File(filePath);

        // Load the PDF document
        try (PDDocument document = Loader.loadPDF(file)) {

            // Create text extractor
            PDFTextStripper textStripper = new PDFTextStripper();

            // Extract text from all pages
            String extractedText = textStripper.getText(document);

            // Return extracted text
            return extractedText;
        }
    }
}
