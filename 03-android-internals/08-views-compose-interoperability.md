# Views, ViewGroups & Jetpack Compose Interoperability

**Validation:** D0/D1 documentation. Snippets are illustrative and not compiled as a standalone Android module. Pin Compose/AndroidX versions before implementation.

## Why this matters

Production apps commonly mix a Fragment/navigation shell, legacy custom Views, RecyclerView, Compose screens, and AndroidView/ComposeView bridges. The hard problems are measurement, lifecycle ownership, state synchronization, nested scrolling, accessibility and disposal—not syntax.

Draw the ownership tree. Every embedded subtree needs an explicit owner for lifecycle, saved state, ViewModel lookup and disposal.

## 1. View measurement and layout

A parent measures a child with two MeasureSpecs:
- EXACTLY: use the supplied size.
- AT_MOST: may be smaller, cannot exceed the supplied size.
- UNSPECIFIED: no parent-imposed upper bound.

A ViewGroup derives child specs from its constraints and LayoutParams, measures children, then places them in onLayout. A custom View's onMeasure must call setMeasuredDimension and respect constraints, padding and suggested minimums.

~~~kotlin
class BadgeView(context: Context) : View(context) {
    override fun onMeasure(widthSpec: Int, heightSpec: Int) {
        val density = resources.displayMetrics.density
        val desiredWidth = (paddingLeft + paddingRight + 48 * density).toInt()
        val desiredHeight = (paddingTop + paddingBottom + 32 * density).toInt()
        setMeasuredDimension(
            resolveSizeAndState(max(suggestedMinimumWidth, desiredWidth), widthSpec, 0),
            resolveSizeAndState(max(suggestedMinimumHeight, desiredHeight), heightSpec, 0)
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        // Reuse Paint/Path; do not allocate or perform I/O per frame.
    }
}
~~~

This is a measurement pattern, not a complete text widget. Real implementations must handle font metrics, RTL, state changes and accessibility.

Common failures: ignoring margins/padding; measuring unnecessarily more than once; using requestLayout for draw-only changes; using invalidate when size changed; allocating in onDraw; omitting RTL/accessibility behavior.

requestLayout asks the hierarchy to measure/layout again. invalidate asks for drawing. They are not interchangeable.

## 2. Compose inside a View hierarchy

Use ComposeView when a Compose subtree lives inside a Fragment or another View host. Align composition disposal with the host view lifecycle.

~~~kotlin
class ProfileFragment : Fragment(R.layout.fragment_profile) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        view.findViewById<ComposeView>(R.id.profileCompose).apply {
            setViewCompositionStrategy(
                ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed
            )
            setContent { ProfileRoute() }
        }
    }
}
~~~

This strategy is commonly appropriate for a Fragment view tree: disposal follows the view lifecycle, not merely the Fragment lifecycle. A Fragment can outlive its view. RecyclerView ViewHolder composition lifetime must follow holder reuse; verify the strategy supported by the pinned Compose UI version.

## 3. A legacy View inside Compose

~~~kotlin
@Composable
fun MapPreview(marker: MarkerUi, modifier: Modifier = Modifier) {
    AndroidView(
        modifier = modifier,
        factory = { context -> LegacyMapView(context) },
        update = { view -> view.render(marker) },
        onRelease = { view -> view.clearTransientCallbacks() }
    )
}
~~~

The factory creates the View; update may run many times and must be cheap and idempotent. Do not create a View on every recomposition, start network calls in update, or retain stale model state. Release callbacks are version-sensitive; unregister observers/listeners and release resources according to the actual View contract.

## 4. State bridging without feedback loops

A naive two-way bridge can loop: Compose state -> View setter -> TextWatcher -> Compose state. Prefer one source of truth and distinguish programmatic rendering from user input.

For a text bridge:
1. Compose owns the current text.
2. AndroidView update assigns only when the value differs.
3. TextWatcher reports user-originated changes.
4. Rendering a model value must not be echoed as new user input.
5. Detach listeners on disposal.

Do not put Activity, Fragment or View references in a ViewModel to simplify bridging.

## 5. Nested scrolling, touch and insets

Test the complete gesture contract:
- Which parent intercepts touch, and when is interception disallowed?
- Are Compose nested-scroll connections and View nested-scrolling contracts connected?
- Is fling velocity handed off at container boundaries?
- Who applies IME/system-bar insets? Avoid applying the same inset twice.
- What happens when a gesture is cancelled or a host detaches?
- Do mouse, trackpad, keyboard, rotary and accessibility actions work too?

## 6. Migration strategy

Use a strangler migration:
1. Define a screen boundary and navigation contract.
2. Pick a leaf screen with low cross-screen coupling.
3. Host Compose in the existing shell.
4. Preserve deep links, analytics, restoration and accessibility.
5. Compare crash/performance metrics before expanding.
6. Migrate shared components only after their API/semantics stabilize.
7. Remove old code after parity and rollback windows are met.

Rendering is not parity. Behavior, accessibility, state restoration, analytics and operational quality must also match.

## 7. Testing matrix

| Concern | Test |
|---|---|
| Custom measurement | Exact/at-most/unspecified, content extremes, RTL |
| ComposeView lifecycle | Destroy/recreate Fragment view; no duplicate collectors |
| AndroidView update | Same/different model; no unnecessary View recreation |
| Listener cleanup | Detach/release; callbacks stop |
| Nested scroll | Drag/fling across parent-child boundary |
| Restoration | Rotation, process recreation, navigation away/back |
| Accessibility | TalkBack traversal, focus order and actions |
| Performance | Macrobenchmark representative scroll and frame timeline |

## Senior interview answer

“I don't treat Views versus Compose as a binary migration. I define ownership at each embedding boundary. ComposeView composition follows the Fragment view lifecycle; AndroidView creates once, renders idempotently and releases callbacks. For custom Views I understand MeasureSpec and requestLayout versus invalidate. I test nested scrolling, insets, accessibility, restoration and performance before broadening migration.”

### Staff follow-ups

- How do you migrate hundreds of screens without blocking feature delivery?
- How do you prevent two design systems and analytics paths from drifting?
- Which metrics justify expanding or pausing migration?
- What compatibility and rollback boundaries should a shared component library have?

## Official references

- [Compose in Views](https://developer.android.com/develop/ui/compose/migrate/interoperability-apis/compose-in-views)
- [Views in Compose](https://developer.android.com/develop/ui/compose/migrate/interoperability-apis/views-in-compose)
- [Custom View components](https://developer.android.com/develop/ui/views/layout/custom-views/custom-components)
- [How Android draws Views](https://developer.android.com/guide/topics/ui/how-android-draws)
- [Compose accessibility](https://developer.android.com/develop/ui/compose/accessibility)
