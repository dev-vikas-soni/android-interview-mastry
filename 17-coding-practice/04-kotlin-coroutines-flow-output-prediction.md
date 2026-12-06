# Kotlin, Coroutines & Flow — Output Prediction Drills

These questions train you to explain what code does, not just recall definitions. Try each question before reading the answer.

**Important:** Coroutine scheduling can depend on the dispatcher and test environment. Every question below either uses an explicit ordering guarantee or calls out where exact print order is not guaranteed.

## 1. Does launch wait for the child?

~~~kotlin
fun main() = runBlocking {
    println("A")
    launch {
        println("B")
    }
    println("C")
}
~~~

**Answer:** A prints first and C prints before runBlocking completes. B is printed before runBlocking returns, but its position relative to C is not a general API guarantee across dispatchers.

**Why:** launch starts a child coroutine and returns a Job. It does not make the caller wait. runBlocking does wait for its child coroutines before it returns.

**Interview point:** Do not promise a universal exact order unless the dispatcher and scheduling rules make it deterministic.

## 2. What does join change?

~~~kotlin
fun main() = runBlocking {
    println("A")
    val job = launch { println("B") }
    job.join()
    println("C")
}
~~~

**Answer:** A, B, C.

**Why:** join suspends the caller until that child completes. It does not block the thread.

## 3. Sequential or concurrent?

~~~kotlin
suspend fun loadA(): String { delay(200); return "A" }
suspend fun loadB(): String { delay(200); return "B" }

fun main() = runBlocking {
    val a = loadA()
    val b = loadB()
    println(a + b)
}
~~~

**Answer:** AB. The calls run one after the other, so the delay portion takes about 400 ms.

**Why:** suspend does not mean parallel. Each call must finish before the next line starts.

**Follow-up:** Use async for independent work, then await both. Explain the parent scope and failure behavior rather than launching work in GlobalScope.

## 4. Does await start async work?

~~~kotlin
fun main() = runBlocking {
    val first = async { delay(200); "A" }
    val second = async { delay(200); "B" }
    println(first.await() + second.await())
}
~~~

**Answer:** AB. The two async coroutines are started when created (with the default start mode), so their delays overlap. The total delay is around 200 ms plus overhead, not 400 ms.

**Why:** await waits for a result; it does not start the work in this example.

## 5. What happens when a child fails?

~~~kotlin
fun main() = runBlocking {
    try {
        coroutineScope {
            launch { throw IllegalStateException("failed") }
            launch { delay(1_000); println("sibling finished") }
        }
    } catch (error: IllegalStateException) {
        println("caught")
    }
}
~~~

**Answer:** caught. The sibling is cancelled, so sibling finished is not printed.

**Why:** coroutineScope uses structured concurrency. A child failure cancels the scope and its sibling. The exception reaches the caller, where the try/catch handles it.

## 6. Does supervisorScope turn errors into values?

~~~kotlin
fun main() = runBlocking {
    supervisorScope {
        val child = launch { throw IllegalStateException("failed") }
        launch { delay(50); println("other child completed") }
        child.join()
    }
}
~~~

**Answer:** The other child can complete even though the first child fails. The failed launch still reports its uncaught exception to the coroutine exception handling mechanism; supervisorScope does not convert it into a Result.

**Why:** A supervisor prevents one child's failure from cancelling its siblings. Each child still needs an error-handling policy.

## 7. Does StateFlow emit the same value twice?

~~~kotlin
fun main() = runBlocking {
    val state = MutableStateFlow(0)
    val values = mutableListOf<Int>()
    val job = launch(start = CoroutineStart.UNDISPATCHED) {
        state.take(3).toList(values)
    }

    state.value = 1
    yield() // let the collector observe 1
    state.value = 1 // equal value: no new emission
    yield()
    state.value = 2
    job.join()
    println(values)
}
~~~

**Answer:** [0, 1, 2].

**Why:** StateFlow suppresses consecutive equal values. It also conflates updates: a slow collector is allowed to skip intermediate values and receive the latest state. For a fully deterministic test, coordinate collector readiness and each update rather than relying on timing.

## 8. What does combine do?

~~~kotlin
fun main() = runBlocking {
    val names = flowOf("Ada", "Lin")
    val scores = flowOf(10, 20)

    names.combine(scores) { name, score -> "$name:$score" }
        .collect(::println)
}
~~~

**Answer:** Do not assume a fixed pair-by-pair output from two immediately completing flows. combine emits after both sources have emitted at least once, then emits when either source changes, using the latest value from the other source. The exact interleaving depends on collection scheduling.

**Why:** combine means latest-value combination, not pairing item 1 with item 1. Use zip when positional pairing is what the product needs.

## 9. Does catch handle collector exceptions?

~~~kotlin
fun main() = runBlocking {
    try {
        flowOf(1, 2, 3)
            .catch { println("upstream error") }
            .collect { value ->
                if (value == 2) error("collector failed")
                println(value)
            }
    } catch (error: IllegalStateException) {
        println("collector error")
    }
}
~~~

**Answer:** 1, then collector error.

**Why:** The catch operator handles exceptions from upstream of that operator. The exception thrown by the collector is downstream, so the outer try/catch handles it.

## 10. Does collectLatest finish old work?

~~~kotlin
fun main() = runBlocking {
    flowOf("old", "new").collectLatest { value ->
        println("start $value")
        delay(100)
        println("finish $value")
    }
}
~~~

**Answer:** start old, start new, finish new. The old block is cancelled when the new value arrives, so finish old is not printed.

**Why:** collectLatest cancels the previous action when a newer value arrives. This is useful for search results, where old work should not update the screen after a new query.

## How to practise these questions

For every snippet:

1. Say what each coroutine or Flow does before predicting output.
2. Mark every suspension point.
3. Identify which scope owns each coroutine.
4. Separate guaranteed ordering from scheduler-dependent ordering.
5. Explain what cancellation does to the work.
6. Change one line and predict how the behavior changes.

## Related chapters

- [Coroutine mental model and structured concurrency](../02-coroutines-flow/01-mental-model-and-structured-concurrency.md)
- [Flow behavior and operators](../02-coroutines-flow/02-flow-semantics.md)
- [Coroutine interview scenarios](../02-coroutines-flow/05-interview-scenarios.md)
- [Kotlin functions and collection behavior](../01-kotlin-advanced/03-functions-collections-and-compiler.md)

## Senior-level output-prediction guardrails

- Structured concurrency means parent completion waits for children, but launch does not synchronously wait at the call site.
- A child failure under a regular Job can cancel siblings; supervisorScope changes sibling cancellation but does not automatically consume exceptions.
- async starts according to its start mode and parent scope; await observes its result and propagates failure. Do not treat async as a fire-and-forget API.
- StateFlow is conflated current state; it is not an event history. SharedFlow replay/buffer settings determine what late subscribers observe.
- Cancellation is cooperative. A non-suspending CPU loop or blocking call can delay cancellation unless it checks or uses an appropriate interruptible bridge.
- Prefer runTest virtual time for deterministic delay tests. Avoid claiming exact wall-clock durations or thread names from scheduler-dependent examples.
