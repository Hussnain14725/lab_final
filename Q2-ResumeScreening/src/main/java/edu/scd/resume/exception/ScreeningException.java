package edu.scd.resume.exception;

/** Base type for every expected failure while screening an application. */
public abstract class ScreeningException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String candidateId;

    protected ScreeningException(String candidateId, String message) {
        super(message);
        this.candidateId = candidateId;
    }

    protected ScreeningException(String candidateId, String message, Throwable cause) {
        super(message, cause);
        this.candidateId = candidateId;
    }

    public String getCandidateId() {
        return candidateId;
    }
}
