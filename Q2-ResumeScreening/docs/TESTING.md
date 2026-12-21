# Testing: design, test doubles, integration

Run everything: `mvn clean verify`
(unit tests via Surefire → `target/surefire-reports`, integration tests via Failsafe → `target/failsafe-reports`,
coverage → `target/site/jacoco/index.html`).

## 1. Test classes

| Class | Kind | What it covers |
|---|---|---|
| `validation/CandidateValidatorTest` | unit, EP + BVA | name, email, phone, null candidate, all-errors message |
| `validation/ResumeValidatorTest` | unit, EP + BVA | supported/unsupported formats, empty, size limits |
| `parser/SectionResumeParserTest` | unit | sections, missing sections, bad experience |
| `evaluation/ScoringRulesTest` | unit, BVA | experience bands, skill share, qualification points, normalisation |
| `service/ResumeScreeningServiceTest` | unit with **mocks, stub, spy** | interactions, fail-fast, AI failure, threshold boundary, fail-safe batch |
| `integration/ResumeScreeningIT` | **integration** | real loader → validators → parser → scorer → AI → audit, using real temp files |

## 2. Equivalence partitioning (EP)

| Input | Valid classes | Invalid classes |
|---|---|---|
| Name | 1–100 non-blank chars | null, `""`, whitespace, >100 chars |
| Email | `a@b.com`, `first.last+tag@uni.edu.pk` | null, `""`, no `@`, no domain, no TLD, contains space |
| Phone | 10–15 digits, optional leading `+` | non-digits (`0300-123456`), only `+`, too short, too long |
| File type | `.pdf`, `.docx`, `.txt` (any case) | `.exe`, `.png`, `.doc`, no extension, trailing dot, null |
| Resume content | non-blank text | null, `""`, only whitespace |
| Experience text | integer ≥ 0 | non-numeric, decimal, negative, missing |
| AI response | 0.0 – 1.0 | < 0, > 1, NaN, exception |

## 3. Boundary-value analysis (BVA)

| Boundary | Values tested | Expected |
|---|---|---|
| Name length (max 100) | 1, 99, **100**, **101** | valid, valid, valid, invalid |
| Phone digits (10–15) | **9**, **10**, 11, 14, **15**, **16** | invalid, valid, valid, valid, valid, invalid |
| Resume size (max 1 MiB) | 0, 1, MAX-1, **MAX**, **MAX+1** | incomplete, ok, ok, ok, too large |
| Experience bands | 0, 1, 2, 3, 5, 6, 40 | 0, 10, 10, 20, 20, 30, 30 points |
| Shortlist threshold 60 | final score **59**, **60**, 62, 0, 80 | REJECTED, SHORTLISTED, SHORTLISTED, REJECTED, SHORTLISTED |
| AI score range | -0.01, 1.01, NaN | MANUAL_REVIEW |

## 4. Test doubles (`ResumeScreeningServiceTest`)

| Double | Object | Example |
|---|---|---|
| **Mock** | `ResumeParser`, `AiEvaluator`, `RuleBasedScorer` (`@Mock`) | `when(aiEvaluator.evaluate(...)).thenThrow(new AiEvaluationException(...))`; `verifyNoInteractions(parser, aiEvaluator)` for fail-fast; `InOrder` to check parser is called before the AI |
| **Stub** | `StubAiEvaluator` (hand-written) | always returns `1.0`; used where only a fixed AI answer is needed (`worksWithHandWrittenStub`) |
| **Spy** | `InMemoryAuditTrail` (`@Spy`) | real object that really stores events, **and** Mockito verifies its calls: `verify(audit, times(3)).record(eq("C10"), captor.capture(), anyString())` → `[RECEIVED, PARSED, SHORTLISTED]` |

Example: the parser → AI interaction

```java
ScreeningResult result = service.screen(validApplication("C1"), JOB);

InOrder order = inOrder(parser, aiEvaluator);
order.verify(parser).parse(eq("C1"), any(Resume.class));
order.verify(aiEvaluator).evaluate("C1", PARSED, JOB);
assertEquals(74, result.score());          // 80 * 0.8 + 0.5 * 20
```

## 5. Integration tests (`ResumeScreeningIT`)

No test doubles. Resumes are written to a JUnit `@TempDir` and loaded with the real `ResumeFileLoader`.

| Test | Modules involved | Expected |
|---|---|---|
| `strongCandidateIsShortlistedEndToEnd` | loader, validators, parser, scorer, AI, audit | SHORTLISTED, score 98, audit `RECEIVED→PARSED→SHORTLISTED` |
| `weakCandidateIsRejectedEndToEnd` | same | REJECTED |
| `parserFailureFlowsThroughToAuditTrail` | parser → service → audit | `IncompleteResumeException`, last audit event `REJECTED_INVALID` |
| `aiFailureWithRealComponentsGoesToManualReview` | parser → AI → service | MANUAL_REVIEW |
| `missingFileIsReportedAsIncompleteResume` | loader | `IncompleteResumeException` |
| `mixedBatchIsProcessedFailSafe` | full batch | `[SHORTLISTED, INVALID, INVALID, REJECTED]` |

## 6. Results

**100 tests, 0 failures** (94 unit + 6 integration). The per-class table generated from the
Surefire/Failsafe reports is in [TEST_RESULTS.md](TEST_RESULTS.md). The demo's console output is in
[demo-output.txt](demo-output.txt). Line coverage per class: `target/site/jacoco/index.html` after `mvn verify`.
