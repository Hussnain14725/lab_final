package edu.scd.resume.evaluation;

import edu.scd.resume.model.JobRequirements;
import edu.scd.resume.model.ParsedResume;

/** 0 years: 0 pts | 1-2: 10 | 3-5: 20 | 6+: 30. */
public class ExperienceRule implements ScoringRule {

    @Override
    public int score(ParsedResume resume, JobRequirements job) {
        int years = resume.yearsOfExperience();
        if (years >= 6) {
            return 30;
        }
        if (years >= 3) {
            return 20;
        }
        return years >= 1 ? 10 : 0;
    }

    @Override
    public int maxPoints() {
        return 30;
    }
}
