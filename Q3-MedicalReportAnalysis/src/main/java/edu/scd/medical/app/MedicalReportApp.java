package edu.scd.medical.app;

import edu.scd.medical.analysis.AnalyzerRegistry;
import edu.scd.medical.analysis.BloodTestAnalyzer;
import edu.scd.medical.analysis.PathologyAnalyzer;
import edu.scd.medical.analysis.RadiologyAnalyzer;
import edu.scd.medical.analysis.UrinalysisAnalyzer;
import edu.scd.medical.model.AnalysisResult;
import edu.scd.medical.model.MedicalReport;
import edu.scd.medical.processing.ConcurrentReportProcessor;
import edu.scd.medical.result.ResultRepository;
import edu.scd.medical.upload.ReportUploadException;
import edu.scd.medical.upload.ReportUploadService;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/** Integrates upload -> analysis -> result modules and shows concurrent processing. */
public final class MedicalReportApp {

    private static final Duration MODEL_LATENCY = Duration.ofMillis(400);
    private static final int THREADS = 4;

    private MedicalReportApp() {
    }

    public static void main(String[] args) throws InterruptedException {
        ReportUploadService uploader = ReportUploadService.withDefaultReaders();
        AnalyzerRegistry registry = new AnalyzerRegistry()
                .register(new BloodTestAnalyzer(MODEL_LATENCY))
                .register(new RadiologyAnalyzer(MODEL_LATENCY))
                .register(new PathologyAnalyzer(MODEL_LATENCY))
                .register(new UrinalysisAnalyzer(MODEL_LATENCY)); // new category, no other code changed

        List<MedicalReport> reports = uploadSamples(uploader);
        System.out.printf("%nRegistered categories: %s%n", registry.categories());

        // 1) sequential baseline (1 thread)
        long seqMs = timeRun(registry, reports, 1, false);
        // 2) concurrent run
        ResultRepository repository = new ResultRepository();
        System.out.printf("%n=== Processing %d reports concurrently on %d threads ===%n", reports.size(), THREADS);
        long start = System.nanoTime();
        try (ConcurrentReportProcessor processor = new ConcurrentReportProcessor(registry, repository, THREADS)) {
            processor.processAll(reports).forEach(MedicalReportApp::print);
        }
        long parMs = (System.nanoTime() - start) / 1_000_000;

        System.out.println("\n=== Results by category ===");
        repository.countByCategory().forEach((cat, n) -> System.out.printf("%-14s %d%n", cat, n));
        System.out.println("\n=== Reports needing attention ===");
        repository.needingAttention().forEach(r ->
                System.out.printf("%s (%s, patient %s): %s%n", r.reportId(), r.category(), r.patientId(), r.findings()));
        System.out.printf("%nSequential (1 thread): %d ms | Concurrent (%d threads): %d ms | speed-up x%.1f%n",
                seqMs, THREADS, parMs, (double) seqMs / parMs);
    }

    private static long timeRun(AnalyzerRegistry registry, List<MedicalReport> reports, int threads, boolean print)
            throws InterruptedException {
        long start = System.nanoTime();
        try (ConcurrentReportProcessor p = new ConcurrentReportProcessor(registry, new ResultRepository(), threads)) {
            List<AnalysisResult> results = p.processAll(reports);
            if (print) {
                results.forEach(MedicalReportApp::print);
            }
        }
        return (System.nanoTime() - start) / 1_000_000;
    }

    private static void print(AnalysisResult r) {
        System.out.printf("[%-10s] %s %-13s %4d ms  %s%n",
                r.processedBy(), r.reportId(), r.category(), r.durationMs(), r.findings());
    }

    private static List<MedicalReport> uploadSamples(ReportUploadService uploader) {
        String[][] files = {
                {"PT-01", "cbc_ali.txt", "Hemoglobin: 10.9\nWBC: 7.2\nPlatelets: 260"},
                {"PT-02", "cbc_sara.csv", "hemoglobin,14.1\nwbc,12.8\nplatelets,300"},
                {"PT-03", "cbc_omar.hl7", "MSH|^~\\&|LAB\nOBX|1|Hemoglobin|13.5\nOBX|2|WBC|6.0\nOBX|3|Platelets|210"},
                {"PT-04", "xray_chest.txt", "Modality: X-Ray\nBodyPart: Chest\nImpression: Right lower lobe opacity"},
                {"PT-05", "ct_head.csv", "modality,CT\nbodypart,Head\nimpression,No acute findings"},
                {"PT-06", "mri_knee.txt", "Modality: MRI\nBodyPart: Knee\nImpression: Small joint effusion"},
                {"PT-07", "biopsy_breast.txt", "Specimen: Breast core biopsy\nDiagnosis: Invasive ductal carcinoma\nGrade: 2"},
                {"PT-08", "biopsy_skin.csv", "specimen,Skin punch\ndiagnosis,Benign nevus"},
                {"PT-09", "urine.txt", "pH: 8.5\nSpecificGravity: 1.020\nProtein: Positive"},
                {"PT-10", "ecg.txt", "HeartRate: 72\nRhythm: Sinus"},
                {"PT-11", "scan.jpg", "binary"},
        };
        List<MedicalReport> reports = new ArrayList<>();
        System.out.println("=== Uploading reports ===");
        for (String[] f : files) {
            try {
                MedicalReport r = uploader.upload(f[0], f[1], f[2]);
                reports.add(r);
                System.out.printf("Uploaded %s  %-18s format=%s%n", r.getReportId(), f[1], r.getFormat());
            } catch (ReportUploadException e) {
                System.out.println("Upload rejected: " + e.getMessage());
            }
        }
        return reports;
    }
}
