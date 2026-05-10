package com.chat.bot.validator;

import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import com.chat.bot.exception.InvalidFileException;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class FileValidator {

    private static final List<String> ALLOWED_CONTENT_TYPES = Arrays.asList(
            "application/pdf"
    );

    private static final long MAX_FILE_SIZE = 100 * 1024 * 1024; // 100MB

    public void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new InvalidFileException("File cannot be empty");
        }

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType)) {
            log.warn("Invalid file type attempted: {}", contentType);
            throw new InvalidFileException("Only PDF files are allowed");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new InvalidFileException("File size exceeds maximum allowed size of 100MB");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.toLowerCase().endsWith(".pdf")) {
            throw new InvalidFileException("File must have .pdf extension");
        }

        log.debug("File validation passed for: {}", originalFilename);
    }
}
