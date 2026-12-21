# Code smells found and refactorings applied

Legacy code: [`legacy-src/ResumeScreener.java`](../legacy-src/ResumeScreener.java) (not built by Maven).
Refactored code: `src/main/java/edu/scd/resume/**`.

## Smells → refactorings

| # | Code smell (legacy) | Where | Refactoring technique | Result |
|---|---|---|---|---|
| 1 | **Long Method / God Method**: `screen()` reads the file, parses, validates, scores, calls the AI, decides and logs (~60 lines, 7 responsibilities) | `ResumeScreener.screen` | *Extract Method*, *Extract Class* | `ResumeScreeningService.screen()` is about 15 lines and delegates to `CandidateValidator`, `ResumeValidator`, `ResumeParser`, `RuleBasedScorer`, `AiEvaluator`, `AuditTrail` |
| 2 | **Duplicated Code**: scoring block copy-pasted in `screen()` and `rescore()` | both methods | *Extract Class* + *Replace Conditional with Polymorphism* (Strategy) | `ScoringRule` interface with `SkillMatchRule`, `ExperienceRule`, `QualificationRule`; combined once in `RuleBasedScorer` |
| 3 | **Primitive Obsession**: candidate stored as `String[6]` (`c[4]` = experience…), degree as `"PhD"` strings | `candidates` list | *Replace Array with Object*, *Replace Type Code with Enum* | `Candidate`, `Resume`, `ParsedResume`, `JobRequirements` types; `Qualification` and `ResumeFormat` enums |
| 4 | **Poor encapsulation / global mutable state**: `public static ArrayList` fields that anyone can change | class fields | *Encapsulate Field*, *Encapsulate Collection* | private `final` fields, immutable records, `List.copyOf` on output |
| 5 | **Tight coupling**: `new AIEngine()` inside the method, AI uses `Math.random()` | `screen()` | *Extract Interface*, *Dependency Injection* (constructor) | `AiEvaluator` interface; the service receives every collaborator in its constructor → mocks possible |
| 6 | **Swallowed exceptions**: `catch (Exception e) { // ignore }`, AI failure becomes score 0 | file read, AI call | *Replace Error Code with Exception* + exception hierarchy | `ScreeningException` → `InvalidCandidateException`, `IncompleteResumeException`, `UnsupportedFileFormatException`, `AiEvaluationException` |
| 7 | **Magic numbers / strings**: `60`, `10`, `30`, `".pdf"` | everywhere | *Replace Magic Number with Symbolic Constant* | threshold in `JobRequirements`, points in enums/rules, `MAX_SIZE_BYTES`, `MAX_NAME_LENGTH` |
| 8 | **String concatenation as a log** (`log = log + …`) | `log` field | *Introduce logging framework* | `java.util.logging` + structured `AuditTrail` / `AuditEvent` |

## OO principles applied

* **Abstraction**: interfaces `ResumeParser`, `AiEvaluator`, `ScoringRule`, `AuditTrail`; abstract base `ScreeningException`.
* **Encapsulation**: `Candidate` is a final class with private final fields and a `toString()` that omits email/phone (PII); records are immutable and copy their collections.
* **High cohesion**: one package per concern: `model`, `validation`, `parser`, `evaluation`, `audit`, `service`, `exception`.
* **Low coupling**: `service` depends on interfaces; `ScreeningServiceFactory` is the only place that names the concrete classes (composition root).

## Defensive programming

| Topic | Implementation |
|---|---|
| Candidate validation | `CandidateValidator`: id, name (1–100 chars), email regex, phone 10–15 digits; reports **all** problems in one exception |
| Resume validation | `ResumeValidator`: file type (pdf/docx/txt), empty/blank content, max 1 MiB |
| Incomplete resumes | `SectionResumeParser` throws `IncompleteResumeException` for missing *Skills*/*Experience*, non-numeric or negative experience |
| AI failures | any exception or out-of-range/NaN score from `AiEvaluator` → `MANUAL_REVIEW` (graceful degradation) |
| Exceptions vs assertions | **exceptions** for bad external input (users, files, AI); **`assert`** only for internal invariants that can only break through a programming error (`RuleBasedScorer`, `combine()` keep scores in 0..100). Assertions are on in tests (Surefire enables `-ea`). |
| `Objects.requireNonNull` | on constructor dependencies and public method arguments |
| Logging | `WARNING` for skipped applications and AI failures (with stack trace), `FINE` for audit events |
| Audit trail | every application gets `RECEIVED` → `PARSED` → `SHORTLISTED/REJECTED/MANUAL_REVIEW`, or `REJECTED_INVALID` with the reason |
| **Fail-fast** | `screen()` validates first and throws before the parser or AI is ever called (checked in tests with `verifyNoInteractions`) |
| **Fail-safe** | `screenAll()` turns each failing application into an `INVALID` result and continues with the rest of the batch |
