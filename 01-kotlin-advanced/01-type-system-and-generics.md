# Kotlin Type System & Generics

## 1. Nullability

Kotlin's type system distinguishes nullable and non-nullable references. Platform types from Java interop weaken that guarantee because nullability may be unknown at compile time. Treat Java boundaries defensively and annotate Java APIs accurately.

The key interview distinction is between a *type-level guarantee* and a runtime check. A value of type `String` is intended to be non-null according to Kotlin's static type system, but Java, reflection, deserialization, JNI, and incorrectly annotated libraries can violate assumptions at boundaries. Kotlin inserts checks in selected generated entry points, but those checks do not make an untrusted boundary safe by design.

Use safe calls, Elvis expressions, and explicit validation to convert uncertain external data into a trusted domain representation. Avoid using `!!` as a routine escape hatch: it moves failure from the boundary to an arbitrary later line and usually loses useful context.

```kotlin
data class User private constructor(val id: String, val displayName: String) {
    companion object {
        fun fromWire(id: String?, name: String?): User {
            require(!id.isNullOrBlank()) { "User id is required" }
            return User(id, name?.takeIf(String::isNotBlank) ?: "Unknown")
        }
    }
}
```

A useful design principle is to keep nullable values at genuine absence boundaries and normalize them once. Do not make every internal property nullable merely because an upstream JSON field is optional.

## 2. Variance

- **out T:** producer; callers can safely read T.
- **in T:** consumer; callers can safely pass T.
- **Invariant T:** both input and output positions may be used.

```kotlin
interface Producer<out T> {
    fun next(): T
}

interface Consumer<in T> {
    fun accept(value: T)
}
```

Variance is a substitutability rule. If `Cat : Animal`, covariance permits `Producer<Cat>` where `Producer<Animal>` is expected because the consumer can only receive an Animal-shaped result. Contravariance permits `Consumer<Animal>` where `Consumer<Cat>` is expected because something capable of consuming every Animal can consume a Cat. Mutable containers are generally invariant because reading and writing through a widened reference could violate type safety.

Use-site projections constrain one particular use:

```kotlin
fun copyAnimals(from: Array<out Animal>, to: Array<in Animal>) {
    for (index in from.indices) to[index] = from[index]
}
```

The source is a producer and the destination a consumer. Star projections express an unknown type argument while retaining the safe operations Kotlin can prove. They are not simply aliases for `Any?`; for an unknown producer you can read an upper-bound value, while writes are restricted.

## 3. Type erasure and reified parameters

On the JVM, generic type arguments are generally erased at runtime. Inline functions with reified type parameters allow selected type operations because the compiler substitutes the concrete type at call sites.

```kotlin
inline fun <reified T> Any?.isType(): Boolean = this is T
```

Reified does not make arbitrary nested generic type information fully available at runtime. A check against `List<String>` cannot reliably inspect the erased element type. For runtime schemas, use explicit tokens, serializers, or validate elements individually. Also remember reified parameters are supported on inline functions and have platform/compiler constraints; they are not a general reflection escape hatch.

## 4. Sealed hierarchies

Sealed classes/interfaces constrain direct subclasses and enable exhaustive `when` expressions within language visibility/module rules. Use them for closed domain states such as loading/success/failure, not extension points that must remain open.

Model states so invalid combinations are difficult to represent. A data class with `isLoading`, nullable `data`, and nullable `error` permits contradictory combinations; a sealed hierarchy makes the alternatives explicit. The trade-off is intentional closure: adding a new subtype can require updating exhaustive consumers and may be an API evolution concern for libraries.

```kotlin
sealed interface PaymentState {
    data object Ready : PaymentState
    data class Submitting(val requestId: String) : PaymentState
    data class Completed(val receipt: Receipt) : PaymentState
    data class Failed(val reason: FailureReason) : PaymentState
}
```

## 5. Type-system design in public APIs

Prefer domain-specific types over primitive obsession when values have different invariants. `UserId`, `OrderId`, and `CurrencyAmount` prevent accidental interchange that a raw String or Long cannot. Keep constructors or factories aligned with invariants; a wrapper that accepts every invalid value merely renames the primitive.

Generic constraints should communicate the operations an algorithm needs, not over-constrain callers. Use bounds such as `T : Comparable<T>` when comparison is truly required. Multiple constraints can be expressed with `where`. Avoid exposing complicated generic signatures when a simpler domain abstraction gives callers a clearer contract.

## 6. Common failure modes and debugging

- A Java API returns an unannotated value; inspect annotations and treat it as a platform boundary.
- An unsafe cast compiles but fails at runtime; replace it with a sealed model, checked conversion, or serializer.
- A generic API becomes invariant unexpectedly; inspect whether T appears in both input and output positions.
- An exhaustive `when` breaks after a new subtype; decide whether the hierarchy is intentionally closed and update all consumers.
- A reified check appears to work for a raw class but fails for nested arguments; remember JVM erasure and validate contents explicitly.

## 7. Interview questions with answer signals

1. **Why is MutableList invariant?** Because it both produces and consumes T. Widening a mutable list could allow inserting an incompatible supertype into a list that a narrower caller expects.
2. **Explain PECS.** Producer Extends / Consumer Super is a useful mnemonic for use-site variance: read from `out`, write to `in`.
3. **What is a platform type?** A Java-origin type with unknown nullability; contain it at the interop boundary using annotations, validation, and conversion.
4. **Can reified inspect List<String>?** Not reliably on the JVM; the outer raw class can be checked, but element generic arguments are erased.
5. **When are sealed types inappropriate?** When external modules/plugins must add new implementations or the domain is intentionally open.
6. **How would you evolve a public sealed API?** Consider source/binary compatibility, consumer exhaustiveness, versioning, and whether a stable fallback subtype is part of the contract.

## 8. Senior/Staff scenario

A platform team proposes a generic `Result<T, E>` abstraction used by dozens of modules. Review its variance, error ownership, cancellation semantics, serialization needs, Java ergonomics, and whether it leaks transport errors into domain code. A strong answer starts with consumer use cases and compatibility requirements, then selects the smallest type model that expresses them. It also defines migration guidance and tests compile-time behavior from Kotlin and Java consumers.

## 9. Practice lab

Implement a typed event bus with a covariant event source and contravariant handler. Add compile-time examples showing which assignments are safe. Then design a sealed checkout state model and write exhaustive reducers. Finally, create a Java caller that returns nullable data without annotations and demonstrate how your Kotlin boundary normalizes it.

## Further reading

- [Kotlin generics](https://kotlinlang.org/docs/generics.html)
- [Kotlin null safety](https://kotlinlang.org/docs/null-safety.html)
- [Kotlin sealed classes](https://kotlinlang.org/docs/sealed-classes.html)

## Interview questions

- Explain declaration-site versus use-site variance.
- Why is MutableList invariant?
- What is a platform type and how do you contain risk at Java boundaries?
- What does type erasure mean for runtime checks?
- When does a sealed hierarchy become a maintenance problem?
- How can variance reduce unsafe casts in an API?

## 10. Senior-level interview answers

### “Does Kotlin non-null mean a value can never be null at runtime?”
It is a compile-time contract within Kotlin's type system, not a security boundary. Java platform types, reflection, JNI, unsafe deserialization and incorrect external annotations can violate assumptions. I validate and normalize data at those boundaries, then keep the internal domain model non-null where absence is not meaningful.

### “Explain variance using a real API.”
A producer can safely be covariant because callers only receive T; a consumer can safely be contravariant because callers only pass T. A source of Dogs can be used as a source of Animals, while a handler that accepts any Animal can handle Dogs. A mutable collection is invariant because it both reads and writes. I use declaration-site variance when it is true for the whole abstraction, and use-site projections when only one call needs a restricted view.

### “What does reified actually give you?”
It gives inline code access to the substituted type for supported operations such as type checks and class references. On the JVM it does not reconstruct erased nested generic arguments, so List<String> cannot be fully validated with a single is check. I use serializers, explicit type tokens or element validation when the schema matters.

### “Would you expose a sealed interface from a library?”
Only if the set of direct implementations is intentionally closed and the compatibility consequences are acceptable. Adding a new subtype can affect exhaustive when expressions in consumers. For an extension point, I prefer an open interface or a documented fallback strategy.

### “Why use Nothing in a result type?”
Nothing has no values and is a subtype of every Kotlin type. A failure branch with no success payload can therefore implement a covariant Result<T> as Result<Nothing>, which can be used as Result<T>. It does not mean Unit: Unit represents normal completion with one value, while Nothing represents no normal return.
