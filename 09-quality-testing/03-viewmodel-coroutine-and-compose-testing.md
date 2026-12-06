# Testing Android ViewModels, Coroutines & UI

This chapter answers a common interview question: “You have a ViewModel that loads data. How would you test it?”

The simple answer is: test the decision-making without Android first, then test Android-specific behavior on a device when the real framework matters.

## 1. Start with the behavior

Imagine a profile screen. It loads a profile, shows a loading state, and lets the user retry after an error.

Test that:
- The screen starts in a loading state.
- A successful request shows the profile.
- A failed request shows an error.
- Retry starts another request.
- Leaving the screen cancels screen-owned work.
- A slow old request cannot replace newer data.

Most of these are ViewModel behaviors. They do not need an emulator.

## 2. Make the ViewModel easy to test

Keep the ViewModel dependent on a small interface. Do not make a unit test create Retrofit, Room, or a real Activity.

~~~kotlin
data class Profile(val id: String, val name: String)

interface ProfileRepository {
    suspend fun loadProfile(): Profile
}

sealed interface ProfileUiState {
    data object Loading : ProfileUiState
    data class Content(val profile: Profile) : ProfileUiState
    data class Error(val message: String) : ProfileUiState
}

class ProfileViewModel(
    private val repository: ProfileRepository
) : ViewModel() {
    private val _state = MutableStateFlow<ProfileUiState>(ProfileUiState.Loading)
    val state: StateFlow<ProfileUiState> = _state.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _state.value = ProfileUiState.Loading
            _state.value = try {
                ProfileUiState.Content(repository.loadProfile())
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                ProfileUiState.Error("Could not load profile")
            }
        }
    }
}
~~~

Cancellation is rethrown. It is how coroutines stop when their owner goes away. It should not be shown as an ordinary network error.

## 3. Use a fake repository

A fake is a small working implementation that you control. It can return a value, fail, or record calls.

~~~kotlin
class FakeProfileRepository : ProfileRepository {
    var result: Result<Profile> = Result.success(Profile("42", "Asha"))
    var calls = 0

    override suspend fun loadProfile(): Profile {
        calls++
        return result.getOrThrow()
    }
}
~~~

A test can check state without a network or database:

~~~kotlin
@Test
fun successfulLoadShowsProfile() = runTest {
    val repository = FakeProfileRepository()
    val viewModel = ProfileViewModel(repository)

    viewModel.load()
    advanceUntilIdle()

    assertEquals(
        ProfileUiState.Content(Profile("42", "Asha")),
        viewModel.state.value
    )
    assertEquals(1, repository.calls)
}
~~~

This example assumes the test replaces Dispatchers.Main before creating the ViewModel, because viewModelScope uses Main.

## 4. Control coroutine time

Do not use Thread.sleep() or real delays to wait for a coroutine test. They make tests slow and flaky.

Use kotlinx-coroutines-test:
- runTest creates a test coroutine scope.
- StandardTestDispatcher queues work until the test advances it.
- runCurrent() runs work that is ready now.
- advanceTimeBy() moves virtual time forward.
- advanceUntilIdle() runs scheduled work until no work is left.

Use one shared test scheduler for dispatchers in the same test. If a Flow never completes, collect only the part you need or launch the collector in backgroundScope.

For debounced search, advance virtual time rather than waiting in real time. Type “c”, “ca”, then “cat” quickly and check that only “cat” triggers a search.

## 5. Test hot Flows correctly

A StateFlow always has a current value. A SharedFlow may have no replay, so values emitted before a collector starts can be lost.

Start collecting before emitting an event when the event is not replayed.

~~~kotlin
@Test
fun activeCollectorReceivesEvent() = runTest {
    val events = MutableSharedFlow<String>()
    val received = mutableListOf<String>()

    backgroundScope.launch {
        events.collect { received += it }
    }
    runCurrent()

    events.emit("saved")
    assertEquals(listOf("saved"), received)
}
~~~

Usually the important result is the state or event the user can observe, not the internal dispatcher details.

## 6. Fakes or mocks?

| Use | Good choice | Why |
|---|---|---|
| Repository returns predictable data | Fake | Simple and readable |
| Verify a boundary was called once | Mock or call counter | Checks a specific interaction |
| SQL query and Room mapping | Real in-memory Room database | Tests actual database behavior |
| JSON parsing | Real serializer with fixtures | Catches schema and adapter issues |
| HTTP error mapping | MockWebServer | Exercises the real client stack |

A mock can prove that a method was called. It cannot prove that the SQL query, JSON adapter, or HTTP configuration works.

Do not mock every class. Too many mocks can make a test pass even when the real pieces do not work together.

## 7. Robolectric or instrumented tests?

Robolectric runs in a local JVM and provides simulated Android framework behavior. It is useful when code needs Android APIs but not a real device.

Instrumented tests run on an emulator or physical device. Use them when the real framework, rendering, permissions, hardware, or interaction with another app matters.

| Question | Robolectric | Instrumented |
|---|---|---|
| Runs where? | Local JVM | Emulator or device |
| Feedback | Usually faster | Usually slower |
| Real rendering/GPU? | No | Yes |
| Real permission flow? | Simulated | Yes |
| Best use | Framework-dependent logic | Platform and user journey behavior |

Neither replaces unit tests. Choose the smallest test that proves the behavior you care about.

## 8. Compose UI tests

Test what the user can see and do. Give important controls clear semantics and stable test tags only when needed.

~~~kotlin
@get:Rule
val composeRule = createComposeRule()

@Test
fun retryButtonCallsRetry() {
    var retryCount = 0

    composeRule.setContent {
        ErrorContent(onRetry = { retryCount++ })
    }

    composeRule.onNodeWithText("Try again").performClick()
    assertEquals(1, retryCount)
}
~~~

For a screen backed by a ViewModel, test the state-to-UI mapping with fake state first. Then add a smaller number of tests for important journeys such as loading, retry, navigation, and accessibility semantics.

Avoid asserting the full internal composable tree. Small UI refactors should not break tests when user-visible behavior stays the same.

## 9. Common testing mistakes

| Mistake | Why it hurts | Better approach |
|---|---|---|
| Waiting with Thread.sleep | Slow and timing-sensitive | Use virtual time |
| Creating ViewModel before setting Main | It may capture the wrong dispatcher | Set Main first |
| Emitting SharedFlow before collecting | The event may be missed | Start collector, then emit |
| Mocking Room and Retrofit in every test | Real adapter bugs go undetected | Add integration tests |
| Testing private methods | Couples tests to implementation | Test public behavior |
| Running every test on an emulator | Slow feedback | Keep business tests on JVM |
| Ignoring cancellation | Work may continue after owner is gone | Test cancellation and lifecycle stop/restart |

## 10. Interview questions

**Q: How do you test a ViewModel that uses viewModelScope?**

I replace the Main dispatcher with a test dispatcher before creating the ViewModel. I give it a fake repository, trigger the action, advance the test scheduler, and assert the public StateFlow state. I reset Main after the test.

**Q: Why use a fake instead of a mock?**

A fake behaves like a small, controlled dependency. It is easy to read and can return success or failure. I use a mock when I specifically need to verify an interaction, not as a replacement for testing real database or network behavior.

**Q: How do you test debounce?**

I use virtual time from kotlinx-coroutines-test. I send several inputs, advance time to just before the debounce window and check that no request happened, then advance past the window and check that only the latest input was used.

**Q: When do you choose an instrumented test?**

When behavior depends on the real Android system: rendering, permissions, hardware, system UI, or interaction with another app. I keep business rules in faster JVM tests.

**Q: What does a flaky test tell you?**

It often means the test depends on uncontrolled time, scheduling, shared state, a network, or device conditions. I find and control that dependency instead of adding a longer sleep.

## 11. Practice exercise

Build a ViewModel for a paged search screen. Write tests for:
1. Initial loading state.
2. Successful first page.
3. Error and retry.
4. Fast typing where only the latest query should win.
5. Cancellation when a newer query arrives.
6. Loading the next page without losing or duplicating items.
7. A Flow collector stopping and restarting with the screen lifecycle.

Then add one Room integration test and one Compose UI test. Be ready to explain what each test proves and what it does not prove.

## References

- [Part 23 — Testing, by AB nay](https://medium.com/cross-commit/part-23-testing-de5231c52eba) — source topic map; only public excerpts were available during this review.
- [Android testing fundamentals](https://developer.android.com/training/testing/fundamentals)
- [Testing Kotlin coroutines](https://kotlinlang.org/api/kotlinx.coroutines/kotlinx-coroutines-test/)
- [Testing in Jetpack Compose](https://developer.android.com/develop/ui/compose/testing)
- [Robolectric](https://robolectric.org/)

## Senior-level test design answers

### “How do you test a ViewModel that collects StateFlow?”
Use runTest with a shared TestCoroutineScheduler, replace Main when the ViewModel uses Main, and start collection before asserting emissions when needed. Assert state transitions and cancellation, not implementation-specific dispatcher threads. Restore Main after each test.

### “Why can a StateFlow test miss intermediate values?”
StateFlow represents current state and conflates updates for slow collectors. A test that expects every assignment as an event is testing the wrong contract. If every event matters, model it as an event stream with explicit buffering/delivery semantics.

### “How do you test Compose with a ViewModel?”
Prefer injecting a state/event contract and test the composable against controlled state for UI behavior; test ViewModel business/state transitions separately. Add an integration test where wiring, lifecycle collection or navigation is the risk. Avoid mocking Compose runtime internals.
