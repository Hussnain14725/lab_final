package edu.scd.eventreg.record;

import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.stream.Collectors;

/** Thread-safe, append-only log of confirmed registrations. */
public class RegistrationRecordStore {

    private final Queue<RegistrationRecord> records = new ConcurrentLinkedQueue<>();

    public void add(RegistrationRecord rec) {
        records.add(rec);
    }

    public List<RegistrationRecord> all() {
        return List.copyOf(records);
    }

    public long countForSession(String sessionId) {
        return records.stream().filter(r -> r.sessionId().equals(sessionId)).count();
    }

    public Map<String, Long> countsBySession() {
        return records.stream().collect(Collectors.groupingBy(RegistrationRecord::sessionId, Collectors.counting()));
    }

    public int size() {
        return records.size();
    }
}
