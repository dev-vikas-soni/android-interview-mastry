# Coroutine Mental Model & Structured Concurrency

## 1. The mental model

A coroutine is a unit of suspendable computation. It can pause at suspension points and resume later without requiring a thread to remain blocked for the entire suspended interval.

Keep these concepts distinct:

- **Coroutine:** the computation.
- **Thread:** an operating-system execution resource.
- **Dispatcher:** a coroutine-context element that controls dispatch.
- **Job:** lifecycle handle participating in parent-child cancellation and completion.
- **Scope:** context and lifetime in which child coroutines are launched.
- **Suspending function:** may suspend; does not inherently create a coroutine or switch threads.

The suspend modifier is not synonymous with background execution. A suspending function can execute on the caller's thread until it suspends or explicitly changes context.

## 2. Structured concurrency

Child work belongs to a parent scope. The parent tracks child completion, and cancellation propagates through the Job hierarchy.

~~~mermaid
flowchart TD
    A[ViewModel scope] --> B[Load dashboard]
    B --> C[Fetch profile]
    B --> D[Fetch preferences]
    C --> E[Combine result]
    D --> E
    E --> F[Publish UI state]
    A -. ViewModel cleared .-> G[Cancel parent Job]
    G --> H[Cancel active children]
~~~

Benefits: identifiable ownership, propagated cancellation, parent completion that accounts for children, and failures connected to the initiating operation.

A process/application scope may be appropriate for intentionally long-lived work, but it requires explicit failure handling, deduplication, and shutdown semantics.

## 3. Cancellation is cooperative

Cancellation is observed at suspension points or explicit checks. CPU-bound loops that never suspend must check cancellation themselves.

~~~kotlin
suspend fun indexDocuments(documents: List<Document>) {
    for (document in documents) {
        currentCoroutineContext().ensureActive()
        index(document)
    }
}
~~~

Do not swallow CancellationException:

~~~kotlin
suspend fun load(): Result<Data> = try {
    Result.success(api.fetch())
} catch (cancelled: CancellationException) {
    throw cancelled
} catch (error: IOException) {
    Result.failure(error)
}
~~~

Catching broad Exception without rethrowing cancellation can make cancelled work continue or report misleading errors.

## 4. Dispatcher ownership and main-safety

A repository contract can promise that callers may invoke a suspend function from Main without blocking it. The implementation moves blocking work to an appropriate injected dispatcher.

~~~kotlin
class FileRepository(
    private val ioDispatcher: CoroutineDispatcher,
) {
    suspend fun readConfig(): Config = withContext(ioDispatcher) {
        blockingFileRead()
    }
}
~~~

Inject dispatchers for deterministic tests. Do not wrap every suspend call in Dispatchers.IO: libraries may already be non-blocking, and context switching has cost. Choose based on the actual operation and contract.

## 5. Failure and supervision

A regular parent-child Job relationship propagates child failure upward and normally cancels siblings. supervisorScope changes sibling-failure propagation: one child can fail without automatically cancelling siblings. It does not consume the exception; the failing child still needs an explicit exception/result strategy.

~~~kotlin
suspend fun loadDashboard(): Dashboard = supervisorScope {
    val profile = async { profileRepository.load() }
    val offers = async { offersRepository.load() }

    Dashboard(
        profile = runCatching { profile.await() }.getOrNull(),
        offers = runCatching { offers.await() }.getOrNull(),
    )
}
~~~

This example intentionally treats both sections as optional. If profile is mandatory, model that requirement rather than hiding its failure. Also ensure cancellation is not accidentally converted into an ordinary optional failure by broad catch logic.

## 6. Interview-ready answer

**Does suspend mean a function runs on a background thread?**

No. suspend marks a function that may suspend and resume; it neither creates a coroutine nor selects a background thread. The caller's coroutine context determines execution unless the implementation changes context. A function that performs blocking work should move that work to an injected dispatcher internally. This keeps the API safe for callers and makes dispatcher behavior testable.

## 7. Follow-ups

- What happens when a child throws inside coroutineScope?
- How does supervisorScope differ from CoroutineExceptionHandler?
- Why can CPU-bound work ignore cancellation?
- When is NonCancellable justified, and how is it bounded?
- Who should choose the dispatcher: UI caller, use case, or repository?

## References

- [Kotlin coroutine documentation](https://kotlinlang.org/docs/coroutines-overview.html)
- [Android coroutines guidance](https://developer.android.com/kotlin/coroutines)
