package edu.scd.resume.service;

import edu.scd.resume.audit.AuditEvent;
import edu.scd.resume.audit.InMemoryAuditTrail;
import edu.scd.resume.evaluation.AiEvaluator;
import edu.scd.resume.evaluation.RuleBasedScorer;
import edu.scd.resume.exception.AiEvaluationException;
import edu.scd.resume.exception.IncompleteResumeException;
import edu.scd.resume.exception.InvalidCandidateException;
import edu.scd.resume.exception.UnsupportedFileFormatException;
import edu.scd.resume.model.Application;
import edu.scd.resume.model.Candidate;
import edu.scd.resume.model.JobRequirements;
import edu.scd.resume.model.ParsedResume;
import edu.scd.resume.model.Qualification;
import edu.scd.resume.model.Resume;
import edu.scd.resume.model.ScreeningDecision;
import edu.scd.resume.model.ScreeningResult;
import edu.scd.resume.parser.ResumeParser;
import edu.scd.resume.validation.CandidateValidator;
import edu.scd.resume.validation.ResumeValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Unit tests of the service in isolation, using test doubles:
 * <ul>
 *   <li>MOCK  - {@code parser}, {@code aiEvaluator}, {@code scorer}: stubbed answers + verified interactions</li>
 *   <li>STUB  - {@link StubAiEvaluator}: hand-written fixed answer</li>
 *   <li>SPY   - {@code audit}: a real {@link InMemoryAuditTrail} whose calls we also verify</li>
 * </ul>
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ResumeScreeningServiceTest {

    private static final JobRequirements JOB = new JobRequirements(Set.of("java", "sql"), 60);
    private static final ParsedResume PARSED = new ParsedResume(Set.of("java", "sql"), 4, Qualification.MS);

    @Mock
    private ResumeParser parser;
    @Mock
    private AiEvaluator aiEvaluator;
    @Mock
    private RuleBasedScorer scorer;
    @Spy
    private InMemoryAuditTrail audit = new InMemoryAuditTrail();

    private ResumeScreeningService service;

    @BeforeEach
    void setUp() {
        service = new ResumeScreeningService(new CandidateValidator(), new ResumeValidator(),
                parser, scorer, aiEvaluator, audit);
        when(parser.parse(anyString(), any(Resume.class))).thenReturn(PARSED);
        when(scorer.score(any(), any())).thenReturn(80);
    }

    private static Application validApplication(String id) {
        return new Application(new Candidate(id, "Ali Raza", "ali@mail.com", "03001234567"),
                new Resume("ali.pdf", "Skills: Java, SQL\nExperience: 4\nEducation: MS"));
    }

    @Test
    @DisplayName("MOCK: parser and AI are called once, in order, with the right arguments")
    void callsParserThenAiEvaluator() {
        when(aiEvaluator.evaluate(anyString(), any(), any())).thenReturn(0.5);

        ScreeningResult result = service.screen(validApplication("C1"), JOB);

        InOrder order = inOrder(parser, aiEvaluator);
        order.verify(parser).parse(eq("C1"), any(Resume.class));
        order.verify(aiEvaluator).evaluate("C1", PARSED, JOB);
        assertEquals(ScreeningDecision.SHORTLISTED, result.decision());
        assertEquals(74, result.score()); // 80*0.8 + 0.5*20 = 74
    }

    @Test
    @DisplayName("Fail-fast: invalid candidate never reaches parser or AI")
    void invalidCandidateFailsFastWithoutCallingCollaborators() {
        Application bad = new Application(new Candidate("C2", "", "x", "1"), new Resume("a.pdf", "Skills: Java"));

        assertThrows(InvalidCandidateException.class, () -> service.screen(bad, JOB));

        verifyNoInteractions(parser, aiEvaluator);
    }

    @Test
    void unsupportedFormatFailsFastWithoutCallingParser() {
        Application exe = new Application(new Candidate("C3", "Sara", "s@mail.com", "03001234567"),
                new Resume("sara.exe", "MZ..."));

        assertThrows(UnsupportedFileFormatException.class, () -> service.screen(exe, JOB));

        verify(parser, never()).parse(anyString(), any());
    }

    @Test
    void incompleteResumeFromParserIsPropagatedAndAudited() {
        when(parser.parse(anyString(), any())).thenThrow(new IncompleteResumeException("C4", "missing skills"));

        assertThrows(IncompleteResumeException.class, () -> service.screen(validApplication("C4"), JOB));

        verify(aiEvaluator, never()).evaluate(anyString(), any(), any());
        verify(audit).record(eq("C4"), eq("REJECTED_INVALID"), anyString()); // SPY verification
    }

    @Test
    @DisplayName("AI failure: graceful degradation to MANUAL_REVIEW, not an exception")
    void aiFailureGoesToManualReview() {
        when(aiEvaluator.evaluate(anyString(), any(), any()))
                .thenThrow(new AiEvaluationException("C5", "model timeout"));

        ScreeningResult result = service.screen(validApplication("C5"), JOB);

        assertEquals(ScreeningDecision.MANUAL_REVIEW, result.decision());
        assertTrue(result.reason().contains("model timeout"));
        verify(audit).record("C5", "AI_FAILED", "model timeout");
    }

    @Test
    void unexpectedAiRuntimeErrorAlsoGoesToManualReview() {
        when(aiEvaluator.evaluate(anyString(), any(), any())).thenThrow(new IllegalStateException("boom"));

        assertEquals(ScreeningDecision.MANUAL_REVIEW, service.screen(validApplication("C6"), JOB).decision());
    }

    @ParameterizedTest(name = "AI returns {0} -> MANUAL_REVIEW")
    @ValueSource(doubles = {-0.01, 1.01, Double.NaN})
    void outOfRangeAiScoreGoesToManualReview(double aiScore) {
        when(aiEvaluator.evaluate(anyString(), any(), any())).thenReturn(aiScore);

        assertEquals(ScreeningDecision.MANUAL_REVIEW, service.screen(validApplication("C7"), JOB).decision());
    }

    @ParameterizedTest(name = "BVA rule={0}, ai=0 -> final {1} -> {2}")
    @CsvSource({"74, 59, REJECTED", "75, 60, SHORTLISTED", "77, 62, SHORTLISTED", "0, 0, REJECTED", "100, 80, SHORTLISTED"})
    void shortlistThresholdBoundary(int ruleScore, int expectedFinal, ScreeningDecision expected) {
        when(scorer.score(any(), any())).thenReturn(ruleScore);
        when(aiEvaluator.evaluate(anyString(), any(), any())).thenReturn(0.0);

        ScreeningResult result = service.screen(validApplication("C8"), JOB);

        assertEquals(expectedFinal, result.score());
        assertEquals(expected, result.decision());
    }

    @Test
    @DisplayName("STUB: hand-written AI stub with a fixed answer")
    void worksWithHandWrittenStub() {
        ResumeScreeningService withStub = new ResumeScreeningService(new CandidateValidator(), new ResumeValidator(),
                parser, scorer, new StubAiEvaluator(1.0), audit);

        ScreeningResult result = withStub.screen(validApplication("C9"), JOB);

        assertEquals(84, result.score()); // 80*0.8 + 1.0*20
        assertEquals(ScreeningDecision.SHORTLISTED, result.decision());
    }

    @Test
    @DisplayName("SPY: real audit trail records the full story and Mockito captures each call")
    void auditTrailRecordsEveryStep() {
        when(aiEvaluator.evaluate(anyString(), any(), any())).thenReturn(0.5);

        service.screen(validApplication("C10"), JOB);

        ArgumentCaptor<String> actions = ArgumentCaptor.forClass(String.class);
        verify(audit, times(3)).record(eq("C10"), actions.capture(), anyString());
        assertEquals(List.of("RECEIVED", "PARSED", "SHORTLISTED"), actions.getAllValues());
        // spy keeps real behaviour: the events are really stored
        assertEquals(3, audit.events().size());
        assertTrue(audit.events().stream().map(AuditEvent::candidateId).allMatch("C10"::equals));
    }

    @Test
    @DisplayName("Fail-safe batch: invalid applications are reported, valid ones still screened")
    void batchContinuesAfterInvalidApplication() {
        when(aiEvaluator.evaluate(anyString(), any(), any())).thenReturn(0.5);
        Application bad = new Application(new Candidate("BAD", "", "", ""), new Resume("x.pdf", "x"));

        List<ScreeningResult> results = service.screenAll(
                List.of(validApplication("A"), bad, validApplication("B")), JOB);

        assertEquals(3, results.size());
        assertEquals(ScreeningDecision.SHORTLISTED, results.get(0).decision());
        assertEquals(ScreeningDecision.INVALID, results.get(1).decision());
        assertEquals(ScreeningDecision.SHORTLISTED, results.get(2).decision());
        verify(aiEvaluator, times(2)).evaluate(anyString(), any(), any());
    }

    @Test
    void nullArgumentsAreRejected() {
        Application app = validApplication("C11");
        assertThrows(NullPointerException.class, () -> service.screen(null, JOB));
        assertThrows(NullPointerException.class, () -> service.screen(app, null));
    }
}
