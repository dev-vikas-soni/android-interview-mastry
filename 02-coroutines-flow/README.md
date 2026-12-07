# Coroutines & Flow

Coroutines help us run work without blocking a thread while that work is waiting. Flow lets us work with values that arrive over time. In interviews, you should be able to explain who starts the work, who cancels it, what happens when it fails, and how you test it.

## Read these chapters
- [Coroutine basics and structured concurrency](01-mental-model-and-structured-concurrency.md)
- [How Flow and its operators work](02-flow-semantics.md)
- [Using coroutines with Android lifecycle](03-android-lifecycle-integration.md)
- [Testing and debugging](04-testing-and-debugging.md)
- [Interview questions and scenarios](05-interview-scenarios.md)
- [RxJava for Android engineers](06-rxjava-for-android-engineers.md)
- [Kotlin Flow output-prediction drills](07-flow-output-prediction.md) — cold flows, operator order, collectLatest, conflate, flowOn, catch, and StateFlow traces.
- [Integrated production case study](08-integrated-production-case-study.md) — design a partially failing, lifecycle-aware feed with bounded concurrency, cancellation, race tests, and production telemetry.
- [Official resources](resources.md) · [Talks and videos](videos-and-talks.md)

## Questions to practise
1. Does `suspend` mean the code runs on a background thread?
2. Who owns a coroutine and what cancels it?
3. What happens when a child coroutine fails?
4. How are `Flow`, `StateFlow`, and `SharedFlow` different?
5. What changes when you use `buffer`, `conflate`, or `collectLatest`?
6. How do you test cancellation, delays, retries, and streams?

## A simple way to explain a design
Say where the coroutine starts, which scope owns it, which dispatcher it uses, what can cancel it, and how errors are handled. Then explain how you test those cases.
## Recommended learning path and topic boundaries

Read the chapters in this order:

1. **Structured concurrency** — Job ownership, cancellation, dispatcher choice, failure propagation, supervision.
2. **Flow semantics** — cold/hot sources, context, exception transparency, StateFlow/SharedFlow, buffering, callback adapters.
3. **Android lifecycle** — distinguish ViewModel work lifetime from UI collector lifetime; understand repeatOnLifecycle and Compose effects.
4. **Testing/debugging** — virtual time, scheduler sharing, cancellation at real adapter boundaries, hot-flow collection.
5. **Interview scenarios** — practise requirements clarification, race analysis, partial failure, durable work and production evidence.
6. **RxJava** — migration semantics and interop; similar operator names do not imply identical contracts.
7. **Output prediction** — trace deterministic ordering and separate API guarantees from scheduler-dependent behavior.
8. **Integrated production case study** — combine all concepts into one feature design and verification plan.

### Where topics overlap intentionally

- Chapter 1 explains cancellation and failure rules; Chapter 5 applies them to product scenarios. The latter should not be read as a replacement for the underlying Job model.
- Chapter 2 explains stream contracts and operator semantics; Chapter 3 explains who collects them on Android and for how long.
- Chapter 4 tests the contracts from Chapters 1–3. A fake coroutine test does not prove a real SDK's cancellation behavior; adapter tests must cover that boundary.
- Chapter 6 compares RxJava semantics with coroutine/Flow semantics. Treat the table as a migration aid, not a mechanical one-to-one conversion.
- Chapter 7 is an output-tracing exercise set. Do not infer exact thread names or interleavings where the API does not guarantee them.

## Self-assessment gate

For each feature you design, be able to state:
- who owns each Job and what event cancels it;
- whether the source is cold, hot, callback-backed or shared;
- whether every emission matters and what replay/buffer/overflow policy applies;
- which failures are expected, retryable, fatal or cancellation;
- whether external operations are idempotent and cancellation-aware;
- how lifecycle stop/restart and process death affect the operation;
- which deterministic test proves each contract and which integration test covers the real dependency.

**Validation note:** snippets are teaching examples, not one compilable Android project. Imports, dependency versions, opt-ins and platform APIs must be checked against the target app. This folder has received static documentation review; it has not been compiled as a unified Gradle module.
