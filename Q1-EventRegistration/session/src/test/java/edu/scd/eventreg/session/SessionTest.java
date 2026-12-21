package edu.scd.eventreg.session;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Written first (TDD, see docs/TDD.md) to drive the session-capacity feature. */
class SessionTest {

    @Test
    @DisplayName("reserves a seat while capacity is available")
    void reservesSeatWhenAvailable() {
        Session session = new Session("S1", "Java", 2);

        assertEquals(SeatReservation.RESERVED, session.reserve("P1"));
        assertEquals(1, session.registeredCount());
        assertEquals(1, session.remainingSeats());
    }

    @Test
    @DisplayName("rejects the same participant twice")
    void rejectsDuplicate() {
        Session session = new Session("S1", "Java", 2);
        session.reserve("P1");

        assertEquals(SeatReservation.ALREADY_REGISTERED, session.reserve("P1"));
        assertEquals(1, session.registeredCount());
    }

    @Test
    @DisplayName("rejects registration once capacity is reached (boundary: capacity, capacity+1)")
    void rejectsWhenFull() {
        Session session = new Session("S1", "Java", 2);

        assertEquals(SeatReservation.RESERVED, session.reserve("P1"));
        assertEquals(SeatReservation.RESERVED, session.reserve("P2"));      // exactly at capacity
        assertEquals(SeatReservation.SESSION_FULL, session.reserve("P3"));  // capacity + 1
        assertEquals(0, session.remainingSeats());
    }

    @Test
    void capacityMustBePositive() {
        assertThrows(IllegalArgumentException.class, () -> new Session("S1", "Java", 0));
        assertThrows(IllegalArgumentException.class, () -> new Session("S1", "Java", -1));
    }

    @Test
    @DisplayName("200 concurrent reservations never exceed capacity 25")
    void concurrentReservationsNeverExceedCapacity() throws Exception {
        Session session = new Session("S1", "Java", 25);
        ExecutorService pool = Executors.newFixedThreadPool(16);
        CountDownLatch startGate = new CountDownLatch(1);
        try {
            List<Future<SeatReservation>> results = IntStream.range(0, 200)
                    .mapToObj(i -> pool.submit(() -> {
                        startGate.await();
                        return session.reserve("P" + i);
                    }))
                    .toList();
            startGate.countDown();

            long reserved = 0;
            for (Future<SeatReservation> f : results) {
                if (f.get() == SeatReservation.RESERVED) {
                    reserved++;
                }
            }
            assertEquals(25, reserved);
            assertEquals(25, session.registeredCount());
        } finally {
            pool.shutdownNow();
        }
    }
}
