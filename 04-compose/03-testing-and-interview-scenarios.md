# Compose Testing: Prove the User Contract

This chapter uses a **checkout screen** as the running example. The user changes quantity, applies a coupon, sees a total, submits an order, and may encounter network delay or an error. Our tests should prove business rules, UI behavior, accessibility, and performance at the right layer.

## 1. Pick the test layer from the question

| Question | Best first test |
|---|---|
| Does a discount calculation handle boundaries? | Pure unit test |
| Does a ViewModel reject an expired coupon? | ViewModel/state-holder test |
| Does tapping Apply render the updated total? | Compose UI test |
| Does the checkout layout break at large font scale? | Screenshot test + accessibility review |
| Does the order journey cause frame jank? | Macrobenchmark |
| Can TalkBack discover and operate the controls? | Semantics test + manual TalkBack |

A business rule does not need an emulator. A screenshot cannot prove a payment operation is idempotent. Choose the narrowest test that proves the contract, then add end-to-end coverage for integration risks.

## 2. A minimal Compose UI test, explained

The following instrumented test verifies a visible interaction. It deliberately keeps business logic trivial so the test demonstrates the Compose test API rather than a full checkout architecture.

```kotlin
class QuantityControlTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun increment_updatesDisplayedQuantity() {
        composeRule.setContent {
            var quantity by remember { mutableIntStateOf(1) }
            Column {
                Text("Quantity: $quantity")
                Button(onClick = { quantity++ }) {
                    Text("Increase")
                }
            }
        }

        composeRule.onNodeWithText("Increase").performClick()
        composeRule.onNodeWithText("Quantity: 2").assertExists()
    }
}
```

Imports: `androidx.compose.runtime.getValue`, `mutableIntStateOf`, `remember`, `setValue`; `androidx.compose.foundation.layout.Column`; `androidx.compose.material3.Button`, `Text`; `androidx.compose.ui.test.assertExists`, `androidx.compose.ui.test.junit4.createComposeRule`, `onNodeWithText`, `performClick`; `org.junit.Rule`, `org.junit.Test`. Requires the Compose UI test dependency and an Android instrumented test source set.

**What is being tested?** The user-visible contract: activating the Increase control changes the displayed quantity. The test does not care whether the implementation uses a local state variable, a reducer, or a ViewModel. That separation makes it resilient to refactoring.

## 3. Semantics is the interface tests and assistive technology consume

Compose tests query the semantics tree, not the private Kotlin call tree. The merged tree usually presents a composite control as a user experiences it. The unmerged tree exposes child semantics for cases where those details matter.

Prefer assertions about:
- Role: button, checkbox, text field, and so on.
- Label: what the user can identify.
- State: selected, checked, disabled, expanded.
- Actions: click, scroll, set text, custom actions.

Avoid asserting exact node counts or implementation-specific nesting unless that structure is the behavior under test. Use `useUnmergedTree = true` only when a real assertion needs the child nodes.

## 4. Test the state machine, not just the happy-path screenshot

For checkout, write a state transition table before writing UI tests:

| Starting state | Event | Expected state |
|---|---|---|
| Cart loaded | Apply valid coupon | Discount shown, total recalculated |
| Cart loaded | Apply invalid coupon | Error shown, total unchanged |
| Submitting | Tap Submit again | No second order request |
| Submitting | Network timeout | Recoverable failure, retry policy |
| Order confirmed | Rotate | Confirmation remains visible |
| Order confirmed | Process recreated | Reconstructed from durable order state |

Most rows belong in unit/state-holder tests. A smaller number should be exercised through Compose UI to prove that the rendered behavior matches the model.

## 5. Asynchrony: why Thread.sleep is not synchronization

Compose's test synchronization waits for Compose work and registered idling resources. It cannot automatically control every arbitrary network call, clock, executor, or coroutine dispatcher.

A deterministic test should:
1. Inject a fake repository.
2. Control when the fake completes.
3. Use a test coroutine dispatcher for coroutine scheduling.
4. Advance a test clock when time is part of the behavior.
5. Wait for observable UI state, not an arbitrary duration.

A sleep such as `Thread.sleep(1_000)` makes the test slower and still does not prove the operation completed. It hides the race instead of controlling it.

For a Flow-driven screen, test the state holder with a deterministic flow, then separately test that Compose renders Loading, Content, and Failure correctly.

## 6. Animation tests

Animations introduce time as an input. Use the Compose test clock when the test needs to verify an intermediate or final animation state. Disable automatic clock advancement only when you intend to advance it explicitly. Do not assert exact wall-clock completion times on a shared CI emulator.

Test meaningful outcomes:
- The element becomes visible.
- The target state is reached.
- An interrupted animation settles at the new target.
- Navigating away cancels composition-owned work.

Do not remove the animation entirely if animation behavior is the requirement being tested.

## 7. Accessibility is not a screenshot property

A checkout button may look correct but be unusable with TalkBack because it has no meaningful label or state. A custom price chart may look obvious visually but expose no summary to a screen reader.

For custom components:
- Expose a meaningful label and value/state description.
- Provide semantic actions for actions otherwise available only through gestures.
- Do not communicate selected/error state by color alone.
- Verify touch target, focus order, keyboard operation, and large text.
- Test with TalkBack on a device; semantics assertions are necessary but not a substitute for real assistive-technology use.

## 8. Screenshot tests: control the environment

For visual regression tests, control:
- Locale and time zone.
- Font scale and device dimensions.
- Light/dark theme and dynamic color assumptions.
- Fake data and image fixtures.
- Animation clock and system bars.
- Layout direction (LTR and RTL).

A golden-image update is a product decision. Do not blindly accept every diff to make CI green. Review clipping, typography, contrast, spacing, and state differences.

## 9. Common senior-level failure investigations

### “It passes locally but flakes in CI”
Identify uncontrolled time, network, dispatcher, animation, or shared device state. Replace live dependencies with fakes, await observable conditions, capture logs/traces, and reproduce the race. Do not add sleeps.

### “The selected tab is wrong after rotation”
Clarify whether selection is navigation/back-stack state or local presentation state. Test Activity recreation separately from process recreation; they exercise different persistence guarantees.

### “The custom chart is inaccessible”
Add a semantic summary/value and an equivalent accessible interaction path. Verify the result using both semantics tests and TalkBack.

### “The UI test suite takes 40 minutes”
Move business rules to unit tests, remove network dependencies, minimize redundant full-screen tests, use stable fixtures, and parallelize only when device and backend isolation are safe.

## 10. Interview answer structure

For any testing question, answer in this order:
1. State the user/business contract.
2. Identify the narrowest layer that can prove it.
3. Name nondeterministic inputs and how to control them.
4. Describe the assertion and failure it would catch.
5. Explain what production telemetry or higher-level test covers the remaining risk.

## 11. Checkout test assignment

Implement the state machine and UI for applying a coupon and submitting an order. Include:
- Unit tests for discount boundaries and invalid coupons.
- ViewModel tests for duplicate-submit prevention and retry.
- Compose tests for coupon success/error and disabled/loading button states.
- Recreation test for order confirmation.
- Screenshot test at large font scale and RTL.
- Manual TalkBack pass for coupon and submit controls.

**Acceptance criteria:** no arbitrary sleeps; every test has a clear contract; duplicate submission is proven at the state-holder boundary; process restoration is tested separately from rotation.

## References

- [Compose testing](https://developer.android.com/develop/ui/compose/testing)
- [Testing APIs](https://developer.android.com/develop/ui/compose/testing/apis)
- [Accessibility](https://developer.android.com/develop/ui/compose/accessibility)
- [Macrobenchmark](https://developer.android.com/topic/performance/benchmarking/macrobenchmark-overview)
