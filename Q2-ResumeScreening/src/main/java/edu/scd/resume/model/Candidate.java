package edu.scd.resume.model;

import java.util.Objects;

/** Immutable candidate. Fields are private and final (encapsulation, no public arrays). */
public final class Candidate {

    private final String id;
    private final String fullName;
    private final String email;
    private final String phone;

    public Candidate(String id, String fullName, String email, String phone) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
    }

    public String getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    /** Leaves out personal data so the object can be logged safely. */
    @Override
    public String toString() {
        return "Candidate[id=" + id + ", name=" + fullName + "]";
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Candidate other && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
