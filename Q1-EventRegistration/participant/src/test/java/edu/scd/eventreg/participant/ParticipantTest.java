package edu.scd.eventreg.participant;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ParticipantTest {

    @Test
    void acceptsValidParticipant() {
        assertDoesNotThrow(() -> new Participant("P1", "Ali", "ali@uni.edu"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "ali", "ali@", "@uni.edu", "ali@uni"})
    void rejectsInvalidEmail(String email) {
        assertThrows(IllegalArgumentException.class, () -> new Participant("P1", "Ali", email));
    }

    @Test
    void rejectsBlankId() {
        assertThrows(IllegalArgumentException.class, () -> new Participant(" ", "Ali", "ali@uni.edu"));
    }

    @Test
    void registryRejectsDuplicateId() {
        ParticipantRegistry registry = new ParticipantRegistry();
        assertTrue(registry.add(new Participant("P1", "Ali", "ali@uni.edu")));
        assertFalse(registry.add(new Participant("P1", "Other", "o@uni.edu")));
    }
}
