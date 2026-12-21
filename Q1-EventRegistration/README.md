# Q1 – Event Registration System

Java 17 / Maven project that processes many conference registrations at once without
ever overbooking a session.

## Build, test, run

```bash
mvn clean verify                                  # all modules: compile + JUnit tests + jars + JaCoCo coverage
java -jar registration/target/event-registration.jar   # concurrent registration demo (runnable fat jar)
mvn pmd:check pmd:cpd-check                       # static analysis
```

## a) Design: Maven modules, cohesion, coupling

The project is a **multi-module Maven build**. Each business area is its own module (its own
`pom.xml`, jar and tests), so the compiler itself stops a module from using classes it does not declare
as a dependency.

```
Q1-EventRegistration/          parent POM (packaging pom)
├── participant/    eventreg-participant    participant registration          (no module dependencies)
├── session/        eventreg-session        session management + capacity     (no module dependencies)
├── record/         eventreg-record         registration records              (no module dependencies)
└── registration/   eventreg-registration   registration service, async processing, app
                                            (depends on participant, session, record)
```

| Module / package | Responsibility | Main classes |
|---|---|---|
| `participant` | who may register | `Participant` (validated, immutable record), `ParticipantRegistry` |
| `session` | sessions and their seats | `Session` (capacity + lock), `SessionManager`, `SeatReservation` |
| `record` | proof of registration | `RegistrationRecord`, `RegistrationRecordStore` |
| `registration` → `registration` | the business rule for one request | `RegistrationService`, `RegistrationRequest/Result/Status` |
| `registration` → `processing` | concurrency: producer-consumer pipeline | `RegistrationProcessor`, `NamedThreadFactory` |
| `registration` → `app` | wiring + demo | `EventRegistrationApp` |

* **High cohesion**: each module does one job (e.g. only `session` knows about capacity).
* **Low coupling**: `participant`, `session` and `record` do not depend on each other at all
  (enforced by Maven); only `RegistrationService` combines them, and it receives them through its
  constructor (dependency injection, also lets the tests pass a fixed `Clock`).

## b) Concurrency and asynchronous programming

| Requirement | Implementation |
|---|---|
| ExecutorService / thread pool | consumers: `Executors.newFixedThreadPool` in `RegistrationProcessor`; producers: a second pool in the demo |
| CompletableFuture | `submit()` returns `CompletableFuture<RegistrationResult>`; `submitAll()` joins with `allOf`; demo chains `supplyAsync → thenCompose → thenApply` |
| Producer-Consumer | bounded `ArrayBlockingQueue`; producers `put()` (block when full = back-pressure), consumers `take()`; shutdown with poison pills |
| Locks / semaphores | `Session.reserve()` does duplicate check + capacity check + seat assignment inside one `ReentrantLock`, so there is no check-then-act race |

### Demo output (shortened)

```
[consumer-4] P39   -> CLOUD-201 : SESSION_FULL
[consumer-3] P999  -> AI-101    : UNKNOWN_PARTICIPANT
[consumer-1] P1    -> NOPE-404  : UNKNOWN_SESSION

================ REGISTRATION SUMMARY ================
CONFIRMED            30
DUPLICATE            1
SESSION_FULL         54
...
SEC-301    Lab: Secure Coding                      5/ 5 seats  (records: 5)
CLOUD-201  Workshop: Cloud Native Java            15/15 seats  (records: 15)
AI-101     Keynote: AI in Software Engineering    10/10 seats  (records: 10)
```

87 requests from 6 producer threads, handled by 4 consumer threads: each session is filled
exactly to capacity and never beyond it.

## c) Testing and TDD

* TDD (Red-Green-Refactor) for the **session capacity** feature: see [docs/TDD.md](docs/TDD.md).
* Tests (`<module>/src/test/java`), 26 in total; results in [docs/TEST_RESULTS.md](docs/TEST_RESULTS.md):
  * `RegistrationRecordStoreTest`: per-session counts, snapshot is read-only, 1000 concurrent adds
  * `SessionTest`: valid seat, duplicate, capacity boundary (capacity, capacity+1), 200 threads racing for 25 seats
  * `RegistrationServiceTest`: valid registration + record, duplicate, capacity limit, unknown participant/session
  * `RegistrationProcessorTest`: 300 concurrent requests → exactly 25 confirmed, 50 concurrent duplicates → 1 confirmed, closed processor, failure → exceptional future
  * `ParticipantTest`: input validation
* Code quality: see [docs/CODE_QUALITY.md](docs/CODE_QUALITY.md).

## d) Build automation and CI/CD

* Parent `pom.xml`: module list, shared plugins: compiler (Java 17), surefire (tests), jar,
  JaCoCo (coverage for SonarQube), PMD. `registration/pom.xml` adds the shade plugin, which packages
  all modules into one runnable jar with `Main-Class`.
* GitHub Actions: [`../.github/workflows/ci.yml`](../.github/workflows/ci.yml) runs
  `mvn verify` for every push on every branch.
* Git branches and commits: see the root [README](../README.md#git-workflow).
