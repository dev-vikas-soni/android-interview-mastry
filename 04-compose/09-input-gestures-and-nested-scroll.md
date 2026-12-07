# Input, Gestures, Interaction, and Nested Scroll

The running example is a **shopping feed** with vertical scrolling, swipe-to-dismiss saved items, a collapsing toolbar, and accessible alternatives. Gesture code is where seemingly small implementation choices can break scrolling, accessibility, or cancellation.

## 1. Prefer the highest-level interaction API that fits

A standard button should use `Button` or `clickable`, not a custom pointer detector. High-level APIs already coordinate:
- Touch target and click semantics.
- Keyboard/focus activation.
- Interaction events such as press/release.
- Indication/ripple.
- Accessibility role and actions.
- Gesture cancellation and platform conventions.

Use raw pointer input only when the product gesture cannot be expressed with established modifiers. A custom gesture means you own touch slop, cancellation, multi-pointer behavior, event consumption, semantics, keyboard alternatives, and feedback.

## 2. pointerInput is a coroutine with a lifecycle

A long-press surface can use `detectTapGestures`. Its callback may change while the detector should remain active, so keep the latest callback without restarting the detector:

```kotlin
@Composable
fun LongPressSurface(
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val latestOnLongPress by rememberUpdatedState(onLongPress)

    Box(
        modifier = modifier.pointerInput(Unit) {
            detectTapGestures(
                onLongPress = { latestOnLongPress() },
            )
        },
    ) {
        // Content
    }
}
```

Imports: `androidx.compose.foundation.gestures.detectTapGestures`, `androidx.compose.foundation.layout.Box`, `androidx.compose.runtime.Composable`, `rememberUpdatedState`, `androidx.compose.ui.Modifier`, `androidx.compose.ui.input.pointer.pointerInput`.

The keys to `pointerInput` define when its coroutine is cancelled and restarted. If the detector's configuration changes in a way that should restart recognition, include that configuration in the keys. Do not use an unstable callback as a restart key when callback freshness is the only requirement.

## 3. Gesture arbitration: who consumes the pointer?

Pointer events are dispatched through Initial, Main, and Final passes. Nodes can observe and consume changes. High-level gesture modifiers participate in this dispatch and implement established touch behavior.

For a horizontal swipe card inside a vertical LazyColumn:
- The vertical list should continue to scroll when the gesture is predominantly vertical.
- The card should take ownership when horizontal intent is established.
- Touch slop prevents tiny initial movement from immediately triggering a gesture.
- Cancellation must restore or settle the card predictably.
- The user needs an accessible action that does not require swiping.

Avoid competing detectors that both assume they own the same pointer stream. Define the direction and consumption policy before coding.

## 4. InteractionSource and indication

`InteractionSource` exposes events such as press, release, focus, and hover. It is useful when a design system needs coordinated visual feedback or analytics at the interaction layer.

Do not replace `clickable` with `pointerInput` merely to customize a ripple. Use the indication APIs supported by the project's Compose version. Keep feedback and semantic behavior consistent across touch, keyboard, and accessibility services.

## 5. Nested scrolling: understand delta accounting

A collapsing toolbar above a vertical feed is the canonical nested-scroll example. The user drags upward:
1. Parent can consume part of the delta in pre-scroll (collapse toolbar).
2. The child list consumes the remaining delta it can scroll.
3. Parent receives the post-scroll remainder and may react to it.

Fling has analogous pre/post velocity handling. A correct implementation must avoid consuming more delta/velocity than is available, define expansion/collapse direction, and handle boundaries and interrupted gestures.

Use nested scroll only when there is an intentional parent/child coordination policy. It is not a generic fix for every scroll conflict. Standard app-bar behaviors may already implement the requirement.

## 6. Design the failure behavior

For swipe-to-dismiss, decide:
- What distance/velocity commits dismissal?
- What happens if the gesture is cancelled?
- Does the item animate back or disappear?
- When is the data source updated?
- What if the repository deletion fails?
- Can the same action be invoked from TalkBack or keyboard?
- Does undo exist, and who owns its lifetime?

A gesture should not optimistically delete durable data with no recovery path. Often the UI animates the item away while a state holder performs the operation and supports undo/error.

## 7. Testing gestures

Compose UI tests can perform swipe/drag gestures and assert semantic state. Test:
- Horizontal swipe inside a vertical list.
- Vertical scroll beginning over the swipeable item.
- Gesture cancellation.
- Fling at the boundary.
- Multi-touch if supported.
- Keyboard/accessibility action equivalent.
- RTL direction if “swipe to delete” is directional.

Do not test only the happy path where the gesture begins in an empty area.

## 8. Interview scenario

**Question:** A horizontally swipeable card lives inside a vertical LazyColumn. How do you avoid breaking vertical scroll?

**Strong answer:** “I first check whether a standard swipe/anchored-draggable API matches the interaction. If custom handling is necessary, I define touch-slop and axis arbitration, consume movement only after horizontal intent is established, handle cancellation and fling, and expose a semantic/keyboard action. I test both gesture directions and interruption in the nested list.”

## 9. Hands-on assignment

Implement a saved-items feed with swipe-to-remove, undo snackbar, vertical scrolling, and a collapsing header.

**Acceptance criteria:** vertical drags still scroll the feed; horizontal intent is handled by the row; cancelled gestures restore the row; deletion failure is recoverable; TalkBack users can remove and undo without a swipe; tests cover boundary and interruption cases.

## References

- [Gesture handling](https://developer.android.com/develop/ui/compose/touch-input/pointer-input)
- [Nested scrolling](https://developer.android.com/develop/ui/compose/touch-input/scroll/nested-scroll)
- [User interactions](https://developer.android.com/develop/ui/compose/touch-input/user-interactions)
