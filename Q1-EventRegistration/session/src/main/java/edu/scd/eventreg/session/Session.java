package edu.scd.eventreg.session;

import java.util.HashSet;
import java.util.Set;

/** A conference session with a fixed capacity. */
public class Session {

    private final String id;
    private final String title;
    private final int capacity;
    private final Set<String> attendees = new HashSet<>();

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

    public synchronized SeatReservation reserve(String participantId) {
        if (attendees.contains(participantId)) {
            return SeatReservation.ALREADY_REGISTERED;
        }
        if (attendees.size() >= capacity) {
            return SeatReservation.SESSION_FULL;
        }
        attendees.add(participantId);
        return SeatReservation.RESERVED;
    }

    public synchronized int registeredCount() {
        return attendees.size();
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
