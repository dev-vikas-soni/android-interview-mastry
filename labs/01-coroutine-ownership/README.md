# Lab 01 — Coroutine ownership and cancellation

## Objective

Implement a use case that runs independent requests concurrently, limits fan-out, preserves caller cancellation, and never leaks work after its owner is cancelled.

## Runnable reference project

This lab now includes a standalone Kotlin/JVM Gradle project:

- [Run instructions and scope](RUNNABLE-LAB.md)
- [Production-style implementation](src/main/kotlin/lab/ProfileLoader.kt)
- [Deterministic tests](src/test/kotlin/lab/ProfileLoaderTest.kt)

The implementation uses structured concurrency and a semaphore to bound active fetches while preserving input order. The tests cover empty input, completion reordering, concurrency limits, caller cancellation, invalid configuration, and child failure. The project is covered by the coroutine ownership CI workflow; check the repository [validation matrix](../../VALIDATION.md) for the latest run against the current main revision.

## Dependency guidance

The runnable project's Gradle build pins Kotlin and kotlinx-coroutines versions in build.gradle.kts. If changing either version, check compatibility and run the full test suite rather than mixing arbitrary versions.

## Acceptance contract

- Empty input returns an empty list without calling fetch.
- Results preserve input order even when completion order differs.
- At most parallelism calls are active simultaneously.
- A failing child fails the operation according to the documented fail-fast policy and sibling work is cancelled.
- Cancelling the caller cancels in-flight fetches and the caller observes cancellation.
- Invalid parallelism is rejected at construction.
- No detached/global coroutine scope is introduced.

## Test technique

Use runTest, CompletableDeferred, and counters to control completion order and measure peak concurrency. Avoid wall-clock sleeps. Use the test scheduler for virtual time.

## Interview probes

1. Why is GlobalScope incorrect here?
2. Would you use Semaphore, limitedParallelism, or a channel worker pool? Compare semantics and overhead.
3. What changes if partial results are acceptable?
4. Which layer chooses the dispatcher, and how do you make blocking dependencies main-safe?
5. How would you expose progress without making the API flaky?
6. What is the memory cost of creating one child coroutine per input, and when would you choose a bounded worker pool?

## Strong answer signals

The candidate states the ownership tree, cancellation contract, ordering guarantee, concurrency bound, and failure policy before choosing operators. They test cancellation as a behavior, not merely a thrown exception.


## CI validation scope

The authoritative test commands and exact evidence boundaries for this lab are recorded in the repository [validation matrix](../../VALIDATION.md). A green workflow proves only the commands executed by that workflow; it does not establish production readiness or validate omitted platform/backend behavior.
