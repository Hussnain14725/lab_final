package edu.scd.medical;

import edu.scd.medical.analysis.AnalyzerRegistry;
import edu.scd.medical.analysis.BloodTestAnalyzer;
import edu.scd.medical.analysis.PathologyAnalyzer;
import edu.scd.medical.analysis.RadiologyAnalyzer;
import edu.scd.medical.model.AnalysisResult;
import edu.scd.medical.model.MedicalReport;
import edu.scd.medical.model.ReportFormat;
import edu.scd.medical.processing.ConcurrentReportProcessor;
import edu.scd.medical.result.ResultRepository;
import edu.scd.medical.upload.ReportUploadException;
import edu.scd.medical.upload.ReportUploadService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MedicalReportSystemTest {

    private ReportUploadService uploader;
    private AnalyzerRegistry registry;

    @BeforeEach
    void setUp() {
        uploader = ReportUploadService.withDefaultReaders();
        registry = new AnalyzerRegistry()
                .register(new BloodTestAnalyzer(Duration.ZERO))
                .register(new RadiologyAnalyzer(Duration.ZERO))
                .register(new PathologyAnalyzer(Duration.ZERO));
    }

    @ParameterizedTest(name = "{0} is read as {1}")
    @CsvSource(delimiter = ';', value = {
            "cbc.txt;TXT;Hemoglobin: 13",
            "cbc.csv;CSV;hemoglobin,13",
            "cbc.hl7;HL7;OBX|1|Hemoglobin|13"})
    void eachFormatIsDecodedToTheSameField(String file, ReportFormat format, String content) {
        MedicalReport report = uploader.upload("P1", file, content);
        assertEquals(format, report.getFormat());
        assertEquals("13", report.field("hemoglobin").orElseThrow());
    }

    @Test
    void unsupportedOrEmptyUploadsAreRejected() {
        assertThrows(ReportUploadException.class, () -> uploader.upload("P1", "scan.jpg", "x"));
        assertThrows(ReportUploadException.class, () -> uploader.upload("P1", "a.txt", "  "));
        assertThrows(ReportUploadException.class, () -> uploader.upload("", "a.txt", "a: b"));
    }

    @ParameterizedTest(name = "{1} -> {0}")
    @CsvSource(delimiter = ';', value = {
            "BLOOD_TEST;WBC: 5",
            "RADIOLOGY;Modality: CT",
            "PATHOLOGY;Diagnosis: benign"})
    void reportsAreClassifiedIntoCategories(String expected, String content) {
        MedicalReport report = uploader.upload("P1", "r.txt", content);
        assertEquals(expected, registry.findFor(report).orElseThrow().category());
    }

    @Test
    void bloodAnalyzerFlagsOutOfRangeValues() {
        MedicalReport report = uploader.upload("P1", "r.txt", "Hemoglobin: 10\nWBC: 7\nPlatelets: 500");
        AnalysisResult r = new BloodTestAnalyzer(Duration.ZERO).analyze(report);
        assertTrue(r.needsAttention());
        assertEquals(2, r.findings().stream().filter(f -> f.startsWith("ABNORMAL")).count());
    }

    @Test
    void pathologyAnalyzerRaisesAlertForCarcinoma() {
        MedicalReport report = uploader.upload("P1", "r.txt", "Specimen: lung\nDiagnosis: Adenocarcinoma");
        assertTrue(new PathologyAnalyzer(Duration.ZERO).analyze(report).needsAttention());
    }

    @Test
    void normalRadiologyNeedsNoAttention() {
        MedicalReport report = uploader.upload("P1", "r.txt", "Modality: X-Ray\nImpression: Normal study");
        assertFalse(new RadiologyAnalyzer(Duration.ZERO).analyze(report).needsAttention());
    }

    @Test
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    void reportsAreProcessedConcurrentlyAndStored() throws InterruptedException {
        AnalyzerRegistry slow = new AnalyzerRegistry().register(new BloodTestAnalyzer(Duration.ofMillis(200)));
        List<MedicalReport> reports = IntStream.range(0, 8)
                .mapToObj(i -> uploader.upload("P" + i, "r" + i + ".txt", "WBC: 6")).toList();
        ResultRepository repo = new ResultRepository();

        long start = System.nanoTime();
        List<AnalysisResult> results;
        try (ConcurrentReportProcessor processor = new ConcurrentReportProcessor(slow, repo, 4)) {
            results = processor.processAll(reports);
        }
        long elapsedMs = (System.nanoTime() - start) / 1_000_000;

        Set<String> threads = results.stream().map(AnalysisResult::processedBy).collect(Collectors.toSet());
        assertEquals(8, repo.size());
        assertTrue(threads.size() > 1, "expected several worker threads but got " + threads);
        assertTrue(elapsedMs < 8 * 200, "8 x 200 ms tasks should overlap, took " + elapsedMs + " ms");
    }

    @Test
    void unknownReportBecomesUnclassified() throws InterruptedException {
        MedicalReport ecg = uploader.upload("P1", "ecg.txt", "HeartRate: 70");
        try (ConcurrentReportProcessor p = new ConcurrentReportProcessor(registry, new ResultRepository(), 2)) {
            assertEquals(ConcurrentReportProcessor.UNCLASSIFIED, p.processAll(List.of(ecg)).get(0).category());
        }
    }
}
