# Compose Testing and Senior Interview Scenarios

This chapter focuses on test strategy and how to reason under interview pressure. Detailed semantics and accessibility guidance is in chapter 12; profiling is in chapter 14.

## 1. Test pyramid for Compose

- Unit tests: reducers, ViewModels, state transitions, request races, formatting, and error mapping.
- Compose UI tests: user-visible semantics and interaction.
- Screenshot tests: visual contracts across themes, sizes, font scales, and RTL.
- Macrobenchmark: startup, scrolling, navigation, and other real journeys.
- Manual accessibility testing: TalkBack, keyboard/focus, touch targets, and large text.

Choose the narrowest layer that can prove the contract. A business rule does not need a UI test.

## 2. Deterministic UI test example

~~~kotlin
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
~~~

Required imports include Compose runtime mutableIntStateOf, remember, Composable; foundation.layout.Column; Material3 Button and Text; ui.test.junit4.createComposeRule; ui.test.onNodeWithText; ui.test.performClick; ui.test.assertExists; JUnit. The module needs the Compose UI test dependency and an Android instrumented test source set.

## 3. Semantics are the test contract

Compose tests query the semantics tree, not private composable structure. The merged tree generally represents user-facing controls; the unmerged tree exposes child nodes. Use unmerged semantics only when necessary. Prefer assertions on role, label, state, and action over brittle assumptions about node count or implementation.

## 4. Asynchrony and flakiness

Compose test synchronization waits for Compose work and registered idling resources. It cannot automatically make arbitrary external work deterministic. Use fake repositories, test dispatchers, controlled clocks, and idling resources when needed. Avoid Thread.sleep: it makes tests slower and hides races rather than establishing synchronization.

For animations, control the test clock and assert meaningful stable states. For Flow, test the state holder with a deterministic source, then verify the UI renders the state.

## 5. Senior scenario drills

### A UI test passes locally and flakes in CI
Ask what asynchronous source is uncontrolled. Replace real network/time with a fake, use deterministic coroutine dispatchers, await observable state, and assert semantics after Compose is idle. Capture the failing trace/log rather than adding a delay.

### A screen restores the wrong selected tab
Separate tab selection from back-stack restoration. Identify whether the state is local, saveable, ViewModel-owned, or durable. Test Activity recreation and process recreation separately; they are not equivalent.

### A test passes but TalkBack cannot operate a custom chart
The screenshot is not the accessibility contract. Add semantics for summary/value/actions or an equivalent accessible representation; test role, label, state, and actions and verify with TalkBack.

### A test suite is slow and brittle
Move business rules to unit tests, use a smaller number of high-value UI journey tests, remove network dependencies, control animations, and parallelize only where device/test isolation is safe.

## 6. Interview answer structure

For a testing question, state the behavior contract, choose the test layer, identify nondeterminism, describe assertions, and explain what regression the test prevents. For a production incident, add severity, blast radius, rollback, telemetry, and follow-up prevention.

## 7. Practice matrix

Implement tests for:
- loading, empty, content, and error state;
- rapid query changes with out-of-order responses;
- list insertion and row-local state identity;
- Activity recreation and state restoration;
- gesture cancellation and nested scrolling;
- RTL and large font scale;
- custom semantics and keyboard actions.

## References

- [Compose testing](https://developer.android.com/develop/ui/compose/testing)
- [Testing APIs](https://developer.android.com/develop/ui/compose/testing/apis)
- [Accessibility](https://developer.android.com/develop/ui/compose/accessibility)
