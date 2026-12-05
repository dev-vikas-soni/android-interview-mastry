# Compose State & Recomposition

## 1. Mental model

Compose is declarative: composables describe UI from inputs and observable state. Recomposition re-executes affected composable scopes when observed state changes. It is optimistic and may be cancelled/restarted; composable bodies must therefore be side-effect free and safe to execute more than once.

~~~mermaid
flowchart TD
    A[State changes] --> B[Snapshot system invalidates readers]
    B --> C[Recomposition scheduled]
    C --> D[Composable scopes re-execute]
    D --> E{Result changed?}
    E -->|Yes| F[Apply UI changes]
    E -->|No| G[Skip unnecessary work where possible]
    F --> H[Layout and draw as needed]
~~~

Recomposition is not a promise that every composable runs exactly once per event. Do not make correctness depend on invocation count.

## 2. State ownership and hoisting

Keep state at the lowest common owner that needs to read and update it. Hoist state when multiple composables need a shared source of truth or when the owner must coordinate business behavior.

~~~kotlin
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
~~~

The stateless UI is easier to preview, test, reuse, and coordinate with a ViewModel. Avoid hoisting every local animation detail into a global state holder.

## 3. Snapshot state and mutation

Compose observes reads of snapshot-aware state. Mutating a plain mutable list or object field does not automatically notify Compose. Prefer immutable UI models and replace values.

~~~kotlin
var items by remember { mutableStateOf(listOf("A", "B")) }
items = items + "C"
~~~

For mutable collections, use snapshot-aware collection types only when mutation semantics are genuinely needed. Immutability usually makes state transitions easier to reason about.

## 4. remember, rememberSaveable, and ViewModel

- **remember:** retain a value across recompositions while its call site remains in composition.
- **rememberSaveable:** save supported small state across Activity recreation/process recreation using saved-state mechanisms.
- **ViewModel:** screen/business orchestration across configuration changes; not durable across process death.
- **Repository/database:** durable domain state.

Do not store large object graphs in saved state. Store keys and reload.

## 5. Effects

- **LaunchedEffect(keys):** coroutine tied to composition and key identity.
- **DisposableEffect(keys):** acquire/release listener or resource.
- **SideEffect:** publish committed Compose state to external code.
- **rememberUpdatedState:** let a long-lived effect observe the latest callback/value without restarting for that change.
- **derivedStateOf:** derive a value when inputs change more frequently than the UI needs to react.

Effect keys are behavioral contracts. Missing keys can leave stale captures; overly broad keys can restart expensive work.

## 6. Interview traps

- Recomposition is not equivalent to redraw.
- remember is not persistence.
- @Stable and @Immutable are contracts, not performance decorations. Incorrect annotations can cause stale UI.
- A composable should not perform network or disk I/O directly in its body.
- A high recomposition count alone does not prove a performance problem.

## References
- [Thinking in Compose](https://developer.android.com/develop/ui/compose/mental-model)
- [State and Jetpack Compose](https://developer.android.com/develop/ui/compose/state)
- [Side-effects in Compose](https://developer.android.com/develop/ui/compose/side-effects)
