package edu.scd.resume.exception;

/** Candidate information is missing or invalid. */
public class InvalidCandidateException extends ScreeningException {

    private static final long serialVersionUID = 1L;

    public InvalidCandidateException(String candidateId, String message) {
        super(candidateId, message);
    }
}
