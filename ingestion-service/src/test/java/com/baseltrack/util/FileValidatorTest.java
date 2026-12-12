package com.baseltrack.util;

import com.baseltrack.exception.FileValidationException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import static org.junit.jupiter.api.Assertions.*;

class FileValidatorTest {
    @Test
    void acceptsSupportedFile() {
        assertDoesNotThrow(() -> FileValidator.validate(
                new MockMultipartFile("file", "submission.csv", "text/csv", "a,b\n1,2".getBytes())));
    }

    @Test
    void rejectsTraversalFilename() {
        assertThrows(FileValidationException.class, () -> FileValidator.validate(
                new MockMultipartFile("file", "../submission.csv", "text/csv", "data".getBytes())));
    }

    @Test
    void rejectsEmptyFile() {
        assertThrows(FileValidationException.class, () -> FileValidator.validate(
                new MockMultipartFile("file", "submission.csv", "text/csv", new byte[0])));
    }
}
