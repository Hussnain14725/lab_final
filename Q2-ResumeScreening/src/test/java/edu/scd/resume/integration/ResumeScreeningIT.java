package edu.scd.resume.integration;

import edu.scd.resume.audit.AuditEvent;
import edu.scd.resume.audit.InMemoryAuditTrail;
import edu.scd.resume.exception.IncompleteResumeException;
import edu.scd.resume.model.Application;
import edu.scd.resume.model.Candidate;
import edu.scd.resume.model.JobRequirements;
import edu.scd.resume.model.Resume;
import edu.scd.resume.model.ScreeningDecision;
import edu.scd.resume.model.ScreeningResult;
import edu.scd.resume.parser.ResumeFileLoader;
import edu.scd.resume.service.ResumeScreeningService;
import edu.scd.resume.service.ScreeningServiceFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Integration tests: real loader + validators + parser + scorer + AI evaluator + audit trail
 * working together. No test doubles. Run by maven-failsafe in the "verify" phase.
 */
class ResumeScreeningIT {

    private static final JobRequirements JOB = new JobRequirements(Set.of("java", "sql", "spring", "docker"), 60);

    @TempDir
    Path uploads;

    private InMemoryAuditTrail audit;
    private ResumeScreeningService service;
    private final ResumeFileLoader loader = new ResumeFileLoader();

    @BeforeEach
    void setUp() {
        audit = new InMemoryAuditTrail();
        service = ScreeningServiceFactory.createDefault(audit);
    }

    private Application fromFile(String id, String fileName, String text) throws IOException {
        Path file = Files.writeString(uploads.resolve(fileName), text);
        return new Application(new Candidate(id, "Name " + id, id.toLowerCase() + "@mail.com", "03001234567"),
                loader.load(id, file));
    }

    @Test
    void strongCandidateIsShortlistedEndToEnd() throws IOException {
        Application app = fromFile("C1", "c1.pdf", "Skills: Java, SQL, Spring, Docker\nExperience: 7\nEducation: PhD");

        ScreeningResult result = service.screen(app, JOB);

        assertEquals(ScreeningDecision.SHORTLISTED, result.decision());
        assertEquals(98, result.score()); // rules 100*0.8 + ai 0.88*20 = 97.6 -> 98
        List<String> actions = audit.events().stream().map(AuditEvent::action).toList();
        assertEquals(List.of("RECEIVED", "PARSED", "SHORTLISTED"), actions);
    }

    @Test
    void weakCandidateIsRejectedEndToEnd() throws IOException {
        Application app = fromFile("C2", "c2.txt", "Skills: HTML\nExperience: 0\nEducation: BS");

        assertEquals(ScreeningDecision.REJECTED, service.screen(app, JOB).decision());
    }

    @Test
    void parserFailureFlowsThroughToAuditTrail() throws IOException {
        Application app = fromFile("C3", "c3.docx", "Skills: Java");

        assertThrows(IncompleteResumeException.class, () -> service.screen(app, JOB));
        assertEquals("REJECTED_INVALID", audit.events().get(audit.events().size() - 1).action());
    }

    @Test
    void aiFailureWithRealComponentsGoesToManualReview() throws IOException {
        Application app = fromFile("C4", "c4.pdf", "Skills: ,\nExperience: 3\nEducation: MS");

        assertEquals(ScreeningDecision.MANUAL_REVIEW, service.screen(app, JOB).decision());
    }

    @Test
    void missingFileIsReportedAsIncompleteResume() {
        Path missing = uploads.resolve("ghost.pdf");
        assertThrows(IncompleteResumeException.class, () -> loader.load("C5", missing));
    }

    @Test
    void mixedBatchIsProcessedFailSafe() throws IOException {
        List<Application> batch = List.of(
                fromFile("A", "a.pdf", "Skills: Java, SQL, Spring\nExperience: 6\nEducation: MS"),
                new Application(new Candidate("B", "Bad", "bad@mail.com", "03001234567"), new Resume("b.exe", "MZ")),
                fromFile("C", "c.txt", "   "),
                fromFile("D", "d.txt", "Skills: Excel\nExperience: 1"));

        List<ScreeningResult> results = service.screenAll(batch, JOB);

        assertEquals(List.of(ScreeningDecision.SHORTLISTED, ScreeningDecision.INVALID,
                ScreeningDecision.INVALID, ScreeningDecision.REJECTED),
                results.stream().map(ScreeningResult::decision).toList());
        assertTrue(audit.events().size() >= 8);
    }
}
