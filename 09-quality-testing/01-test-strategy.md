# Mobile Test Strategy

## 1. Risk-based test design

A test strategy should maximize confidence per unit of feedback time. The familiar pyramid is a heuristic, not a fixed ratio. Put deterministic business rules in fast tests, validate real adapters with integration tests, and reserve end-to-end tests for journeys whose cross-system behavior matters.

| Test | Proves | Typical failure caught |
|---|---|---|
| Unit | Policy and transformations | Incorrect business rule |
| Integration | Real adapter collaboration | SQL, serialization, HTTP mapping |
| Contract | Consumer/provider agreement | Breaking API/schema change |
| UI/instrumented | User-visible behavior/platform | Navigation, permission, semantics |
| End-to-end | Critical journey | Wiring and workflow defects |
| Performance | Timing/resource budget | Startup/jank regression |

## 2. Test behavior, not implementation

Prefer observable outcomes and stable contracts. Excessive mocks of internal collaborators couple tests to implementation and can make a broken system appear correct. Use fakes for deterministic stateful behavior and real implementations for integration boundaries where the behavior itself is under test.

Test invariants, not only examples. For pagination, assert no duplicates or gaps under defined conditions. For money, test rounding/currency rules. For sync, test idempotency and conflict outcomes. Property-based testing is useful when input space is large and invariants can be stated.

## 3. Determinism

Control clock/time zone, coroutine dispatchers and virtual time, random IDs, network responses/order, database state/migrations, locale/font scale/permissions/API level, and background scheduling. Tests should not depend on internet, wall-clock sleeps, shared mutable fixtures, or execution order.

A flaky test often reveals a race or hidden dependency. Quarantine only as temporary containment with an owner and expiry. Track flaky rate and time-to-fix; do not normalize permanent quarantine.

## 4. Coroutine and Flow testing

Use kotlinx-coroutines-test with injected dispatchers and a shared TestCoroutineScheduler. Prefer advanceUntilIdle/runCurrent/advanceTimeBy to real delays. For infinite streams, bound collection with take or launch a collector in backgroundScope. Ensure subscription begins before emitting into hot flows.

Test cancellation, exception propagation, retry policy, backpressure/conflation where relevant, and lifecycle stop/restart. Do not assert scheduler implementation details when the contract is emitted state/order.

## 5. Database and migration tests

Test schema migration from every supported historical version or use a defined migration test matrix. Validate data preservation, indexes/constraints, transaction atomicity, and downgrade policy if supported. A test that only creates the latest schema does not prove upgrade safety.

## 6. Contract and API tests

For network clients, validate serialization, required/optional fields, unknown enum values, error mapping, pagination, and backwards compatibility. For SDKs, compile consumer samples and validate public API. For internal module boundaries, architecture tests can enforce forbidden dependencies.

## 7. CI feedback design

Run cheap deterministic checks early; parallelize independent suites; keep critical integration checks mandatory before merge/release. Publish test reports and make failure ownership clear. Optimize the slowest feedback bottleneck based on measured queue and execution time, not by deleting valuable tests.

## 8. Release confidence

```mermaid
flowchart TD
 A[Change] --> B[Static checks and unit tests]
 B --> C[Integration and contract tests]
 C --> D[UI and critical journey tests]
 D --> E[Build release artifact]
 E --> F[Internal / staged rollout]
 F --> G[Monitor technical and business signals]
 G --> H{Healthy?}
 H -->|Yes| I[Expand rollout]
 H -->|No| J[Halt, rollback or hotfix]
 J --> K[Root cause and regression test]
```

## 9. Interview questions and answer signals

- **How many tests should be unit tests?** Choose by risk, speed, and boundary; pyramid is a heuristic.
- **Why can mocks reduce confidence?** They may validate expected calls while missing real integration behavior.
- **How test migrations?** Upgrade representative old schemas and assert data/invariants, not just latest schema creation.
- **How diagnose flaky tests?** Find uncontrolled time, concurrency, shared state, external services, and environment variation.
- **What belongs in CI?** Fast checks early, critical contract/integration gates, release artifact validation, and actionable ownership.

## 10. Staff scenario

A large app has thousands of tests but production regressions persist. Segment escaped defects by category and identify missing boundaries, flaky suites, and tests that only assert implementation. Add targeted contract/integration tests and production canaries. Measure escaped defect rate and feedback time rather than chasing coverage percentage.

## 11. Practice lab

Build a test matrix for an offline-first feature. Include reducer invariants, Flow cancellation, Room migrations, API contract fixtures, UI semantics, process restoration, and a Macrobenchmark journey. Introduce one flaky race and document how you diagnose and eliminate it.

## References
- [Android testing fundamentals](https://developer.android.com/training/testing/fundamentals)
- [Testing Kotlin coroutines](https://kotlinlang.org/api/kotlinx.coroutines/kotlinx-coroutines-test/)
- [Room migration testing](https://developer.android.com/training/data-storage/room/migrating-db-versions)

## 12. Senior-level interview answers

### “How do you choose the right test boundary?”

I start from the failure mode and the cheapest test that exercises the real contract. Pure policy belongs in fast unit tests; SQL, serialization, HTTP mapping and transaction behavior need integration tests with the real adapter; consumer/provider assumptions need contract tests; lifecycle, permissions and rendering need device/UI tests. A mock-heavy unit test cannot prove a Room query or R8 rule works. I keep a small number of end-to-end tests for critical cross-system journeys and use production signals to find gaps.

### “What does deterministic coroutine testing require?”

All test dispatchers should share one TestCoroutineScheduler. I inject dispatchers and clocks, use virtual time instead of sleeping, and ensure hot-flow collectors are subscribed before emission. I test cancellation and exception behavior as part of the contract. Infinite collectors need an explicit lifetime—such as backgroundScope or take—and must not leak into later tests. Advancing virtual time does not validate real thread scheduling or Android lifecycle integration; those require appropriate integration tests.

### “How do you test a Room migration safely?”

I create a database using each supported historical schema, insert representative rows, run the migration chain, and assert both schema and data invariants. I include indexes, foreign keys, nullability, defaults and edge cases. Creating only the latest schema tests entity definitions, not upgrade safety. I also test destructive migration policy explicitly; it should never be an accidental fallback for user data.

### “How do you respond to a flaky test?”

I treat flakiness as evidence of an uncontrolled dependency: wall clock, scheduling race, shared state, external network, environment variation or test order. I capture enough diagnostics to reproduce it, isolate the nondeterministic boundary, and fix the cause. Quarantine is temporary containment with owner and expiry, not a permanent way to keep CI green. I track flaky rate and time-to-repair.

### “Why is code coverage a weak quality target?”

Coverage shows which lines/branches executed, not whether assertions detect incorrect behavior or whether important failure modes were represented. I use coverage as a gap-finding signal, then prioritize invariants, mutation-sensitive assertions, boundary conditions, and escaped-defect patterns.

## 13. Test strategy precision

- A fake is a controlled implementation of a boundary; a mock primarily verifies interactions. Either can be useful, but the test should validate a meaningful contract.
- TestCoroutineScheduler controls test dispatchers using it; a separately created scheduler can make virtual-time ordering surprising.
- Room migration tests should use exported schemas and realistic historical data, not just instantiate the newest in-memory database.
- UI tests do not replace accessibility review with TalkBack, and screenshot tests do not prove semantics or behavior.
- Macrobenchmarks need controlled devices/build modes and repeated measurements; unit-test success is not performance evidence.

## 14. Staff test-strategy drills

### “A migration test passes on the latest schema. Is the database upgrade safe?”
No. I need exported historical schemas and representative data from supported prior versions, then run the full migration chain and assert schema, indexes, foreign keys and data invariants. I also test interrupted/failed upgrade behavior where the platform and migration design make it relevant. A test that creates only the newest schema proves creation, not upgrade compatibility.

### “How do you test a retrying coroutine deterministically?”
Inject the dispatcher/clock/backoff policy where appropriate, use one shared TestCoroutineScheduler, advance virtual time explicitly, and assert attempt count and terminal state. Test cancellation separately: cancellation should propagate and should not be classified as a retryable business failure. Avoid real sleeps and wall-clock assertions.

### “When is a fake better than a mock?”
When the contract has meaningful state or behavior—such as a repository, clock, transport or database boundary—a small fake often makes the scenario and invariant clearer. Mocks are useful for narrow interaction contracts, but verifying every internal call couples tests to implementation. Choose the test double that proves the externally meaningful behavior.
