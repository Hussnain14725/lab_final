package edu.scd.medical.analysis;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Extensibility example: a NEW category added by writing this class and registering
 * it in the app. No existing class was modified.
 */
public class UrinalysisAnalyzer extends AbstractReportAnalyzer {

    public UrinalysisAnalyzer(Duration latency) {
        super(latency);
    }

    @Override
    public String category() {
        return "URINALYSIS";
    }

    @Override
    protected Set<String> indicatorFields() {
        return Set.of("ph", "specificgravity");
    }

    @Override
    protected List<String> fieldsToExtract() {
        return List.of("ph", "specificgravity", "protein");
    }

    @Override
    protected List<String> interpret(Map<String, String> extracted) {
        List<String> findings = new ArrayList<>();
        if (extracted.containsKey("ph")) {
            findings.add(checkRange("ph", extracted.get("ph"), 4.5, 8.0));
        }
        if ("positive".equalsIgnoreCase(extracted.get("protein"))) {
            findings.add("ABNORMAL: protein in urine");
        }
        return findings;
    }
}
