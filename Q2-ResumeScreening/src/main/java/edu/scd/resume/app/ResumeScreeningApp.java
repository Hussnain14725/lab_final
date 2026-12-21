package edu.scd.resume.app;

import edu.scd.resume.audit.AuditEvent;
import edu.scd.resume.audit.InMemoryAuditTrail;
import edu.scd.resume.model.Application;
import edu.scd.resume.model.Candidate;
import edu.scd.resume.model.JobRequirements;
import edu.scd.resume.model.Resume;
import edu.scd.resume.model.ScreeningResult;
import edu.scd.resume.service.ResumeScreeningService;
import edu.scd.resume.service.ScreeningServiceFactory;

import java.util.List;
import java.util.Set;

/** Demo: screens a batch that mixes strong, weak and invalid applications. */
public final class ResumeScreeningApp {

    private ResumeScreeningApp() {
    }

    public static void main(String[] args) {
        InMemoryAuditTrail audit = new InMemoryAuditTrail();
        ResumeScreeningService service = ScreeningServiceFactory.createDefault(audit);
        JobRequirements job = new JobRequirements(Set.of("java", "sql", "spring", "docker"), 60);

        List<Application> batch = List.of(
                app("C1", "Ayesha Khan", "ayesha@mail.com", "03001234567", "ayesha.pdf",
                        "Skills: Java, SQL, Spring, Docker, Kafka\nExperience: 6\nEducation: MS"),
                app("C2", "Bilal Ahmed", "bilal@mail.com", "03007654321", "bilal.docx",
                        "Skills: HTML, CSS\nExperience: 1\nEducation: BS"),
                app("C3", "Sara Ali", "sara@mail.com", "03111111111", "sara.exe", "binary"),
                app("C4", "", "not-an-email", "12", "x.pdf", "Skills: Java\nExperience: 2"),
                app("C5", "Usman Tariq", "usman@mail.com", "03221234567", "usman.txt",
                        "Skills: Java, SQL\nEducation: BS"),
                app("C6", "Hina Riaz", "hina@mail.com", "03331234567", "hina.pdf", "   "),
                app("C7", "Omar Farooq", "omar@mail.com", "03441234567", "omar.pdf",
                        "Skills: ,\nExperience: 4\nEducation: PhD"));

        List<ScreeningResult> results = service.screenAll(batch, job);

        System.out.println("\n================= SCREENING RESULTS =================");
        results.forEach(r -> System.out.printf("%-4s %-14s score=%3d  %s%n",
                r.candidateId(), r.decision(), r.score(), r.reason()));
        System.out.println("\n==================== AUDIT TRAIL ====================");
        audit.events().stream().map(AuditEvent::toString).forEach(System.out::println);
    }

    private static Application app(String id, String name, String email, String phone, String file, String text) {
        return new Application(new Candidate(id, name, email, phone), new Resume(file, text));
    }
}
