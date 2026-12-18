package com.baseltrack.util;

import com.baseltrack.exception.FileSizeExceededException;
import com.baseltrack.exception.FileValidationException;
import org.springframework.web.multipart.MultipartFile;

import java.util.Set;

/**
 * Provides file behavior in the Data Ingestion Service module.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Keeps file responsibilities within the Data Ingestion Service boundary.
 */
public final class FileValidator {
    private static final long MAX_SIZE = 25L * 1024 * 1024;
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("csv", "xlsx", "xml", "json");

    private FileValidator() {}

    public static void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new FileValidationException("File is required and must not be empty");
        }
        String name = file.getOriginalFilename();
        if (name == null || name.isBlank() || name.contains("..")
                || name.contains("/") || name.contains("\\") || name.length() > 255) {
            throw new FileValidationException("Filename is invalid");
        }
        int separator = name.lastIndexOf('.');
        if (separator < 1 || separator == name.length() - 1
                || !ALLOWED_EXTENSIONS.contains(name.substring(separator + 1).toLowerCase())) {
            throw new FileValidationException("Unsupported file extension");
        }
        if (file.getSize() > MAX_SIZE) {
            throw new FileSizeExceededException("File size must not exceed 25 MB");
        }
        if (file.getContentType() == null || file.getContentType().isBlank()) {
            throw new FileValidationException("File content type is required");
        }
    }
}
