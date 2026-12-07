# Compose Stability and Performance Engineering

This chapter is about making a screen measurably faster. We will use a **chat conversation feed** with hundreds of messages, avatars, delivery indicators, reactions, and a typing indicator. The goal is not “fewer recompositions”; the goal is a feed that scrolls and responds smoothly on representative devices.

## 1. Define the user-visible problem first

Before changing code, write down the failing journey:

- Device and OS, including refresh rate and memory tier.
- Release-like build variant and exact app version.
- Number and shape of messages, image sizes, cache state, and network state.
- Whether the problem occurs on first open, scroll, fling, typing, or returning to the screen.
- Frame-time distribution and jank rate, not just average FPS.

At 60 Hz a display refresh interval is about 16.7 ms; at 120 Hz it is about 8.3 ms. The application shares that budget with scheduling, system work, and rendering. A 120 Hz device therefore has a much smaller time budget per frame.

A useful incident statement is: “On a mid-tier device, flinging a 500-message conversation with uncached avatars produces repeated missed frames after the first screenful.” This is actionable. “Compose is slow” is not.

## 2. Understand stability before changing models

Compose stability is a contract about equality and observable mutation. It is not the same as thread safety, a Kotlin data class, or having only `val` properties.

- **Immutable:** public observable properties cannot change after construction.
- **Stable:** equality is consistent and changes to public observable properties are observable to Compose.
- **Unstable:** Compose cannot safely make those assumptions.

A Kotlin `List<Message>` is read-only through that reference, but the actual implementation could be mutable. This is why collection interfaces are conservatively treated in stability inference.

Prefer an immutable UI model:

```kotlin
@Immutable
data class MessageUi(
    val id: String,
    val text: String,
    val author: String,
    val timestampLabel: String,
    val delivery: DeliveryState,
)
```

Only use `@Immutable` if the promise is actually true, including nested values. The annotation does not freeze an object, copy collections, or make hidden mutation observable. An incorrect annotation can make stale UI harder to diagnose.

## 3. Strong skipping: what it changes and what it does not

With Kotlin 2.0.20+ Compose compiler plugin configurations, strong skipping is enabled by default. Confirm the actual toolchain and compiler reports; do not assume every repository has the same behavior.

With strong skipping, restartable composables can be skippable even when they have unstable parameters. Stable parameters are compared using equality; unstable parameters use instance identity. This is not a license to mutate objects in place. If a message object is mutated but its identity remains the same, identity comparison can make that mutation especially easy to miss.

A practical debugging sequence:
1. Inspect the exact Kotlin and Compose compiler plugin versions.
2. Generate compiler stability/metrics reports for the affected module.
3. Inspect the parameter types of the row composable.
4. Check for mutable collections, mutable properties, and cross-module types.
5. Confirm that the row is actually on the critical path in a trace.
6. Fix the data contract before considering annotations or stability configuration.

## 4. Lazy lists: identity and content reuse solve different problems

`key` identifies the logical item. `contentType` tells the lazy layout which items have compatible composition structure and can be reused efficiently.

```kotlin
LazyColumn {
    items(
        items = messages,
        key = { message -> message.id },
        contentType = { message -> message.kind },
    ) { message ->
        when (message.kind) {
            MessageKind.TEXT -> TextMessageRow(message)
            MessageKind.IMAGE -> ImageMessageRow(message)
            MessageKind.SYSTEM -> SystemMessageRow(message)
        }
    }
}
```

Imports: `androidx.compose.foundation.lazy.LazyColumn` and `androidx.compose.foundation.lazy.items`. The model must provide a stable, unique ID and a content kind. A duplicate key violates identity assumptions.

**Failure example:** a row remembers whether its reaction panel is expanded. If the list uses positional identity and a new message is inserted at index zero, remembered state can appear on the wrong message. A stable key keeps state attached to the logical message.

**Do not confuse the two:** `contentType` does not replace a stable key. It describes structural compatibility, not domain identity.

## 5. Defer state reads to the phase that needs them

Imagine a chat screen with a floating “Jump to latest” button whose vertical offset follows scroll position. A broad composition read can invalidate the parent on every scroll update:

```kotlin
val offset by remember { derivedStateOf { listState.firstVisibleItemScrollOffset } }
JumpButton(Modifier.offset(y = offset.dp))
```

This example is intentionally naïve: it reads the value in composition and also incorrectly treats pixels as dp. A phase-specific read can avoid recomposing the parent for a placement-only change:

```kotlin
JumpButton(
    modifier = Modifier.offset {
        IntOffset(x = 0, y = calculateOffsetPx(listState))
    }
)
```

The lambda form reads the changing value during placement. Use the phase that owns the dependency: composition for structure/content, layout for size/position, draw for pixels. Do not move reads merely to game recomposition counters; confirm the effect with a trace.

## 6. remember and derivedStateOf are not universal optimizers

Use `remember` when retaining an object identity or avoiding a calculation that is genuinely expensive and whose inputs have clear keys. It adds bookkeeping and can retain objects longer than intended.

Use `derivedStateOf` when source values update more frequently than the derived result changes. Example: scroll offset changes on every pixel, but “show Jump to latest” changes only when crossing a threshold.

```kotlin
val showJumpToLatest by remember {
    derivedStateOf { listState.firstVisibleItemIndex > 2 }
}
```

The predicate only changes at a boundary, so the button's visibility need not react to every pixel. If the derived value changes just as frequently as the source, derived state may add overhead without reducing work.

## 7. Diagnose by evidence, not by intuition

| Evidence in trace/profiling | Likely area to investigate |
|---|---|
| Main-thread CPU during composition | Expensive composable work, broad invalidation, allocations |
| Repeated/expensive measure | Intrinsic measurement, nested layouts, subcomposition |
| Long draw or GPU work | Overdraw, clipping, shadows, blur, large layers |
| GC spikes during fling | Per-row/per-frame allocations, image/object churn |
| Stalls when avatars appear | Decode size, cache misses, image pipeline |
| Slow first frame | Class loading, initialization, blocking I/O, startup profile |

Layout Inspector recomposition counts are clues, not a performance score. Compiler reports explain inferred stability, not whether the UI is janky. Perfetto and Macrobenchmark provide evidence about the user journey.

## 8. Images are often the real feed bottleneck

A list can have perfect keys and stable models but still stutter because it decodes oversized images or performs work on the main thread. Request an image close to its rendered dimensions, use an image-loading library with memory/disk caching, define placeholders and failure behavior, and avoid repeatedly creating expensive transformations.

Measure cold and warm cache journeys separately. A warm-cache-only benchmark can hide a production problem experienced by first-time users.

## 9. Baseline Profiles and startup

Baseline Profiles precompile code paths important to startup and common user journeys. They complement algorithmic and rendering work; they do not fix blocking I/O, poor image sizing, or expensive drawing.

Separate:
- Time to initial display.
- Time until the screen is interactive.
- Time until asynchronous content is fully populated.

Ensure the release pipeline generates, packages, and exercises the profile. Verify the profile actually covers the journeys that matter.

## 10. Interview answers

**Can an unstable parameter still be skipped?** “With strong skipping, restartable composables can be skippable with unstable parameters; comparison rules differ. I verify the Kotlin/compiler setup and reports. It does not make hidden mutation safe.”

**Should I add remember everywhere?** “No. It has key and retention semantics. I use it for identity or expensive work whose reuse matters, then measure.”

**How do you prove an improvement?** “I reproduce the same release journey on the same device tier, capture traces and Macrobenchmark results before and after, compare frame-time percentiles and jank, and keep a regression benchmark.”

## 11. Hands-on investigation

Create a mixed-content chat feed with 500 messages, stable IDs, three content types, avatars, and local reaction state.

1. Record baseline scroll performance on a mid-tier physical device.
2. Insert a message at the beginning and verify reaction state follows its message.
3. Capture a Perfetto trace during fling.
4. Determine whether the bottleneck is composition, measurement, image decode, allocation/GC, or GPU.
5. Make one targeted change.
6. Repeat with the same dataset and cache conditions.
7. Record device, build, trace, benchmark, and before/after metrics.

**Acceptance criteria:** the explanation identifies the measured bottleneck; keys and content types are justified separately; no claim is based only on recomposition counts.

## References

- [Compose performance](https://developer.android.com/develop/ui/compose/performance)
- [Stability](https://developer.android.com/develop/ui/compose/performance/stability)
- [Fix stability issues](https://developer.android.com/develop/ui/compose/performance/stability/fix)
- [Macrobenchmark](https://developer.android.com/topic/performance/benchmarking/macrobenchmark-overview)
