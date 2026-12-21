package edu.scd.resume.model;

public enum ScreeningDecision {
    SHORTLISTED,
    REJECTED,
    /** AI evaluation failed; a recruiter must look at this application. */
    MANUAL_REVIEW,
    /** The application itself was invalid (bad data, bad file...). */
    INVALID
}
