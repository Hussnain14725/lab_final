package edu.scd.medical.upload;

import edu.scd.medical.model.ReportFormat;

/** Simplified HL7: only OBX segments are read, e.g. "OBX|1|WBC|7.1". */
public class Hl7ReportReader extends AbstractLineReader {

    @Override
    public ReportFormat format() {
        return ReportFormat.HL7;
    }

    @Override
    protected String[] splitLine(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length < 4 || !"OBX".equals(parts[0])) {
            return NO_FIELD;
        }
        return new String[]{parts[2], parts[3]};
    }
}
