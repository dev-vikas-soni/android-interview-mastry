# Lab 02 — Compose state, identity, and performance

## Objective

Build a paginated list screen with loading, content, empty, and error states. Preserve scroll identity across updates and prevent UI events from being lost or replayed accidentally.

## Implementation tasks

1. Model screen state as a sealed UI state or immutable state holder.
2. Keep business state in a ViewModel/state holder; keep ephemeral visual state local when its lifetime is composition-scoped.
3. Use stable item keys that represent domain identity, not list position.
4. Make retry an explicit event and prevent duplicate pagination requests.
5. Handle lifecycle-aware collection at the UI boundary.
6. Add semantics for loading, errors, and actionable controls.

## Starter model

```kotlin
data class FeedItem(
    val id: String,
    val title: String,
)

sealed interface FeedUiState {
    data object Loading : FeedUiState
    data class Content(
        val items: List<FeedItem>,
        val isAppending: Boolean,
    ) : FeedUiState
    data object Empty : FeedUiState
    data class Error(val message: String) : FeedUiState
}
```

## Validation

- Compose UI tests cover loading, empty, error/retry, content, and append states.
- Updating an item does not reset the scroll position or move remembered row state to another item.
- Repeated bottom-of-list signals do not launch duplicate page requests.
- A configuration change does not duplicate an in-flight request.
- TalkBack semantics expose meaningful labels and state descriptions.

## Performance investigation

Create a reproducible Macrobenchmark for a representative scroll journey. Capture a baseline before optimizing. Use Layout Inspector/recomposition tooling to identify expensive work; do not treat recomposition count alone as a performance metric. Check allocations, frame timing, and main-thread work.

## Interview probes

- Explain why a composable may recompose and why recomposition is not itself a bug.
- What are stability and skipping? What can compiler reports tell you?
- When is `remember` correct versus `rememberSaveable`?
- Why can using list indices as keys create state migration bugs?
- When would you use `derivedStateOf`, and when is it unnecessary?
