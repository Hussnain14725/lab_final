package edu.scd.eventreg.app;

import edu.scd.eventreg.participant.Participant;
import edu.scd.eventreg.participant.ParticipantRegistry;
import edu.scd.eventreg.processing.NamedThreadFactory;
import edu.scd.eventreg.processing.RegistrationProcessor;
import edu.scd.eventreg.record.RegistrationRecordStore;
import edu.scd.eventreg.registration.RegistrationRequest;
import edu.scd.eventreg.registration.RegistrationResult;
import edu.scd.eventreg.registration.RegistrationService;
import edu.scd.eventreg.registration.RegistrationStatus;
import edu.scd.eventreg.session.Session;
import edu.scd.eventreg.session.SessionManager;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Demo: 40 participants hit "register" at the same moment. Producer threads submit
 * requests asynchronously; consumer threads process them; capacities are never exceeded.
 */
public final class EventRegistrationApp {

    private static final int PARTICIPANTS = 40;
    private static final int PRODUCER_THREADS = 6;
    private static final int CONSUMER_THREADS = 4;

    private EventRegistrationApp() {
    }

    public static void main(String[] args) {
        ParticipantRegistry participants = new ParticipantRegistry();
        SessionManager sessions = new SessionManager();
        RegistrationRecordStore records = new RegistrationRecordStore();
        RegistrationService service = new RegistrationService(participants, sessions, records);

        sessions.createSession("AI-101", "Keynote: AI in Software Engineering", 10);
        sessions.createSession("CLOUD-201", "Workshop: Cloud Native Java", 15);
        sessions.createSession("SEC-301", "Lab: Secure Coding", 5);

        for (int i = 1; i <= PARTICIPANTS; i++) {
            participants.add(new Participant("P" + i, "Participant " + i, "p" + i + "@uni.edu"));
        }

        List<RegistrationRequest> requests = buildRequests();
        System.out.printf("Submitting %d registration requests with %d producers and %d consumers...%n%n",
                requests.size(), PRODUCER_THREADS, CONSUMER_THREADS);

        ExecutorService producers = Executors.newFixedThreadPool(PRODUCER_THREADS, new NamedThreadFactory("producer"));
        long start = System.nanoTime();
        try (RegistrationProcessor processor = new RegistrationProcessor(service, CONSUMER_THREADS, 16)) {
            List<CompletableFuture<RegistrationResult>> futures = requests.stream()
                    .map(req -> CompletableFuture
                            .supplyAsync(() -> req, producers)          // producer thread picks the request
                            .thenCompose(processor::submit)             // ...and enqueues it
                            .thenApply(EventRegistrationApp::log))      // runs when a consumer completes it
                    .toList();
            CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new)).join();
            printSummary(futures.stream().map(CompletableFuture::join).toList(), sessions, records);
        } finally {
            producers.shutdown();
        }
        System.out.printf("%nTotal time: %d ms%n", (System.nanoTime() - start) / 1_000_000);
    }

    /** Every participant asks for two sessions; some also double-click (duplicate request). */
    private static List<RegistrationRequest> buildRequests() {
        String[] ids = {"AI-101", "CLOUD-201", "SEC-301"};
        List<RegistrationRequest> requests = new ArrayList<>();
        for (int i = 1; i <= PARTICIPANTS; i++) {
            String pid = "P" + i;
            requests.add(new RegistrationRequest(pid, ids[i % 3]));
            requests.add(new RegistrationRequest(pid, ids[(i + 1) % 3]));
            if (i % 7 == 0) {
                requests.add(new RegistrationRequest(pid, ids[i % 3]));
            }
        }
        requests.add(new RegistrationRequest("P999", "AI-101"));
        requests.add(new RegistrationRequest("P1", "NOPE-404"));
        return requests;
    }

    private static RegistrationResult log(RegistrationResult r) {
        System.out.printf("[%-10s] %-5s -> %-9s : %s%n",
                r.processedBy(), r.request().participantId(), r.request().sessionId(), r.status());
        return r;
    }

    private static void printSummary(List<RegistrationResult> results, SessionManager sessions,
                                     RegistrationRecordStore records) {
        Map<RegistrationStatus, Integer> byStatus = new EnumMap<>(RegistrationStatus.class);
        results.forEach(r -> byStatus.merge(r.status(), 1, Integer::sum));

        System.out.println("\n================ REGISTRATION SUMMARY ================");
        byStatus.forEach((status, count) -> System.out.printf("%-20s %d%n", status, count));
        System.out.println("------------------------------------------------------");
        for (Session s : sessions.all()) {
            System.out.printf("%-10s %-38s %2d/%2d seats  (records: %d)%n", s.getId(), s.getTitle(),
                    s.registeredCount(), s.getCapacity(), records.countForSession(s.getId()));
        }
        System.out.println("Total registration records: " + records.size());
    }
}
