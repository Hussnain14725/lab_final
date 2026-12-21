# Test execution results

Generated from the Surefire/Failsafe XML reports
after `mvn clean verify` on 2026-12-21 09:59 (java version "17.0.12" 2024-07-16 LTS).

| Test class | Kind | Tests | Failures | Errors | Skipped | Time (s) |
|---|---|---:|---:|---:|---:|---:|
| `ResumeScreeningIT` | integration | 6 | 0 | 0 | 0 | 0.151 |
| `ScoringRulesTest` | unit | 19 | 0 | 0 | 0 | 0.135 |
| `SectionResumeParserTest` | unit | 8 | 0 | 0 | 0 | 0.021 |
| `ResumeScreeningServiceTest` | unit | 18 | 0 | 0 | 0 | 1.329 |
| `CandidateValidatorTest$Email` | unit | 9 | 0 | 0 | 0 | 0.017 |
| `CandidateValidatorTest$Name` | unit | 7 | 0 | 0 | 0 | 0.014 |
| `CandidateValidatorTest$Phone` | unit | 13 | 0 | 0 | 0 | 0.025 |
| `CandidateValidatorTest` | unit | 0 | 0 | 0 | 0 | 0.071 |
| `ResumeValidatorTest` | unit | 20 | 0 | 0 | 0 | 0.042 |
| **Total** | | **100** | **0** | **0** | **0** | |

**Static analysis in the same build:** PMD rule check ran in 1 module(s) and CPD
copy-paste check in 1 module(s): **0 violations, 0 duplications** (the build fails otherwise).

Maven summary:

```
[INFO] Tests run: 94, Failures: 0, Errors: 0, Skipped: 0
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```
