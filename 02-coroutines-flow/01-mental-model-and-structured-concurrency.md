# Coroutine Mental Model & Structured Concurrency

## In simple terms

A coroutine is work that can pause while it waits and continue later. It does not need to block a thread while it waits. A scope is the place that starts and owns coroutines. When that scope is cancelled, its child coroutines are cancelled too. Keep these three questions in mind: who starts the work, who stops it, and what happens if it fails.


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

At the compiler level, a suspend function is transformed into a continuation-passing form. Conceptually it receives a continuation representing where execution should resume and may return either a value or a suspended marker. The compiler generates a state machine for suspension points; local variables that must survive suspension become part of that state. This explains why suspension is not equivalent to blocking a thread, but it also explains why suspend functions have a calling convention distinct from ordinary functions.

A coroutine context is an indexed set of elements. Common elements include Job, CoroutineDispatcher, CoroutineName, and exception-related handlers. Context composition with `+` replaces an element with the same key. A dispatcher is not the coroutine's identity or lifetime; Job is the primary lifecycle relationship.

## 2. Structured concurrency

Child work belongs to a parent scope. The parent tracks child completion, and cancellation propagates through the Job hierarchy.

```mermaid
flowchart TD
    A[ViewModel scope] --> B[Load dashboard]
    B --> C[Fetch profile]
    B --> D[Fetch preferences]
    C --> E[Combine result]
    D --> E
    E --> F[Publish UI state]
    A -. ViewModel cleared .-> G[Cancel parent Job]
    G --> H[Cancel active children]
```

Benefits: identifiable ownership, propagated cancellation, parent completion that accounts for children, and failures connected to the initiating operation.

A process/application scope may be appropriate for intentionally long-lived work, but it requires explicit failure handling, deduplication, and shutdown semantics. Detached `GlobalScope` work discards structured ownership and makes tests, cancellation, and error attribution harder. Prefer an injected application scope with a documented owner when work must outlive a screen.

## 3. Cancellation is cooperative

Cancellation is observed at suspension points or explicit checks. CPU-bound loops that never suspend must check cancellation themselves.

```kotlin
suspend fun indexDocuments(documents: List<Document>) {
    for (document in documents) {
        currentCoroutineContext().ensureActive()
        index(document)
    }
}
```

Do not swallow CancellationException:

```kotlin
suspend fun load(): Result<Data> = try {
    Result.success(api.fetch())
} catch (cancelled: CancellationException) {
    throw cancelled
} catch (error: IOException) {
    Result.failure(error)
}
```

Catching broad Exception without rethrowing cancellation can make cancelled work continue or report misleading errors. Cancellation is a control signal, not an ordinary domain failure. In a `finally` block, cleanup normally runs during cancellation; if cleanup itself suspends, the cancelled context may immediately throw again. Use `withContext(NonCancellable)` only for short, bounded cleanup that must complete, never as a way to make arbitrary work uncancellable.

A timeout is implemented through cancellation. Therefore code inside `withTimeout` must be cancellation-safe and must not convert timeout cancellation into success by catching every exception. Resource acquisition also needs care: if a resource is created just before cancellation is observed, use `try/finally` or a resource-safe abstraction so it is not leaked.

## 4. Dispatcher ownership and main-safety

A repository contract can promise that callers may invoke a suspend function from Main without blocking it. The implementation moves blocking work to an appropriate injected dispatcher.

```kotlin
class FileRepository(
    private val ioDispatcher: CoroutineDispatcher,
) {
    suspend fun readConfig(): Config = withContext(ioDispatcher) {
        blockingFileRead()
    }
}
```

Inject dispatchers for deterministic tests. Do not wrap every suspend call in Dispatchers.IO: libraries may already be non-blocking, and context switching has cost. Choose based on the actual operation and contract. Dispatchers.Default is intended for CPU-intensive work; IO is intended for blocking IO and can share resources with Default under implementation-specific policies. Never assume a dispatcher guarantees a dedicated thread.

## 5. Failure and supervision

A regular parent-child Job relationship propagates child failure upward and normally cancels siblings. supervisorScope changes sibling-failure propagation: one child can fail without automatically cancelling siblings. It does not consume the exception; the failing child still needs an explicit exception/result strategy.

```kotlin
suspend fun loadDashboard(): Dashboard = supervisorScope {
    val profile = async { profileRepository.load() }
    val offers = async { offersRepository.load() }

    Dashboard(
        profile = runCatching { profile.await() }.getOrNull(),
        offers = runCatching { offers.await() }.getOrNull(),
    )
}
```

This example intentionally treats both sections as optional. If profile is mandatory, model that requirement rather than hiding its failure. Also ensure cancellation is not accidentally converted into an ordinary optional failure by broad catch logic. In production, prefer a helper that rethrows CancellationException before mapping expected failures.

A CoroutineExceptionHandler is a last-resort handler for uncaught exceptions in particular root coroutine contexts; it is not a replacement for try/catch around an awaited operation and does not handle exceptions from every child in the way many developers assume. An exception from `async` is retained by Deferred and is observed at `await`; `launch` has different uncaught-exception behavior. Explain builder semantics rather than saying "the handler catches coroutine errors."

## 6. Choosing builders

- `launch` starts a coroutine whose result is not returned; it produces a Job.
- `async` starts a coroutine that produces a Deferred; call `await` to obtain its result and observe failure.
- `coroutineScope` creates a lexical child scope and waits for its children; a child failure fails the scope.
- `supervisorScope` isolates sibling cancellation but still waits for children.
- `withContext` changes context for a lexical block and returns its result; it is not a fire-and-forget builder.

Use `async` when concurrency and a result are both required, not simply because a function returns a value. Avoid launching children and immediately awaiting them one after another; that accidentally serializes work.

## 7. Testing and observability

Inject dispatchers and use a shared test scheduler so virtual time controls delays and timeouts. Test cancellation explicitly: start a long-running operation, cancel its owner, and assert cleanup ran and no later side effect occurred. Use CoroutineName and structured logging to make traces attributable. Debug probes can help inspect suspended coroutine stacks, but production diagnosis still needs operation IDs, cancellation reasons, and lifecycle ownership in logs.

## 8. Interview-ready answer

**Does suspend mean a function runs on a background thread?**

No. suspend marks a function that may suspend and resume; it neither creates a coroutine nor selects a background thread. The caller's coroutine context determines execution unless the implementation changes context. A function that performs blocking work should move that work to an injected dispatcher internally. This keeps the API safe for callers and makes dispatcher behavior testable.

## 9. Follow-ups with answer signals

- **What happens when a child throws inside coroutineScope?** The child failure cancels the parent scope and siblings; the scope rethrows after children complete/cancel.
- **How does supervisorScope differ from CoroutineExceptionHandler?** Supervision changes parent-child failure propagation; the handler reports certain uncaught exceptions and does not define supervision policy.
- **Why can CPU-bound work ignore cancellation?** No suspension/check means no cooperative cancellation observation; call ensureActive/isActive or use cancellable primitives.
- **When is NonCancellable justified?** Short mandatory cleanup in finally; it must be bounded and must not hide a stuck network request.
- **Who chooses the dispatcher?** The layer that knows whether its operation blocks should make the implementation main-safe, usually behind an injected dispatcher.
- **Can cancellation race with resource acquisition?** Yes; acquisition and ownership transfer must be atomic or protected by cleanup logic.

## 10. Senior/Staff scenario

A screen starts three requests. One is mandatory, two are optional, and a user can navigate away while requests are running. Design the concurrency tree, failure policy, cancellation behavior, and test strategy. A strong design uses a structured scope, makes mandatory/optional semantics explicit, rethrows cancellation, avoids duplicate work across recreated screens where appropriate, and records operation-level telemetry. Discuss whether the work belongs to the ViewModel, repository cache, or an application-owned coordinator based on product semantics—not convenience.

## 11. Practice lab

1. Implement a parallel aggregator with one mandatory and two optional child operations.
2. Add a CPU-bound loop and demonstrate cooperative cancellation.
3. Write a resource acquisition function whose cleanup suspends; make cleanup bounded and cancellation-safe.
4. Test timeout, parent cancellation, child failure, and supervisor isolation with virtual time.
5. Compare sequential awaits with concurrent async/await using a deterministic fake repository.

## References

- [Kotlin coroutine documentation](https://kotlinlang.org/docs/coroutines-overview.html)
- [Android coroutines guidance](https://developer.android.com/kotlin/coroutines)
- [Cancellation and timeouts](https://kotlinlang.org/docs/cancellation-and-timeouts.html)

## Senior-level structured-concurrency answers

### “What happens when a child coroutine fails?”
Under a regular Job hierarchy, an uncaught child failure cancels its parent and siblings; the failure propagates according to the Job hierarchy. A SupervisorJob/supervisorScope isolates sibling failures, but it does not automatically handle or log exceptions. I choose supervision based on whether child tasks are independent, and still define how each failure reaches state, logs or a retry policy.

### “Does cancellation stop work immediately?”
Cancellation is cooperative. Suspending coroutine APIs generally check cancellation, but CPU loops and blocking calls must cooperate or be isolated in an interruptible/blocking boundary where supported. I do not swallow CancellationException. For external side effects, cancellation cannot undo work already committed remotely.

### “When should a scope be created?”
At the owner whose lifetime should bound the work: a request, ViewModel, lifecycle, application component or durable worker. I avoid GlobalScope because it removes structured ownership. A custom scope needs an explicit owner, dispatcher/context policy, cancellation point and failure handling.

### “What does withContext guarantee?”
It switches coroutine context for the block and suspends the caller until the block completes; it does not create an unstructured fire-and-forget task. Cancellation propagates through the structured call.
## 12. Cancellation-safe result mapping

Kotlin's runCatching catches Throwable, which includes CancellationException. That makes it convenient for synchronous parsing but dangerous around suspending work unless cancellation is explicitly rethrown.

Avoid:

~~~kotlin
suspend fun load(): Result<Data> = runCatching {
    api.fetch() // CancellationException can become Result.failure
}
~~~

Prefer:

~~~kotlin
suspend fun load(): Result<Data> = try {
    Result.success(api.fetch())
} catch (cancelled: CancellationException) {
    throw cancelled
} catch (failure: IOException) {
    Result.failure(failure)
}
~~~

Catch only failures the layer can meaningfully classify. Do not convert programmer errors into routine network errors. The same rule applies to broad catch blocks, retry wrappers, and optional-child aggregation.

## 13. Structured concurrency does not make external effects transactional

Cancelling a coroutine stops or requests cancellation of local work; it cannot roll back a request already committed by a server or a database transaction already committed. For writes, use idempotency keys, durable operation IDs, reconciliation, and explicit in-progress/confirmed/unknown states. A timeout can mean "the client stopped waiting", not "the server did nothing".
