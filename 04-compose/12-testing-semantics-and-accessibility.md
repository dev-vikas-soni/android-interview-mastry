# Compose Testing, Semantics, and Accessibility

The running example is a **custom seat-selection screen**. Seats are drawn as a grid, selected seats change color, a price summary updates, and the user confirms the selection. A screenshot can look perfect while the screen remains impossible to use with TalkBack or keyboard input. This chapter tests the full interaction contract.

## 1. Choose the correct test layer

| Contract | Best first test |
|---|---|
| Price calculation and seat availability rules | Pure unit test |
| State holder rejects selecting an unavailable seat | ViewModel/reducer test |
| Tapping a seat updates selected state | Compose UI test |
| Layout works on compact and expanded windows | Screenshot/device test |
| Custom seat has a useful screen-reader label/action | Semantics test + TalkBack |
| Seat map scrolling causes jank | Macrobenchmark |

Do not force business rules into emulator tests. Do not use screenshots to prove state transitions or accessibility.

## 2. Semantics tree: the public interface of a composable

Compose UI tests interact with the semantics tree, not private composable structure. The merged tree generally reflects how a user perceives a composite control. The unmerged tree exposes child nodes for cases where child-level semantics are required.

For a seat, useful semantics might be:
- Label: “Seat A12”.
- State description: “Available”, “Selected”, or “Unavailable”.
- Role: button.
- Action: click/select.
- Disabled state for unavailable seats.

Tests should assert these contracts rather than exact node count or internal nesting. Use `useUnmergedTree = true` only when a test truly needs child semantics.

## 3. Minimal Compose UI test

```kotlin
class SeatSelectionTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun selectingAvailableSeat_updatesSelection() {
        composeRule.setContent {
            var selected by remember { mutableStateOf(false) }
            Button(
                onClick = { selected = true },
                modifier = Modifier.semantics {
                    stateDescription = if (selected) "Selected" else "Available"
                },
            ) {
                Text("Seat A12")
            }
        }

        composeRule.onNodeWithText("Seat A12").performClick()
        composeRule.onNodeWithText("Seat A12")
            .assert(SemanticsMatcher.expectValue(
                SemanticsProperties.StateDescription,
                "Selected",
            ))
    }
}
```

Imports: `androidx.compose.runtime.*`, `androidx.compose.material3.Button`, `Text`, `androidx.compose.ui.Modifier`, `androidx.compose.ui.semantics.semantics`, `stateDescription`, `androidx.compose.ui.test.*`, `androidx.compose.ui.test.junit4.createComposeRule`, and JUnit. This is an instrumented UI test and requires the Compose UI test dependency. Depending on the exact assertion style, add the relevant semantics matcher imports.

The test proves that the semantic state changes after the interaction. In production, the selected value should normally come from the screen state holder, not a local test-only variable.

## 4. Accessibility for custom-drawn controls

Canvas pixels do not automatically become accessible controls. If a seat map is drawn on Canvas, expose a semantic representation:
- A meaningful label and state for each selectable seat, or
- A carefully designed accessible list/grid alternative with equivalent information and actions.

Do not expose hundreds of decorative drawing primitives as meaningless nodes. Group content where appropriate, but do not merge away the seat's identity and action.

A custom chart should expose a summary/value and, when useful, a way to inspect data points. A swipe-only action needs an accessible custom action or visible button alternative. State must not be communicated only through color.

## 5. Synchronization and flaky tests

Compose test synchronization waits for Compose work and registered idling resources. External asynchronous work may need controlled fakes or an IdlingResource.

For deterministic tests:
1. Inject a fake repository.
2. Control when the fake emits/returns.
3. Use test coroutine dispatchers for coroutine scheduling.
4. Use the Compose test clock for animations.
5. Assert observable state, not elapsed wall-clock time.

Avoid arbitrary `Thread.sleep`. A sleep neither guarantees the operation completed nor establishes a happens-before relationship.

## 6. Screenshot tests: freeze the environment

For screenshot/golden tests, control locale, time zone, font scale, device size, layout direction, theme, fake data, images, system bars, and animation clock. Verify:
- Large text does not clip.
- RTL mirrors directional layout correctly.
- Dark theme maintains contrast.
- Loading/error/empty states remain legible.
- Window resizing does not overlap controls.

Review screenshot diffs as product changes. Updating the golden without investigating can encode a regression.

## 7. Gesture, focus, and keyboard coverage

For the seat map, test more than tapping:
- D-pad/keyboard focus order.
- Enter/space activation where appropriate.
- TalkBack announces label and selected state.
- Touch targets are usable.
- Disabled seats cannot be selected.
- Scrolling does not steal selection gestures.
- Focus remains meaningful when the layout changes.

Automated semantics tests help, but manual TalkBack and keyboard checks are necessary for custom interaction.

## 8. Test beyond the happy path

A useful seat-selection matrix:
- Available seat selected.
- Selected seat deselected.
- Unavailable seat disabled.
- Selection limit reached.
- Price summary recalculated.
- Seat becomes unavailable while screen is open.
- Network failure while confirming.
- Process recreation restores only intended selection inputs.
- RTL and large font scale remain usable.

Test business transitions at the state-holder layer and a smaller set of high-value interactions in Compose UI.

## 9. Interview scenario: tests pass, TalkBack fails

**Strong answer:** “A screenshot and click test do not prove accessibility. I inspect the semantics tree and define the control's role, label, state, and actions. For custom drawing, I provide an accessible equivalent rather than assuming Canvas is understood. I validate with semantics tests and TalkBack on a real device, including focus and state announcements.”

## 10. Hands-on assignment

Build a custom seat map with selection, price summary, and confirmation.

**Acceptance criteria:** every interactive seat has a meaningful accessible identity and state; unavailable seats cannot be activated; selection rules are unit-tested; UI tests assert semantics rather than private hierarchy; screenshot tests cover RTL and large font; manual TalkBack verification is recorded.

## References

- [Compose testing](https://developer.android.com/develop/ui/compose/testing)
- [Testing APIs](https://developer.android.com/develop/ui/compose/testing/apis)
- [Accessibility in Compose](https://developer.android.com/develop/ui/compose/accessibility)
- [Macrobenchmark](https://developer.android.com/topic/performance/benchmarking/macrobenchmark-overview)
