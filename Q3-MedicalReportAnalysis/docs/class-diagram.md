# Class diagram – AI Medical Report Analysis System

![Class diagram](class-diagram.png)

Source: [class-diagram.puml](class-diagram.puml) (PlantUML). Re-render with
`java -jar plantuml.jar -tpng class-diagram.puml`.

The same diagram as Mermaid (GitHub renders it in the browser):

```mermaid
classDiagram
    direction LR

    namespace upload {
        class ReportUploadService {
            -Map~ReportFormat, ReportFormatReader~ readers
            -AtomicInteger sequence
            +upload(patientId, fileName, content) MedicalReport
            -detectFormat(fileName) ReportFormat
        }
        class ReportFormatReader {
            <<interface>>
            +format() ReportFormat
            +read(content) Map
        }
        class AbstractLineReader {
            <<abstract>>
            +read(content) Map
            #splitLine(line)* String[]
        }
        class TxtReportReader
        class CsvReportReader
        class Hl7ReportReader
    }

    namespace model {
        class MedicalReport {
            -String reportId
            -String patientId
            -ReportFormat format
            -Map fields
            +field(name) Optional
            +hasField(name) boolean
        }
        class AnalysisResult {
            <<record>>
            reportId, patientId, category
            extracted, findings
            processedBy, durationMs
            +needsAttention() boolean
        }
        class ReportFormat {
            <<enumeration>>
            TXT
            CSV
            HL7
        }
    }

    namespace analysis {
        class ReportAnalyzer {
            <<interface>>
            +category() String
            +supports(report) boolean
            +analyze(report) AnalysisResult
        }
        class AbstractReportAnalyzer {
            <<abstract>>
            +analyze(report) AnalysisResult
            #indicatorFields()* Set
            #fieldsToExtract()* List
            #interpret(extracted)* List
            #checkRange(...) String
        }
        class BloodTestAnalyzer
        class RadiologyAnalyzer
        class PathologyAnalyzer
        class UrinalysisAnalyzer
        class AnalyzerRegistry {
            -List~ReportAnalyzer~ analyzers
            +register(analyzer) AnalyzerRegistry
            +findFor(report) Optional
        }
    }

    namespace processing {
        class ConcurrentReportProcessor {
            -ExecutorService pool
            +processAll(reports) List
            +close()
        }
    }

    namespace result {
        class ResultRepository {
            -ConcurrentHashMap results
            +save(result)
            +countByCategory() Map
            +needingAttention() List
        }
    }

    ReportFormatReader <|.. AbstractLineReader
    AbstractLineReader <|-- TxtReportReader
    AbstractLineReader <|-- CsvReportReader
    AbstractLineReader <|-- Hl7ReportReader
    ReportUploadService o--> ReportFormatReader
    ReportUploadService ..> MedicalReport : creates

    ReportAnalyzer <|.. AbstractReportAnalyzer
    AbstractReportAnalyzer <|-- BloodTestAnalyzer
    AbstractReportAnalyzer <|-- RadiologyAnalyzer
    AbstractReportAnalyzer <|-- PathologyAnalyzer
    AbstractReportAnalyzer <|-- UrinalysisAnalyzer
    AnalyzerRegistry o--> ReportAnalyzer
    ReportAnalyzer ..> AnalysisResult : produces

    ConcurrentReportProcessor --> AnalyzerRegistry
    ConcurrentReportProcessor --> ResultRepository
    ResultRepository o--> AnalysisResult
    MedicalReport --> ReportFormat
```

## How the diagram shows the requirements

| Requirement | Where |
|---|---|
| Abstraction | `ReportAnalyzer` interface + `AbstractReportAnalyzer` (Template Method); `ReportFormatReader` + `AbstractLineReader` |
| Modularity | 5 packages: `upload`, `analysis`, `processing`, `result`, `model`; each depends only on `model` and on interfaces |
| Encapsulation | `MedicalReport` is immutable with private fields; repositories hide their concurrent maps |
| New category without changing code | `UrinalysisAnalyzer` was added and registered in `MedicalReportApp`. No other class changed |
| Concurrency | `ConcurrentReportProcessor` runs one `Callable` per report on a fixed `ExecutorService` (`invokeAll`) |
