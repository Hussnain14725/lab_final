package edu.scd.medical.analysis;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Complete blood count. */
public class BloodTestAnalyzer extends AbstractReportAnalyzer {

    private static final Map<String, double[]> NORMAL_RANGES = Map.of(
            "hemoglobin", new double[]{12.0, 17.5},
            "wbc", new double[]{4.0, 11.0},
            "platelets", new double[]{150, 450});

    public BloodTestAnalyzer(Duration latency) {
        super(latency);
    }

    @Override
    public String category() {
        return "BLOOD_TEST";
    }

    @Override
    protected Set<String> indicatorFields() {
        return NORMAL_RANGES.keySet();
    }

    @Override
    protected List<String> fieldsToExtract() {
        return List.of("hemoglobin", "wbc", "platelets");
    }

    @Override
    protected List<String> interpret(Map<String, String> extracted) {
        List<String> findings = new ArrayList<>();
        extracted.forEach((name, value) -> {
            double[] range = NORMAL_RANGES.get(name);
            findings.add(checkRange(name, value, range[0], range[1]));
        });
        return findings;
    }
}
