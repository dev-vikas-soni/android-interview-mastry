# Testing & Debugging Coroutines

## 1. Deterministic test dispatchers

Use kotlinx-coroutines-test to control scheduling and virtual time. Inject dispatchers and replace Main in tests that use viewModelScope.

~~~kotlin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    val dispatcher: TestDispatcher = StandardTestDispatcher(),
) : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(dispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}
~~~

Register it with JUnit using @get:Rule. Set Main before constructing a ViewModel that uses viewModelScope. Use one shared test scheduler for test dispatchers in a test; runTest provides a test scope and scheduler.

## 2. Test virtual time, not wall-clock time

This is a complete debounce test that does not depend on a ViewModel implementation:

~~~kotlin
import kotlinx.coroutines.cancel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class DebounceTest {
    @Test
    fun emitsOnlyAfterQuietWindow() = runTest {
        val query = MutableStateFlow("")
        val emitted = mutableListOf<String>()

        val collector = backgroundScope.launch {
            query.debounce(300)
                .filter { it.isNotBlank() }
                .toList(emitted)
        }
        runCurrent()

        query.value = "k"
        advanceTimeBy(299)
        runCurrent()
        assertTrue(emitted.isEmpty())

        advanceTimeBy(1)
        runCurrent()
        assertEquals(listOf("k"), emitted)

        collector.cancel()
    }
}
~~~

Depending on the kotlinx-coroutines version, debounce may require the FlowPreview opt-in; keep the annotation if the selected dependency version requires it. Avoid sleeps: they make tests slow and flaky.

## 3. Testing hot flows

StateFlow is conflated; assert current state or use a collector when intermediate emissions are part of the contract. For SharedFlow, explicitly test replay, buffer capacity, and behavior with no subscribers when those settings matter.

A test collector can keep a WhileSubscribed upstream active. Ensure the collector setup matches the behavior being tested. For a non-replaying SharedFlow, start the collector and run its subscription setup before emitting.

## 4. Cancellation tests

Verify cancellation reaches the underlying operation and cleanup executes. Test cancellation separately from ordinary failure; they are different control-flow outcomes.

~~~kotlin
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.launch
import kotlin.test.Test
import kotlin.test.assertTrue

@Test
fun cancellationReachesSuspendingDependency() = runTest {
    var dependencyCancelled = false
    val job = backgroundScope.launch {
        try {
            awaitCancellation()
        } finally {
            dependencyCancelled = true
        }
    }

    runCurrent()
    job.cancel()
    runCurrent()
    assertTrue(dependencyCancelled)
}
~~~

For production adapters, also test the actual HTTP/database client cancellation contract. A fake that uses awaitCancellation proves structured cancellation reaches the fake; it does not prove a third-party blocking API stops its underlying work.

## 5. Debugging checklist

- Inspect coroutine name, Job hierarchy, dispatcher, and stack trace.
- Identify the scope owner and whether it remains active.
- Look for blocking calls on Main.
- Look for unbounded launches, buffers, and duplicate cold-flow collection.
- Check swallowed CancellationException and broad catch blocks.
- Use coroutine debug support and IDE coroutine inspection where available.
- Correlate long-running work with screen/request/trace identifiers without logging secrets.

## References

- [kotlinx.coroutines API reference](https://kotlinlang.org/api/kotlinx.coroutines/)
- [Kotlin coroutine overview](https://kotlinlang.org/docs/coroutines-overview.html)
- [Android coroutine guidance](https://developer.android.com/kotlin/coroutines)
## 6. Testing StateFlow and stateIn without hanging

StateFlow never completes, so avoid terminal operators such as toList() unless the collection is bounded with take(n). For a stateIn pipeline using WhileSubscribed, start a collector before asserting upstream behavior.

~~~kotlin
@Test
fun stateInStartsWhenCollected() = runTest {
    var subscriptions = 0
    val upstream = flow {
        subscriptions++
        emit("ready")
        awaitCancellation()
    }
    val state = upstream.stateIn(
        backgroundScope,
        SharingStarted.WhileSubscribed(),
        "loading",
    )

    val collector = backgroundScope.launch { state.collect() }
    runCurrent()
    assertEquals(1, subscriptions)
    collector.cancel()
}
~~~

Use backgroundScope for intentionally long-lived test jobs so runTest cancels them at test completion. If testing stop timeouts, advance virtual time beyond the configured timeout and assert upstream cleanup/subscription count.

## 7. Test cancellation at the boundary that matters

A fake that suspends in awaitCancellation verifies coroutine cancellation reaches that fake. It does not prove a real HTTP call, database driver, Bluetooth stack, or blocking SDK releases its resource. Add adapter-level tests that assert the library's cancellation/disposal hook is invoked. Also test the ambiguous case where the server commits a write but the client times out: retry safety requires an idempotency key or reconciliation API.

## 8. Turbine and direct collection

Turbine can make Flow tests readable with awaitItem, awaitError, awaitComplete, and cancelAndIgnoreRemainingEvents. Turbine is a test assertion library, not a replacement for understanding the Flow contract. Always cancel or consume the test flow deliberately; an infinite StateFlow should not be expected to complete.

Example shape (requires the Turbine dependency in the test source set):

~~~kotlin
flowOf(1, 2).test {
    assertEquals(1, awaitItem())
    assertEquals(2, awaitItem())
    awaitComplete()
}
~~~

Do not add a dependency merely for trivial one-value assertions; direct collection is sufficient for simple state transformations.

## 9. Scheduler and dispatcher traps

- All TestDispatchers participating in one test should share the same TestCoroutineScheduler.
- Replace Dispatchers.Main before constructing objects that capture viewModelScope/Main.
- Inject dispatchers instead of hard-coding Dispatchers.IO/Default in production code.
- runCurrent executes tasks scheduled at the current virtual time; advanceTimeBy moves the clock, and boundary tasks may require a subsequent runCurrent depending on the test API/version.
- StandardTestDispatcher queues work until the scheduler is advanced; UnconfinedTestDispatcher enters eagerly and can hide ordering assumptions. Choose deliberately.
- Do not assert thread names or real elapsed time unless thread identity/time is the actual contract.

## 10. Failure, retry, and race test matrix

For each asynchronous feature, test at least:
1. Success and empty result.
2. Expected domain/network failure.
3. Unexpected programming failure is not silently converted into success.
4. Cancellation while waiting, parsing, and persisting.
5. Retry count, backoff, and cancellation during backoff.
6. Two requests completing out of order.
7. Collector stopping/restarting and duplicate upstream subscriptions.
8. Resource cleanup after failure and cancellation.

A test that only asserts the final happy-path value does not validate concurrency behavior.
