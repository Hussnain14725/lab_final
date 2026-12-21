package edu.scd.resume.service;

import edu.scd.resume.audit.AuditTrail;
import edu.scd.resume.evaluation.KeywordAiEvaluator;
import edu.scd.resume.evaluation.RuleBasedScorer;
import edu.scd.resume.parser.SectionResumeParser;
import edu.scd.resume.validation.CandidateValidator;
import edu.scd.resume.validation.ResumeValidator;

/** Wires the default production components (composition root). */
public final class ScreeningServiceFactory {

    private ScreeningServiceFactory() {
    }

    public static ResumeScreeningService createDefault(AuditTrail audit) {
        return new ResumeScreeningService(new CandidateValidator(), new ResumeValidator(),
                new SectionResumeParser(), RuleBasedScorer.withDefaultRules(), new KeywordAiEvaluator(), audit);
    }
}
