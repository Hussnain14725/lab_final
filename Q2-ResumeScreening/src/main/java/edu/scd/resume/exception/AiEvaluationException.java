package edu.scd.resume.exception;

/** The AI evaluation component failed (timeout, model error, bad response...). */
public class AiEvaluationException extends ScreeningException {

    private static final long serialVersionUID = 1L;

    public AiEvaluationException(String candidateId, String message) {
        super(candidateId, message);
    }

    public AiEvaluationException(String candidateId, String message, Throwable cause) {
        super(candidateId, message, cause);
    }
}
