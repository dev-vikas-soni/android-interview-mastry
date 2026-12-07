# Android Lifecycle Integration

## 1. Match work lifetime to its owner

| Owner | Typical scope | Lifetime |
|---|---|---|
| ViewModel | viewModelScope | Until ViewModel is cleared |
| Composable effect | LaunchedEffect | While effect key is active |
| Composable callback | rememberCoroutineScope | While composition scope remains valid |
| Lifecycle-aware screen collector | repeatOnLifecycle | While lifecycle is at/above chosen state |
| Application/process service | Explicit application-owned scope | Only for intentionally process-wide work |

Ask what should happen on navigation, configuration change, backgrounding, process death, and user cancellation. These are different lifecycle events and should not be treated as one generic "screen closed" case.

## 2. Collect UI state with lifecycle awareness

For Views:

~~~kotlin
lifecycleScope.launch {
    repeatOnLifecycle(Lifecycle.State.STARTED) {
        viewModel.uiState.collect(::render)
    }
}
~~~

For Compose:

~~~kotlin
@Composable
fun ProfileRoute(viewModel: ProfileViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ProfileScreen(state = state)
}
~~~

The UI collector's lifecycle and the ViewModel's work lifecycle differ. Stopping collection does not automatically clear the ViewModel. With repeatOnLifecycle, the inner block is cancelled below the chosen state and relaunched when the lifecycle returns.

## 3. Compose effect APIs

- **LaunchedEffect(key):** launches work tied to composition and restarts when keys change.
- **rememberCoroutineScope():** scope for launching from callbacks such as click handlers.
- **DisposableEffect(key):** registers a resource/listener and disposes it when leaving or when keys change.
- **SideEffect:** publishes Compose state to non-Compose code after successful composition; not a coroutine launcher.
- **rememberUpdatedState:** lets a long-lived effect use the latest callback/value without restarting solely because that value changed.

Avoid launching coroutines directly during composition. Composition can run repeatedly; side effects belong in effect APIs or event callbacks. Do not put durable uploads or business operations in LaunchedEffect merely because the UI starts them.

## 4. Latest-query-wins example

This is a complete ViewModel-level example. It assumes the repository's suspend search is main-safe and returns a list; the repository should move blocking I/O to an injected dispatcher internally.

~~~kotlin
import androidx.lifecycle.ViewModel
import java.io.IOException
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted

data class SearchResult(val id: String, val title: String)

interface SearchRepository {
    suspend fun search(query: String): List<SearchResult>
}

sealed interface SearchUiState {
    data object Empty : SearchUiState
    data object Loading : SearchUiState
    data class Success(val results: List<SearchResult>) : SearchUiState
    data class Failure(val message: String) : SearchUiState
}

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class SearchViewModel(
    private val repository: SearchRepository,
) : ViewModel() {
    private val query = MutableStateFlow("")

    val results: StateFlow<SearchUiState> = query
        .debounce(300)
        .distinctUntilChanged()
        .flatMapLatest { text ->
            if (text.isBlank()) {
                flowOf(SearchUiState.Empty)
            } else {
                flow {
                    emit(SearchUiState.Loading)
                    emit(SearchUiState.Success(repository.search(text)))
                }.catch { failure ->
                    // Flow catch is transparent to cancellation; expected failures become UI state.
                    if (failure is IOException) emit(SearchUiState.Failure(failure.message ?: "Network request failed")) else throw failure
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SearchUiState.Empty,
        )

    fun onQueryChanged(value: String) {
        query.value = value
    }
}
~~~

flatMapLatest cancels collection of the previous inner flow when a new debounced query arrives. That prevents stale results only when the upstream operation cooperates with cancellation. A blocking client that ignores interruption may continue consuming resources; use a cancellable client and, where needed, a request-generation guard before publishing results.

WhileSubscribed(5_000) is a policy: upstream remains active briefly after the last collector disappears, then stops. It is useful for short lifecycle gaps but is not universally correct. The ViewModel can outlive a stopped UI collector, and the current query remains in StateFlow so the pipeline can restart.

## 5. Common production mistakes

- Collecting a UI Flow in an unbounded scope after the screen is gone.
- Assuming stopping collection cancels ViewModel-owned upstream work.
- Using LaunchedEffect(Unit) when work depends on changing inputs.
- Performing expensive synchronous work inside a composable.
- Modeling one-off effects without defining replay/consumption behavior.
- Duplicating network work because multiple collectors independently collect a cold Flow.
- Putting durable operations in a composition-owned scope.
- Using GlobalScope to "fix" work that is cancelled on navigation.

## 6. Interview follow-ups

**Why use collectAsStateWithLifecycle instead of collectAsState?**

For Android UI, lifecycle-aware collection stops collecting below the configured lifecycle state, reducing unnecessary work while the UI is not visible. It does not destroy the ViewModel or automatically cancel all work owned by it.

**Does flatMapLatest guarantee the old HTTP request is stopped?**

It cancels the previous inner collection. The HTTP client and repository must cooperate with cancellation; otherwise the remote/server work may continue even though its result should no longer be published.

**Where should an upload live?**

Clarify required lifetime. A screen-only upload can belong to a ViewModel. An upload that must survive process death needs persisted operation state and a durable scheduler such as WorkManager, or a foreground service when the work is immediate and user-visible under current platform rules.

## References

- [Android coroutine guidance](https://developer.android.com/kotlin/coroutines)
- [Lifecycle-aware coroutine APIs](https://developer.android.com/topic/libraries/architecture/coroutines)
- [Compose and Kotlin coroutines](https://developer.android.com/develop/ui/compose/kotlin)
## 7. Multiple flows with repeatOnLifecycle

Launch one child collection per stream inside the lifecycle block. The block is cancelled below the target state and recreated when the lifecycle returns.

~~~kotlin
viewLifecycleOwner.lifecycleScope.launch {
    viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
        launch { viewModel.uiState.collect(::render) }
        launch { viewModel.effects.collect(::handleEffect) }
    }
}
~~~

Do not write sequential infinite collections in the same block:

~~~kotlin
repeatOnLifecycle(Lifecycle.State.STARTED) {
    viewModel.uiState.collect(::render) // Never completes
    viewModel.effects.collect(::handleEffect) // Usually never reached
}
~~~

A lifecycle restart creates new collectors. Therefore event replay and consumption semantics still matter; repeatOnLifecycle does not make a SharedFlow durable.

## 8. ViewModel work versus UI collection

A common architecture is: ViewModel owns state production in viewModelScope; the Fragment/Composable owns only the active UI subscription. When the UI stops, collection stops, but a StateFlow retains its latest value. Whether upstream work also stops depends on the ViewModel pipeline—for example, stateIn(WhileSubscribed) observes subscriber count, while a separately launched viewModelScope job continues until the ViewModel is cleared.

Do not infer upstream cancellation merely because the screen is not rendering. Trace the actual Job owner and sharing policy.

## 9. Compose keys and stale callbacks

LaunchedEffect restarts when a key changes. Use stable keys that represent the operation identity; using a constant key for work that depends on changing input can leave stale work running. Conversely, keying on an unstable object can restart expensive work on every recomposition. For a long-lived effect that should keep running but invoke the latest callback, use rememberUpdatedState rather than restarting solely for callback identity.

~~~kotlin
@Composable
fun ObserveConnection(
    source: ConnectionSource,
    onChanged: (ConnectionState) -> Unit,
) {
    val latestOnChanged by rememberUpdatedState(onChanged)
    LaunchedEffect(source) {
        source.states.collect { latestOnChanged(it) }
    }
}
~~~

This does not make the source process-durable; it only handles callback freshness within the composition lifetime.

## 10. Lifecycle decision table

| Requirement | Appropriate owner/pattern | Important caveat |
|---|---|---|
| Render screen state only while visible | repeatOnLifecycle / collectAsStateWithLifecycle | Stops collection, not necessarily ViewModel work |
| Load data for a ViewModel | viewModelScope | Ends when ViewModel is cleared, not on every STOP |
| Work tied to a composable identity | LaunchedEffect(key) | Key changes cancel/restart |
| User-triggered short UI operation | rememberCoroutineScope or ViewModel event | Pick owner based on whether it is UI-only or business work |
| Must survive process death | Persist operation + WorkManager or platform-appropriate service | A coroutine scope alone cannot survive process death |
