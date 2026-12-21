package edu.scd.resume.model;

/** A job application = candidate + resume. */
public record Application(Candidate candidate, Resume resume) {
}
