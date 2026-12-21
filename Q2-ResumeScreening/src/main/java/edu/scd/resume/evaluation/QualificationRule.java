package edu.scd.resume.evaluation;

import edu.scd.resume.model.JobRequirements;
import edu.scd.resume.model.ParsedResume;

/** Points come from the {@link edu.scd.resume.model.Qualification} enum (max 30). */
public class QualificationRule implements ScoringRule {

    @Override
    public int score(ParsedResume resume, JobRequirements job) {
        return resume.qualification().points();
    }

    @Override
    public int maxPoints() {
        return 30;
    }
}
