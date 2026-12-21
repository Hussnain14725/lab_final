package edu.scd.resume.model;

/** Outcome for one application. */
public record ScreeningResult(String candidateId, ScreeningDecision decision, int score, String reason) {
}
