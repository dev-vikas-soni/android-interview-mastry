# Lab 01 — Coroutine ownership and cancellation

## Objective

Implement a use case that runs independent requests concurrently, limits fan-out, preserves caller cancellation, and never leaks work after its owner is cancelled.

## Dependencies

In a Kotlin/JVM or Android unit-test module, use matching Kotlin and kotlinx-coroutines versions managed by your version catalog:

```kotlin
dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:<version>")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:<version>")
    testImplementation(kotlin("test"))
}
```

Replace placeholders with versions compatible with the project. Do not mix arbitrary coroutine versions.

## Starter implementation

```kotlin
class ProfileLoader(
    private val fetch: suspend (String) -> Profile,
    private val parallelism: Int = 4,
) {
    init { require(parallelism > 0) }

    suspend fun loadAll(ids: List<String>): List<Profile> = TODO()
}

data class Profile(val id: String)
```

Implement with structured concurrency and bounded parallelism. Preserve input ordering. Do not swallow `CancellationException`. Avoid creating an unbounded number of active requests.

## Acceptance tests

- Empty input returns an empty list without calling fetch.
- Results preserve the input order even when completion order differs.
- At most `parallelism` calls are active simultaneously.
- A failing child fails the operation according to the documented policy and sibling work is cancelled.
- Cancelling the caller cancels in-flight fetches and the caller observes cancellation.
- Invalid parallelism is rejected at construction.

## Suggested test technique

Use `runTest`, `CompletableDeferred`, and a counter guarded by atomic operations to control completion order and measure peak concurrency. Avoid wall-clock sleeps. Use the test scheduler for virtual time.

## Interview probes

1. Why is `GlobalScope` incorrect here?
2. Would you use `Semaphore`, `limitedParallelism`, or a channel worker pool? Compare semantics and overhead.
3. What changes if partial results are acceptable?
4. Which layer chooses the dispatcher, and how do you make blocking dependencies main-safe?
5. How would you expose progress without making the API flaky?

## Strong answer signals

The candidate states the ownership tree, cancellation contract, ordering guarantee, concurrency bound, and failure policy before choosing operators. They test cancellation as a behavior, not merely a thrown exception.
