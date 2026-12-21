package edu.scd.medical.processing;

import edu.scd.medical.analysis.AnalyzerRegistry;
import edu.scd.medical.model.AnalysisResult;
import edu.scd.medical.model.MedicalReport;
import edu.scd.medical.result.ResultRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/** Processes many reports at the same time on a fixed thread pool. */
public class ConcurrentReportProcessor implements AutoCloseable {

    public static final String UNCLASSIFIED = "UNCLASSIFIED";

    private final AnalyzerRegistry registry;
    private final ResultRepository repository;
    private final ExecutorService pool;

    public ConcurrentReportProcessor(AnalyzerRegistry registry, ResultRepository repository, int threads) {
        this.registry = registry;
        this.repository = repository;
        AtomicInteger n = new AtomicInteger(1);
        this.pool = Executors.newFixedThreadPool(threads, r -> new Thread(r, "analyzer-" + n.getAndIncrement()));
    }

    /** Submits one task per report, waits for all, and returns results in input order. */
    public List<AnalysisResult> processAll(List<MedicalReport> reports) throws InterruptedException {
        List<Callable<AnalysisResult>> tasks = reports.stream()
                .<Callable<AnalysisResult>>map(r -> () -> process(r))
                .toList();
        List<AnalysisResult> results = new ArrayList<>();
        for (Future<AnalysisResult> future : pool.invokeAll(tasks)) {
            try {
                results.add(future.get());
            } catch (ExecutionException e) {
                throw new IllegalStateException("Report processing failed: " + e.getCause().getMessage(), e);
            }
        }
        return results;
    }

    private AnalysisResult process(MedicalReport report) {
        AnalysisResult result = registry.findFor(report)
                .map(analyzer -> analyzer.analyze(report))
                .orElseGet(() -> new AnalysisResult(report.getReportId(), report.getPatientId(), UNCLASSIFIED,
                        Map.of(), List.of("WARNING: no analyzer for this report"),
                        Thread.currentThread().getName(), 0));
        repository.save(result);
        return result;
    }

    @Override
    public void close() {
        pool.shutdown();
        try {
            if (!pool.awaitTermination(5, TimeUnit.SECONDS)) {
                pool.shutdownNow();
            }
        } catch (InterruptedException e) {
            pool.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
