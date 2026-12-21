package edu.scd.medical.result;

import edu.scd.medical.model.AnalysisResult;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/** Result-management module: thread-safe storage and queries over analysis results. */
public class ResultRepository {

    private final Map<String, AnalysisResult> results = new ConcurrentHashMap<>();

    public void save(AnalysisResult result) {
        results.put(result.reportId(), result);
    }

    public Optional<AnalysisResult> find(String reportId) {
        return Optional.ofNullable(results.get(reportId));
    }

    public List<AnalysisResult> all() {
        return results.values().stream().sorted(Comparator.comparing(AnalysisResult::reportId)).toList();
    }

    public Map<String, Long> countByCategory() {
        return results.values().stream()
                .collect(Collectors.groupingBy(AnalysisResult::category, TreeMap::new, Collectors.counting()));
    }

    public List<AnalysisResult> needingAttention() {
        return all().stream().filter(AnalysisResult::needsAttention).toList();
    }

    public int size() {
        return results.size();
    }
}
