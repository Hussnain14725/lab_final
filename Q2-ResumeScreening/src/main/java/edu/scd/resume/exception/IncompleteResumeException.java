package edu.scd.resume.exception;

/** Resume is empty or misses a required section. */
public class IncompleteResumeException extends ScreeningException {

    private static final long serialVersionUID = 1L;

    public IncompleteResumeException(String candidateId, String message) {
        super(candidateId, message);
    }

    public IncompleteResumeException(String candidateId, String message, Throwable cause) {
        super(candidateId, message, cause);
    }
}
