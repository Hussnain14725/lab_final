package edu.scd.resume.evaluation;

import edu.scd.resume.model.JobRequirements;
import edu.scd.resume.model.ParsedResume;
import edu.scd.resume.model.Qualification;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ScoringRulesTest {

    private static final JobRequirements JOB = new JobRequirements(Set.of("Java", "SQL", "Spring", "Docker"), 60);

    private static ParsedResume resume(Set<String> skills, int years, Qualification q) {
        return new ParsedResume(skills, years, q);
    }

    @ParameterizedTest(name = "BVA {0} years -> {1} points")
    @CsvSource({"0,0", "1,10", "2,10", "3,20", "5,20", "6,30", "40,30"})
    void experienceBoundaries(int years, int expected) {
        assertEquals(expected, new ExperienceRule().score(resume(Set.of("java"), years, Qualification.NONE), JOB));
    }

    @Test
    void negativeExperienceCannotExist() {
        Set<String> skills = Set.of("java");
        assertThrows(IllegalArgumentException.class, () -> resume(skills, -1, Qualification.NONE));
    }

    @ParameterizedTest
    @EnumSource(Qualification.class)
    void qualificationPointsComeFromEnum(Qualification q) {
        assertEquals(q.points(), new QualificationRule().score(resume(Set.of("java"), 0, q), JOB));
    }

    @ParameterizedTest(name = "matched {0}/4 skills -> {1} points")
    @CsvSource({
            "'', 0",
            "'java', 10",
            "'java,sql', 20",
            "'java,sql,spring', 30",
            "'java,sql,spring,docker', 40"})
    void skillMatchIsProportional(String skills, int expected) {
        Set<String> set = skills.isEmpty() ? Set.of() : Set.of(skills.split(","));
        assertEquals(expected, new SkillMatchRule().score(resume(set, 0, Qualification.NONE), JOB));
    }

    @Test
    void scorerNormalisesToHundred() {
        RuleBasedScorer scorer = RuleBasedScorer.withDefaultRules();
        assertEquals(100, scorer.score(resume(Set.of("java", "sql", "spring", "docker"), 6, Qualification.PHD), JOB));
        assertEquals(0, scorer.score(resume(Set.of("cobol"), 0, Qualification.NONE), JOB));
    }

    @Test
    void keywordAiEvaluatorStaysWithinZeroAndOne() {
        double score = new KeywordAiEvaluator()
                .evaluate("C1", resume(Set.of("java", "sql", "spring", "docker"), 3, Qualification.BS), JOB);
        assertEquals(0.88, score, 1e-9);
    }
}
