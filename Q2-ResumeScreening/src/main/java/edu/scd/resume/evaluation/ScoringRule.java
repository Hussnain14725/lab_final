package edu.scd.resume.evaluation;

import edu.scd.resume.model.JobRequirements;
import edu.scd.resume.model.ParsedResume;

/** One independent scoring criterion (Strategy). Replaces the duplicated scoring blocks. */
public interface ScoringRule {

    /** @return points in the range 0..{@link #maxPoints()} */
    int score(ParsedResume resume, JobRequirements job);

    int maxPoints();
}
