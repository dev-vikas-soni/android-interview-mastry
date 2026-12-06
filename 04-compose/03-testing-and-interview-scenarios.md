# Compose Testing & Interview Scenarios

## 1. Test at the right boundary

Compose applications need a layered test strategy. A composable UI test is not a substitute for testing business policy, and a ViewModel unit test cannot prove semantics, accessibility, navigation, or real layout behavior.

| Layer | What to prove | Typical tools |
|---|---|---|
| Pure state/policy | Deterministic transitions and invariants | JUnit, property tests |
| ViewModel/state holder | Events, state emission, cancellation | kotlinx-coroutines-test |
| Compose UI | Semantics, interaction, visible state | Compose UI test APIs |
| Screenshot | Visual regression in controlled environment | Screenshot testing framework |
| Integration | Navigation, DB, permissions, platform adapters | Android test framework |
| Performance | Startup, scrolling, animation frame time | Macrobenchmark, profiling |

Keep most tests below the UI layer for speed, but retain UI tests for behavior that only exists in the composition/semantics tree. Avoid asserting private implementation details that change during harmless refactors.

## 2. Semantics are the test and accessibility contract

Compose tests interact with semantics, not pixels or implementation nodes. A control should expose role, label, state, and actions in a way assistive technology and tests can understand. Use test tags only when user-facing semantics are insufficient; do not turn every node into a test-tagged implementation detail.

```kotlin
@get:Rule
val composeRule = createComposeRule()

@Test
fun incrementUpdatesDisplayedQuantity() {
    composeRule.setContent {
        var quantity by remember { mutableIntStateOf(0) }
        QuantityControl(quantity) { quantity = it }
    }
    composeRule.onNodeWithRole(Role.Button)
        .filterToOne(hasText("+"))
        .performClick()
    composeRule.onNodeWithText("1").assertExists()
}
```

The exact finder can be simplified for a particular component; the important contract is that tests query accessible semantics and perform user-like actions.

## 3. Deterministic coroutine and Flow tests

Use a test scheduler and injected dispatchers. Avoid real delays and wall-clock timing. For state holders, assert meaningful state transitions and ensure collectors are active before triggering emissions. Test cancellation and completion, not only happy-path values.

A common failure is a test that hangs because StateFlow is infinite and the test calls toList() without take(). Another is a flaky assertion caused by launching a collector and emitting before it has subscribed. Use backgroundScope for long-lived collectors and advanceUntilIdle/runCurrent deliberately.

## 4. Screenshot testing

Screenshot tests are useful for typography, spacing, color, dark theme, font scale, and adaptive layouts. Control density, locale, clock, animations, system bars, font availability, and network-loaded images. Establish review policy for baseline changes; a screenshot diff is a signal, not an automatic failure diagnosis. Avoid golden tests for highly dynamic content unless the data and environment are deterministic.

## 5. Test state restoration and lifecycle

Test configuration recreation and process-death restoration separately. rememberSaveable may restore supported UI state, but a ViewModel does not survive process death. Verify that navigation arguments and repository-backed state can reconstruct the screen. Test effects for listener registration/disposal and ensure callbacks do not fire after leaving composition.

## 6. Performance regression tests

Macrobenchmark user journeys rather than isolated composable invocation counts. Use representative devices/build variants, warm/cold startup modes, and stable data. Track frame timing/jank and startup distributions. Microbenchmarks can isolate a component, but they do not replace end-to-end validation of the actual user path.

## 7. Scenario: recomposition and jank

Clarify whether the complaint is slow interaction, dropped frames, CPU use, or merely a high recomposition counter. Reproduce on release-like build, trace composition/layout/draw/main-thread/GPU, identify high-frequency state reads and expensive work, then change one cause and remeasure. Do not add stability annotations blindly.

## 8. Scenario: list scroll jumps after refresh

Inspect stable item IDs, list-state ownership, sorting, key uniqueness, and whether refresh replaces logical identities. Test insertions, deletions, reorder, paging append, and restoration. If the product requires preserving the visible item, define whether to anchor by item ID or index/offset.

## 9. Scenario: event repeats after rotation

Decide whether the thing is durable state or a transient effect. Define replay, acknowledgement, and behavior when no UI collector is active. A Channel or SharedFlow does not provide durable exactly-once delivery across process death. For important outcomes, persist state and let the UI render/acknowledge it.

## 10. Interview questions and answer signals

- **How do you test Compose?** Semantics-based UI tests plus unit tests at state/domain boundaries; use screenshot and benchmark tests for visual/performance contracts.
- **Why not test every detail in UI tests?** They are slower and more brittle; test policy below UI and retain UI tests for actual interaction/semantics.
- **How do you avoid Flow test hangs?** Bound finite collection, use test scheduler, and manage long-lived collectors in backgroundScope.
- **How do you test restoration?** Separate Activity recreation from process recreation and verify state is reconstructed from saved state and durable data.
- **How do you make screenshot tests stable?** Control environment and deterministic inputs; review visual diffs as evidence.

## 11. Practice lab

Build a stateful form and feed. Test reducer invariants, ViewModel cancellation, semantics, TalkBack labels, list identity after reorder, process restoration, and a Macrobenchmark scroll journey. Intentionally introduce a stale callback and a non-unique lazy key; make tests expose each defect.

## References
- [Compose testing](https://developer.android.com/develop/ui/compose/testing)
- [Compose accessibility](https://developer.android.com/develop/ui/compose/accessibility)
- [Macrobenchmark](https://developer.android.com/topic/performance/benchmarking/macrobenchmark-overview)
- [Testing Kotlin coroutines](https://kotlinlang.org/api/kotlinx.coroutines/kotlinx-coroutines-test/)

## Senior-level Compose testing answers

### “What should a Compose UI test assert?”
Assert user-visible semantics and behavior: labels, roles, state, actions, navigation outcome and accessibility-relevant semantics. Avoid brittle assertions against implementation details or exact node trees that are not part of the UX contract. Use test tags only when semantics cannot provide a stable selector.

### “Why did my test click fail when the node is visible?”
The visible drawing is not necessarily the semantics node the test queries. Inspect the semantics tree, merged/unmerged semantics, enabled state, clipping and pointer input. Tests should interact through the same accessible semantics users rely on where possible.

### “Can screenshot tests replace interaction tests?”
No. Screenshots detect visual regressions under a controlled environment but do not prove actions, state transitions, accessibility or navigation. Combine semantics-driven UI tests, screenshot coverage for high-value visual surfaces, and device tests for platform integration.
