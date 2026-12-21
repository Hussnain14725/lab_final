package edu.scd.resume.model;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

/** Supported resume file types (replaces repeated endsWith(".pdf") checks). */
public enum ResumeFormat {
    PDF("pdf"),
    DOCX("docx"),
    TXT("txt");

    private final String extension;

    ResumeFormat(String extension) {
        this.extension = extension;
    }

    public String extension() {
        return extension;
    }

    public static Optional<ResumeFormat> fromFileName(String fileName) {
        if (fileName == null) {
            return Optional.empty();
        }
        int dot = fileName.lastIndexOf('.');
        if (dot < 0 || dot == fileName.length() - 1) {
            return Optional.empty();
        }
        String ext = fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
        return Arrays.stream(values()).filter(f -> f.extension.equals(ext)).findFirst();
    }
}
