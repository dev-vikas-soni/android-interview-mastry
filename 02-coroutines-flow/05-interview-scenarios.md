# Coroutines & Flow — Interview Scenarios

## 1. Search requests return out of order

**Prompt:** A slow earlier request overwrites a later query.

Clarify latest-wins semantics, debounce requirements, and whether cancellation reaches the HTTP client. Model query changes as a stream and use flatMapLatest when obsolete inner work should be cancelled. Ensure stale results cannot publish after a newer query. Test with virtual time and controllable fake responses.

Follow-ups: What if server work continues after client cancellation? What if results should be cached? What if requests are non-cancellable side effects?

## 2. Dashboard has independent panels

Profile, recommendations, and promotions load concurrently; one failure should not blank all panels. Define required versus optional data, launch independent operations concurrently, isolate optional failures, and represent partial success explicitly. A supervisor boundary prevents sibling cancellation but does not turn exceptions into values; each child needs a failure policy.

Discuss latency budgets, cached content, retries, and whether one panel can update independently.

## 3. Duplicate API requests after navigation

Investigate multiple collectors of a cold Flow, multiple ViewModel instances, repeated effect keys, duplicated events, or multiple owners invoking the repository. Share upstream work at the correct scope only when consumers genuinely share lifetime. Define cache invalidation and account boundaries before adding global caching.

## 4. Upload must survive screen exit

Clarify whether work must survive screen exit, process death, reboot, and force-stop. A ViewModel scope is usually too short for durable work. Persist operation identity and state, use platform-managed scheduling when appropriate, and make remote writes idempotent. Define cancellation and visible progress.

## 5. Flow pipeline leaks memory

Inspect unbounded buffers, replay cache, never-ending upstream in application scope, collectors retaining UI, and high-frequency emissions. Verify subscription cancellation and buffer overflow policy. Use heap/allocation profiling to distinguish retained collectors from transient allocation churn.

## 6. Cancellation is swallowed

A catch(Throwable) or broad runCatching can convert CancellationException into an ordinary error and allow stale work to continue. Re-throw cancellation, use structured scopes, and test cancellation during each suspending boundary. Ensure lower layers do not turn cancellation into retry.

## 7. SharedFlow event disappears

Clarify replay, buffer, overflow, and collector lifecycle. SharedFlow is a hot broadcast abstraction, not durable exactly-once delivery. If an event must survive process death or an inactive collector, persist it as state with acknowledgement or reconstruct it from durable domain state.

## 8. Staff-level answer structure

1. Clarify product semantics and lifecycle requirements.
2. State invariants: latest wins, every event matters, partial success, etc.
3. Draw scope and data-flow ownership.
4. Explain cancellation, failure, retry, and concurrency limits.
5. Define deterministic tests for timing/lifecycle/failure.
6. Add production observability and rollout/rollback criteria.

## Practice prompts

Explain a deadlock caused by runBlocking on main; design bounded parallel fan-out; debug a hot Flow that never completes; model a retrying upload; and compare StateFlow, SharedFlow, Channel, and cold Flow for explicit delivery semantics.
