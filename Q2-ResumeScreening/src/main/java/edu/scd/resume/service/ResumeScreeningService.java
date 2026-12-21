package edu.scd.resume.service;

import edu.scd.resume.audit.AuditTrail;
import edu.scd.resume.evaluation.AiEvaluator;
import edu.scd.resume.evaluation.RuleBasedScorer;
import edu.scd.resume.exception.ScreeningException;
import edu.scd.resume.model.Application;
import edu.scd.resume.model.Candidate;
import edu.scd.resume.model.JobRequirements;
import edu.scd.resume.model.ParsedResume;
import edu.scd.resume.model.ScreeningDecision;
import edu.scd.resume.model.ScreeningResult;
import edu.scd.resume.parser.ResumeParser;
import edu.scd.resume.validation.CandidateValidator;
import edu.scd.resume.validation.ResumeValidator;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Orchestrates screening. All collaborators are injected (low coupling, easy to test).
 * <ul>
 *   <li>{@link #screen}: <b>fail-fast</b>. Invalid input throws at once, before the
 *       parser or the AI model is called.</li>
 *   <li>{@link #screenAll}: <b>fail-safe</b>. One bad application is recorded as INVALID
 *       and the rest of the batch continues.</li>
 *   <li>AI failure: <b>graceful degradation</b>. The application goes to MANUAL_REVIEW
 *       instead of being silently scored 0 (the legacy behaviour).</li>
 * </ul>
 */
public class ResumeScreeningService {

    static final double RULE_WEIGHT = 0.8;
    static final int AI_WEIGHT = 20;

    private static final Logger LOG = Logger.getLogger(ResumeScreeningService.class.getName());

    private final CandidateValidator candidateValidator;
    private final ResumeValidator resumeValidator;
    private final ResumeParser parser;
    private final RuleBasedScorer scorer;
    private final AiEvaluator aiEvaluator;
    private final AuditTrail audit;

    @SuppressWarnings("java:S107") // constructor injection of the six collaborators is intentional
    public ResumeScreeningService(CandidateValidator candidateValidator, ResumeValidator resumeValidator,
                                  ResumeParser parser, RuleBasedScorer scorer, AiEvaluator aiEvaluator,
                                  AuditTrail audit) {
        this.candidateValidator = Objects.requireNonNull(candidateValidator);
        this.resumeValidator = Objects.requireNonNull(resumeValidator);
        this.parser = Objects.requireNonNull(parser);
        this.scorer = Objects.requireNonNull(scorer);
        this.aiEvaluator = Objects.requireNonNull(aiEvaluator);
        this.audit = Objects.requireNonNull(audit);
    }

    /** Screens one application; throws a {@link ScreeningException} for invalid input (fail-fast). */
    public ScreeningResult screen(Application application, JobRequirements job) {
        Objects.requireNonNull(application, "application");
        Objects.requireNonNull(job, "job");
        Candidate candidate = application.candidate();
        String id = candidate == null ? null : candidate.getId();
        audit.record(id, "RECEIVED", application.resume() == null ? "no resume" : application.resume().fileName());
        try {
            candidateValidator.validate(candidate);
            resumeValidator.validate(id, application.resume());
            ParsedResume parsed = parser.parse(id, application.resume());
            audit.record(id, "PARSED", parsed.skills().size() + " skills, "
                    + parsed.yearsOfExperience() + " yrs, " + parsed.qualification());
            return evaluate(id, parsed, job);
        } catch (ScreeningException e) {
            audit.record(id, "REJECTED_INVALID", e.getClass().getSimpleName() + ": " + e.getMessage());
            throw e;
        }
    }

    /** Screens a batch; invalid applications do not stop the batch (fail-safe). */
    public List<ScreeningResult> screenAll(List<Application> applications, JobRequirements job) {
        List<ScreeningResult> results = new ArrayList<>(applications.size());
        for (Application application : applications) {
            try {
                results.add(screen(application, job));
            } catch (ScreeningException e) {
                if (LOG.isLoggable(Level.WARNING)) {
                    LOG.log(Level.WARNING, "Skipping invalid application {0}: {1}",
                            new Object[]{e.getCandidateId(), e.getMessage()});
                }
                results.add(new ScreeningResult(e.getCandidateId(), ScreeningDecision.INVALID, 0, e.getMessage()));
            }
        }
        return results;
    }

    private ScreeningResult evaluate(String id, ParsedResume parsed, JobRequirements job) {
        int ruleScore = scorer.score(parsed, job);
        double aiScore;
        try {
            aiScore = aiEvaluator.evaluate(id, parsed, job);
        } catch (RuntimeException e) { // AiEvaluationException or any unexpected model error
            LOG.log(Level.WARNING, e, () -> "AI evaluation failed for " + id);
            audit.record(id, "AI_FAILED", e.getMessage());
            return decide(id, ScreeningDecision.MANUAL_REVIEW, ruleScore, "AI evaluation failed: " + e.getMessage());
        }
        if (Double.isNaN(aiScore) || aiScore < 0.0 || aiScore > 1.0) {
            audit.record(id, "AI_FAILED", "AI score out of range: " + aiScore);
            return decide(id, ScreeningDecision.MANUAL_REVIEW, ruleScore, "AI returned invalid score " + aiScore);
        }
        int finalScore = combine(ruleScore, aiScore);
        ScreeningDecision decision = finalScore >= job.shortlistThreshold()
                ? ScreeningDecision.SHORTLISTED : ScreeningDecision.REJECTED;
        return decide(id, decision, finalScore,
                "rules=" + ruleScore + ", ai=" + String.format(Locale.ROOT, "%.2f", aiScore));
    }

    static int combine(int ruleScore, double aiScore) {
        int score = (int) Math.round(ruleScore * RULE_WEIGHT + aiScore * AI_WEIGHT);
        assert score >= 0 && score <= 100 : "final score out of range: " + score;
        return score;
    }

    private ScreeningResult decide(String id, ScreeningDecision decision, int score, String reason) {
        audit.record(id, decision.name(), "score=" + score + " (" + reason + ")");
        return new ScreeningResult(id, decision, score, reason);
    }
}
