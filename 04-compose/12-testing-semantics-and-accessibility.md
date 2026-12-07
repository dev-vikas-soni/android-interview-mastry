# Compose Testing, Semantics, and Accessibility

## Test contracts at the right layer

Unit-test reducers/ViewModels for state transitions, request races, and error handling. Compose UI tests verify user-visible behavior through semantics. Screenshot tests protect visual contracts across themes, sizes, font scales, and RTL. Macrobenchmark measures real journeys such as startup and scrolling. Accessibility checks and manual assistive-technology testing cover interaction quality beyond pixels.

Do not force every behavior into a UI test. Keep business rules testable without launching composition.

## Semantics tree

Compose tests interact with semantics, not private implementation details. The merged tree is designed around user-facing controls; the unmerged tree exposes more detail. Use useUnmergedTree only when an assertion genuinely needs child semantics.

~~~kotlin
class CounterTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun increment_updatesDisplayedCount() {
        composeRule.setContent {
            var count by remember { mutableIntStateOf(0) }
            Column {
                Text("Count: $count")
                Button(onClick = { count++ }) { Text("Add") }
            }
        }

        composeRule.onNodeWithText("Add").performClick()
        composeRule.onNodeWithText("Count: 1").assertExists()
    }
}
~~~

Imports: androidx.compose.runtime.getValue, androidx.compose.runtime.mutableIntStateOf, androidx.compose.runtime.remember, androidx.compose.runtime.setValue, androidx.compose.foundation.layout.Column, androidx.compose.material3.Button, androidx.compose.material3.Text, androidx.compose.ui.test.assertExists, androidx.compose.ui.test.junit4.createComposeRule, androidx.compose.ui.test.onNodeWithText, androidx.compose.ui.test.performClick, org.junit.Rule, org.junit.Test. This is an instrumented UI-test source example and requires the project's Compose UI test dependency. This is a UI-test source example and requires the project's Compose UI test dependency.

## Synchronization and flaky tests

Compose test synchronization waits for registered idling work and frames, but external asynchronous work may need an IdlingResource or controlled fake. Avoid arbitrary sleeps. Use test dispatchers for coroutine work and deterministic fake repositories. For animations, control the test clock and assert stable states rather than relying on wall-clock timing.

## Test beyond text

Test semantic role, label, state description, custom actions, keyboard/focus behavior, touch targets, gestures, cancellation, nested scrolling, lazy-list identity after reorder, navigation/restoration, loading/empty/error/content states, font scale, RTL, dark theme, and window-size classes.

## Accessibility semantics

A custom-drawn chart should expose a meaningful label/value summary or equivalent accessible representation. A swipe-only action needs a semantic and keyboard alternative. Do not communicate state only through color. Merging semantics can simplify a composite control; clearing semantics can hide important content and must be deliberate.

## Screenshot tests

Use deterministic data, fixed locale/time zone, controlled font scale, fixed device configuration, and stable animation clocks. Avoid network and live clocks. Review diffs as product changes, not merely update golden files to make CI green.

## Interview scenario

A test passes locally but flakes in CI because a Flow emits after the assertion. Replace live timing with a fake and test dispatcher, assert the observable state transition, and ensure Compose has idled before checking UI. Explain why Thread.sleep masks rather than fixes synchronization.

## References

- [Compose testing](https://developer.android.com/develop/ui/compose/testing)
- [Testing APIs](https://developer.android.com/develop/ui/compose/testing/apis)
- [Accessibility in Compose](https://developer.android.com/develop/ui/compose/accessibility)
- [Macrobenchmark](https://developer.android.com/topic/performance/benchmarking/macrobenchmark-overview)
