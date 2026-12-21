package edu.scd.eventreg.processing;

import edu.scd.eventreg.participant.Participant;
import edu.scd.eventreg.participant.ParticipantRegistry;
import edu.scd.eventreg.record.RegistrationRecordStore;
import edu.scd.eventreg.registration.RegistrationRequest;
import edu.scd.eventreg.registration.RegistrationResult;
import edu.scd.eventreg.registration.RegistrationService;
import edu.scd.eventreg.registration.RegistrationStatus;
import edu.scd.eventreg.session.SessionManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegistrationProcessorTest {

    private SessionManager sessions;
    private RegistrationRecordStore records;
    private RegistrationService service;

    @BeforeEach
    void setUp() {
        ParticipantRegistry participants = new ParticipantRegistry();
        sessions = new SessionManager();
        records = new RegistrationRecordStore();
        service = new RegistrationService(participants, sessions, records);
        sessions.createSession("AI", "AI Keynote", 25);
        IntStream.rangeClosed(1, 300).forEach(i ->
                participants.add(new Participant("P" + i, "N" + i, "p" + i + "@uni.edu")));
    }

    @Test
    @Timeout(value = 10, unit = TimeUnit.SECONDS)
    void concurrentRequestsNeverExceedCapacity() {
        List<RegistrationRequest> requests = IntStream.rangeClosed(1, 300)
                .mapToObj(i -> new RegistrationRequest("P" + i, "AI")).toList();

        List<RegistrationResult> results;
        try (RegistrationProcessor processor = new RegistrationProcessor(service, 8, 32)) {
            results = processor.submitAll(requests).join();
        }

        long confirmed = results.stream().filter(RegistrationResult::isConfirmed).count();
        long full = results.stream().filter(r -> r.status() == RegistrationStatus.SESSION_FULL).count();
        assertEquals(300, results.size());
        assertEquals(25, confirmed);
        assertEquals(275, full);
        assertEquals(25, records.countForSession("AI"));
        assertEquals(25, sessions.find("AI").orElseThrow().registeredCount());
    }

    @Test
    @Timeout(value = 10, unit = TimeUnit.SECONDS)
    void requestsAreProcessedOnConsumerThreads() {
        try (RegistrationProcessor processor = new RegistrationProcessor(service, 2, 4)) {
            RegistrationResult r = processor.submit(new RegistrationRequest("P1", "AI")).join();
            assertTrue(r.processedBy().startsWith("consumer-"));
        }
    }

    @Test
    @Timeout(value = 10, unit = TimeUnit.SECONDS)
    void concurrentDuplicatesAreConfirmedOnlyOnce() {
        List<RegistrationRequest> sameRequest = IntStream.range(0, 50)
                .mapToObj(i -> new RegistrationRequest("P1", "AI")).toList();
        try (RegistrationProcessor processor = new RegistrationProcessor(service, 8, 16)) {
            List<RegistrationResult> results = processor.submitAll(sameRequest).join();
            assertEquals(1, results.stream().filter(RegistrationResult::isConfirmed).count());
            assertEquals(49, results.stream().filter(r -> r.status() == RegistrationStatus.DUPLICATE).count());
        }
    }

    @Test
    void submitAfterCloseIsRejected() {
        RegistrationProcessor processor = new RegistrationProcessor(service, 1, 1);
        processor.close();
        RegistrationRequest request = new RegistrationRequest("P1", "AI");
        assertThrows(IllegalStateException.class, () -> processor.submit(request));
    }

    @Test
    void failedProcessingCompletesFutureExceptionally() {
        RegistrationService broken = new RegistrationService(null, sessions, records);
        try (RegistrationProcessor processor = new RegistrationProcessor(broken, 1, 1)) {
            CompletableFuture<RegistrationResult> f = processor.submit(new RegistrationRequest("P1", "AI"));
            assertThrows(Exception.class, f::join);
        }
    }
}
