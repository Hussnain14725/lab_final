package edu.scd.eventreg.participant;

import java.util.Objects;
import java.util.regex.Pattern;

/** Immutable conference participant. Validates its own data on creation. */
public record Participant(String id, String name, String email) {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    public Participant {
        requireText(id, "id");
        requireText(name, "name");
        Objects.requireNonNull(email, "email must not be null");
        if (!EMAIL.matcher(email).matches()) {
            throw new IllegalArgumentException("Invalid email: " + email);
        }
    }

    private static void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
    }
}
