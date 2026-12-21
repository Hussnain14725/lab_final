package edu.scd.resume.evaluation;

import edu.scd.resume.model.JobRequirements;
import edu.scd.resume.model.ParsedResume;

import java.util.List;

/** Combines all rules into a 0..100 score. */
public class RuleBasedScorer {

    private final List<ScoringRule> rules;
    private final int maxTotal;

    public RuleBasedScorer(List<ScoringRule> rules) {
        this.rules = List.copyOf(rules);
        this.maxTotal = this.rules.stream().mapToInt(ScoringRule::maxPoints).sum();
        if (maxTotal <= 0) {
            throw new IllegalArgumentException("Rules must allow a positive maximum score");
        }
    }

    public static RuleBasedScorer withDefaultRules() {
        return new RuleBasedScorer(List.of(new SkillMatchRule(), new ExperienceRule(), new QualificationRule()));
    }

    /** @return normalised score 0..100 */
    public int score(ParsedResume resume, JobRequirements job) {
        int raw = rules.stream().mapToInt(r -> r.score(resume, job)).sum();
        int normalized = Math.round(100f * raw / maxTotal);
        assert normalized >= 0 && normalized <= 100 : "rule score out of range: " + normalized;
        return normalized;
    }
}
