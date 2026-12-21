package edu.scd.resume.evaluation;

import edu.scd.resume.model.JobRequirements;
import edu.scd.resume.model.ParsedResume;

/** Up to 40 points, proportional to the share of required skills the candidate has. */
public class SkillMatchRule implements ScoringRule {

    private static final int MAX = 40;

    @Override
    public int score(ParsedResume resume, JobRequirements job) {
        long matched = job.requiredSkills().stream().filter(resume.skills()::contains).count();
        return (int) Math.round(MAX * (double) matched / job.requiredSkills().size());
    }

    @Override
    public int maxPoints() {
        return MAX;
    }
}
