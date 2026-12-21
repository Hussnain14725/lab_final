# Q2 – AI-Based Resume Screening System (refactoring)

* `legacy-src/ResumeScreener.java`: the **original, hard-to-maintain code** (kept for comparison, not compiled by Maven).
* `src/main/java`: the **refactored** application.

## Build, test, run

```bash
mvn clean verify                                   # unit tests + integration tests (*IT) + jar + coverage
java -jar target/resume-screening-2.0.0.jar        # demo batch with valid and invalid applications
mvn pmd:check pmd:cpd-check                        # static analysis
```

## Structure

```
edu.scd.resume
├── model        Candidate, Resume, ParsedResume, JobRequirements, Application,
│                ResumeFormat, Qualification, ScreeningDecision, ScreeningResult
├── exception    ScreeningException (abstract) → InvalidCandidate / IncompleteResume /
│                UnsupportedFileFormat / AiEvaluation
├── validation   CandidateValidator, ResumeValidator
├── parser       ResumeParser (interface), SectionResumeParser, ResumeFileLoader
├── evaluation   ScoringRule (interface) + SkillMatch/Experience/Qualification rules,
│                RuleBasedScorer, AiEvaluator (interface), KeywordAiEvaluator
├── audit        AuditTrail (interface), InMemoryAuditTrail, AuditEvent
├── service      ResumeScreeningService (orchestration), ScreeningServiceFactory
└── app          ResumeScreeningApp (demo)
```

## Demo output

```
C1   SHORTLISTED    score= 90  rules=90, ai=0.90
C2   REJECTED       score= 17  rules=20, ai=0.04
C3   INVALID        score=  0  Unsupported resume format: 'sara.exe' (allowed: pdf, docx, txt)
C4   INVALID        score=  0  Invalid candidate: name is required; valid email is required; phone must have 10-15 digits
C5   INVALID        score=  0  Resume is missing the 'experience' section
C6   INVALID        score=  0  Resume is empty
C7   MANUAL_REVIEW  score= 50  AI evaluation failed: AI model received no skills to evaluate
```

followed by the full audit trail (`RECEIVED → PARSED → decision` for every candidate).

## Deliverables

| Deliverable | Where |
|---|---|
| 1. Refactored source | `src/main/java` |
| 2. Code smells + refactorings | [docs/REFACTORING.md](docs/REFACTORING.md) |
| 3. JUnit tests + results | `src/test/java`, [docs/TESTING.md](docs/TESTING.md), `target/surefire-reports` |
| 4. Test doubles | [docs/TESTING.md §4](docs/TESTING.md#4-test-doubles-resumescreeningservicetest), `ResumeScreeningServiceTest`, `StubAiEvaluator` |
| 5. Integration tests | `ResumeScreeningIT`, `target/failsafe-reports` |
| 6. Code-quality report | [docs/CODE_QUALITY.md](docs/CODE_QUALITY.md) |
