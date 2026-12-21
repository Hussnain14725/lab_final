# Test execution results

Generated from the Surefire/Failsafe XML reports
after `mvn clean verify` on 2026-12-21 09:58 (java version "17.0.12" 2024-07-16 LTS).

| Test class | Kind | Tests | Failures | Errors | Skipped | Time (s) |
|---|---|---:|---:|---:|---:|---:|
| `ParticipantTest` | unit | 8 | 0 | 0 | 0 | 0.098 |
| `RegistrationRecordStoreTest` | unit | 3 | 0 | 0 | 0 | 0.058 |
| `RegistrationProcessorTest` | unit | 5 | 0 | 0 | 0 | 0.108 |
| `RegistrationServiceTest` | unit | 5 | 0 | 0 | 0 | 0.012 |
| `SessionTest` | unit | 5 | 0 | 0 | 0 | 0.063 |
| **Total** | | **26** | **0** | **0** | **0** | |

**Static analysis in the same build:** PMD rule check ran in 5 module(s) and CPD
copy-paste check in 5 module(s): **0 violations, 0 duplications** (the build fails otherwise).

Maven summary:

```
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0
[INFO] Tests run: 10, Failures: 0, Errors: 0, Skipped: 0
[INFO] Reactor Summary for Event Registration System 1.0.0:
[INFO] Event Registration System .......................... SUCCESS [  0.782 s]
[INFO] Event Registration :: Participant registration ..... SUCCESS [  3.770 s]
[INFO] Event Registration :: Session management and seat capacity SUCCESS [  1.992 s]
[INFO] Event Registration :: Registration records ......... SUCCESS [  1.853 s]
[INFO] Event Registration :: Registration service, async processing and app SUCCESS [  2.265 s]
[INFO] BUILD SUCCESS
```
