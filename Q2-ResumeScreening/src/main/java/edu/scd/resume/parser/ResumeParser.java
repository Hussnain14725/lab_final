package edu.scd.resume.parser;

import edu.scd.resume.exception.IncompleteResumeException;
import edu.scd.resume.model.ParsedResume;
import edu.scd.resume.model.Resume;

/** Turns resume text into structured data. */
public interface ResumeParser {

    /** @throws IncompleteResumeException if a required section is missing or malformed */
    ParsedResume parse(String candidateId, Resume resume);
}
