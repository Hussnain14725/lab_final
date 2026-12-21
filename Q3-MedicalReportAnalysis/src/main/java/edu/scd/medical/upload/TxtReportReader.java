package edu.scd.medical.upload;

import edu.scd.medical.model.ReportFormat;

/** "Hemoglobin: 13.2" */
public class TxtReportReader extends AbstractLineReader {

    @Override
    public ReportFormat format() {
        return ReportFormat.TXT;
    }

    @Override
    protected String[] splitLine(String line) {
        int i = line.indexOf(':');
        return i <= 0 ? NO_FIELD : new String[]{line.substring(0, i), line.substring(i + 1)};
    }
}
