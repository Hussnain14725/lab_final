package edu.scd.eventreg.session;

/** A conference session with a fixed capacity. (TDD stub) */
public class Session {

    private final String id;
    private final String title;
    private final int capacity;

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
        return SeatReservation.RESERVED; // stub: always says yes
    }

    public int registeredCount() {
        return 0; // stub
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
