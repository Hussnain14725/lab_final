package edu.scd.resume.model;

import java.util.Locale;

/** Replaces magic strings ("PhD", "MS"...) and the if/else score ladder. */
public enum Qualification {
    NONE(0),
    BS(10),
    MS(20),
    PHD(30);

    private final int points;

    Qualification(int points) {
        this.points = points;
    }

    public int points() {
        return points;
    }

    public static Qualification parse(String text) {
        if (text == null || text.isBlank()) {
            return NONE;
        }
        String normalized = text.trim().toUpperCase(Locale.ROOT).replace(".", "");
        for (Qualification q : values()) {
            if (q.name().equals(normalized)) {
                return q;
            }
        }
        return NONE;
    }
}
