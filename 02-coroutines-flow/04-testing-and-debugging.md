# Testing & Debugging Coroutines

## 1. Deterministic test dispatchers

Use kotlinx-coroutines-test to control scheduling and virtual time. Inject dispatchers and replace Main in tests that use viewModelScope.

~~~kotlin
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

Use one shared test scheduler for test dispatchers in a test. runTest provides a test scope and scheduler; use advanceUntilIdle, advanceTimeBy, and runCurrent intentionally.

## 2. Test virtual time, not wall-clock time

~~~kotlin
@Test
fun searchWaitsForDebounce() = runTest {
    viewModel.onQueryChanged("k")
    advanceTimeBy(299)
    runCurrent()
    // Assert the debounced operation has not run.

    advanceTimeBy(1)
    runCurrent()
    // Assert the query has now been processed.
}
~~~

Adapt assertions to the actual state contract. Avoid sleeps: they make tests slow and flaky.

## 3. Testing hot flows

StateFlow is conflated; assert current state or use a collector when intermediate emissions are part of the contract. For SharedFlow, explicitly test replay, buffer capacity, and behavior with no subscribers when those settings matter.

A test collector can keep a WhileSubscribed upstream active. Ensure the collector setup matches the behavior being tested.

## 4. Cancellation tests

Verify cancellation reaches the underlying operation and cleanup executes. Test cancellation separately from ordinary failure; they are different control-flow outcomes.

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
