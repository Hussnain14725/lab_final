# SCD Lab – Software Construction & Development

| Folder | Question | Main topics |
|---|---|---|
| [Q1-EventRegistration](Q1-EventRegistration) | Event Registration System | modular design, ExecutorService, CompletableFuture, producer-consumer, locks, TDD, JUnit, CI/CD |
| [Q2-ResumeScreening](Q2-ResumeScreening) | AI Resume Screening (refactoring) | code smells, OO refactoring, defensive programming, EP/BVA, mocks/stubs/spies, integration tests, static analysis |
| [Q3-MedicalReportAnalysis](Q3-MedicalReportAnalysis) | AI Medical Report Analysis | interfaces/abstract classes, modularity, thread pools, integration demo, class diagram |

Requirements: JDK 17 and Maven 3.9+.

```bash
cd Q1-EventRegistration     && mvn clean verify && java -jar registration/target/event-registration.jar
cd Q2-ResumeScreening       && mvn clean verify && java -jar target/resume-screening-2.0.0.jar
cd Q3-MedicalReportAnalysis && mvn clean verify && java -jar target/medical-report-analysis-1.0.0.jar
```

## CI/CD

[.github/workflows/ci.yml](.github/workflows/ci.yml) runs on every push (all branches) and on
pull requests to `main`. For each of the three projects it:

1. sets up JDK 17 with a Maven cache,
2. runs `mvn verify` (compile → unit tests → package → integration tests → coverage),
3. runs PMD static analysis,
4. runs the demo jar,
5. runs SonarCloud analysis if the `SONAR_TOKEN` secret is set,
6. uploads test reports, coverage and the jar as build artifacts.

## Git workflow

* `main` holds only merged, tested work.
* Each piece of work is done on its own branch and merged with `--no-ff`, so the branch stays visible in the history:
  `feature/session-capacity`, `feature/registration-records`, `feature/async-processing`,
  `refactor/resume-screening`, `feature/medical-report-analysis`.
* Commit messages follow *Conventional Commits* (`feat:`, `test:`, `refactor:`, `docs:`, `chore:`).
* The TDD feature has separate **RED**, **GREEN** and **REFACTOR** commits.

Every push triggers the pipeline; results are in the repository's **Actions** tab.
