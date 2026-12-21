package edu.scd.medical.analysis;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Biopsy / histopathology reports. */
public class PathologyAnalyzer extends AbstractReportAnalyzer {

    public PathologyAnalyzer(Duration latency) {
        super(latency);
    }

    @Override
    public String category() {
        return "PATHOLOGY";
    }

    @Override
    protected Set<String> indicatorFields() {
        return Set.of("specimen", "diagnosis");
    }

    @Override
    protected List<String> fieldsToExtract() {
        return List.of("specimen", "diagnosis", "grade");
    }

    @Override
    protected List<String> interpret(Map<String, String> extracted) {
        List<String> findings = new ArrayList<>();
        String diagnosis = extracted.getOrDefault("diagnosis", "").toLowerCase(Locale.ROOT);
        if (diagnosis.contains("carcinoma") || diagnosis.contains("malignan")) {
            findings.add("ALERT: malignancy reported, urgent oncology referral");
        } else {
            findings.add("OK: no malignancy reported");
        }
        if (extracted.containsKey("grade")) {
            findings.add("INFO: grade " + extracted.get("grade"));
        }
        return findings;
    }
}
