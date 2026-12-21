package edu.scd.medical.upload;

import edu.scd.medical.model.ReportFormat;

import java.util.Map;

/** Decodes one file format into normalised (lower-case key) fields. */
public interface ReportFormatReader {

    ReportFormat format();

    Map<String, String> read(String content);
}
