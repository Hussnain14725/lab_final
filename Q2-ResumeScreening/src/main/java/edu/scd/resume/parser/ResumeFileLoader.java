package edu.scd.resume.parser;

import edu.scd.resume.exception.IncompleteResumeException;
import edu.scd.resume.model.Resume;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;

/** Loads a resume from disk (the legacy code swallowed every IOException here). */
public class ResumeFileLoader {

    public Resume load(String candidateId, Path file) {
        try {
            return new Resume(file.getFileName().toString(), Files.readString(file, StandardCharsets.UTF_8));
        } catch (NoSuchFileException e) {
            throw new IncompleteResumeException(candidateId, "Resume file not found: " + file.getFileName(), e);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read resume " + file, e);
        }
    }
}
