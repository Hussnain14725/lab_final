package edu.scd.eventreg.record;

import java.time.Instant;

/** Immutable proof that a participant was registered for a session. */
public record RegistrationRecord(String participantId, String sessionId, Instant registeredAt, String processedBy) {
}
