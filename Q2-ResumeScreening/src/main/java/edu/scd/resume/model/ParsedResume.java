package edu.scd.resume.model;

import java.util.Set;

/** Structured data extracted from a resume. */
public record ParsedResume(Set<String> skills, int yearsOfExperience, Qualification qualification) {

    public ParsedResume {
        skills = Set.copyOf(skills);
        if (yearsOfExperience < 0) {
            throw new IllegalArgumentException("yearsOfExperience must be >= 0");
        }
    }
}
