package edu.scd.medical.analysis;

import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** X-ray / CT / MRI reports. */
public class RadiologyAnalyzer extends AbstractReportAnalyzer {

    private static final List<String> ABNORMAL_TERMS = List.of("fracture", "mass", "opacity", "lesion", "effusion");

    public RadiologyAnalyzer(Duration latency) {
        super(latency);
    }

    @Override
    public String category() {
        return "RADIOLOGY";
    }

    @Override
    protected Set<String> indicatorFields() {
        return Set.of("modality", "impression");
    }

    @Override
    protected List<String> fieldsToExtract() {
        return List.of("modality", "bodypart", "impression");
    }

    @Override
    protected List<String> interpret(Map<String, String> extracted) {
        String impression = extracted.getOrDefault("impression", "").toLowerCase(Locale.ROOT);
        return ABNORMAL_TERMS.stream()
                .filter(impression::contains)
                .map(term -> "ABNORMAL: imaging shows " + term)
                .findFirst()
                .map(List::of)
                .orElse(List.of("OK: no abnormal imaging terms"));
    }
}
