# Advanced Compose State, Effects & Performance Lab

This chapter goes beyond remembering Compose APIs. It trains you to explain why a composable runs again, how state changes travel through the runtime, how effects are owned, and how to prove a performance problem with measurements.

## 1. The three phases and why they matter

Compose work is commonly discussed as composition, layout, and drawing. Composition reads state and describes the UI tree. Layout measures and places nodes. Drawing renders the result. A state read can invalidate the scope that read it, but the exact work that follows depends on where the read happened and what changed.

Do not say “every recomposition redraws the whole screen.” Compose can skip eligible work, reuse nodes, and limit invalidation. Also do not assume that fewer recompositions always means a faster UI: expensive layout, drawing, image decoding, or main-thread work may dominate.

## 2. State reads determine invalidation

A composable that reads a state value becomes a consumer of that state. When the value changes, the runtime can schedule the relevant scope for recomposition.

```kotlin
@Composable
fun FeedTitle(title: State<String>) {
    Text(title.value)
}
```

The read occurs inside `FeedTitle`. If the same state is read much higher in the tree and passed down as a plain value, the invalidation boundary may be broader.

A useful technique is to pass stable state holders or lambdas where appropriate and read state close to the UI that needs it. This is not a rule to hide all state behind lambdas; it is a tool to control where reads occur. Keep APIs understandable.

## 3. State hoisting and ownership

State should live at the lowest common owner that needs to coordinate it. A text field's cursor state may be local. A selected filter shared by toolbar and list belongs higher. Business data usually belongs in a ViewModel/repository rather than being recreated as ephemeral UI state.

Separate:
- **Source of truth:** the owner that decides the current value.
- **UI state:** a stable representation the screen renders.
- **Events:** user intent sent back to the owner.
- **Effects:** one-time work such as navigation or showing a message.

Avoid two writable copies of the same fact. They drift.

## 4. Snapshot state and mutation pitfalls

Compose snapshot state observes writes made through supported state APIs. Mutating an ordinary mutable object inside a state holder may not notify Compose.

```kotlin
var items by remember { mutableStateOf(mutableListOf("A")) }
items.add("B") // the list reference did not change
```

Prefer immutable updates:

```kotlin
var items by remember { mutableStateOf(listOf("A")) }
items = items + "B"
```

For larger lists, use an appropriate observable collection or immutable state model and measure update costs. Do not mutate a published list behind StateFlow or Compose state and expect observers to infer the change.

## 5. remember, rememberSaveable and ViewModel

- `remember` survives recomposition while the composition location remains.
- `rememberSaveable` can save supported values across recreation through saved state.
- A ViewModel survives configuration changes while its owner remains, but is not durable storage.
- A database/DataStore is for data that must survive process death or app restart.

Do not put large domain graphs into saved instance state. Saved state is intended for small restoration inputs, not as a replacement for persistence.

## 6. Effects: choose ownership carefully

### LaunchedEffect

Use for suspend work tied to a composable's presence and keys. When keys change, the old effect is cancelled and a new one starts. If the composable leaves composition, its effect is cancelled.

### DisposableEffect

Use when entering composition requires registering something that must be unregistered. Always pair registration and cleanup.

### SideEffect

Use to publish Compose state to a non-Compose object after a successful recomposition. It is not for launching asynchronous work.

### rememberUpdatedState

Use when a long-lived effect should call the latest callback/value without restarting just because that callback changed.

### snapshotFlow

Use to observe snapshot state as a Flow. It emits when the observed snapshot values change; apply operators such as distinctUntilChanged when the consumer needs semantic changes rather than every observed update.

Common mistake: launching a coroutine from the body of a composable. The body can run more than once. Side effects must have explicit lifecycle ownership.

## 7. Effect key mistakes

A key must represent the identity of the work. If it is too broad, work restarts unnecessarily. If it is too narrow, stale data can be captured.

```kotlin
LaunchedEffect(userId) {
    viewModel.load(userId)
}
```

If the callback changes but the key does not, the effect may still hold an old callback. Use `rememberUpdatedState` when the effect should continue but call the newest callback.

Never use a random key or a changing timestamp to “force” an effect unless restarting is truly the desired behavior.

## 8. Stability and skipping

Stability helps the compiler/runtime reason about whether inputs changed and whether a composable can be skipped. Do not treat annotations such as `@Stable` or `@Immutable` as performance decorations. They are contracts. If an object marked immutable changes internally, the UI can become stale.

Prefer immutable UI models. Check compiler stability reports for the Kotlin/Compose compiler version in use. Stability inference and compiler behavior can evolve; verify the exact toolchain rather than relying on old blog examples.

## 9. Lazy lists and identity

Use stable, unique keys when item identity matters across insertions, removals, and reordering.

```kotlin
LazyColumn {
    items(
        items = messages,
        key = { it.id }
    ) { message ->
        MessageRow(message)
    }
}
```

Without stable identity, remembered state can be associated with the wrong row after a list change. Keys must be unique within the lazy layout. Avoid using list index as identity when items can move.

Content types can help lazy layouts reuse compatible item compositions when a list contains different row shapes. Use them when the structure justifies it, not mechanically.

## 10. Performance investigation workflow

1. Reproduce on a release-like build and representative device.
2. Record the exact journey and expected frame behavior.
3. Use Macrobenchmark for repeatable startup/scroll interaction measurements.
4. Capture a system trace/Perfetto trace.
5. Check main-thread work, layout/measure, draw, RenderThread/GPU, image decode, disk and scheduling.
6. Use Compose tracing/compiler reports where they answer a specific question.
7. Change one cause at a time.
8. Compare before/after with the same device, build, dataset and thermal conditions.
9. Keep a regression benchmark if the path is important.

A recomposition counter is a clue, not a diagnosis. A screen can recompose frequently and still meet frame deadlines; a screen can recompose rarely and still jank due to expensive drawing.

## 11. Lab A: stale mutable list

Create a screen with a list held in `mutableStateOf(mutableListOf(...))`. Mutate the list in place and observe that the UI may not update. Change to immutable replacement or a snapshot-aware collection. Explain which write the runtime can observe.

## 12. Lab B: wrong effect key

Start a `LaunchedEffect` using a user ID, then change the ID while the request is in flight. Verify the old work is cancelled and the new user's result is displayed. Add a fake repository that can complete requests out of order. Guard state publication so an obsolete response cannot overwrite current state.

## 13. Lab C: lazy-list identity

Display rows with local expansion state. Insert an item at the beginning. First use positional identity and observe state moving to another row. Then add stable keys and verify state follows the logical item.

## 14. Lab D: prove a performance improvement

Build a long feed with images and mixed row types. Measure scrolling with Macrobenchmark. Capture a trace. Identify whether the bottleneck is image decode, main-thread work, allocation, layout or GPU. Make one targeted change and compare distributions rather than one best run.

## 15. Senior interview questions

**Why can a mutable list update fail to trigger recomposition?**  
Because Compose observes snapshot state writes, not arbitrary mutations inside an object whose reference did not change. Use immutable replacement or an observable snapshot collection.

**Does fewer recompositions always mean better performance?**  
No. Measure frame time and trace the critical path. Layout, drawing, image decode, I/O and scheduling can dominate.

**When should an effect restart?**  
When its key represents a change in the identity or inputs of the work. Otherwise keep the effect alive and read the latest callback/value with an appropriate state holder.

**What is the difference between rememberSaveable and ViewModel?**  
They have different ownership and restoration roles. Save small UI restoration inputs with saved state; keep screen business state in a ViewModel; persist durable data separately.

**How do you debug jank?**  
Reproduce, measure, trace, identify the critical path, change one cause, and measure again on comparable hardware.

## References

- [Compose state](https://developer.android.com/develop/ui/compose/state)
- [Compose side effects](https://developer.android.com/develop/ui/compose/side-effects)
- [Compose performance](https://developer.android.com/develop/ui/compose/performance)
- [Macrobenchmark](https://developer.android.com/topic/performance/benchmarking/macrobenchmark-overview)
