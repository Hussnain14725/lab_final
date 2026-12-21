package edu.scd.medical.model;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/** An uploaded report after its format was decoded into normalised fields. Immutable. */
public final class MedicalReport {

    private final String reportId;
    private final String patientId;
    private final String fileName;
    private final ReportFormat format;
    private final Map<String, String> fields;

    public MedicalReport(String reportId, String patientId, String fileName, ReportFormat format,
                         Map<String, String> fields) {
        this.reportId = reportId;
        this.patientId = patientId;
        this.fileName = fileName;
        this.format = format;
        this.fields = Map.copyOf(fields);
    }

    public String getReportId() {
        return reportId;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getFileName() {
        return fileName;
    }

    public ReportFormat getFormat() {
        return format;
    }

    /** Field names are stored lower-case; lookup is case-insensitive. */
    public Optional<String> field(String name) {
        return Optional.ofNullable(fields.get(name.toLowerCase(Locale.ROOT)));
    }

    public boolean hasField(String name) {
        return fields.containsKey(name.toLowerCase(Locale.ROOT));
    }

    public Map<String, String> fields() {
        return fields;
    }
}
