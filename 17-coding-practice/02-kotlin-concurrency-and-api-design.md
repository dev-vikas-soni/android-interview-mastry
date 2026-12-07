# Kotlin Coding Practice — Concurrency and API Contracts

## Define concurrency behavior first
For a bounded concurrent mapper, clarify maximum in-flight operations, output order, failure policy, cancellation behavior, and whether the input can be infinite. "Run concurrently" is not a complete contract.

## Structured concurrency checklist
- Child work remains within a caller-owned scope.
- Cancellation propagates and is not converted into an ordinary result.
- Concurrency is bounded with a semaphore/channel/worker pool appropriate to the workload.
- Shared mutable state is avoided or protected with a clear synchronization strategy.
- Output ordering is explicit.
- Failure semantics are explicit: fail-fast, supervisor/partial result, or per-item outcome.

## Retry contract
Retry only classified transient failures, use bounded attempts and exponential backoff with jitter, honor server retry hints, and rethrow CancellationException immediately. Do not retry non-idempotent side effects without an idempotency contract. Inject clock, delay, and randomness for deterministic tests.

## API design questions
For an LRU or TTL cache, specify capacity, eviction semantics, thread safety, time source, expiry boundary, null values, and behavior for capacity zero. For a rate limiter, specify monotonic time, window boundary, per-key isolation, and atomicity under concurrent calls.

## Tests
Use controlled gates to force completion order. Test cancellation during a suspended operation, one task failing while siblings run, maximum observed concurrency, output ordering, and no leaked child jobs. Use virtual time for delay policy, not to assume all dispatchers share one scheduler unless configured.

## Exercise
Implement a bounded mapper that preserves input order while limiting concurrency. Add tests proving the limit is never exceeded, cancellation stops outstanding work, and one failure follows the documented policy.

**Validation:** contract and test-design chapter; no runnable module added.