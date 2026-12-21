package edu.scd.medical.analysis;

import edu.scd.medical.model.AnalysisResult;
import edu.scd.medical.model.MedicalReport;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Template Method: the analysis steps are fixed here (extract, then interpret);
 * subclasses fill in what is category-specific.
 */
public abstract class AbstractReportAnalyzer implements ReportAnalyzer {

    private final Duration simulatedModelLatency;

    protected AbstractReportAnalyzer(Duration simulatedModelLatency) {
        this.simulatedModelLatency = simulatedModelLatency;
    }

    /** Field names whose presence identifies this category. */
    protected abstract Set<String> indicatorFields();

    /** Fields this category extracts from the report. */
    protected abstract List<String> fieldsToExtract();

    /** Category-specific interpretation of the extracted data. */
    protected abstract List<String> interpret(Map<String, String> extracted);

    @Override
    public boolean supports(MedicalReport report) {
        return indicatorFields().stream().anyMatch(report::hasField);
    }

    @Override
    public final AnalysisResult analyze(MedicalReport report) {
        long start = System.nanoTime();
        Map<String, String> extracted = extract(report);
        simulateModelInference();
        List<String> findings = interpret(extracted);
        long ms = (System.nanoTime() - start) / 1_000_000;
        return new AnalysisResult(report.getReportId(), report.getPatientId(), category(), extracted, findings,
                Thread.currentThread().getName(), ms);
    }

    private Map<String, String> extract(MedicalReport report) {
        Map<String, String> extracted = new LinkedHashMap<>();
        for (String name : fieldsToExtract()) {
            report.field(name).ifPresent(v -> extracted.put(name, v));
        }
        return extracted;
    }

    /** Stands in for the time an AI model would need; makes concurrency visible in the demo. */
    private void simulateModelInference() {
        try {
            Thread.sleep(simulatedModelLatency.toMillis());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** Helper for numeric range checks shared by subclasses. */
    protected static String checkRange(String name, String raw, double low, double high) {
        try {
            double value = Double.parseDouble(raw);
            if (value < low) {
                return "ABNORMAL: " + name + " low (" + raw + ", normal " + low + "-" + high + ")";
            }
            if (value > high) {
                return "ABNORMAL: " + name + " high (" + raw + ", normal " + low + "-" + high + ")";
            }
            return "OK: " + name + " " + raw;
        } catch (NumberFormatException e) {
            return "WARNING: " + name + " is not numeric (" + raw + ")";
        }
    }
}
