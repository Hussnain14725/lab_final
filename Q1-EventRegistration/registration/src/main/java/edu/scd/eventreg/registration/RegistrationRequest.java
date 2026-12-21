package edu.scd.eventreg.registration;

/** A participant's request to join a session. */
public record RegistrationRequest(String participantId, String sessionId) {
}
