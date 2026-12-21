package edu.scd.resume.evaluation;

import edu.scd.resume.exception.AiEvaluationException;
import edu.scd.resume.model.JobRequirements;
import edu.scd.resume.model.ParsedResume;

/** Abstraction over the AI model so it can be replaced or mocked (was: new AIEngine() inside screen()). */
public interface AiEvaluator {

    /**
     * @return relevance of the candidate for the job in the range 0.0..1.0
     * @throws AiEvaluationException when the model cannot produce an answer
     */
    double evaluate(String candidateId, ParsedResume resume, JobRequirements job);
}
