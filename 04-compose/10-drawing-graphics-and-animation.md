# Drawing, Graphics, and Animation

The running example is a **fitness dashboard** showing a live progress ring, a chart, and an animated goal-completion card. The key is to separate data, visual interpolation, drawing, and accessibility. Custom graphics should solve a real product need, not replace standard components without reason.

## 1. Canvas: when the UI is a visualization

Use Canvas for content such as charts, signatures, maps, custom indicators, and decorative shapes. Use normal composables for text, buttons, and controls whenever possible; Canvas does not automatically provide semantics or interaction behavior.

A progress ring is a small example:

```kotlin
@Composable
fun ProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
) {
    val fraction = progress.coerceIn(0f, 1f)
    Canvas(modifier.size(72.dp)) {
        val strokeWidth = 6.dp.toPx()
        drawArc(
            color = Color.LightGray,
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            style = Stroke(width = strokeWidth),
        )
        drawArc(
            color = Color(0xFF1565C0),
            startAngle = -90f,
            sweepAngle = 360f * fraction,
            useCenter = false,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
        )
    }
}
```

Imports: `androidx.compose.foundation.Canvas`, `androidx.compose.foundation.layout.size`, `androidx.compose.runtime.Composable`, `androidx.compose.ui.Modifier`, `androidx.compose.ui.graphics.Color`, `androidx.compose.ui.graphics.StrokeCap`, `androidx.compose.ui.graphics.drawscope.Stroke`, `androidx.compose.ui.unit.dp`.

A screen reader cannot infer “you have completed 72%” from pixels. Add a semantic description or pair the graphic with a textual value, for example a visible “72% of daily goal” label. If the ring is interactive, expose the equivalent action and state.

## 2. Avoid per-frame allocation

Drawing can run frequently. Avoid rebuilding expensive paths, text layouts, or large collections on every draw when the inputs have not changed. `drawWithCache` can retain drawing objects while the size/observed inputs remain valid.

Cache only what is actually reusable. If a path depends on changing data, update it when that data changes; do not cache stale geometry. Profile before adding caches because caching also consumes memory and adds invalidation rules.

## 3. Graphics layers: transform and compositing trade-offs

`graphicsLayer` can apply scale, rotation, alpha, clipping, shadow, and compositing behavior. A transform can change how content is drawn without changing its measured size or causing parent remeasurement. This can be useful for a card that scales on press.

However, layers can introduce offscreen buffers, texture memory, or extra GPU work. Alpha, clipping, blur, shadows, and compositing are not free. Use layers where the visual effect requires them, then profile on representative hardware.

## 4. Choose the animation API by the state transition

| Requirement | Typical API | Why |
|---|---|---|
| A value should smoothly follow a target | `animate*AsState` | Declarative target animation |
| An imperative, interruptible animation | `Animatable` | Coroutine-driven control and bounds |
| Several values move together from one state | `updateTransition` | Shared transition state |
| Content enters/exits | `AnimatedVisibility` | Visibility transition |
| One content model changes to another | `AnimatedContent` | Content transform |
| Decorative infinite motion | `rememberInfiniteTransition` | Repeating presentation |
| Gesture controls an animated value | `Animatable` + gesture API | Explicit drag/settle behavior |

Keep domain values separate from animated presentation. For example, the server says the user completed 72% of a goal; the UI animates the displayed ring from its previous visual value to 72%. Do not store “current animation progress” as durable business state.

## 5. Animatable and interruption

An `Animatable` is useful when an animation must be driven imperatively and interrupted by a new target. Starting a new animation can interrupt the previous one. This is valuable for gesture-driven cards or a progress indicator whose target can change while animating.

Define:
- What starts the animation?
- What happens if a new target arrives?
- What happens if the composable leaves composition?
- What bounds are valid?
- Does a user gesture interrupt the programmatic animation?
- Should the animation resume when the screen returns?

Do not launch a new animation on every recomposition. Start it from a user event or a keyed effect with an explicit lifecycle.

## 6. Streaming data while a card animates

Imagine live workout data arrives every second while a goal-completion card expands. The expansion is a presentation transition; the incoming metrics are data updates. Avoid coupling the animation lifetime to every new metric.

A robust design:
1. Keep the authoritative workout state in a state holder.
2. Derive a stable target state for the card (collapsed/expanded).
3. Animate the target with an animation API.
4. Update the text/graph from current data independently.
5. Coalesce or sample data only if the product and measurement justify it.
6. Verify that rapid updates do not restart an unrelated transition.

## 7. Shared element transitions

Shared transitions coordinate matching content across navigation/content changes. They depend on stable identity, compatible scopes, and a fallback when an item is absent or the transition is interrupted. API names, scopes, and opt-ins evolve with Compose and Navigation versions; verify exact signatures against the project's dependencies.

Do not let a decorative transition become a navigation correctness dependency. Back navigation and missing content must still work if the transition cannot run.

## 8. Performance and accessibility checklist

- Avoid large object/path allocation on every frame.
- Animate the smallest visual state surface that expresses the change.
- Read rapidly changing values in layout/draw phases when appropriate.
- Avoid unnecessary clipping, blur, shadows, and offscreen compositing.
- Test interruption, backgrounding, and navigation away.
- Respect reduced-motion expectations where applicable.
- Expose meaningful semantics for custom graphics.
- Profile on low-end hardware and representative refresh rates.

## 9. Interview scenario

**Question:** A large card animates while streaming workout data updates its content. How do you avoid jank and animation restarts?

**Strong answer:** “I separate the authoritative data model from the visual transition target. I choose an animation API based on whether the transition is declarative or imperative, avoid keying the effect to every metric update, and keep drawing work allocation-light. I profile composition, layout, draw, and GPU separately. I also expose an accessible textual summary.”

## 10. Hands-on assignment

Build a workout dashboard with a progress ring, a small chart, and an animated goal card.

**Acceptance criteria:** chart/ring have accessible summaries; progress is clamped; animation handles rapid target changes and navigation away; drawing does not allocate expensive geometry every frame; benchmark evidence identifies whether the bottleneck is Kotlin, draw, or GPU.

## References

- [Graphics in Compose](https://developer.android.com/develop/ui/compose/graphics/draw/overview)
- [Animation overview](https://developer.android.com/develop/ui/compose/animation)
- [Value-based animation](https://developer.android.com/develop/ui/compose/animation/value-based)
