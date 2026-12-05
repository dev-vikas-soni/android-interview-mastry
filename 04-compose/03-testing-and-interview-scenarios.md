# Compose Testing & Interview Scenarios

## Testing strategy

- **Unit tests:** reducers, ViewModels, use cases, state transformations.
- **Compose UI tests:** semantics, user interactions, state rendering, accessibility-facing behavior.
- **Screenshot/golden tests:** visual regression for stable, controlled environments.
- **Integration tests:** navigation, persistence, network boundaries, and platform integration.
- **Macrobenchmark:** startup and user journeys where timing matters.

Prefer semantics-based assertions over implementation details such as internal node structure. Keep tests resilient to harmless layout refactors.

## Example

~~~kotlin
@get:Rule
val composeRule = createComposeRule()

@Test
fun incrementUpdatesDisplayedQuantity() {
    composeRule.setContent {
        var quantity by remember { mutableIntStateOf(0) }
        QuantityControl(quantity) { quantity = it }
    }

    composeRule.onNodeWithText("+").performClick()
    composeRule.onNodeWithText("1").assertExists()
}
~~~

## Scenario: screen recomposes excessively

Clarify user-visible impact first. Use Layout Inspector/tracing and compiler stability reports where relevant. Identify the state read causing invalidation, unstable parameter behavior, expensive body work, and allocations. Fix the smallest measured bottleneck and re-run a benchmark.

## Scenario: list scroll jumps after refresh

Check item identity and stable keys, ordering, content updates, and scroll restoration policy. Determine whether items were replaced with new identities or list state was recreated. Test insertion, deletion, reorder, and refresh with stable IDs.

## Scenario: one-off event repeats after rotation

Clarify whether the event is state or an effect. Define delivery/replay/consumption semantics and lifecycle behavior. Avoid assuming a Channel or SharedFlow automatically solves exactly-once UI delivery across process recreation; durable effects may require state and acknowledgement.

## References
- [Compose testing](https://developer.android.com/develop/ui/compose/testing)
- [Compose accessibility](https://developer.android.com/develop/ui/compose/accessibility)
- [Macrobenchmark](https://developer.android.com/topic/performance/benchmarking/macrobenchmark-overview)
