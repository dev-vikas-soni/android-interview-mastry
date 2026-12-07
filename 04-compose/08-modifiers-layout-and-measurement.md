# Modifiers, Layout, and Measurement

The running example is a **product tile** with an image, price, favourite action, and optional sale badge. Small modifier-order mistakes can change its visual bounds, click target, clipping, or measurement. We will reason from constraints and the modifier chain rather than memorize recipes.

## 1. A Modifier is an ordered chain of behavior

A modifier can participate in measurement, placement, drawing, pointer input, focus, and semantics. It is not a bag of independent style properties. Each element wraps or observes the chain at a particular point.

Compare:

```kotlin
Modifier
    .padding(16.dp)
    .background(Color.LightGray)
    .clickable { onClick() }
```

with:

```kotlin
Modifier
    .clickable { onClick() }
    .background(Color.LightGray)
    .padding(16.dp)
```

In the first chain, padding is outside the background and clickable region: the outer padding is not part of the clickable/background area. In the second chain, the clickable modifier wraps the later background and padding, so the hit target includes the padded content. Exact visual result also depends on the surrounding layout and clipping.

For interactive controls, decide intentionally whether padding belongs inside or outside the click target. Prefer Material components or `clickable` over raw pointer input when standard semantics, focus, keyboard support, and indication are required.

## 2. The measure/place contract

A parent measures a child by passing constraints:
- Minimum width and height.
- Maximum width and height (which may be unbounded).

The child chooses a size within those constraints and returns a placeable. The parent then chooses its own size and places the child. Parents generally control the constraints they pass; children cannot demand arbitrary space outside those constraints.

A product tile might receive a maximum width of 180 dp and an unbounded height in a lazy list. The image is measured within that width, text wraps, and the parent places the favourite button over the image. If text grows at large font scale, the tile's height should grow rather than clipping.

Understand:
- Bounded vs unbounded constraints.
- Minimum constraints and `requiredSize`.
- Intrinsic measurement and why it can add work.
- Alignment lines and baseline alignment.
- Parent-data modifiers such as `weight`.
- Relative placement for RTL.

## 3. Why modifier order changes constraints

Modifiers that affect measurement can alter the constraints seen by inner content. Padding reduces the space available to inner content; size modifiers can impose or constrain dimensions; `requiredSize` can report a size different from the constraints a parent requested, with positioning behavior that may surprise you.

When a tile is clipped unexpectedly, inspect the chain from outermost to innermost and write down the constraints at each step. Do not randomly reorder modifiers until the screenshot looks right.

## 4. Custom Layout: only when you own a real algorithm

Imagine a promotional tile where a fixed-width image sits beside text, but on narrow widths the image moves above the text. Standard `Row`, `Column`, and adaptive primitives may already solve this. Write a custom `Layout` only when the measurement and placement rule is genuinely reusable and cannot be expressed clearly with standard components.

A minimal vertical header/body layout:

```kotlin
@Composable
fun HeaderBody(
    header: @Composable () -> Unit,
    body: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    gap: Dp = 8.dp,
) {
    Layout(
        content = {
            Box { header() }
            Box { body() }
        },
        modifier = modifier,
    ) { measurables, constraints ->
        require(measurables.size == 2)
        val gapPx = gap.roundToPx()
        val headerPlaceable = measurables[0].measure(
            constraints.copy(minHeight = 0)
        )
        val bodyMaxHeight = if (constraints.hasBoundedHeight) {
            (constraints.maxHeight - headerPlaceable.height - gapPx).coerceAtLeast(0)
        } else {
            Constraints.Infinity
        }
        val bodyPlaceable = measurables[1].measure(
            constraints.copy(minHeight = 0, maxHeight = bodyMaxHeight)
        )
        val width = maxOf(headerPlaceable.width, bodyPlaceable.width)
            .coerceIn(constraints.minWidth, constraints.maxWidth)
        val desiredHeight = headerPlaceable.height + gapPx + bodyPlaceable.height
        val height = constraints.constrainHeight(desiredHeight)
        layout(width, height) {
            headerPlaceable.placeRelative(0, 0)
            bodyPlaceable.placeRelative(0, headerPlaceable.height + gapPx)
        }
    }
}
```

Imports: `androidx.compose.foundation.layout.Box`, `androidx.compose.runtime.Composable`, `androidx.compose.ui.Modifier`, `androidx.compose.ui.layout.Layout`, `androidx.compose.ui.unit.Constraints`, `Dp`, `dp`, `roundToPx`. This is an educational example; production code must define overflow behavior when the header alone exceeds bounded height and whether body content should scroll or clip. Verify API signatures against the project's Compose UI version.

## 5. Intrinsics and SubcomposeLayout

Intrinsic measurement asks a child about a preferred/minimum size before normal measurement. It can be useful for layouts such as text with a divider aligned to its height, but it may trigger extra work. Avoid intrinsic measurement in large repeated trees unless the design needs it.

`SubcomposeLayout` allows content to be composed during measurement, which is useful when the content structure depends on constraints or measured content. Lazy layouts and some constraint-dependent components use this pattern. It adds complexity and can add composition work. Prefer `BoxWithConstraints` or standard primitives when they express the requirement clearly.

## 6. Modifier.Node: custom modifier implementation

For reusable custom modifiers, modern Compose UI uses the `Modifier.Node` family rather than relying on legacy `composed` for every case. A node has explicit lifecycle and can implement behavior such as layout, draw, pointer input, semantics, and focus.

The important design rules:
- Keep immutable configuration in the modifier element.
- Update the node through the element's update path.
- Do not retain stale callback/configuration values.
- Implement attach/detach cleanup when resources are acquired.
- Avoid custom nodes when a standard modifier already meets the requirement.

Node interfaces and signatures evolve; use the documentation for the exact Compose UI version in the project.

## 7. Common product bugs and how to diagnose them

| Symptom | First thing to inspect |
|---|---|
| Entire card is not clickable | Modifier order and hit-target bounds |
| Sale badge draws behind image | Draw order, clipping, and overlay structure |
| Text clips at large font | Constraints, fixed height, overflow policy |
| RTL placement is wrong | Absolute `place` vs `placeRelative`, start/end |
| List performance regresses | Intrinsic measurement, subcomposition, repeated measure |
| Custom modifier retains old callback | Node update path / latest callback handling |

## 8. Interview prompts

**Why does modifier order matter?** “Modifiers form an ordered chain. Padding, background, clipping, click handling, and semantics can affect different bounds and phases. I reason from the outer chain inward and test the actual hit target.”

**When do you write a custom Layout?** “When there is a reusable measurement/placement algorithm that standard Row, Column, Box, or FlowRow cannot express clearly. I also own RTL, overflow, font scaling, and testing.”

**When use SubcomposeLayout?** “When the structure of content genuinely depends on measurement. I do not use it just to read constraints.”

## 9. Hands-on assignment

Build a responsive product tile with image, sale badge, favourite button, and multi-line title.

Test:
- Narrow and wide constraints.
- Long localized title.
- Large font scale.
- RTL layout.
- Click target bounds.
- Zero-height/very small parent constraints.
- Unbounded-height list item.

Compare a standard layout implementation against a custom one. Keep the custom implementation only if it materially improves clarity or enables a requirement.

## References

- [Custom layouts](https://developer.android.com/develop/ui/compose/layouts/custom)
- [Constraints and modifiers](https://developer.android.com/develop/ui/compose/layouts/constraints-modifiers)
- [Custom modifiers](https://developer.android.com/develop/ui/compose/custom-modifiers)
