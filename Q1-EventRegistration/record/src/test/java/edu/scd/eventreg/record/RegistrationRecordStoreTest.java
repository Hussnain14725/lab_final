package edu.scd.eventreg.record;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegistrationRecordStoreTest {

    private static RegistrationRecord rec(String participant, String session) {
        return new RegistrationRecord(participant, session, Instant.EPOCH, "test");
    }

    @Test
    void countsRecordsPerSession() {
        RegistrationRecordStore store = new RegistrationRecordStore();
        store.add(rec("P1", "AI"));
        store.add(rec("P2", "AI"));
        store.add(rec("P1", "SEC"));

        assertEquals(3, store.size());
        assertEquals(2, store.countForSession("AI"));
        assertEquals(0, store.countForSession("NONE"));
        assertEquals(Map.of("AI", 2L, "SEC", 1L), store.countsBySession());
    }

    @Test
    void allReturnsAnUnmodifiableSnapshot() {
        RegistrationRecordStore store = new RegistrationRecordStore();
        store.add(rec("P1", "AI"));
        List<RegistrationRecord> snapshot = store.all();
        RegistrationRecord extra = rec("P2", "AI");

        assertThrows(UnsupportedOperationException.class, () -> snapshot.add(extra));
        store.add(extra);
        assertEquals(1, snapshot.size());
    }

    @Test
    void concurrentAddsAreNotLost() throws InterruptedException {
        RegistrationRecordStore store = new RegistrationRecordStore();
        ExecutorService pool = Executors.newFixedThreadPool(8);
        IntStream.range(0, 1000).forEach(i -> pool.execute(() -> store.add(rec("P" + i, "AI"))));
        pool.shutdown();
        assertTrue(pool.awaitTermination(5, TimeUnit.SECONDS));
        assertEquals(1000, store.size());
    }
}
