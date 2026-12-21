# Q3 – AI-Based Medical Report Analysis System

## Build, test, run

```bash
mvn clean verify
java -jar target/medical-report-analysis-1.0.0.jar
```

## Modules

| Package | Responsibility |
|---|---|
| `upload` | accepts files, detects the format (TXT / CSV / HL7) and decodes it with a `ReportFormatReader` |
| `analysis` | `ReportAnalyzer` interface, `AbstractReportAnalyzer` (Template Method), one analyzer per category, `AnalyzerRegistry` for classification |
| `processing` | `ConcurrentReportProcessor`: fixed thread pool, one `Callable` per report, `invokeAll` |
| `result` | `ResultRepository`: thread-safe storage, grouping by category, reports needing attention |
| `model` | `MedicalReport` (immutable), `AnalysisResult`, `ReportFormat` |
| `app` | `MedicalReportApp`: wires the modules together and runs the demo |

Class diagram: [docs/class-diagram.md](docs/class-diagram.md).

**Adding a new report category:** write a subclass of `AbstractReportAnalyzer` and call
`registry.register(new XyzAnalyzer(...))`. `UrinalysisAnalyzer` was added this way without
changing any other class.

## Demo output (shortened)

```
=== Processing 10 reports concurrently on 4 threads ===
[analyzer-1] R-001 BLOOD_TEST     400 ms  [ABNORMAL: hemoglobin low (10.9, normal 12.0-17.5), OK: wbc 7.2, ...]
[analyzer-2] R-002 BLOOD_TEST     401 ms  [OK: hemoglobin 14.1, ABNORMAL: wbc high (12.8, normal 4.0-11.0), ...]
[analyzer-3] R-003 BLOOD_TEST     401 ms  [OK: hemoglobin 13.5, OK: wbc 6.0, OK: platelets 210]
[analyzer-4] R-004 RADIOLOGY      401 ms  [ABNORMAL: imaging shows opacity]
[analyzer-3] R-005 RADIOLOGY      412 ms  [OK: no abnormal imaging terms]
[analyzer-1] R-006 RADIOLOGY      413 ms  [ABNORMAL: imaging shows effusion]
[analyzer-4] R-007 PATHOLOGY      412 ms  [ALERT: malignancy reported, urgent oncology referral, INFO: grade 2]
[analyzer-2] R-008 PATHOLOGY      413 ms  [OK: no malignancy reported]
[analyzer-4] R-009 URINALYSIS     401 ms  [ABNORMAL: ph high (8.5, normal 4.5-8.0), ABNORMAL: protein in urine]
[analyzer-2] R-010 UNCLASSIFIED     0 ms  [WARNING: no analyzer for this report]

Sequential (1 thread): 3704 ms | Concurrent (4 threads): 1224 ms | speed-up x3.0
```

Three formats (TXT, CSV, HL7), four categories, and four threads (`analyzer-1..4`) working at
the same time. The concurrent run is about 3× faster than the single-threaded baseline. Take your
screenshots from this output.
