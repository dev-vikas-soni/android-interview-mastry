# Input, Gestures, Interaction, and Nested Scroll

## Pointer input is lifecycle-bound

pointerInput(keys) creates pointer-input handling whose coroutine is cancelled/restarted when keys change or the modifier leaves composition. Keys describe the detector's identity and inputs. Use rememberUpdatedState for callbacks that should update without restarting a long-lived detector.

~~~kotlin
@Composable
fun LongPressSurface(
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val latestOnLongPress by rememberUpdatedState(onLongPress)
    Box(
        modifier.pointerInput(Unit) {
            detectTapGestures(
                onLongPress = { latestOnLongPress() }
            )
        }
    ) { }
}
~~~

Imports: foundation.gestures.detectTapGestures, ui.input.pointer.pointerInput, and runtime.rememberUpdatedState.

## Gesture arbitration

Pointer events travel through Initial, Main, and Final passes and can be consumed. High-level modifiers such as clickable, scrollable, draggable, and combinedClickable implement semantics, focus, keyboard, indication, and interaction behavior beyond raw pointer detection.

Prefer the highest-level API that matches the interaction. Use raw pointer input only when the gesture cannot be expressed with established modifiers. For custom gestures, define cancellation, touch slop, multi-pointer behavior, consumption, accessibility alternatives, keyboard behavior, and interaction feedback.

## InteractionSource and indication

InteractionSource exposes events such as press, release, focus, and hover. It is useful when a design system coordinates visual feedback. Do not replace clickable with pointerInput merely to customize a ripple; use the indication APIs supported by the project's Compose version.

## Nested scrolling

Nested scroll coordinates scroll deltas and fling velocity between ancestors and descendants. The cycle includes pre-scroll, node consumption, and post-scroll; fling has analogous pre/post handling. A collapsing toolbar is canonical: the app bar consumes some delta before the list, then reacts to what remains.

A correct implementation preserves delta accounting, defines collapse/expand direction, handles fling velocity consistently, avoids competing scroll owners, and tests boundaries and interrupted gestures. Do not add a nestedScrollConnection as a generic fix for every scroll conflict. First identify intended ownership and propagation policy.

## Interview scenario

A horizontally swipeable card lives inside a vertical LazyColumn. Explain gesture orientation, touch slop, consumption, cancellation, accessibility alternatives, and why a high-level draggable/swipeable API is safer than a custom pointer detector unless the product interaction requires one.

## References

- [Gesture handling](https://developer.android.com/develop/ui/compose/touch-input/pointer-input)
- [Nested scrolling](https://developer.android.com/develop/ui/compose/touch-input/scroll/nested-scroll)
- [User interactions](https://developer.android.com/develop/ui/compose/touch-input/user-interactions)
