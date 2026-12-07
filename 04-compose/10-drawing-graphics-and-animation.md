# Drawing, Graphics, and Animation

## Canvas and DrawScope

Canvas is appropriate for charts, signatures, visualizations, and decorative graphics. DrawScope provides density-aware operations. Avoid expensive path construction and allocation in per-frame drawing; cache reusable geometry with drawWithCache when its inputs are stable.

~~~kotlin
@Composable
fun ProgressRing(progress: Float, modifier: Modifier = Modifier) {
    Canvas(modifier.size(72.dp)) {
        val stroke = 6.dp.toPx()
        drawArc(
            color = Color.Gray,
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            style = Stroke(width = stroke),
        )
        drawArc(
            color = Color(0xFF1565C0),
            startAngle = -90f,
            sweepAngle = 360f * progress.coerceIn(0f, 1f),
            useCenter = false,
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
    }
}
~~~

Imports: androidx.compose.foundation.Canvas, androidx.compose.foundation.layout.size, androidx.compose.runtime.Composable, androidx.compose.ui.Modifier, androidx.compose.ui.graphics.Color, androidx.compose.ui.graphics.StrokeCap, androidx.compose.ui.graphics.drawscope.Stroke, and androidx.compose.ui.unit.dp. Custom drawing does not automatically expose meaningful accessibility semantics; add a semantic description/value or an equivalent accessible control.

## Graphics layers

graphicsLayer can isolate transforms, alpha, clipping, shadow, and compositing. It can reduce repeated work in some cases but can also introduce offscreen buffers, memory, and GPU cost. Profile before applying it broadly. A transform does not necessarily change measured size or cause parent remeasurement.

## Choose animation API by ownership

- animate*AsState: animate a value toward a target.
- Animatable: imperative, interruptible value animation.
- updateTransition: coordinate multiple values from one state.
- AnimatedVisibility: enter/exit content.
- AnimatedContent: transition between content states.
- rememberInfiniteTransition: continuous decorative motion.
- Animatable plus gesture APIs: gesture-driven animation.

Keep target values in state and let animation APIs interpolate visual presentation. Animations are not domain state.

## Cancellation and interruption

Animatable supports coroutine-driven animations and mutual exclusion: a new animation can interrupt the prior one. This suits gesture-driven motion, but callers must define cancellation and bounds. Do not launch an animation on every recomposition; launch from an event or effect with clear ownership.

## Shared transitions

Shared transitions coordinate matching content across navigation or content changes. They require stable identity, compatible scopes, and a fallback when an item is absent or a transition is interrupted. APIs evolve; verify exact navigation/Compose versions and experimental opt-ins.

## Animation performance

Avoid allocating large objects or rebuilding paths every frame. Animate the smallest state surface that represents the visual change. Read rapidly changing values in layout/draw phases when appropriate. Avoid unnecessary clipping, blur, shadows, and offscreen compositing. Profile on representative refresh rates and low-end hardware. Verify interruption, backgrounding, navigation away, and reduced-motion/accessibility expectations.

## Interview scenario

A large card animates while streaming data updates its content. Explain which values should animate, which data changes should be coalesced, how to avoid restarting the animation, and how to measure composition, layout, draw, and GPU cost.

## References

- [Graphics in Compose](https://developer.android.com/develop/ui/compose/graphics/draw/overview)
- [Animation overview](https://developer.android.com/develop/ui/compose/animation)
- [Value-based animation](https://developer.android.com/develop/ui/compose/animation/value-based)
