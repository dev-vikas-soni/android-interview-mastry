# Compose Layout, Effects & Navigation

## 1. Layout phases

Compose layout follows composition, measurement, placement, and drawing. Modifiers participate in this pipeline and their order can change behavior. A modifier chain is not merely a set of unordered styles.

Measurement is constraint-driven. A parent supplies min/max width and height; children return a size satisfying those constraints, and the parent places them. Understanding constraints explains common surprises such as why fillMaxWidth behaves differently under unbounded constraints or why a child cannot exceed a parent's maximum. Modifiers wrap layout nodes and can transform constraints, measured size, placement, drawing, pointer input, and semantics.

Modifier order is behavioral: padding before background paints a different region than background before padding; clickable before/after padding changes the hit target; clip and shadow order affects visual output. When debugging, reduce the chain to a minimal example and reason from outermost to innermost wrappers.

## 2. Custom layout mental model

A custom Layout measures children with constraints and places measured children within its own bounds. Avoid measuring the same child more times than the API contract permits. Use SubcomposeLayout only when composition genuinely depends on measurement or constraints; it has additional complexity.

```kotlin
@Composable
fun TwoColumnLayout(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Layout(modifier = modifier, content = content) { measurables, constraints ->
        val childConstraints = constraints.copy(minWidth = 0, minHeight = 0)
        val placeables = measurables.map { it.measure(childConstraints) }
        val width = constraints.constrainWidth(placeables.sumOf { it.width })
        val height = constraints.constrainHeight(placeables.maxOfOrNull { it.height } ?: 0)
        layout(width, height) {
            var x = 0
            placeables.forEach { placeable ->
                placeable.placeRelative(x, 0)
                x += placeable.width
            }
        }
    }
}
```

The example illustrates the measure/place contract, not a complete adaptive two-column implementation. Production layouts must account for overflow, RTL, density, intrinsic measurements where required, and constraints that may be unbounded. Custom layouts should be introduced only when Row/Column/Box/FlowRow or a standard component cannot express the requirement clearly.

SubcomposeLayout allows composing content during measurement, such as a lazy layout or a component whose content depends on available constraints. It can incur additional composition work and complicate intrinsic measurement. Do not choose it merely to access constraints in ordinary UI; BoxWithConstraints or a custom Layout may be enough.

## 3. Effect selection

| Need | API |
|---|---|
| Launch suspend work tied to composition identity | LaunchedEffect |
| Launch from user callback | rememberCoroutineScope |
| Register and dispose listener/resource | DisposableEffect |
| Publish committed state externally | SideEffect |
| Keep latest callback in long-running effect | rememberUpdatedState |
| Run cleanup when composition leaves | DisposableEffect/onDispose |

Effects are not business-logic containers. Keep use cases and repository orchestration outside composable bodies. For callback-triggered work, rememberCoroutineScope is appropriate because the event starts the coroutine; do not key a LaunchedEffect on a Boolean just to simulate a click handler unless state-driven execution is genuinely intended.

## 4. Effect keys and stale captures

Keys define when an effect instance becomes obsolete. If a key changes, the old effect is cancelled/disposed and a new one starts. Include every value whose change should restart the operation. If a callback changes but the subscription should remain, use rememberUpdatedState to observe the newest callback without tearing down the resource.

```kotlin
@Composable
fun ObserveLocation(
    client: LocationClient,
    enabled: Boolean,
    onLocation: (Location) -> Unit,
) {
    val latestCallback by rememberUpdatedState(onLocation)
    DisposableEffect(client, enabled) {
        if (!enabled) return@DisposableEffect onDispose { }
        val listener: (Location) -> Unit = { latestCallback(it) }
        client.addListener(listener)
        onDispose { client.removeListener(listener) }
    }
}
```

Avoid capturing an Activity or mutable object in a long-lived effect. Ensure registration and disposal use the same listener identity. Effects can be cancelled during navigation/recomposition; cleanup must be safe if called more than once or during partial initialization.

## 5. Navigation

A navigation destination should receive stable identifiers and reconstruct its state from a state holder/repository. Avoid passing large mutable object graphs through navigation. Deep links are external inputs and require validation and authorization.

Treat navigation arguments as untrusted input. Validate format and existence, then load the domain object through a repository that applies authorization rules. A route identifier is not proof that the current user can access the referenced entity. Handle deleted records, expired sessions, and malformed deep links with explicit fallback UX.

Navigation state should be restorable and should not duplicate business state already owned by the data layer. Define back-stack behavior for nested graphs, authentication gates, notification entry, and multiple tasks. Avoid storing sensitive tokens or entire domain objects in route strings.

## 6. Accessibility

Use semantic roles, labels, state descriptions, and meaningful focus order. Custom drawing does not automatically create accessible semantics. Test with TalkBack and automated semantics assertions, and support font scaling and larger display sizes.

Combine semantics intentionally: merging child semantics can simplify a composite control, while clearing semantics can hide information from accessibility services if misused. Touch targets should meet platform guidance. Custom gestures need an accessible action alternative; color alone must not communicate state.

## 7. Performance and layout debugging

Use Layout Inspector and tracing to understand measure/layout passes and expensive subcomposition. Watch for nested scrolling conflicts, intrinsic measurement in large repeated trees, excessive modifier allocations in hot paths, and expensive graphics effects. Reuse Modifier chains only when profiling or API clarity justifies it; Compose's modifier model is designed for declarative construction, so do not prematurely optimize every chain.

## 8. Interview questions with answer signals

- **How do modifier order and constraints affect layout?** Modifiers wrap layout behavior; order changes constraint transformation, drawing, hit testing, and semantics.
- **When is SubcomposeLayout appropriate?** When composition depends on measurement/constraints, and simpler primitives cannot express the layout.
- **How do you prevent stale callback captures in LaunchedEffect?** Include restart-relevant values as keys or use rememberUpdatedState for callbacks that should update without restart.
- **How do you model deep links safely?** Parse/validate external identifiers, authenticate/authorize through domain/data layer, and reconstruct a valid back stack.
- **How do you test accessibility semantics?** Assert roles/labels/state/actions and verify with TalkBack, font scaling, and touch-target behavior.

## 9. Senior/Staff scenario

A design system introduces a custom adaptive layout used by many screens. Teams report inconsistent clipping, RTL bugs, and accessibility regressions. Establish a minimal reproduction and a constraint/semantics contract, test at extreme sizes and RTL, and decide whether the abstraction should be a custom Layout or a simpler composition of standard primitives. Publish migration guidance and add screenshot/semantics tests to prevent regressions.

## 10. Practice lab

Implement a custom wrapping layout with RTL support and constraints, then test narrow, wide, and unbounded parent constraints. Add a lifecycle-bound listener with a changing callback and verify correct disposal. Add a deep-link route that handles malformed IDs, missing entities, and unauthorized access. Run accessibility checks and semantics tests.

## References
- [Compose layout basics](https://developer.android.com/develop/ui/compose/layouts/basics)
- [Compose side effects](https://developer.android.com/develop/ui/compose/side-effects)
- [Navigation in Compose](https://developer.android.com/develop/ui/compose/navigation)
- [Compose accessibility](https://developer.android.com/develop/ui/compose/accessibility)

## Senior-level layout and effect answers

### “Why is LaunchedEffect(key) restarted?”
The effect is cancelled and relaunched when its key changes or when it leaves composition and later re-enters. Keys must represent the identity of the work. A constant key means the effect is tied to that call site's composition lifetime; it does not mean application lifetime.

### “When use rememberUpdatedState?”
When a long-lived effect should keep running but must call the latest callback/value without restarting. It updates the value observed by the effect while preserving the effect's lifecycle. It is not a replacement for choosing correct effect keys.

### “Why should composable bodies avoid side effects?”
Composition can be repeated, skipped or abandoned. Performing I/O, navigation or one-off mutations directly in the body can duplicate or produce effects for a composition that never commits. Use effect APIs or event handlers with clear ownership and cancellation semantics.

### “What is the navigation state restoration boundary?”
Navigation state can restore the back stack and arguments according to the navigation library's saved-state behavior, but it does not persist arbitrary domain state or guarantee process-independent completion of work. Persist durable business operations separately and make destinations reconstructible from stable identifiers.
