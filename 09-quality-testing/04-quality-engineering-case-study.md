# Quality Engineering Case — Safe Offline Checkout Release

## Risk statement
A checkout flow supports cached cart display, offline edits, payment authorization, and eventual order confirmation. The highest risks are duplicate charge/order, stale price or inventory, lost user intent, account leakage, and a false success state. Test design begins with these invariants, not a target coverage percentage.

## Contracts to define
- Cart edits may be local drafts; payment/order confirmation requires authoritative server acknowledgement.
- Every checkout attempt has a stable idempotency key and a documented scope/retention period.
- Price, tax, promotion, and inventory are revalidated by the server at commitment.
- A timeout after server commit is ambiguous; retry must reconcile the same operation, not create a new order.
- Account switching cannot move a pending checkout to another identity.
- UI never reports payment success based solely on request dispatch.

## Layered validation
**Domain unit tests:** totals, promotion eligibility, state transitions, and validation rules.

**Repository/database integration tests:** local cart persistence, transactional outbox, cursor/version updates, migration from every supported schema.

**API contract tests:** idempotency, version conflicts, typed errors, duplicate requests, and server response compatibility.

**Coroutine/Flow tests:** cancellation, retry budget, stale response ordering, virtual-time backoff, and hot-flow collection.

**UI/instrumented tests:** accessibility, disabled/repeated submit, process recreation, navigation and lifecycle.

**End-to-end tests:** success, declined payment, lost response after commit, offline restart, account switch, and server reconciliation.

## Determinism and flakiness
Inject dispatchers, clocks, random sources, and retry policies. Use one shared TestCoroutineScheduler when multiple test dispatchers participate in a scenario. Avoid arbitrary sleeps. Wait for observable state or controlled gates. A fake is useful when it models a contract; it is dangerous when it silently assumes server behavior that needs contract tests.

When a test flakes, capture failure frequency and environment, identify shared mutable state, scheduler races, external dependencies, and cleanup leaks. Quarantining can protect CI temporarily, but it must have an owner and expiry; do not normalize permanent quarantine.

## Release gates
Gate on critical journey tests, migration compatibility, crash/ANR regression, security checks, artifact integrity, and cohort-specific performance. Match gate strictness to change risk. A green suite is evidence, not proof; monitor leading indicators and retain rollback/kill-switch paths.

## Worked failure
A test passes locally but fails in CI because a stateIn(WhileSubscribed) flow never starts: the test reads value without establishing a collector, and no upstream subscription exists. Fix the test by collecting during the assertion or explicitly testing the intended sharing policy; do not add a sleep.

## Interview answer
"I derive tests from failure impact and domain invariants. I use fast deterministic policy tests, real adapter and migration tests, API contract tests for server guarantees, and a small number of critical end-to-end journeys. I treat CI flakiness as a reliability problem with an owner, not as noise."

## Exercise
Write the failure matrix for offline checkout and mark which layer can actually prove each guarantee. Identify server-side properties that a mobile fake cannot establish.

**Validation:** test strategy case study; no test suite was run.