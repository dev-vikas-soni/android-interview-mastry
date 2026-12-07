# Compose Compiler, Stability, and Snapshots

## Stability is an observable-behavior contract

Stability is not the same as being a Kotlin data class, using val properties, or being thread-safe. The compiler/runtime need to reason about whether a value can change without that change being observable.

- Immutable: after construction, observable properties never change.
- Stable: equality is consistent and changes to public observable properties are observable to Compose.
- Unstable: Compose cannot make those assumptions.

Standard Kotlin collection interfaces such as List are conservatively treated because implementations may be mutable. A read-only reference is not proof of deep immutability.

## Compiler and strong skipping

The Compose compiler infers stability from types and configuration. Skipping behavior depends on compiler/runtime versions and strong-skipping configuration. Strong skipping is enabled by default with Kotlin 2.0.20+ Compose compiler plugin setups; verify the actual project toolchain before applying version-specific assumptions.

With strong skipping, restartable composables can be skippable even when they have unstable parameters. Stable parameters use equality comparison; unstable parameters use instance identity comparison. This changes simplistic claims that every unstable parameter forces recomposition, but it does not make hidden mutation correct.

Use compiler stability reports and metrics rather than guessing from source appearance. Reports describe one build configuration, not a universal property of a type across every module.

## Annotation hazards

@Immutable promises that public properties cannot change after construction. @Stable promises stable equality and observable changes. Neither annotation freezes an object or wraps fields in snapshot state.

A data class containing immutable strings and numbers is a reasonable immutable UI model. A class exposing a mutable list and mutating it behind Compose's back is not. Cross-module boundaries matter because the UI module may not see the implementation or stability metadata of a dependency. Prefer immutable API types; consider persistent collections or stability configuration only after measuring and documenting the invariant.

## Snapshot model

Compose snapshots provide state observation and consistency for snapshot-aware state. Reads are observed in a snapshot context; writes create changes that become visible according to snapshot application rules. Mutable snapshots can be isolated and later applied. Conflicting writes can produce snapshot conflicts that callers must resolve or retry.

Snapshots are not a database, general-purpose transaction manager, or synchronization mechanism for arbitrary mutable objects. Only state participating in the snapshot system receives these semantics.

## derivedStateOf and snapshotFlow

derivedStateOf is useful when inputs change more frequently than the derived value meaningfully changes. For example, a scroll index may update repeatedly while a Boolean “past first item” changes only once at the boundary. It is not a generic memoization primitive and has tracking overhead.

snapshotFlow converts snapshot reads inside its block into a Flow. It emits when the observed result changes according to equality semantics. Apply Flow operators such as map and distinctUntilChanged when downstream consumers need semantic changes rather than every raw update.

## Interview traps

- A Kotlin List is read-only through that reference, not necessarily deeply immutable.
- @Stable is not a performance switch.
- Strong skipping does not make mutation bugs safe.
- Snapshot state does not observe arbitrary fields inside ordinary objects.
- A snapshot is not a cross-process or persistence transaction.
- derivedStateOf should solve a real update-frequency mismatch.

## Scenario

A shared UI model from a domain module is reported unstable. Do not immediately annotate it. Inspect public properties, collection types, mutability guarantees, module visibility, and actual recomposition cost. Prefer a small immutable UI model at the UI boundary if that clarifies ownership. If you add a stability configuration, document the invariant and add tests that would catch violations.

## References

- [Stability](https://developer.android.com/develop/ui/compose/performance/stability)
- [Fix stability issues](https://developer.android.com/develop/ui/compose/performance/stability/fix)
- [Diagnose stability](https://developer.android.com/develop/ui/compose/performance/stability/diagnose)
- [Snapshot API](https://developer.android.com/reference/kotlin/androidx/compose/runtime/snapshots/package-summary)
