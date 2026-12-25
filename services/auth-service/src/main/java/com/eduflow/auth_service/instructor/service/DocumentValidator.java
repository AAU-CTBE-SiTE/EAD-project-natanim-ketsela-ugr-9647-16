
package com.eduflow.auth_service.instructor.service;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Component
public class DocumentValidator {

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    public void validate(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please select a document.");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException(
                    "Document size must not exceed 10 MB.");
        }

        if (!"application/pdf".equalsIgnoreCase(file.getContentType())) {
            throw new IllegalArgumentException(
                    "Only PDF documents are allowed.");
        }

        String filename = file.getOriginalFilename();

        if (filename == null || !filename.toLowerCase().endsWith(".pdf")) {
            throw new IllegalArgumentException(
                    "The uploaded file must have a PDF filename.");
        }
        try {
            byte[] header;

            try (var inputStream = file.getInputStream()) {
                header = inputStream.readNBytes(5);
            }

            if (!new String(header, java.nio.charset.StandardCharsets.US_ASCII)
                    .equals("%PDF-")) {
                throw new IllegalArgumentException(
                        "The uploaded file does not contain a valid PDF signature.");
            }

        } catch (IOException exception) {
            throw new IllegalArgumentException(
                    "Unable to read the uploaded document.", exception);
        }
    }
}
