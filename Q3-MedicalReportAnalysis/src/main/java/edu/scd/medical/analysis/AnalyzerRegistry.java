package edu.scd.medical.analysis;

import edu.scd.medical.model.MedicalReport;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

/** Classifies a report by asking each registered analyzer whether it supports it. */
public class AnalyzerRegistry {

    private final List<ReportAnalyzer> analyzers = new CopyOnWriteArrayList<>();

    public AnalyzerRegistry register(ReportAnalyzer analyzer) {
        analyzers.add(analyzer);
        return this;
    }

    public Optional<ReportAnalyzer> findFor(MedicalReport report) {
        return analyzers.stream().filter(a -> a.supports(report)).findFirst();
    }

    public List<String> categories() {
        return analyzers.stream().map(ReportAnalyzer::category).toList();
    }
}
