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