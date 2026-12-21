package edu.scd.medical.upload;

import edu.scd.medical.model.MedicalReport;
import edu.scd.medical.model.ReportFormat;

import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/** Upload module: accepts a file, detects its format and turns it into a {@link MedicalReport}. */
public class ReportUploadService {

    private final Map<ReportFormat, ReportFormatReader> readers = new EnumMap<>(ReportFormat.class);
    private final AtomicInteger sequence = new AtomicInteger();

    public ReportUploadService(List<ReportFormatReader> readers) {
        readers.forEach(r -> this.readers.put(r.format(), r));
    }

    public static ReportUploadService withDefaultReaders() {
        return new ReportUploadService(List.of(new TxtReportReader(), new CsvReportReader(), new Hl7ReportReader()));
    }

    public MedicalReport upload(String patientId, String fileName, String content) {
        if (patientId == null || patientId.isBlank()) {
            throw new ReportUploadException("Patient id is required");
        }
        if (content == null || content.isBlank()) {
            throw new ReportUploadException("Report '" + fileName + "' is empty");
        }
        ReportFormatReader reader = readers.get(detectFormat(fileName));
        Map<String, String> fields = reader.read(content);
        if (fields.isEmpty()) {
            throw new ReportUploadException("No data could be read from '" + fileName + "'");
        }
        String id = String.format("R-%03d", sequence.incrementAndGet());
        return new MedicalReport(id, patientId, fileName, reader.format(), fields);
    }

    private ReportFormat detectFormat(String fileName) {
        String ext = fileName == null ? "" : fileName.substring(fileName.lastIndexOf('.') + 1).toUpperCase(Locale.ROOT);
        try {
            ReportFormat format = ReportFormat.valueOf(ext);
            if (readers.containsKey(format)) {
                return format;
            }
        } catch (IllegalArgumentException ignored) {
            // fall through to the error below
        }
        throw new ReportUploadException("Unsupported report format: " + fileName);
    }
}
