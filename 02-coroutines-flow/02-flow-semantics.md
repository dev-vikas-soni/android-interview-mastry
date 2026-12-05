# Flow Semantics & Operator Behavior

## 1. Cold Flow versus hot streams

A normal Flow is usually cold: its upstream block starts for each collector. StateFlow and SharedFlow are hot: they exist independently of an individual collector and broadcast according to their contracts.

| Type | Starts without collector? | Replay/current value | Typical use |
|---|---:|---|---|
| Flow | Usually no | No built-in replay | A computation/stream per collection |
| StateFlow | Yes | Always has current value | Observable state |
| SharedFlow | Yes | Configurable replay | Broadcast events/signals |

Avoid saying every Flow is cold: Flow is an interface and operators can wrap hot sources. Explain the concrete source semantics.

## 2. Flow pipeline

~~~mermaid
flowchart LR
    A[Source] --> B[Intermediate operators]
    B --> C[Terminal collector]
    C --> D[Side effect or UI state]
    E[Cancellation] -. stops collection .-> C
    C -. propagates upstream .-> A
~~~

Intermediate operators generally build a pipeline; terminal operators such as collect, first, and toList trigger collection.

## 3. Operator semantics interviewers probe

- **map:** transform each value.
- **filter:** retain matching values.
- **buffer:** decouple upstream and downstream with a channel boundary; changes concurrency and buffering behavior.
- **conflate:** let a slow collector skip intermediate values and receive the latest available value.
- **collectLatest:** cancel the previous action when a new value arrives.
- **flatMapLatest:** switch to a new inner Flow and cancel the previous inner collection.
- **debounce:** emit after a quiet interval; useful for search input, not a substitute for cancellation or server rate limiting.
- **distinctUntilChanged:** suppress consecutive equal values.

Do not treat these as interchangeable. conflate does not cancel the collector's current action, while collectLatest cancels the previous action block.

## 4. StateFlow for UI state

~~~kotlin
data class SearchUiState(
    val query: String = "",
    val results: List<SearchResult> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)

class SearchViewModel(
    private val repository: SearchRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    fun onQueryChanged(query: String) {
        _uiState.update { it.copy(query = query) }
    }
}
~~~

StateFlow conflates updates and exposes the latest state, not a guaranteed event log. Do not use it when every intermediate event must be delivered and processed.

## 5. Sharing upstream work

stateIn and shareIn convert an upstream Flow into a shared hot stream within a supplied scope. SharingStarted controls when upstream collection starts and stops.

~~~kotlin
val uiState: StateFlow<UiState> = repository.observe()
    .map(::toUiState)
    .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UiState.Loading,
    )
~~~

The timeout is a policy choice, not a universal best practice. Explain why it suits the screen and what happens when no collectors remain.

## 6. Common comparisons

| Comparison | Distinction |
|---|---|
| collect vs collectLatest | Sequential action vs cancellation of prior action on a new value |
| flatMapConcat vs flatMapMerge vs flatMapLatest | Sequential vs concurrent vs latest-only inner flows |
| StateFlow vs SharedFlow | State with mandatory current value vs configurable broadcast/replay |
| buffer vs conflate | Queue according to buffer policy vs skip intermediate values |
| debounce vs sample | Wait for quiet period vs emit periodically/latest value |

## 7. Design questions

Before choosing an operator, answer: Can values be dropped? Can old work be cancelled? Must every event be processed? Is ordering important? What is the maximum acceptable queue/memory growth? Who owns the upstream subscription?

## References

- [Kotlin coroutines overview](https://kotlinlang.org/docs/coroutines-overview.html)
- [Android Kotlin Flow guide](https://developer.android.com/kotlin/flow)
- [Android lifecycle-aware coroutine APIs](https://developer.android.com/topic/libraries/architecture/coroutines)
