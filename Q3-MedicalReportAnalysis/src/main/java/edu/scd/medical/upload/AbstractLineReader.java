package edu.scd.medical.upload;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** Shared line-by-line decoding; subclasses only say how to split one line. */
abstract class AbstractLineReader implements ReportFormatReader {

    @Override
    public final Map<String, String> read(String content) {
        Map<String, String> fields = new LinkedHashMap<>();
        for (String line : content.split("\\R")) {
            String[] kv = splitLine(line.trim());
            if (kv.length == 2 && !kv[0].isBlank()) {
                fields.put(kv[0].trim().toLowerCase(Locale.ROOT), kv[1].trim());
            }
        }
        return fields;
    }

    /** Returned by {@link #splitLine} when a line carries no field. */
    protected static final String[] NO_FIELD = new String[0];

    /** @return {key, value}, or {@link #NO_FIELD} when the line carries no field */
    protected abstract String[] splitLine(String line);
}
