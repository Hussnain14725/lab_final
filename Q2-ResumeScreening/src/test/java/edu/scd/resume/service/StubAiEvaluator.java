package edu.scd.resume.service;

import edu.scd.resume.evaluation.AiEvaluator;
import edu.scd.resume.model.JobRequirements;
import edu.scd.resume.model.ParsedResume;

/**
 * Hand-written STUB: returns a canned answer and has no behaviour to verify.
 * Used where we only need the AI to "answer something fixed".
 */
class StubAiEvaluator implements AiEvaluator {

    private final double cannedScore;

    StubAiEvaluator(double cannedScore) {
        this.cannedScore = cannedScore;
    }

    @Override
    public double evaluate(String candidateId, ParsedResume resume, JobRequirements job) {
        return cannedScore;
    }
}
