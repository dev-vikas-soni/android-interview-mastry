# Compose State, Ownership, and Recomposition

This chapter teaches you to design a screen's state from a real feature, not memorize Compose APIs. We will use a **product search and filter screen** throughout: the user types a query, selects a category, sees loading/results/empty/error states, opens a product, and expects the screen to behave correctly after rotation or process recreation.

## 1. Start with the feature, not with remember

Before choosing an API, list the values and ask three questions:

1. **Who is authoritative?** Who decides the correct value?
2. **Who needs it?** One component, sibling components, the whole screen, or multiple screens?
3. **How long must it live?** Until a recomposition, while this destination exists, across rotation, after process death, or permanently?

For the search feature:

| Value | Authority | Lifetime | Typical owner |
|---|---|---|---|
| Whether a filter chip is pressed for a local preview | Component | While composed | `remember` |
| Search query and selected category | Screen behavior | Screen + restoration policy | ViewModel / SavedStateHandle |
| Current result list | Repository-backed data | Re-fetch/reconstruct | Repository + ViewModel |
| Product favourite | Domain/user data | Across app restarts/devices | Repository/database/server |
| Animation progress of a chip | Presentation only | Animation lifetime | Animation API |

A useful rule: **put state at the lowest owner that can satisfy both sharing and lifetime requirements**. Hoisting everything to a ViewModel makes simple components harder to reuse; keeping business decisions inside a composable makes them hard to test and easy to lose.

## 2. State hoisting: make the component a function of inputs

A quantity control should not secretly own the cart's quantity. It should display the value supplied by its owner and report intent.

```kotlin
@Composable
fun QuantityControl(
    quantity: Int,
    onQuantityChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        IconButton(
            enabled = quantity > 0,
            onClick = { onQuantityChange((quantity - 1).coerceAtLeast(0)) },
        ) { Icon(Icons.Default.Remove, contentDescription = "Decrease quantity") }

        Text(quantity.toString())

        IconButton(
            onClick = { onQuantityChange(quantity + 1) },
        ) { Icon(Icons.Default.Add, contentDescription = "Increase quantity") }
    }
}
```

The parent owns the source of truth:

```kotlin
@Composable
fun CartLine() {
    var quantity by rememberSaveable { mutableIntStateOf(1) }

    QuantityControl(
        quantity = quantity,
        onQuantityChange = { quantity = it },
    )
}
```

**What happens:** the parent passes the current quantity down. A click sends an event up. The parent changes state; Compose observes that write and updates the affected UI. The child does not need to know whether the value came from a ViewModel, a database, or a preview.

This is unidirectional data flow (UDF): state down, events up. It is not merely a style preference; it gives one authoritative place to enforce rules such as stock limits, minimum quantity, analytics, and cart updates.

Imports for the snippets: `androidx.compose.runtime.*`, `androidx.compose.runtime.saveable.rememberSaveable`, `androidx.compose.foundation.layout.*`, `androidx.compose.material.icons.Icons`, `androidx.compose.material.icons.filled.Add`, `androidx.compose.material.icons.filled.Remove`, `androidx.compose.material3.*`, `androidx.compose.ui.Alignment`, `androidx.compose.ui.Modifier`. Material icon artifacts may need to be added to the app module.

## 3. Why mutating a normal collection does not update the screen

This code looks plausible but is wrong:

```kotlin
var names by remember { mutableStateOf(mutableListOf("Ada")) }

fun addGrace() {
    names.add("Grace") // mutates the same list; does not assign Compose state
}
```

Compose observes writes to snapshot state. Calling `add` changes an ordinary mutable list; it does not write a new value to the `MutableState` object. No observable state write means no reliable invalidation.

Use immutable replacement:

```kotlin
var names by remember { mutableStateOf(listOf("Ada")) }
names = names + "Grace"
```

The assignment writes a new list reference to snapshot state. For large, frequently mutated collections, snapshot-aware collections such as `SnapshotStateList` can be appropriate, but choose them intentionally: they have different mutation and ownership semantics. Do not confuse Kotlin's read-only `List` interface with deep immutability; the backing implementation may still be mutable.

## 4. Model screen states so impossible combinations cannot occur

A screen with four booleans (`isLoading`, `hasError`, `isEmpty`, `hasContent`) can represent contradictory combinations. Use a model that expresses the states the product actually supports:

```kotlin
sealed interface SearchUiState {
    data object Initial : SearchUiState
    data class Loading(val previous: List<Product> = emptyList()) : SearchUiState
    data class Content(val products: List<Product>) : SearchUiState
    data object Empty : SearchUiState
    data class Failure(
        val message: String,
        val previous: List<Product> = emptyList(),
    ) : SearchUiState
}
```

This example assumes Kotlin 1.9+ for `data object`. Notice that refresh can retain old results while loading or after a failure. That is a product decision represented explicitly, rather than an accidental combination of booleans.

A UI renders the state; it does not invent the state machine:

```kotlin
@Composable
fun SearchResults(state: SearchUiState, onRetry: () -> Unit) {
    when (state) {
        SearchUiState.Initial -> EmptySearchPrompt()
        is SearchUiState.Loading -> {
            if (state.previous.isNotEmpty()) ProductList(state.previous)
            LinearProgressIndicator()
        }
        is SearchUiState.Content -> ProductList(state.products)
        SearchUiState.Empty -> EmptyResults()
        is SearchUiState.Failure -> {
            if (state.previous.isNotEmpty()) ProductList(state.previous)
            ErrorPanel(state.message, onRetry)
        }
    }
}
```

The helper composables and `Product` model are feature-specific placeholders. The important part is exhaustive rendering: adding a new state forces the compiler to identify places that must handle it.

## 5. Race conditions: why cancellation is not the whole policy

Consider this timeline:

1. User types `ca`; request A starts.
2. User types `cat`; request B starts.
3. B returns first and displays cat results.
4. A returns later and incorrectly replaces them with ca results.

The feature needs a **latest-query-wins** policy. Cancellation is useful, but some callback-based or remote operations may not stop immediately when their coroutine is cancelled. Protect publication with request identity as well.

```kotlin
class SearchViewModel(
    private val repository: SearchRepository,
) : ViewModel() {
    private var searchJob: Job? = null
    private var requestId = 0L

    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Initial)
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    fun search(query: String) {
        val thisRequest = ++requestId
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _uiState.value = SearchUiState.Loading()
            try {
                val products = repository.search(query)
                if (thisRequest == requestId) {
                    _uiState.value = if (products.isEmpty()) {
                        SearchUiState.Empty
                    } else {
                        SearchUiState.Content(products)
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: IOException) {
                if (thisRequest == requestId) {
                    _uiState.value = SearchUiState.Failure("Search failed")
                }
            }
        }
    }
}
```

This is an illustrative ViewModel excerpt. It assumes AndroidX Lifecycle ViewModel, Kotlin coroutines, StateFlow, and a suspend repository. Production code should also define debounce policy, query normalization, retry behavior, error mapping, and whether old results remain visible. Never swallow `CancellationException`: structured concurrency relies on cancellation propagating.

For a stream of query changes, `flatMapLatest` is often a natural latest-wins operator. Still understand the repository's cancellation behavior and protect side effects at the correct boundary.

## 6. Choose the correct lifetime mechanism

| Mechanism | What it survives | What it does not guarantee |
|---|---|---|
| `remember` | Recomposition while the same call remains in composition | Leaving composition, Activity recreation |
| `rememberSaveable` | Supported saved-state recreation | Arbitrary large objects or durable business work |
| `ViewModel` | Configuration change for its ViewModelStoreOwner | Process death, permanent persistence |
| `SavedStateHandle` | Small restoration inputs with saved-state integration | A database or durable job queue |
| Repository/database/DataStore | App restarts according to persistence design | Automatic UI restoration without reconstruction |

For search, save the query and selected category if product requirements say they should return after process recreation. Re-query or restore results from a cache. Do not put a huge result list or an in-flight network operation into saved instance state.

## 7. What recomposition actually means

When a composable reads snapshot state, Compose records that read. A relevant state write can invalidate the scope that observed it. The Recomposer schedules work; eligible scopes may re-run, skip, or have work coalesced. A composable must not depend on being called exactly once.

Composition, layout, and drawing are distinct phases. A state read in composition can invalidate composition; a read in a placement or draw lambda can often be handled in that later phase. Therefore:

- Recomposition is not synonymous with redraw.
- A high recomposition count is not proof of jank.
- A low recomposition count is not proof of smooth scrolling.
- Never put network calls, analytics, navigation, or arbitrary external mutation in a composable body.

Runtime details are expanded in [chapter 06](06-compose-runtime-internals.md); phase-specific performance is in [chapter 02](02-stability-and-performance.md) and [chapter 14](14-performance-profiling-and-production.md).

## 8. Interview answers that show engineering judgment

**Where should state live?** “I decide from authority, sharing, and lifetime. A local disclosure animation stays local; query and filter state belong to the screen state holder; durable favourites belong in the repository. I can explain what survives rotation and process death separately.”

**Why immutable UI state?** “It gives consumers a coherent snapshot and makes transitions testable. It prevents hidden mutation through aliases. I still check the actual collection implementation because Kotlin's read-only interfaces do not guarantee deep immutability.”

**Does recomposition mean redraw?** “No. State reads invalidate scopes, and composition, layout, and draw are separate. I use traces to find the expensive phase instead of optimizing a counter.”

**When is hoisting harmful?** “When a purely local visual detail is lifted to a distant owner without sharing or lifetime requirements. It expands APIs and couples components unnecessarily.”

## 9. Practice: build and test the search screen

Implement the feature with:
- Query input, category chips, loading, content, empty, and error.
- A fake repository that allows tests to complete requests in arbitrary order.
- A latest-wins policy, including cancellation propagation.
- Query/filter restoration after Activity recreation.
- A test proving an old response cannot replace a newer query.
- A decision record explaining which state is local, screen-owned, and durable.

**Acceptance criteria:** explain each state owner's lifetime; demonstrate the stale-response test failing before the fix and passing after it; rotate and recreate the process to verify only the intended state is restored.

## References

- [Thinking in Compose](https://developer.android.com/develop/ui/compose/mental-model)
- [State and Jetpack Compose](https://developer.android.com/develop/ui/compose/state)
- [Save UI state](https://developer.android.com/topic/libraries/architecture/saving-states)
- [Kotlin cancellation](https://kotlinlang.org/docs/cancellation-and-timeouts.html)
