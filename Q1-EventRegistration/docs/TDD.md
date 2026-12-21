# TDD: Red-Green-Refactor for "session capacity"

**Feature:** a session must reject new participants once it is full, must not register the
same participant twice, and must stay correct when many threads register at once.

The test class that drove the feature is
`session/src/test/java/edu/scd/eventreg/session/SessionTest.java`.
Each step is one commit on the `feature/session-capacity` branch, so the cycle can be replayed with
`git checkout <commit> && mvn test`. The outputs below were captured that way.

---

## 1. RED: write the failing tests first

Commit: `build(q1): multi-module Maven layout; test(session): failing tests for capacity and duplicates (RED)`

The five tests in `SessionTest` were written against a stub, so the code compiled but the behaviour was missing:

```java
public SeatReservation reserve(String participantId) {
    return SeatReservation.RESERVED;          // stub: always says yes
}
public int registeredCount() {
    return 0;                                 // stub
}
```

`mvn test` on this commit:

```
[ERROR] Failures:
[ERROR]   SessionTest.concurrentReservationsNeverExceedCapacity:77 expected: <25> but was: <200>
[ERROR]   SessionTest.rejectsDuplicate:35 expected: <ALREADY_REGISTERED> but was: <RESERVED>
[ERROR]   SessionTest.rejectsWhenFull:46 expected: <SESSION_FULL> but was: <RESERVED>
[ERROR]   SessionTest.reservesSeatWhenAvailable:25 expected: <1> but was: <0>
[ERROR] Tests run: 5, Failures: 4, Errors: 0, Skipped: 0
[INFO] BUILD FAILURE
```

(`capacityMustBePositive` already passes because the constructor guard was written together with the stub.)

## 2. GREEN: the simplest code that passes

Commit: `feat(session): enforce capacity and reject duplicate registrations (GREEN)`

```java
public synchronized SeatReservation reserve(String participantId) {
    if (attendees.contains(participantId)) return SeatReservation.ALREADY_REGISTERED;
    if (attendees.size() >= capacity)       return SeatReservation.SESSION_FULL;
    attendees.add(participantId);
    return SeatReservation.RESERVED;
}
```

`mvn test` on this commit:

```
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

## 3. REFACTOR: improve the design, tests stay green

Commit: `refactor(session): replace synchronized with an explicit ReentrantLock; add SessionManager (REFACTOR)`

* Replaced `synchronized` with an explicit **fair `ReentrantLock`** (`lock()` / `try` / `finally unlock()`),
  as the assignment asks for locks; fairness stops early threads from starving late ones.
* `registeredCount()` also reads under the same lock, and `remainingSeats()` reuses it.
* Javadoc explains why the three steps must sit inside one lock (no check-then-act race).
* Added `SessionManager` to create and look up sessions.

`mvn test` on this commit:

```
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

After refactoring, `RegistrationService` and `RegistrationProcessor` were built on top of the
tested `Session`, with their own tests written alongside. Every later commit in the history
builds and passes its tests.
