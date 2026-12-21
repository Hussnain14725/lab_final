package edu.scd.eventreg.participant;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** Thread-safe store of participants who may register for sessions. */
public class ParticipantRegistry {

    private final Map<String, Participant> participants = new ConcurrentHashMap<>();

    /** @return true if added, false if a participant with the same id already exists */
    public boolean add(Participant participant) {
        return participants.putIfAbsent(participant.id(), participant) == null;
    }

    public Optional<Participant> find(String participantId) {
        return Optional.ofNullable(participants.get(participantId));
    }

    public int count() {
        return participants.size();
    }
}
