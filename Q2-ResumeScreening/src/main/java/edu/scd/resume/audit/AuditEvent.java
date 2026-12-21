package edu.scd.resume.audit;

import java.time.Instant;

/** One line of the screening audit trail. */
public record AuditEvent(Instant timestamp, String candidateId, String action, String detail) {

    @Override
    public String toString() {
        return timestamp + " | " + candidateId + " | " + action + " | " + detail;
    }
}
