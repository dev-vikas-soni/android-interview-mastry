# Coroutines & Flow — Interview Scenarios

These are discussion prompts, not API-name quizzes. In every answer, clarify product semantics first, then explain ownership, cancellation, failure, concurrency, tests, and production signals.

## 1. Search requests return out of order

**Prompt:** A slow earlier request overwrites a later query.

Clarify whether the contract is latest-query-wins, whether debounce is required, and whether the HTTP client cooperates with cancellation.

**Strong answer:** "I would model query input as a StateFlow and derive results with debounce, distinctUntilChanged, and flatMapLatest. The new query cancels collection of the previous request. I would represent Loading, Content, Empty, and Error explicitly, and make the repository main-safe. Cancellation only prevents stale publication if the underlying client cooperates; for a dependency that can ignore cancellation, I would also guard the state update with a request generation or ID. I would test virtual-time debounce and deliberately complete request B before request A."

Follow-ups: What if server work continues after client cancellation? What if results should be cached? What if requests are non-cancellable side effects?

## 2. Dashboard has independent panels

Profile, recommendations, and promotions load concurrently; one failure should not blank all panels. Clarify which data is mandatory and which is optional.

**Strong answer:** "I would use structured concurrency and run independent calls concurrently. For optional panels I would map expected failures to explicit panel state while rethrowing CancellationException. A supervisor boundary can prevent one child failure from automatically cancelling siblings, but it does not consume exceptions. If profile is mandatory, its failure should fail the screen-level operation or produce a defined blocking state. I would give each panel independent loading/content/error state so one retry does not reload every section."

Discuss latency budgets, cached content, retries, and whether one panel can update independently.

## 3. Duplicate API requests after navigation

Investigate multiple collectors of a cold Flow, multiple ViewModel instances, repeated effect keys, duplicated events, or multiple owners invoking the repository.

**Strong answer:** "I would trace request IDs and identify whether the duplicate comes from two collectors, two state holders, a repeated effect, or a repository method called from more than one event path. I would share upstream work only if the consumers genuinely share lifetime, using stateIn/shareIn at the correct owner. I would not add a global cache before defining account scope, invalidation, and freshness."

## 4. Upload must survive screen exit

Clarify whether work must survive screen exit, process death, reboot, force-stop, and account switch. A ViewModel scope is usually too short for durable work.

**Strong answer:** "I would persist the upload operation and its stable ID before scheduling. I would use WorkManager for deferrable durable work, or evaluate a foreground service for immediate user-visible ongoing work under current platform rules. The worker would be idempotent, checkpointable where possible, and bound to the originating account. A timeout after server commit is ambiguous, so the same idempotency key must be retried and deduplicated by the server. I would test process death, network loss, duplicate scheduling, sign-out, and server-success/client-crash."

## 5. Flow pipeline leaks memory

Inspect unbounded buffers, replay cache, never-ending upstream in application scope, collectors retaining UI, and high-frequency emissions.

**Strong answer:** "I would first distinguish retained objects from allocation churn. I would inspect the Job/collector lifetime, replay and buffer sizes, and the reference path to any retained screen. I would verify that lifecycle stop cancels the collector and that a shared upstream stops according to its SharingStarted policy. Then I would bound buffers/replay and test cancellation and backpressure rather than simply moving the Flow to an application scope."

Use heap/allocation profiling to distinguish retained collectors from transient allocation churn.

## 6. Cancellation is swallowed

A catch(Throwable) or broad runCatching can convert CancellationException into an ordinary error and allow stale work to continue.

**Strong answer:** "I would rethrow CancellationException before mapping expected failures, keep work in structured scopes, and avoid retrying cancellation. I would test cancellation during debounce, network wait, parsing, and persistence, and assert that cleanup runs and no later state update occurs. I would also inspect repository and adapter layers because a lower layer can accidentally translate cancellation into a retryable network failure."

## 7. SharedFlow event disappears

Clarify replay, buffer, overflow, and collector lifecycle. SharedFlow is a hot broadcast abstraction, not durable exactly-once delivery.

**Strong answer:** "I would first decide whether this is ephemeral UI feedback or a business event. A snackbar can be dropped or replayed according to an explicit UI policy. A payment confirmation or required navigation outcome should be reconstructable from durable state, not depend on a collector being active at the exact time an event is emitted. If acknowledgement matters, persist the event/state and model consumption explicitly."

## 8. StateFlow, SharedFlow, Channel, or cold Flow?

| Primitive | Useful mental model | Main trade-off |
|---|---|---|
| Cold Flow | A computation/stream per collector | Multiple collectors can repeat upstream work |
| StateFlow | Current state snapshot | Conflates equal/latest state; not an event log |
| SharedFlow | Broadcast with configured replay/buffer | Delivery depends on replay, subscribers and overflow policy |
| Channel | Point-to-point queue/hand-off | Ownership and buffering/consumer lifecycle must be explicit |

Do not claim any of these provides durable exactly-once delivery across process death. Persist important domain events and use acknowledgement/reconciliation where required.

## 9. Staff-level answer structure

1. Clarify product semantics and lifecycle requirements.
2. State invariants: latest wins, every event matters, partial success, ordering, etc.
3. Draw scope and data-flow ownership.
4. Explain cancellation, failure, retry, and concurrency limits.
5. Define deterministic tests for timing, lifecycle, and failure.
6. Add production observability and rollout/rollback criteria.
7. Explain which guarantees are client-side and which require backend support.

## Practice prompts

Explain a deadlock caused by runBlocking on Main; design bounded parallel fan-out; debug a hot Flow that never completes; model a retrying upload; and compare StateFlow, SharedFlow, Channel, and cold Flow for explicit delivery semantics.
## 10. Worked scenario: search races with cache and network

**Situation:** The user types "cat", then "cater". The cache returns immediately, network request A is slow, request B is fast, and the user navigates away.

A strong design makes the product contract explicit:
- Query input is normalized before distinctUntilChanged if whitespace/case should be equivalent.
- Debounce reduces request volume but does not guarantee ordering or server cancellation.
- flatMapLatest expresses latest-query-wins for collection.
- Cache and network results need an explicit precedence rule: stale-while-revalidate, network-wins, or cache-only.
- Attach a query/request identity to results so a non-cooperative dependency cannot publish stale data.
- UI collection is lifecycle-aware; upstream lifetime is determined by the ViewModel and SharingStarted policy.
- Tests complete B before A, stop/restart collection, and assert no stale A result is rendered.

## 11. Worked scenario: fan-out with partial failure

**Situation:** A home screen needs account data (mandatory), recommendations (optional), and promotions (optional). Recommendations may fail without blocking promotions.

Do not use a single broad runCatching around every await: it catches CancellationException too. Prefer a cancellation-aware helper:

~~~kotlin
suspend fun <T> optionalResult(block: suspend () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (failure: IOException) {
        Result.failure(failure)
    }
~~~

Use supervisorScope only if sibling independence is intended. Map expected optional failures into panel state; unexpected failures should remain visible to error reporting. Mandatory account failure follows a separate screen-level policy. A strong candidate also discusses deadlines, bounded concurrency, caching, and per-panel retry.

## 12. Worked scenario: callback source leaks after navigation

**Situation:** A Bluetooth or location listener keeps firing after a screen closes.

Trace ownership from UI collector to adapter. Use callbackFlow with awaitClose to unregister, then test that cancelling the collector unregisters exactly once. Decide whether the source should be shared at repository/application level when multiple screens need it; do not register one hardware listener per collector without considering resource cost. If values are snapshots, conflate may be appropriate; if every measurement matters, use a bounded queue and define overload behavior.

## 13. Worked scenario: event emitted while no UI collector exists

**Situation:** A ViewModel emits a SharedFlow event while the app is backgrounded.

A replay-zero SharedFlow does not queue the event for a future subscriber when there are no subscribers. Increasing extraBufferCapacity does not turn it into a durable offline queue. Decide whether the event is ephemeral UI feedback or a business outcome. For business outcomes, persist state and reconstruct UI from it; for a transient snackbar, define whether dropping or replaying is acceptable and guard against duplicate presentation.

## 14. Staff-level trade-off questions

**Would you use an application scope to avoid duplicate network calls?** Not without defining ownership, cancellation, account isolation, cache invalidation, and failure policy. Share work at the narrowest owner whose lifetime matches the product requirement.

**Can flatMapMerge solve slow requests?** It increases concurrency up to a limit; it does not guarantee rate limiting, preserve input order, or make a backend faster. Bound concurrency and resource usage, and measure tail latency.

**Can SharedFlow guarantee exactly-once delivery?** No. It is in-memory broadcast with replay/buffer semantics. Durable delivery and acknowledgement require persisted state and an idempotent consumer/protocol.

**What evidence would you collect in production?** Request IDs, scope/owner identity, subscription count/churn, queue/drop counters, cancellation reason, retry attempt, latency percentiles, and lifecycle transition. Avoid logging tokens, query contents, or personal data unnecessarily.
