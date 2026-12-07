# Compose Compiler, Stability, and Snapshots

We will use a **shared product card component** consumed by several feature modules. One team reports that updates do not appear consistently; another wants to add `@Stable` to every model to improve performance. This chapter explains how to diagnose the contract rather than decorate types until the warning disappears.

## 1. Stability is about observable change

Stability is not the same as a Kotlin data class, all-`val` properties, thread safety, or a read-only reference.

- **Immutable:** after construction, public observable properties never change.
- **Stable:** equality is consistent, and changes to public observable properties are observable to Compose.
- **Unstable:** Compose cannot safely make those assumptions.

For example, this looks immutable:

```kotlin
data class ProductUi(
    val id: String,
    val title: String,
    val tags: List<String>,
)
```

But Kotlin's `List` is a read-only interface, not a guarantee that the backing collection cannot be mutated through another reference. A caller could mutate the backing list without replacing the state value. The UI model's apparent immutability is therefore not automatically a deep guarantee.

A stronger contract uses immutable values throughout, or copies mutable inputs at the UI boundary. Persistent immutable collections can help when their semantics are understood and their dependency cost is justified.

## 2. What the Compose compiler contributes

The Compose compiler plugin transforms composable functions so the runtime can track calls, parameters, restart scopes, and skipping opportunities. It infers stability from visible type information and project configuration.

A stability report can tell you why a parameter is considered unstable. It does not tell you whether that parameter is causing a user-visible performance problem. Reports are specific to a module, compiler version, and build configuration.

When a component crosses module boundaries, the UI compiler may not have the same implementation visibility as the module that defines the model. Public API design matters: expose immutable contracts rather than relying on implementation details consumers cannot inspect.

## 3. Strong skipping: version-specific behavior

With Kotlin 2.0.20+ Compose compiler plugin setups, strong skipping is enabled by default. Verify the actual toolchain and build configuration before applying this statement to a project.

Under strong skipping:
- Restartable composables can be skippable even with unstable parameters.
- Stable parameters are compared using equality.
- Unstable parameters are compared using instance identity.

This changes the old simplified rule that “an unstable parameter always forces recomposition.” It does **not** make hidden mutation safe. If an unstable object is mutated in place while its identity stays the same, identity comparison cannot detect that mutation as a new instance.

Use compiler reports to understand the generated contract, then use a trace to decide whether it matters.

## 4. Annotation hazards: promises are not transformations

`@Immutable` and `@Stable` do not freeze objects, wrap fields in snapshot state, or repair incorrect ownership.

Good candidate:

```kotlin
@Immutable
data class PriceLabel(
    val amountMinor: Long,
    val currencyCode: String,
)
```

Potentially false promise:

```kotlin
@Immutable
class ProductUi(
    val id: String,
    val tags: MutableList<String>,
)
```

The second type exposes a mutable list. Marking it immutable does not make it immutable. Incorrect annotations can allow stale UI and hide the real data-contract defect.

Use annotations only when the documented invariant is true for every public property and nested value. Otherwise redesign the model or use an observable mutation mechanism.

## 5. Snapshot model: what is and is not observed

Compose snapshots provide observation and consistency for state that participates in the snapshot system. Reads are tracked in a snapshot context. Writes create changes that become visible according to snapshot application rules. Mutable snapshots can isolate changes and later apply them; conflicting writes may require conflict handling.

This is not a general-purpose transaction manager:
- Mutating a normal field inside an ordinary object is not automatically observable.
- A Compose snapshot is not a database transaction.
- It does not persist state across process death.
- It does not make arbitrary cross-thread mutation safe.

Use snapshot-aware state when the UI genuinely needs observable mutable state. Prefer immutable state snapshots for screen models because transitions are easier to test and reason about.

## 6. derivedStateOf: reduce update frequency at a boundary

Suppose a product list scroll offset changes every pixel, but the UI only needs to show a compact toolbar after the user scrolls past the first item.

```kotlin
val compactToolbar by remember {
    derivedStateOf { listState.firstVisibleItemIndex > 0 }
}
```

The input can change frequently while the Boolean output changes only at a threshold. The derived state can prevent downstream consumers from reacting to every raw update.

Do not use it as generic memoization. If the derived value changes just as frequently as its inputs, the tracking overhead may not be worthwhile.

## 7. snapshotFlow: observe snapshot reads from a coroutine

```kotlin
LaunchedEffect(listState) {
    snapshotFlow { listState.firstVisibleItemIndex > 0 }
        .distinctUntilChanged()
        .collect { hasScrolled ->
            // Trigger UI-scoped behavior on meaningful transitions.
        }
}
```

The block tracks snapshot state reads and emits when its result changes according to equality. It is useful when a coroutine needs to react to Compose state. It is not a reason to move business logic into a scroll observer. Apply Flow operators when the downstream contract is semantic rather than raw.

## 8. Debugging a cross-module stability warning

A shared UI model is reported unstable. Do not immediately annotate it.

1. Inspect the generated stability report for the exact module.
2. Identify which property makes the type unstable.
3. Check collection backing types and nested models.
4. Check whether callers can mutate the object through another reference.
5. Check module visibility and compiler configuration.
6. Determine whether the component is on a measured performance critical path.
7. Prefer a small immutable UI model if it makes the API contract clearer.
8. If a stability configuration or persistent collection is chosen, document the invariant and test it.

A stability warning is a diagnostic input, not a production incident by itself.

## 9. Interview traps

- A Kotlin `List` reference does not prove deep immutability.
- `@Stable` is not a performance switch.
- Strong skipping does not make hidden mutation correct.
- Snapshot state does not observe arbitrary fields inside normal objects.
- A snapshot is not a persistence transaction.
- `derivedStateOf` should solve an actual update-frequency mismatch.

## 10. Hands-on assignment

Create a shared product card module with a UI model containing price, tags, and availability.

- Start with a mutable nested collection and inspect stability diagnostics.
- Demonstrate the stale-update bug when the backing collection is mutated.
- Replace it with an immutable model and explicit state update.
- Compare compiler reports before/after.
- Benchmark the screen to determine whether the stability change affects a real user journey.

**Acceptance criteria:** explain the exact observable-mutation contract; do not use annotations to silence a warning; report performance only when benchmark evidence supports it.

## References

- [Stability](https://developer.android.com/develop/ui/compose/performance/stability)
- [Fix stability issues](https://developer.android.com/develop/ui/compose/performance/stability/fix)
- [Diagnose stability](https://developer.android.com/develop/ui/compose/performance/stability/diagnose)
- [Snapshot API](https://developer.android.com/reference/kotlin/androidx/compose/runtime/snapshots/package-summary)
