# Code quality

## Tools

* **PMD 7.0** with the **quickstart** ruleset + **CPD** copy-paste detection (min. 40 tokens). Both run
  in every module during `mvn verify`, so the build and the GitHub Actions pipeline **fail on any violation**.
* **JaCoCo** coverage per module (`<module>/target/site/jacoco/index.html`), in the format SonarQube imports.
* **SonarQube** can be run on top: `mvn verify sonar:sonar -Dsonar.host.url=... -Dsonar.token=...`
  (see the root README). In CI it runs automatically when the `SONAR_TOKEN` secret is set.

## Result

| Module | PMD violations | CPD duplications |
|---|---:|---:|
| participant | 0 | 0 |
| session | 0 | 0 |
| record | 0 | 0 |
| registration | 0 | 0 |

## Issues found and fixed

| Found by | Issue | Fix |
|---|---|---|
| PMD `AvoidUsingVolatile` | `RegistrationProcessor` used a `volatile boolean closed` flag; two threads calling `close()` together could both send poison pills | `AtomicBoolean` with `compareAndSet(false, true)`: only the first caller shuts down |
| Concurrency review (TDD) | check-then-act race: two threads could both see a free seat and overbook | duplicate check, capacity check and seat assignment inside one `ReentrantLock` (see [TDD.md](TDD.md)) |
| Concurrency review | lock not released if an exception is thrown | `lock()` followed by `try { … } finally { unlock(); }` |
| Concurrency review | `InterruptedException` swallowed in the consumer loop | interrupt flag restored with `Thread.currentThread().interrupt()` |
| Thread-safety | shared `ArrayList`/`HashMap` | `ConcurrentHashMap`, `ConcurrentLinkedQueue`, lock-guarded `HashSet` |
| Clean code | errors printed with `System.out` | `java.util.logging`; `System.out` only in the demo `main` |
| Clean code | magic numbers in the demo | named constants |
| Testability | `Instant.now()` hard-coded | injected `java.time.Clock` (tests use a fixed clock) |
| Test quality | waiting for threads with `Thread.sleep` | `CountDownLatch` start gate and `Future.get()` / `CompletableFuture.join()` |
| Design | one Maven project with packages only | multi-module build: `participant`, `session`, `record` cannot depend on each other |
