# Mobile Test Strategy

## 1. Choose tests by risk and boundary

| Test type | Best at validating | Typical cost |
|---|---|---|
| Unit | Deterministic business rules and transformations | Low |
| Integration | Real collaboration across storage/network adapters | Medium |
| UI/instrumented | User-visible behavior and platform integration | Higher |
| Contract | Compatibility between independently deployed components | Medium |
| End-to-end | Critical journey across major system boundaries | High |
| Macrobenchmark | Performance of representative user journeys | Higher |

A pyramid is a heuristic, not a quota. Add tests where failures are expensive and where the boundary can be validated reliably.

## 2. Test behavior, not implementation

Prefer asserting observable outcomes and public contracts. Excessive mocking of internal collaborators makes refactoring expensive while providing weak confidence. Use fakes for deterministic control and real implementations for integration boundaries where behavior matters.

## 3. Determinism

Control sources of nondeterminism: clock and time zone, coroutine dispatchers and virtual time, randomness and generated IDs, network responses and ordering, database state and migrations, device locale/font scale/permissions/API level, and background scheduling/lifecycle transitions.

A flaky test signals uncontrolled dependencies, race conditions, or unstable test environment. Quarantine only as temporary containment with an owner and expiry.

## 4. Release confidence

~~~mermaid
flowchart TD
    A[Change] --> B[Static checks and unit tests]
    B --> C[Integration and contract tests]
    C --> D[UI and critical journey tests]
    D --> E[Build signed release artifact]
    E --> F[Internal / staged rollout]
    F --> G[Monitor crash, ANR, latency, business signals]
    G --> H{Healthy?}
    H -->|Yes| I[Expand rollout]
    H -->|No| J[Halt, rollback or hotfix]
    J --> K[Root cause and regression test]
~~~

## 5. Quality metrics

Use actionable metrics: crash-free users/sessions, ANR rate, startup and critical interaction latency, release regression and rollback frequency, escaped defect severity, time to detect/mitigate, flaky-test rate, CI feedback time, and critical-journey failure rate.

Segment by app version, device/API, geography, and cohort where privacy permits. Avoid vanity coverage percentages without risk context.

## 6. Interview scenario

**A team has 8,000 tests but releases still regress.**

Inspect test distribution, signal quality, flakiness, environment fidelity, missing integration contracts, release observability, and rollout policy. Map incidents to untested boundaries. Improve the highest-risk gaps first; do not simply demand more unit tests.

## References
- [Android testing fundamentals](https://developer.android.com/training/testing/fundamentals)
- [Test apps on Android](https://developer.android.com/training/testing)
- [Macrobenchmark](https://developer.android.com/topic/performance/benchmarking/macrobenchmark-overview)
