package edu.scd.medical.upload;

import edu.scd.medical.model.ReportFormat;

/** "hemoglobin,13.2" */
public class CsvReportReader extends AbstractLineReader {

    @Override
    public ReportFormat format() {
        return ReportFormat.CSV;
    }

    @Override
    protected String[] splitLine(String line) {
        int i = line.indexOf(',');
        return i <= 0 ? NO_FIELD : new String[]{line.substring(0, i), line.substring(i + 1)};
    }
}
