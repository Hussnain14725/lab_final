package edu.scd.eventreg.registration;

/** Result of processing one {@link RegistrationRequest}. */
public record RegistrationResult(RegistrationRequest request, RegistrationStatus status, String processedBy) {

    public boolean isConfirmed() {
        return status == RegistrationStatus.CONFIRMED;
    }
}
