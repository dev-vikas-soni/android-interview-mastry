# Flow Semantics & Operator Behavior

## 1. Cold Flow versus hot streams

A normal Flow is usually cold: its upstream block starts for each collector. StateFlow and SharedFlow are hot: they exist independently of an individual collector and broadcast according to their contracts.

| Type | Starts without collector? | Replay/current value | Typical use |
|---|---:|---|---|
| Flow | Usually no | No built-in replay | A computation/stream per collection |
| StateFlow | Yes | Always has current value | Observable state |
| SharedFlow | Yes | Configurable replay | Broadcast events/signals |

Avoid saying every Flow is cold: Flow is an interface and operators can wrap hot sources. Explain the concrete source semantics. Coldness also means two collectors can trigger two upstream executions. If that represents duplicate network requests or database observers, sharing may be needed—but sharing changes lifetime, caching, and backpressure semantics and must be deliberate.

## 2. Flow pipeline

```mermaid
flowchart LR
    A[Source] --> B[Intermediate operators]
    B --> C[Terminal collector]
    C --> D[Side effect or UI state]
    E[Cancellation] -. stops collection .-> C
    C -. propagates upstream .-> A
```

Intermediate operators generally build a pipeline; terminal operators such as collect, first, and toList trigger collection. Flow is sequential by default: upstream emission and downstream processing execute in one coroutine unless an operator introduces a concurrency boundary such as buffer, flowOn, or a flattening operator.

## 3. Operator semantics interviewers probe

- **map:** transform each value.
- **filter:** retain matching values.
- **buffer:** decouple upstream and downstream with a channel boundary; changes concurrency and buffering behavior.
- **conflate:** let a slow collector skip intermediate values and receive the latest available value.
- **collectLatest:** cancel the previous action when a new value arrives.
- **flatMapLatest:** switch to a new inner Flow and cancel the previous inner collection.
- **debounce:** emit after a quiet interval; useful for search input, not a substitute for cancellation or server rate limiting.
- **distinctUntilChanged:** suppress consecutive equal values.

Do not treat these as interchangeable. conflate does not cancel the collector's current action, while collectLatest cancels the previous action block. Cancellation of a previous inner Flow also depends on cooperative cancellation in the upstream implementation; blocking or cancellation-ignoring code can delay the switch.

## 4. Context and flowOn

Flow context preservation is a core invariant: downstream operators run in the collector's context unless an operator explicitly changes upstream execution. `flowOn` changes the context of operators above it, not below it, and may introduce a channel boundary when dispatchers differ.

```kotlin
fun observeArticles(): Flow<List<Article>> =
    flow { emit(api.fetchArticles()) }
        .map(::toDomain)
        .flowOn(ioDispatcher)
```

Prefer placing dispatcher ownership close to blocking work. Do not use flowOn as a blanket decoration; understand which upstream operations move and whether the boundary affects buffering/order. A flow builder must not emit from an unrelated context; use flowOn or a channelFlow when concurrent/context-shifted emission is truly required.

## 5. Exception transparency

Exceptions from upstream can be handled with catch, but catch is transparent to downstream failures and does not catch cancellation as an ordinary error. A catch operator handles exceptions from operators above it, not failures thrown by downstream collector code.

```kotlin
repository.observe()
    .map(::toUiModel)
    .catch { error ->
        if (error is CancellationException) throw error
        emit(UiState.Error(error.toUserMessage()))
    }
    .collect(::render)
```

Use retry/retryWhen only for failures that are plausibly transient. Add bounded attempts, exponential backoff, jitter, and cancellation-aware delay. Retrying non-idempotent writes can duplicate effects; the server/API contract must support idempotency or deduplication.

## 6. StateFlow for UI state

```kotlin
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
```

StateFlow conflates updates and exposes the latest state, not a guaranteed event log. It suppresses equal values according to equality. Updates should be immutable snapshots; mutating a list held inside state without assigning a new value can prevent observers from seeing a meaningful change. The update lambda may be evaluated more than once under contention, so keep it pure and free of side effects.

Do not use StateFlow when every intermediate event must be delivered and processed. Model durable state as state; model commands/events with an explicit delivery and replay policy. A SharedFlow with replay zero can lose an event when no subscriber is active, while replay can cause the same event to be handled again after a new collector appears.

## 7. Sharing upstream work

stateIn and shareIn convert an upstream Flow into a shared hot stream within a supplied scope. SharingStarted controls when upstream collection starts and stops.

```kotlin
val uiState: StateFlow<UiState> = repository.observe()
    .map(::toUiState)
    .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UiState.Loading,
    )
```

The timeout is a policy choice, not a universal best practice. Explain why it suits the screen and what happens when no collectors remain. `WhileSubscribed` can restart upstream work after the stop timeout; if upstream is expensive, decide whether cached state is retained and whether a new subscription should refresh. `Eagerly` starts immediately and `Lazily` starts on first subscriber but remains active according to its contract. The sharing scope controls how long the shared producer can live.

## 8. Backpressure, buffering, and throughput

Flow's default sequential behavior naturally makes a fast producer wait for a slow collector. Buffering allows stages to overlap but introduces queued values and memory use. A bounded buffer eventually suspends the producer; a conflated/latest policy discards values. Choose based on the meaning of data: telemetry snapshots may be droppable, financial ledger events generally are not.

Ask four questions: Is every value important? What is the maximum acceptable latency? What is the maximum queue size? What should happen when downstream is slower for a long period? There is no universal "fastest" operator independent of these semantics.

## 9. Common comparisons

| Comparison | Distinction |
|---|---|
| collect vs collectLatest | Sequential action vs cancellation of prior action on a new value |
| flatMapConcat vs flatMapMerge vs flatMapLatest | Sequential vs concurrent vs latest-only inner flows |
| StateFlow vs SharedFlow | State with mandatory current value vs configurable broadcast/replay |
| buffer vs conflate | Queue according to buffer policy vs skip intermediate values |
| debounce vs sample | Wait for quiet period vs emit periodically/latest value |

## 10. Testing Flow correctly

Use a test dispatcher sharing one TestCoroutineScheduler. Assert emissions and completion, not arbitrary wall-clock delays. Turbine is a common test library for asserting item/error/complete events, but the same principles apply to direct collection. Test cold-flow re-execution, cancellation, retry count, latest-wins behavior, and sharing start/stop policy. For StateFlow, assert the current state and meaningful transitions; do not assume every rapid update is observed by a slow collector.

## 11. Design questions and interview answer signals

- **When is StateFlow better than SharedFlow?** When consumers need the latest state immediately and equality conflation is acceptable.
- **When is SharedFlow better?** For broadcast signals with explicit replay/buffer semantics; still explain loss/replay behavior.
- **Why can flatMapLatest still show stale results?** A non-cooperative source may not stop promptly, or downstream side effects may already have started; attach request identity and make cancellation effective.
- **What does flowOn affect?** Upstream operators only; downstream remains in collector context.
- **Can catch handle collector exceptions?** No; it is exception-transparent downstream.
- **How do you avoid unbounded memory?** Use bounded buffers, backpressure, conflation, or dropping policies based on domain semantics.

## 12. Senior/Staff scenario

A shared repository Flow feeds a screen, a badge count, and analytics. The screen can disappear, analytics must not block UI, and a slow consumer must not cause unbounded buffering. Design ownership and stream topology. A strong answer separates product state from analytics events, shares only where duplicate upstream work is undesirable, chooses an explicit buffer/drop policy for telemetry, and documents who owns the producer scope. It also measures subscription churn and request duplication.

## 13. Practice lab

Build a search pipeline with debounce, distinctUntilChanged, flatMapLatest, retry with bounded exponential backoff, and typed UI state. Add tests for rapid input, cancellation, transient failure, permanent failure, and empty query. Then build a high-rate sensor stream and compare sequential collection, bounded buffer, conflate, and collectLatest; explain which samples are allowed to disappear.

## References

- [Kotlin Flow documentation](https://kotlinlang.org/docs/flow.html)
- [Android Kotlin Flow guide](https://developer.android.com/kotlin/flow)
- [Android lifecycle-aware coroutine APIs](https://developer.android.com/topic/libraries/architecture/coroutines)

## Senior-level Flow answers

### “Is Flow always cold?”
The Flow interface does not itself guarantee coldness. The flow builder creates a cold flow, while SharedFlow and StateFlow are hot shared flows; callback/channel adapters have their own behavior. I state the source contract and ownership rather than equating every Flow with cold work.

### “What does flowOn move?”
It changes the context of upstream operators before that flowOn boundary. The downstream collector remains in its own context. Context preservation and flow invariants mean a normal flow builder should not emit from an arbitrary different context; use channelFlow or an appropriate builder when concurrent sends are required.

### “Why is catch not a global try/catch?”
catch handles upstream exceptions relative to its position and is transparent to downstream collector failures and cancellation. Operator placement changes which failures it can see. I keep cancellation separate from domain errors and place recovery close to the boundary whose failures I understand.

### “When do you use buffer, conflate or collectLatest?”
buffer decouples producer/consumer with a channel and can increase concurrency/queued work; conflate allows the current collector action to finish while retaining the latest pending value; collectLatest cancels the previous action when a new value arrives. I choose based on whether every item matters, whether in-flight work is cancellable and what ordering the product requires.
