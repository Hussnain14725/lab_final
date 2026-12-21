package edu.scd.medical.model;

import java.util.List;
import java.util.Map;

/** What the analysis produced for one report. */
public record AnalysisResult(String reportId, String patientId, String category,
                             Map<String, String> extracted, List<String> findings,
                             String processedBy, long durationMs) {

    public AnalysisResult {
        extracted = Map.copyOf(extracted);
        findings = List.copyOf(findings);
    }

    public boolean needsAttention() {
        return findings.stream().anyMatch(f -> f.startsWith("ABNORMAL") || f.startsWith("ALERT"));
    }
}
