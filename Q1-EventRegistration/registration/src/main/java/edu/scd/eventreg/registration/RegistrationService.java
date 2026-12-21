package edu.scd.eventreg.registration;

import edu.scd.eventreg.participant.ParticipantRegistry;
import edu.scd.eventreg.record.RegistrationRecord;
import edu.scd.eventreg.record.RegistrationRecordStore;
import edu.scd.eventreg.session.Session;
import edu.scd.eventreg.session.SessionManager;

import java.time.Clock;
import java.util.Optional;

/**
 * Coordinates one registration: validates the participant and the session,
 * reserves a seat and writes a registration record. Thread-safe because every
 * collaborator it uses is thread-safe.
 */
public class RegistrationService {

    private final ParticipantRegistry participants;
    private final SessionManager sessions;
    private final RegistrationRecordStore records;
    private final Clock clock;

    public RegistrationService(ParticipantRegistry participants, SessionManager sessions,
                               RegistrationRecordStore records) {
        this(participants, sessions, records, Clock.systemUTC());
    }

    public RegistrationService(ParticipantRegistry participants, SessionManager sessions,
                               RegistrationRecordStore records, Clock clock) {
        this.participants = participants;
        this.sessions = sessions;
        this.records = records;
        this.clock = clock;
    }

    public RegistrationResult register(RegistrationRequest request) {
        if (participants.find(request.participantId()).isEmpty()) {
            return result(request, RegistrationStatus.UNKNOWN_PARTICIPANT);
        }
        Optional<Session> session = sessions.find(request.sessionId());
        if (session.isEmpty()) {
            return result(request, RegistrationStatus.UNKNOWN_SESSION);
        }
        return switch (session.get().reserve(request.participantId())) {
            case RESERVED -> confirm(request);
            case ALREADY_REGISTERED -> result(request, RegistrationStatus.DUPLICATE);
            case SESSION_FULL -> result(request, RegistrationStatus.SESSION_FULL);
        };
    }

    private RegistrationResult confirm(RegistrationRequest request) {
        records.add(new RegistrationRecord(request.participantId(), request.sessionId(),
                clock.instant(), currentThread()));
        return result(request, RegistrationStatus.CONFIRMED);
    }

    private static RegistrationResult result(RegistrationRequest request, RegistrationStatus status) {
        return new RegistrationResult(request, status, currentThread());
    }

    private static String currentThread() {
        return Thread.currentThread().getName();
    }
}
