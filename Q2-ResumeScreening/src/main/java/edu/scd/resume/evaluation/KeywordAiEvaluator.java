package edu.scd.resume.evaluation;

import edu.scd.resume.exception.AiEvaluationException;
import edu.scd.resume.model.JobRequirements;
import edu.scd.resume.model.ParsedResume;

/**
 * Deterministic stand-in for the AI model: a relevance score that rewards coverage of
 * the required skills and breadth of skills. A real implementation would call an ML service.
 */
public class KeywordAiEvaluator implements AiEvaluator {

    @Override
    public double evaluate(String candidateId, ParsedResume resume, JobRequirements job) {
        if (resume.skills().isEmpty()) {
            throw new AiEvaluationException(candidateId, "AI model received no skills to evaluate");
        }
        long matched = job.requiredSkills().stream().filter(resume.skills()::contains).count();
        double coverage = (double) matched / job.requiredSkills().size();
        double breadth = Math.min(1.0, resume.skills().size() / 10.0);
        return 0.8 * coverage + 0.2 * breadth;
    }
}
