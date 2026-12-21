package edu.scd.resume.validation;

import edu.scd.resume.exception.IncompleteResumeException;
import edu.scd.resume.exception.UnsupportedFileFormatException;
import edu.scd.resume.model.Resume;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static edu.scd.resume.validation.ResumeValidator.MAX_SIZE_BYTES;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ResumeValidatorTest {

    private final ResumeValidator validator = new ResumeValidator();

    @ParameterizedTest(name = "EP supported format: {0}")
    @ValueSource(strings = {"cv.pdf", "cv.docx", "cv.txt", "CV.PDF", "my.final.cv.docx"})
    void supportedFormatsAreAccepted(String fileName) {
        assertDoesNotThrow(() -> validator.validate("C1", new Resume(fileName, "Skills: Java")));
    }

    @ParameterizedTest(name = "EP unsupported format: [{0}]")
    @NullSource
    @ValueSource(strings = {"cv.exe", "cv.png", "cv.doc", "cv", "cv.", "pdf"})
    void unsupportedFormatsAreRejected(String fileName) {
        Resume resume = new Resume(fileName, "Skills: Java");
        assertThrows(UnsupportedFileFormatException.class, () -> validator.validate("C1", resume));
    }

    @Test
    void missingResumeIsRejected() {
        assertThrows(IncompleteResumeException.class, () -> validator.validate("C1", null));
    }

    @ParameterizedTest(name = "EP empty content: [{0}]")
    @ValueSource(strings = {"", "   ", "\n\t"})
    void emptyResumeIsIncomplete(String content) {
        Resume resume = new Resume("cv.pdf", content);
        assertThrows(IncompleteResumeException.class, () -> validator.validate("C1", resume));
    }

    @Test
    void nullContentIsIncomplete() {
        Resume resume = new Resume("cv.pdf", null);
        assertThrows(IncompleteResumeException.class, () -> validator.validate("C1", resume));
    }

    @Test
    void bvaOneByteIsAccepted() {
        assertDoesNotThrow(() -> validator.validate("C1", new Resume("cv.txt", "x")));
    }

    @Test
    void bvaMaxSizeMinusOneAndMaxSizeAreAccepted() {
        assertDoesNotThrow(() -> validator.validate("C1", new Resume("cv.txt", "x".repeat(MAX_SIZE_BYTES - 1))));
        assertDoesNotThrow(() -> validator.validate("C1", new Resume("cv.txt", "x".repeat(MAX_SIZE_BYTES))));
    }

    @Test
    void bvaMaxSizePlusOneIsRejected() {
        Resume resume = new Resume("cv.txt", "x".repeat(MAX_SIZE_BYTES + 1));
        assertThrows(IncompleteResumeException.class, () -> validator.validate("C1", resume));
    }
}
