package edu.scd.eventreg.session;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * A conference session with a fixed capacity.
 * <p>
 * The duplicate check, the capacity check and the seat assignment happen inside one
 * {@link ReentrantLock}, so concurrent registrations can never exceed the capacity
 * or register the same participant twice (no check-then-act race).
 */
public class Session {

    private final String id;
    private final String title;
    private final int capacity;
    private final Set<String> attendees = new HashSet<>();
    private final Lock lock = new ReentrantLock(true);

    public Session(String id, String title, int capacity) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Session id must not be blank");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive but was " + capacity);
        }
        this.id = id;
        this.title = title;
        this.capacity = capacity;
    }

    public SeatReservation reserve(String participantId) {
        lock.lock();
        try {
            if (attendees.contains(participantId)) {
                return SeatReservation.ALREADY_REGISTERED;
            }
            if (attendees.size() >= capacity) {
                return SeatReservation.SESSION_FULL;
            }
            attendees.add(participantId);
            return SeatReservation.RESERVED;
        } finally {
            lock.unlock();
        }
    }

    public int registeredCount() {
        lock.lock();
        try {
            return attendees.size();
        } finally {
            lock.unlock();
        }
    }

    public int remainingSeats() {
        return capacity - registeredCount();
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public int getCapacity() {
        return capacity;
    }
}
