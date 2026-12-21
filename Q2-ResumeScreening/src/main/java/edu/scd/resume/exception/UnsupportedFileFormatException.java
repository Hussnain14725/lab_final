package edu.scd.resume.exception;

/** Resume file type is not supported. */
public class UnsupportedFileFormatException extends ScreeningException {

    private static final long serialVersionUID = 1L;

    public UnsupportedFileFormatException(String candidateId, String message) {
        super(candidateId, message);
    }
}
