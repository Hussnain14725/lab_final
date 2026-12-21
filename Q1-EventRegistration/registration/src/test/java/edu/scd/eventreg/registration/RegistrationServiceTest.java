package edu.scd.eventreg.registration;

import edu.scd.eventreg.participant.Participant;
import edu.scd.eventreg.participant.ParticipantRegistry;
import edu.scd.eventreg.record.RegistrationRecord;
import edu.scd.eventreg.record.RegistrationRecordStore;
import edu.scd.eventreg.session.SessionManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegistrationServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-21T09:00:00Z");

    private RegistrationRecordStore records;
    private RegistrationService service;

    @BeforeEach
    void setUp() {
        ParticipantRegistry participants = new ParticipantRegistry();
        SessionManager sessions = new SessionManager();
        records = new RegistrationRecordStore();
        service = new RegistrationService(participants, sessions, records, Clock.fixed(NOW, ZoneOffset.UTC));

        sessions.createSession("AI", "AI Keynote", 2);
        for (String id : new String[]{"P1", "P2", "P3"}) {
            participants.add(new Participant(id, "Name " + id, id.toLowerCase() + "@uni.edu"));
        }
    }

    @Test
    void validRegistrationIsConfirmedAndRecorded() {
        RegistrationResult result = service.register(new RegistrationRequest("P1", "AI"));

        assertTrue(result.isConfirmed());
        assertEquals(1, records.size());
        RegistrationRecord rec = records.all().get(0);
        assertEquals("P1", rec.participantId());
        assertEquals("AI", rec.sessionId());
        assertEquals(NOW, rec.registeredAt());
    }

    @Test
    void duplicateRegistrationIsRejectedAndNotRecordedTwice() {
        service.register(new RegistrationRequest("P1", "AI"));

        RegistrationResult second = service.register(new RegistrationRequest("P1", "AI"));

        assertEquals(RegistrationStatus.DUPLICATE, second.status());
        assertEquals(1, records.size());
    }

    @Test
    void registrationBeyondCapacityIsRejected() {
        service.register(new RegistrationRequest("P1", "AI"));
        service.register(new RegistrationRequest("P2", "AI"));

        RegistrationResult third = service.register(new RegistrationRequest("P3", "AI"));

        assertEquals(RegistrationStatus.SESSION_FULL, third.status());
        assertEquals(2, records.countForSession("AI"));
    }

    @Test
    void unknownParticipantIsRejected() {
        assertEquals(RegistrationStatus.UNKNOWN_PARTICIPANT,
                service.register(new RegistrationRequest("GHOST", "AI")).status());
        assertEquals(0, records.size());
    }

    @Test
    void unknownSessionIsRejected() {
        assertEquals(RegistrationStatus.UNKNOWN_SESSION,
                service.register(new RegistrationRequest("P1", "NOPE")).status());
    }
}
