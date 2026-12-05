# Android Lifecycle Integration

## 1. Match work lifetime to its owner

| Owner | Typical scope | Lifetime |
|---|---|---|
| ViewModel | viewModelScope | Until ViewModel is cleared |
| Composable effect | LaunchedEffect | While effect key is active |
| Composable callback | rememberCoroutineScope | While composition scope remains valid |
| Lifecycle-aware screen collector | repeatOnLifecycle | While lifecycle is at/above chosen state |
| Application/process service | Explicit application-owned scope | Only for intentionally process-wide work |

Ask what should happen on navigation, configuration change, backgrounding, process death, and user cancellation.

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

The UI collector's lifecycle and the ViewModel's work lifecycle differ. Stopping collection does not automatically clear the ViewModel.

## 3. Compose effect APIs

- **LaunchedEffect(key):** launches work tied to composition and restarts when keys change.
- **rememberCoroutineScope():** scope for launching from callbacks such as click handlers.
- **DisposableEffect(key):** registers a resource/listener and disposes it when leaving or when keys change.
- **SideEffect:** publishes Compose state to non-Compose code after successful composition; not a coroutine launcher.

Avoid launching coroutines directly during composition. Composition can run repeatedly; side effects belong in effect APIs or event callbacks.

## 4. Latest-query-wins example

~~~kotlin
private val query = MutableStateFlow("")

val results: StateFlow<SearchUiState> =
    query
        .debounce(300)
        .distinctUntilChanged()
        .flatMapLatest { text ->
            if (text.isBlank()) flowOf(SearchUiState.Empty)
            else repository.search(text)
                .map(SearchUiState::Success)
                .catch { emit(SearchUiState.Failure(it)) }
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            SearchUiState.Empty,
        )
~~~

This policy makes older search work obsolete when a newer query arrives. Production code should classify expected failures, preserve cancellation, expose loading state, and consider whether the repository Flow is cancellable.

## 5. Common production mistakes

- Collecting a UI Flow in an unbounded scope after the screen is gone.
- Assuming stopping collection cancels ViewModel-owned upstream work.
- Using LaunchedEffect(Unit) when work depends on changing inputs.
- Performing expensive synchronous work inside a composable.
- Modeling one-off effects without defining replay/consumption behavior.
- Duplicating network work because multiple collectors independently collect a cold Flow.

## References

- [Android coroutine guidance](https://developer.android.com/kotlin/coroutines)
- [Lifecycle-aware coroutine APIs](https://developer.android.com/topic/libraries/architecture/coroutines)
- [Compose and Kotlin coroutines](https://developer.android.com/develop/ui/compose/kotlin)
