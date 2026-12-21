package edu.scd.resume.model;

import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/** What the job needs and the score a candidate must reach to be shortlisted. */
public record JobRequirements(Set<String> requiredSkills, int shortlistThreshold) {

    public JobRequirements {
        if (requiredSkills == null || requiredSkills.isEmpty()) {
            throw new IllegalArgumentException("At least one required skill is needed");
        }
        if (shortlistThreshold < 0 || shortlistThreshold > 100) {
            throw new IllegalArgumentException("Threshold must be within 0..100");
        }
        requiredSkills = requiredSkills.stream()
                .map(s -> s.trim().toLowerCase(Locale.ROOT))
                .collect(Collectors.toUnmodifiableSet());
    }
}
