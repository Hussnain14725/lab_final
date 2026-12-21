package edu.scd.medical.upload;

/** The uploaded file cannot be accepted. */
public class ReportUploadException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ReportUploadException(String message) {
        super(message);
    }
}
