# Modifiers, Layout, and Measurement

## Modifier is an ordered behavior chain

A Modifier is not a bag of properties. Elements participate in measurement, placement, drawing, pointer input, focus, and semantics. Order changes which node receives constraints, where drawing occurs, and what region is clickable.

For example, outer padding, background, click handling, and inner padding create different visual and hit-target bounds than the same elements in another order. Reason from the outermost modifier inward; do not memorize modifier order as cosmetic syntax.

## Constraints and measurement

A parent measures a child with minimum and maximum width/height constraints. The child returns a size within those constraints, and the parent places it. Understand bounded versus unbounded constraints, minimum constraints, requiredSize behavior, intrinsic measurement, alignment lines, parent-data modifiers such as weight, and RTL-aware placement.

Intrinsic measurement can trigger additional measurement work. Avoid it in large repeated trees unless the layout requirement needs it.

## Custom Layout example

This is a minimal bounded-height example. Production code must define behavior for unbounded constraints and content overflow explicitly.

~~~kotlin
@Composable
fun HeaderBody(
    header: @Composable () -> Unit,
    body: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    gap: Dp = 8.dp,
) {
    Layout(
        content = {
            header()
            body()
        },
        modifier = modifier,
    ) { measurables, constraints ->
        require(measurables.size == 2)
        val gapPx = gap.roundToPx()
        val headerPlaceable = measurables[0].measure(
            constraints.copy(minHeight = 0)
        )
        val bodyConstraints = constraints.copy(
            minHeight = 0,
            maxHeight = (constraints.maxHeight - headerPlaceable.height - gapPx)
                .coerceAtLeast(0),
        )
        val bodyPlaceable = measurables[1].measure(bodyConstraints)
        val width = maxOf(headerPlaceable.width, bodyPlaceable.width)
            .coerceIn(constraints.minWidth, constraints.maxWidth)
        val height = (headerPlaceable.height + gapPx + bodyPlaceable.height)
            .coerceIn(constraints.minHeight, constraints.maxHeight)
        layout(width, height) {
            headerPlaceable.placeRelative(0, 0)
            bodyPlaceable.placeRelative(0, headerPlaceable.height + gapPx)
        }
    }
}
~~~

Imports: androidx.compose.runtime.Composable, androidx.compose.ui.layout.Layout, androidx.compose.ui.Modifier, androidx.compose.ui.unit.Dp, androidx.compose.ui.unit.dp, and androidx.compose.ui.unit.roundToPx. This example assumes maxHeight is bounded.

## SubcomposeLayout

SubcomposeLayout composes content during measurement, allowing content to depend on constraints or measured content. Lazy layouts and constraint-dependent components are examples. It adds complexity and can add composition work. Prefer BoxWithConstraints or standard primitives when sufficient.

## Modifier.Node

Modern custom modifiers should generally use Modifier.Node APIs rather than legacy composed modifiers for reusable, performance-sensitive behavior. Nodes have explicit lifecycle and can implement layout, draw, pointer input, semantics, and focus interfaces. Update node properties through the element update path and avoid stale parameters. Signatures evolve; use the API version in the project's Compose UI dependency.

## Interview prompts

**Why does modifier order matter?** Each modifier wraps or observes behavior in the chain. Padding, background, clipping, pointer input, and semantics can therefore affect different bounds and phases.

**When write a custom Layout?** When a real reusable constraint and placement algorithm cannot be expressed clearly with standard Row, Column, Box, or FlowRow primitives.

**When use SubcomposeLayout?** When the set or structure of content genuinely depends on measurement, not merely to read constraints.

## Lab

Build a wrapping chip layout with RTL support. Test zero children, one child, narrow bounded width, large width, and unbounded height. Add screenshot tests for RTL and font scaling. Compare against FlowRow before accepting the maintenance cost.

## References

- [Custom layouts](https://developer.android.com/develop/ui/compose/layouts/custom)
- [Constraints and modifiers](https://developer.android.com/develop/ui/compose/layouts/constraints-modifiers)
- [Custom modifiers](https://developer.android.com/develop/ui/compose/custom-modifiers)
