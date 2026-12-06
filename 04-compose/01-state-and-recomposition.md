# Compose State & Recomposition

## In simple terms

Compose builds the screen from the current state. When state changes, Compose may run the functions that read that state again. This is called recomposition. It does not mean the whole screen is rebuilt every time. Your code should still work if Compose runs a function more than once, skips it, or starts it again after a change.


## 1. Mental model

Compose is declarative: composables describe UI from inputs and observable state. Recomposition re-executes affected composable scopes when observed state changes. It is optimistic and may be cancelled/restarted; composable bodies must therefore be side-effect free and safe to execute more than once.

```mermaid
flowchart TD
    A[State changes] --> B[Snapshot system invalidates readers]
    B --> C[Recomposition scheduled]
    C --> D[Composable scopes re-execute]
    D --> E{Result changed?}
    E -->|Yes| F[Apply UI changes]
    E -->|No| G[Skip unnecessary work where possible]
    F --> H[Layout and draw as needed]
```

Recomposition is not a promise that every composable runs exactly once per event. Do not make correctness depend on invocation count. The runtime tracks snapshot-state reads and associates them with scopes. When a state object is written, scopes that observed the relevant state can be invalidated. The runtime may coalesce invalidations and schedule work with frame timing; it is not a one-write/one-render pipeline.

Composition, layout, and drawing are distinct phases. A state read during composition can invalidate composition; a read deferred to a placement/draw lambda can often invalidate only that later phase. The right phase depends on what the value changes. Recomposition is not synonymous with a full redraw, and not every recomposition causes layout.

## 2. State ownership and hoisting

Keep state at the lowest common owner that needs to read and update it. Hoist state when multiple composables need a shared source of truth or when the owner must coordinate business behavior.

```kotlin
@Composable
fun QuantityControl(
    quantity: Int,
    onQuantityChange: (Int) -> Unit,
) {
    Row {
        Button(onClick = { onQuantityChange((quantity - 1).coerceAtLeast(0)) }) {
            Text("−")
        }
        Text(quantity.toString())
        Button(onClick = { onQuantityChange(quantity + 1) }) {
            Text("+")
        }
    }
}
```

The stateless UI is easier to preview, test, reuse, and coordinate with a ViewModel. Avoid hoisting every local animation detail into a global state holder. A useful test is: who needs to read this value, who is allowed to change it, and how long must it survive? Hoist only as far as required by those answers.

State hoisting produces a unidirectional data flow: state flows down, events flow up. The state owner applies business rules and publishes the next immutable snapshot. This makes it easier to reason about event ordering, testing, and restoration. Avoid callbacks that expose arbitrary mutation of the owner's internal model.

## 3. Snapshot state and mutation

Compose observes reads of snapshot-aware state. Mutating a plain mutable list or object field does not automatically notify Compose. Prefer immutable UI models and replace values.

```kotlin
var items by remember { mutableStateOf(listOf("A", "B")) }
items = items + "C"
```

For mutable collections, use snapshot-aware collection types only when mutation semantics are genuinely needed. Immutability usually makes state transitions easier to reason about. Snapshot state participates in a snapshot system that coordinates reads/writes and can detect conflicting mutable snapshots. It is not a general-purpose replacement for a database or thread-safe domain model.

Be careful with nested mutable objects: changing `state.value.user.name` may not trigger observation if `name` is not itself snapshot state and the outer state reference is unchanged. Immutable data classes plus copy/update operations are usually easier to validate. Also avoid mutating a collection while a UI is iterating it from another thread.

## 4. remember, rememberSaveable, and ViewModel

- **remember:** retain a value across recompositions while its call site remains in composition.
- **rememberSaveable:** save supported small state across Activity recreation/process recreation using saved-state mechanisms.
- **ViewModel:** screen/business orchestration across configuration changes; not durable across process death.
- **Repository/database:** durable domain state.

Do not store large object graphs in saved state. Store keys and reload. remember is associated with a position in the composition; when that call site leaves composition, its remembered values are forgotten. Keys can reset a remembered value when identity changes. rememberSaveable additionally needs a saver for custom types and remains constrained by saved-state size/parceling requirements.

A ViewModel should not hold references to Activity, View, or short-lived composable objects. Its lifetime can exceed a particular UI instance. Expose immutable observable state and explicit events rather than exposing mutable flows directly.

## 5. Effects

- **LaunchedEffect(keys):** coroutine tied to composition and key identity.
- **DisposableEffect(keys):** acquire/release listener or resource.
- **SideEffect:** publish committed Compose state to external code.
- **rememberUpdatedState:** let a long-lived effect observe the latest callback/value without restarting for that change.
- **derivedStateOf:** derive a value when inputs change more frequently than the UI needs to react.

Effect keys are behavioral contracts. Missing keys can leave stale captures; overly broad keys can restart expensive work. LaunchedEffect is cancelled when it leaves composition or keys change. It is appropriate for work whose lifetime genuinely follows that composable identity, not for durable domain operations that must outlive the screen.

```kotlin
@Composable
fun ConnectivityObserver(
    source: ConnectivitySource,
    onStatus: (Boolean) -> Unit,
) {
    val currentOnStatus by rememberUpdatedState(onStatus)

    DisposableEffect(source) {
        val listener: (Boolean) -> Unit = { connected ->
            currentOnStatus(connected)
        }
        source.addListener(listener)
        onDispose { source.removeListener(listener) }
    }
}
```

Use rememberUpdatedState when an effect/listener should remain registered but call the newest callback. If the resource itself depends on a changing input, that input belongs in the effect key and should trigger disposal/reacquisition.

## 6. Events versus state

A UI state describes what should be rendered now; an event describes something that happened. Turning every event into a StateFlow value can cause replay/consumption ambiguity, especially after rotation or collector restart. Define whether an event must be delivered once, may be dropped while no UI is active, or must be persisted until acknowledged. Navigation, snackbars, and permission prompts each need explicit delivery semantics.

For important business outcomes, prefer representing the outcome as durable state that the UI can render, rather than relying on a one-shot event that can disappear during process recreation.

## 7. Testing and debugging

Test state transitions at the state-holder boundary and user-visible behavior through Compose UI tests. Use semantics rather than brittle view-tree assumptions. When diagnosing excess work, identify which state read invalidates which scope; Layout Inspector recomposition counts are clues, while tracing/benchmarking determines whether the work is actually expensive. Add keys and stability only after understanding identity and parameter behavior.

## 8. Interview traps

- Recomposition is not equivalent to redraw.
- remember is not persistence.
- @Stable and @Immutable are contracts, not performance decorations. Incorrect annotations can cause stale UI.
- A composable should not perform network or disk I/O directly in its body.
- A high recomposition count alone does not prove a performance problem.
- LaunchedEffect is not a substitute for a ViewModel-owned operation that must outlive composition.

## 9. Interview questions with answer signals

1. **What causes recomposition?** A state read observed by a scope changes; the runtime invalidates relevant scopes and schedules work. Inputs and compiler/runtime skipping rules also matter.
2. **Can recomposition be skipped or cancelled?** Yes. It is optimistic; composable code must not rely on execution side effects.
3. **When do you hoist state?** When another component needs the same source of truth or an owner must coordinate changes; keep purely local state local.
4. **remember vs rememberSaveable?** Composition retention vs retention through saved-state restoration for supported values.
5. **Why can a mutable list fail to update UI?** Plain mutation is not snapshot-observable; use immutable replacement or snapshot-aware collections.
6. **When is LaunchedEffect wrong?** For operations whose lifetime is not the composable's identity or which must survive leaving composition.

## 10. Senior/Staff scenario

A complex screen recomposes frequently after a realtime feed update. Do not start by adding @Stable. Map state ownership and read scopes, identify high-frequency state, split state by update cadence, defer reads to layout/draw when appropriate, and measure composition/layout/draw costs. Decide whether the UI needs every event or only the latest snapshot. Coordinate with data-layer owners if the source is emitting excessive updates. A Staff-level answer includes a benchmark and a shared rule for future feature teams.

## 11. Practice lab

Build a screen with a rapidly changing scroll offset, a realtime price, and a form. First instrument recomposition and frame time. Then isolate state by cadence, defer offset reads to placement, and use immutable form state. Add tests for state restoration, callback freshness, and effect disposal. Explain why each change reduces real work rather than merely lowering a counter.

## References
- [Thinking in Compose](https://developer.android.com/develop/ui/compose/mental-model)
- [State and Jetpack Compose](https://developer.android.com/develop/ui/compose/state)
- [Side-effects in Compose](https://developer.android.com/develop/ui/compose/side-effects)

## Senior-level state and recomposition answers

### “Where should UI state live?”
At the lowest owner whose lifetime matches the requirement. Ephemeral interaction state can live in composition; screen state often belongs in a ViewModel; durable domain state belongs in a repository/database. I distinguish state needed only across recomposition from state needed across configuration change or process recreation.

### “Does recomposition mean the whole screen redraws?”
No. Compose tracks state reads and invalidates scopes; composition, layout and drawing are distinct phases. A state change may cause work in one or more phases depending on where it is read. I use tracing/layout inspector and frame metrics to identify the expensive phase rather than treating recomposition count as the performance metric.

### “Why should state be immutable?”
Immutable snapshots make change observation and equality predictable. Mutating a list in place may not produce a new observable state value, and shared aliases make ownership unclear. I publish new state values and keep mutable builders local to the reducer/repository.
