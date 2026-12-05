# Runnable coroutine ownership lab

This directory is a standalone Kotlin/JVM Gradle project, separate from the Android repository's root build. It implements the lab contract with bounded concurrency, input-order preservation, fail-fast child failure, and caller cancellation.

## Requirements

- JDK 17
- Gradle 8.10+ installed locally (or import the directory in IntelliJ IDEA and use its Gradle integration)
- Network access on first build to resolve Maven Central dependencies

## Run

From this directory:

~~~bash
gradle test
~~~

The project intentionally does not check in a Gradle wrapper binary. If you prefer a wrapper, generate it with your team's approved Gradle distribution after reviewing the version and checksum policy.

## What the tests establish

- Empty input does not call the dependency.
- Completion order does not change result order.
- Active fetches never exceed configured parallelism.
- Caller cancellation reaches cooperative in-flight fetches.
- Invalid parallelism is rejected.
- A child failure fails the operation and structured concurrency cancels sibling work.

## Review questions

1. The implementation creates one child coroutine per input. When does this become too much memory?
2. What changes if partial results should be returned?
3. How would you expose progress without coupling the loader to UI state?
4. What if fetch wraps a blocking API that ignores cancellation?
5. Would a Semaphore, limitedParallelism dispatcher, or bounded worker pool be best for an unbounded stream?

## Scope

This lab is executable Kotlin/JVM code, not an Android app. It does not prove Android lifecycle integration, iOS/Kotlin-Native behavior, or device performance. Those require their platform toolchains and dedicated integration tests.
