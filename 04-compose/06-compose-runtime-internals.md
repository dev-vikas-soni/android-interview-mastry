# Compose Runtime Internals: From State Write to Pixels

This chapter follows one concrete event through Compose: **a user taps Like on a product card**. The heart icon changes, the product count updates, and perhaps a parent summary changes. Understanding the pipeline helps explain identity, recomposition, skipping, and why a composable body must not perform side effects.

> Runtime implementation details evolve. The public mental model is stable enough for engineering reasoning; slot-table structures and generated implementation details are not APIs to depend on.

## 1. The declarative contract

A composable describes what UI should look like for the current inputs. It is not an imperative script that must run exactly once.

```kotlin
@Composable
fun LikeButton(liked: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(
            imageVector = if (liked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
            contentDescription = if (liked) "Unlike" else "Like",
        )
    }
}
```

The caller owns `liked`. The composable renders it. When the user taps, the callback expresses intent; the owner changes state; Compose updates the UI. If you put a network call directly in the composable body, recomposition could repeat it because the body is not an event handler.

## 2. The lifecycle of an observed state write

Conceptually, the path is:

1. The composable reads snapshot state while composing. Compose records which scope observed that state.
2. A user event changes the state.
3. The snapshot system makes the write observable and invalidates scopes that read the changed state.
4. The Recomposer schedules affected work.
5. The Composer re-executes affected scopes and reconciles the new description with the existing composition.
6. Changes are applied to the UI tree through an Applier.
7. Measurement, placement, and drawing run as required to produce the frame.

This is not a guarantee of one recomposition per state write. Several writes can be coalesced; a recomposition can be skipped or cancelled; and a state change that only affects drawing may not require a full composition pass.

**Interview precision:** do not say “Compose diffs a virtual DOM.” Both systems are declarative, but Compose uses compiler/runtime cooperation, positional groups, remembered slots, and Applier-based updates. The analogy is limited.

## 3. Composition identity: why remember belongs to a call site

Consider a list of users where each row remembers whether its menu is open. Remembered values are associated with a position and identity in the composition. If the list is reordered without stable item identity, a remembered value can become associated with a different logical user.

```kotlin
LazyColumn {
    items(users, key = { it.id }) { user ->
        UserRow(user)
    }
}
```

The key tells the lazy layout which logical item is which across insertions and moves. Keys must be stable and unique within the relevant collection.

There are three related concepts:
- **Call-site identity:** the source location and structure of a composable call.
- **Explicit composition key:** disambiguates identity when the same call site represents different logical entities.
- **Lazy item key:** gives each lazy item stable domain identity for insertions, removals, and reorder.

Do not add keys everywhere mechanically. Use them where logical identity differs from positional identity. If a value must survive removal from composition, a key alone is not enough; the state needs a longer-lived owner.

## 4. Groups, slots, and the Composer

The compiler transforms composable calls so the runtime can track groups and restart scopes. The runtime retains remembered values and identity information associated with those groups. This retained structure is often discussed in terms of a slot table.

Useful conceptual mapping:
- A **group** represents a region of composition with identity and structure.
- A **slot** stores retained information such as remembered values.
- A **restart scope** is a region that can be re-executed when observed inputs change.
- The **Applier** applies structural changes to the target UI tree.

These terms help explain behavior, but do not build application logic around internal slot indexes, generated parameter masks, or exact group layouts. Those are implementation details.

## 5. Restartable is not the same as skippable

A restartable composable can be re-executed when its observed inputs change. A skippable composable can be skipped when the compiler/runtime determines its inputs have not meaningfully changed under the active stability and skipping rules.

A function may be restartable without being skippable. Strong skipping changes which functions can be skipped; it does not make mutable data contracts safe. See [chapter 07](07-compiler-stability-and-snapshots.md) for compiler and stability behavior.

When investigating a suspected issue:
1. Check the actual compiler/runtime versions.
2. Inspect compiler reports.
3. Identify the state reads and parameters involved.
4. Confirm whether the scope is actually on the slow path.
5. Measure before changing annotations or splitting composables.

## 6. Optimistic recomposition explains why side effects are unsafe in the body

Compose can perform optimistic recomposition: work may be cancelled or restarted before changes are applied. A body can execute without its proposed UI changes becoming the committed result.

Therefore, this is incorrect:

```kotlin
@Composable
fun ProductCard(product: Product) {
    analytics.track("card_rendered") // Wrong: rendering is not a user event
    repository.refresh(product.id)  // Wrong: body execution is not request ownership
    Text(product.name)
}
```

Move analytics to the actual impression/event policy, and repository work to a ViewModel or an effect with a clearly defined lifecycle. Choose `LaunchedEffect`, `DisposableEffect`, or event callbacks based on the trigger and lifetime, not because they are convenient.

## 7. Recomposer and frame production

The Recomposer coordinates invalidated compositions. It does not promise a one-to-one mapping between state writes and recompositions. Composition, apply, measure, placement, draw, RenderThread, and GPU work are distinct parts of producing a visible frame.

A missed frame may be caused by:
- Expensive Kotlin work during composition.
- Repeated or complex measurement.
- Expensive drawing, clipping, or offscreen layers.
- Image decode or allocation/GC.
- Main-thread blocking or lock contention.
- RenderThread/GPU fill or texture pressure.

A recomposition counter cannot identify all of these. Use Layout Inspector to form hypotheses and Perfetto/Macrobenchmark to validate them.

## 8. Worked debugging exercise

Create a product feed with a Like button and per-row menu state.

1. Start with positional list identity and reproduce state moving after insertion.
2. Add stable lazy keys and explain why the behavior changes.
3. Add a state write that affects only a color; inspect whether the full screen needs composition.
4. Add an expensive operation to the composable body and observe why it can repeat.
5. Move the operation to an explicit owner.
6. Capture a trace before and after a deliberately expensive UI change.

**Acceptance criteria:** explain the state-write pipeline in order; distinguish composition identity from durable state ownership; explain why recomposition count is not a frame-time metric.

## Interview answers

**What happens after mutableStateOf changes?** “The write participates in snapshot observation. Scopes that read the changed state can be invalidated. The Recomposer schedules work; the Composer re-executes affected scopes and records changes; the Applier updates the UI tree. Layout and draw run as needed. Scheduling can coalesce work.”

**Is Compose a virtual DOM?** “It is declarative, but that analogy does not describe the implementation. Compose uses compiler/runtime cooperation, positional groups, remembered slots, restart scopes, and Applier-based updates.”

**Why must composables be side-effect free?** “A composable body may be skipped, restarted, or cancelled. A render pass is not a reliable event-delivery mechanism. Effects and state holders give work an explicit trigger and lifetime.”

## References

- [Compose mental model](https://developer.android.com/develop/ui/compose/mental-model)
- [Compose runtime source](https://cs.android.com/androidx/platform/frameworks/support/+/androidx-main:compose/runtime/)
- [Stability diagnostics](https://developer.android.com/develop/ui/compose/performance/stability/diagnose)
