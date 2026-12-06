# Kotlin Flow Output-Prediction Drills

These exercises train you to explain what happens, not just name an operator. In an interview, state the rules, then trace values in order. Do not guess thread names or exact timings when the API does not guarantee them.

## Drill 1 — A cold Flow runs once per collector

~~~kotlin
val numbers = flow {
    println("start")
    emit(1)
    emit(2)
}

suspend fun main() {
    println("before")
    numbers.collect { println("A: $it") }
    numbers.collect { println("B: $it") }
}
~~~

**Output**

~~~text
before
start
A: 1
A: 2
start
B: 1
B: 2
~~~

**Why:** Creating a cold Flow does not run its builder. Each collect starts the upstream block again. If two collectors observe a cold Flow that calls an API, the API call may happen twice.

**Follow-up:** How would you share one upstream request? Discuss shareIn or stateIn, the scope that owns the shared work, and the SharingStarted policy.

## Drill 2 — Operators work on each value in order

~~~kotlin
(1..4).asFlow()
    .filter {
        println("filter $it")
        it % 2 == 0
    }
    .map {
        println("map $it")
        it * 10
    }
    .collect {
        println("collect $it")
    }
~~~

**Output**

~~~text
filter 1
filter 2
map 2
collect 20
filter 3
filter 4
map 4
collect 40
~~~

**Why:** Flow is sequential by default. Each value passes through the chain before the next value is processed. A value rejected by filter never reaches map or collect.

**Follow-up:** What changes if you add buffer()? The upstream and downstream can work in separate coroutines with a channel between them. Do not promise a fixed print interleaving once concurrency is introduced.

## Drill 3 — collectLatest cancels the previous action

~~~kotlin
flow {
    emit("A")
    delay(100)
    emit("B")
    delay(100)
    emit("C")
}.collectLatest { value ->
    println("start $value")
    delay(150)
    println("done $value")
}
~~~

**Output**

~~~text
start A
start B
start C
done C
~~~

**Why:** The action for A needs 150 ms, but B arrives after 100 ms and cancels it. C cancels B in the same way. C is the last value, so its action finishes.

**Android example:** Search-as-you-type. If a new query arrives, cancel the old search and show the latest result.

**Important:** Cancellation is cooperative. Blocking code that ignores cancellation can delay the switch. Do not put long blocking work inside a collectLatest action and assume it will stop automatically.

## Drill 4 — conflate and collectLatest are not the same

Imagine values arrive every 100 ms, while the collector takes 250 ms to process one value.

- With conflate, the current collector action is allowed to finish. Values waiting in between are replaced by the latest waiting value.
- With collectLatest, a new value cancels the current collector action and starts the action for the new value.

**Interview answer:** I use conflate when I want the current work to finish but do not need every intermediate update. I use collectLatest when newer input makes the previous action obsolete.

Do not promise one exact output list for a timing-based snippet unless the test controls its scheduler and the emission/collection timing precisely.

## Drill 5 — flowOn changes upstream, not the collector

~~~kotlin
flow {
    println("emit")
    emit(1)
}
    .map {
        println("map")
        it
    }
    .flowOn(Dispatchers.IO)
    .collect {
        println("collect")
    }
~~~

**Guaranteed order**

~~~text
emit
map
collect
~~~

**Why:** flowOn affects the operators above it: the builder and map. The collector stays in the context that called collect.

**Do not say:** “The collector always runs on Main.” It runs in the collector's context. In an Android UI this is often Main, but the Flow API itself does not force that.

Avoid promising an exact thread name. Dispatcher implementation and thread reuse can vary.

## Drill 6 — catch handles upstream failures

~~~kotlin
flow {
    emit(1)
    emit(2)
}
    .map {
        if (it == 2) error("bad value")
        it
    }
    .catch {
        println("caught")
        emit(-1)
    }
    .collect {
        println("value $it")
    }
~~~

**Output**

~~~text
value 1
caught
value -1
~~~

**Why:** The exception is thrown in map, which is upstream of catch. The catch block handles it and emits a fallback value.

Now move the failure into the collector:

~~~kotlin
flowOf(1, 2)
    .catch { println("caught upstream") }
    .collect {
        if (it == 2) error("collector failed")
    }
~~~

The catch operator does not handle the collector's exception. It is downstream of catch.

**Cancellation note:** Do not turn CancellationException into a normal error state. Cancellation is part of coroutine control flow and should normally propagate.

## Drill 7 — StateFlow is current state, not an event log

~~~kotlin
val state = MutableStateFlow(0)

state.value = 1
state.value = 2
state.value = 2
state.value = 3
~~~

A collector that starts after these assignments receives the current value, 3. It does not receive the history 0, 1, 2, 2, 3.

A collector that is already active may skip intermediate values if updates happen faster than it can process them. Equal values are suppressed.

**Android lesson:** Keep StateFlow values immutable. Do not mutate a list inside the current state and expect collectors to detect the change. Create a new state value.

## A repeatable way to answer output questions

1. **Find the trigger.** Does the work start when the Flow is created or only when collected?
2. **Draw the chain.** Write source → operators → collector.
3. **Mark concurrency boundaries.** Look for buffer, flowOn, channelFlow, merge operators, and launched coroutines.
4. **Mark cancellation.** Look for collectLatest, flatMapLatest, take, and scope cancellation.
5. **Mark exception direction.** Identify whether the failure is upstream or downstream of catch.
6. **Separate guarantees from timing.** State exact output only when scheduling and timing make it deterministic.

## Interview questions

**Why does collecting a Flow twice call the repository twice?**

If it is a cold Flow, each collection starts the upstream work again. If I want one shared producer, I use stateIn or shareIn with a scope and start policy that match the feature's lifetime.

**Does conflate cancel the current collector block?**

No. It lets the current block finish and keeps the latest waiting value. collectLatest cancels the previous action when a new value arrives.

**Does flowOn(Dispatchers.IO) move the collector to IO?**

No. It changes the upstream part of the Flow. The collector stays in the context that called collect.

**Can catch handle every exception in the chain?**

No. It handles upstream failures. It does not catch exceptions thrown by downstream collector code, and cancellation should not be treated as an ordinary failure.

## Practice

For each drill, close the answer and say the output aloud. Then change one operator and predict what changes. Write a test with kotlinx-coroutines-test for any example that depends on timing. Avoid Thread.sleep() and avoid asserting thread names.

## Additional precision for output-prediction interviews

- A cold flow builder executes per collection; a hot StateFlow/SharedFlow has an independently owned producer and subscriber semantics.
- flowOn creates an upstream context boundary; do not infer a particular thread name or scheduling interleaving.
- catch is position-sensitive and does not convert cancellation into a normal error.
- conflate preserves the currently executing collector action; collectLatest cancels that action when a new value arrives, subject to cooperative cancellation.
- Timing snippets that use delay are deterministic only when the coroutine test scheduler controls both emissions and actions. Use runTest and virtual time rather than wall-clock sleeps.
