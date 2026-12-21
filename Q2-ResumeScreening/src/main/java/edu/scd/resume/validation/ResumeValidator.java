package edu.scd.resume.validation;

import edu.scd.resume.exception.IncompleteResumeException;
import edu.scd.resume.exception.UnsupportedFileFormatException;
import edu.scd.resume.model.Resume;
import edu.scd.resume.model.ResumeFormat;

/** Validates an uploaded resume before it is parsed. */
public class ResumeValidator {

    /** 1 MiB of extracted text. */
    public static final int MAX_SIZE_BYTES = 1_048_576;

    public void validate(String candidateId, Resume resume) {
        if (resume == null) {
            throw new IncompleteResumeException(candidateId, "No resume uploaded");
        }
        if (ResumeFormat.fromFileName(resume.fileName()).isEmpty()) {
            throw new UnsupportedFileFormatException(candidateId,
                    "Unsupported resume format: '" + resume.fileName() + "' (allowed: pdf, docx, txt)");
        }
        int size = resume.sizeInBytes();
        if (size == 0 || resume.content().isBlank()) {
            throw new IncompleteResumeException(candidateId, "Resume is empty");
        }
        if (size > MAX_SIZE_BYTES) {
            throw new IncompleteResumeException(candidateId,
                    "Resume is too large: " + size + " bytes (max " + MAX_SIZE_BYTES + ")");
        }
    }
}
