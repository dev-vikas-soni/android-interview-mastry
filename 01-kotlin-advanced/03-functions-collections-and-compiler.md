# Kotlin Functions, Collections & Compiler Concepts

## 1. Higher-order functions and lambdas

Functions are first-class values. Higher-order APIs improve composition, but runtime cost depends on inlining, captures, allocation, escape behavior, and call frequency. A capturing lambda may retain its receiver/context. Do not assume every lambda allocates or every inline function is faster; inspect bytecode and benchmark hot paths.

Inline APIs can enable non-local returns and reified type parameters, but affect binary behavior and code size. Prefer clear APIs over clever DSLs unless the abstraction meaningfully constrains valid usage.

## 2. Collection pipelines

Collection operators are generally eager and may allocate intermediate collections. Sequence pipelines are lazy and can reduce intermediate allocations for large, multi-stage transformations, but add iterator/lambda overhead and may be slower for small inputs.

```kotlin
val activeNames = users
    .asSequence()
    .filter(User::isActive)
    .map(User::displayName)
    .toList()
```

Use sequences when laziness/short-circuiting or intermediate allocation matters. For small collections, ordinary collection operations may be simpler and faster. Measure with representative sizes and operation shapes.

Understand List/Set/Map interfaces versus mutability of concrete implementations. Kotlin's read-only collection interface does not make the underlying object deeply immutable. Defensive copying and ownership matter when data crosses threads or module boundaries.

## 3. Equality, hashing, and data classes

Structural equality in data classes is based on primary-constructor properties. Mutable properties used in hash-based collections can break lookup if changed after insertion. Data class copy is shallow: nested mutable references remain shared. Use immutable value models for state and understand equality cost for large graphs.


## 4. Scope functions: let, run, with, apply, and also

Scope functions run a block using an object. They mainly change two things: how you refer to that object inside the block, and what the block returns. They do not create a new scope with a new lifetime, and they do not make code asynchronous.

| Function | Object inside block | Returns | Common use |
|---|---|---|---|
| `let` | `it` | Block result | Transform a nullable value or pass it to a function |
| `run` | `this` | Block result | Configure/use an object and calculate a result |
| `with` | `this` | Block result | Call several functions on an existing object |
| `apply` | `this` | Original object | Configure an object and return it |
| `also` | `it` | Original object | Do a side action such as logging and keep the value |

### Examples

```kotlin
val displayName = user?.let { person ->
    person.name.trim().uppercase()
}

val request = Request().apply {
    url = endpoint
    timeoutMs = 3_000
}

val saved = request.also {
    logger.debug("Sending request to ${it.url}")
}

val labelLength = with(user) {
    name.trim().length
}
```

A simple way to remember the choice:

- Need a **new result** from the block? Consider `let`, `run`, or `with`.
- Need the **same object back** after configuration? Consider `apply`.
- Need to **observe the object** without changing the value returned? Consider `also`.

Do not chain scope functions just to make code look more Kotlin-like. Deep nesting creates several meanings for `this` and `it`, making it harder to see which object is being changed. Use a named variable when it makes the code clearer.

### Common interview traps

- `apply` returns the receiver, not the last expression in the block.
- `also` returns the receiver, not the result of its block.
- `let`, `run`, and `with` return the block result.
- `this` can be implicit inside `run`, `with`, and `apply`; qualify it when nested receivers make the target unclear.
- A scope function does not make a nullable value non-null outside the block. The result type still follows normal Kotlin nullability rules.

## 5. DSLs and receiver lambdas

A lambda with receiver creates a scoped API for builders/configuration. Good DSLs constrain valid operations, provide clear diagnostics, and avoid ambiguous implicit receivers. Use @DslMarker to prevent accidental outer receiver access in nested DSLs. Context parameters and other newer language features are version-sensitive; verify compiler support before depending on them.

## 6. Contracts

Kotlin contracts communicate control-flow facts to the compiler, such as calls-in-place or implications about return conditions. They are not runtime validation. Incorrect contracts can make compiler assumptions unsound and cause confusing behavior. Use them only when the implementation truly guarantees the stated semantics.

## 7. Compiler and K2

The Kotlin compiler translates source into platform-specific outputs. K2 is the newer frontend architecture and changes compiler internals/performance/tooling behavior; language semantics should be distinguished from implementation details. Compiler plugins can generate code or alter compilation and must be treated as toolchain dependencies with compatibility and build-cache implications.

When debugging compiler behavior, capture Kotlin version, compiler options, plugin versions, target, and a minimal reproducer. Do not assume a behavior observed in one compiler version is a language guarantee.

## 8. KSP versus KAPT

KAPT adapts Java annotation processing to Kotlin by generating Java stubs and invoking Java processors. KSP provides a Kotlin-oriented symbol processing API and can avoid some stub-generation overhead. KSP is not a drop-in runtime replacement for every processor: verify processor support, generated API shape, incremental behavior, and supported language features.

## 9. Performance and debugging workflow

For unexpected allocations or slow collection transformations:
1. Build a representative benchmark with realistic input sizes.
2. Profile allocation and CPU hot paths.
3. Inspect bytecode/decompiled output when compiler lowering matters.
4. Compare eager/lazy pipelines and inlining alternatives.
5. Validate correctness and memory trade-offs.
6. Keep the simplest implementation that meets the measured budget.

## 10. Interview questions and answer signals

- **How do you choose a scope function?** Choose based on whether the block returns a result or the original object, and whether the receiver is clearer as `this` or `it`.
- **When are sequences useful?** Large/multi-stage or short-circuit pipelines; not universally faster.
- **What is shallow copy?** Data class copy retains nested references.
- **What do contracts do?** Communicate compiler control-flow facts, not runtime checks.
- **KSP vs KAPT?** Kotlin symbol processing vs Java annotation processing via stubs; compatibility differs.
- **How diagnose allocations?** Profile, inspect hot path/bytecode, benchmark representative workload.
- **What risks do compiler plugins add?** Toolchain compatibility, generated behavior, build cache, and debugging complexity.

## 11. Practice lab

Benchmark collection transformations over small/medium/large datasets. Inspect bytecode for inline and value-class examples. Write a small KSP processor or study generated output from a real processor. Add tests for mutable-key hazards and shallow data-class copies.

## References
- [Kotlin collections overview](https://kotlinlang.org/docs/collections-overview.html)
- [Sequences](https://kotlinlang.org/docs/sequences.html)
- [Kotlin contracts](https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.contracts/)
- [KSP](https://kotlinlang.org/docs/ksp-overview.html)
