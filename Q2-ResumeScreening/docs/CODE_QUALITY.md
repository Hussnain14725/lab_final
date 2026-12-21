# Code-quality analysis

## Tool and setup

Static analysis uses **PMD 7.0** (`maven-pmd-plugin` 3.22.0) with PMD's **quickstart** ruleset (the
recommended general-purpose Java rules) and **CPD** copy-paste detection (minimum 40 tokens).
It runs inside `mvn verify`, so the build and the GitHub Actions pipeline **fail on any violation**.

```bash
mvn verify                 # tests + PMD + CPD
mvn pmd:pmd pmd:cpd        # HTML/XML reports in target/site/pmd.html, target/pmd.xml, target/cpd.xml
```

SonarQube can be run as well (`mvn sonar:sonar`, see the root README). The JaCoCo coverage file it
needs is already produced by `mvn verify`.

## Results: legacy vs refactored (same rules)

| | Legacy `legacy-src/ResumeScreener.java` | Refactored `src/main/java` |
|---|---|---|
| PMD rule violations | **40** | **0** |
| CPD duplicated blocks | **1** (scoring logic in `screen()` and `rescore()`) | **0** |
| Unit + integration tests | 0 | 100 (94 unit + 6 integration), all passing |

### Legacy violations by rule (measured)

| Count | PMD rule | What it means here | Fixed by |
|---:|---|---|---|
| 20 | ControlStatementBraces | `if`/`for` without braces | consistent braces everywhere |
| 6 | LiteralsFirstInComparisons | `degree.equals("PhD")` can throw NPE | `Qualification` enum, no string comparison |
| 4 | UseLocaleWithCaseConversions | `toLowerCase()` without `Locale` | `toLowerCase(Locale.ROOT)` |
| 3 | LooseCoupling | fields declared as `ArrayList` instead of `List` | interfaces as types |
| 3 | ForLoopCanBeForeach | index loops over arrays | streams / for-each |
| 1 | EmptyCatchBlock | `catch (Exception e) { // ignore }` | typed exceptions that are rethrown or logged |
| 1 | CloseResource | `BufferedReader` is never closed | `Files.readString` (nothing to close) |
| 1 | UseUtilityClass | class has only static methods | real objects with injected collaborators |
| 1 | NoPackage | class in the default package | `edu.scd.resume.*` packages |

CPD found the duplicated scoring block (3 lines / 50 tokens of copied `if/else` ladders). It is
removed by the `ScoringRule` strategies.

### Issues PMD found in the first refactored draft (fixed)

The refactored code was also checked, and the analysis found real problems that were then fixed:

| Rule | Where | Fix |
|---|---|---|
| PreserveStackTrace | `ResumeFileLoader`: `NoSuchFileException` turned into `IncompleteResumeException` without its cause | new constructor `IncompleteResumeException(id, msg, cause)`, cause passed on |
| PreserveStackTrace | `SectionResumeParser`: `NumberFormatException` cause lost | same |
| GuardLogStatement | `ResumeScreeningService.screenAll`: parameterised log call built its argument array even when WARNING is off | wrapped in `if (LOG.isLoggable(Level.WARNING))` |
| (javac `-Xlint`) serial | exception classes without `serialVersionUID` | added |

After these fixes: **0 violations**.

### Rule kept on purpose

`ResumeScreeningService` takes six constructor parameters (Sonar would report `java:S107`). They are
the injected collaborators that make the class testable with mocks, so this is a deliberate design choice;
the code says so in a `@SuppressWarnings("java:S107")` comment.
