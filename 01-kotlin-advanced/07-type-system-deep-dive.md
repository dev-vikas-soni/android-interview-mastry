# Kotlin Type System — Deep Dive

This chapter focuses on the questions that separate memorized syntax from real type-system understanding. The examples use Kotlin/JVM where runtime details are platform-specific.

## 1. Any, Unit, Nothing and nullable types

- `Any` is the root of Kotlin's non-null type hierarchy. It is not the same as Java's nullable `Object`.
- `Any?` includes null.
- `Unit` means there is no useful result value. It has one value, `Unit`, and is not the same as Java's `void` in every interop detail.
- `Nothing` has no values. It is the return type of code that never completes normally, such as a function that always throws.

```kotlin
fun fail(message: String): Nothing =
    throw IllegalStateException(message)

fun requireUser(id: String?): String =
    id ?: fail("Missing user id")
```

Because `Nothing` is a subtype of every Kotlin type, it fits branches that do not return. It is also used for expressions such as `throw`. `Nothing?` has only one possible value: null.

**Interview trap:** `Unit` is not a synonym for `Nothing`. A function returning Unit completes normally; a function returning Nothing does not.

## 2. Smart casts and stability

After a type/null check, Kotlin may smart-cast a value when it can prove the value will not change between the check and its use.

```kotlin
fun render(value: Any) {
    if (value is String) {
        println(value.length)
    }
}
```

Smart casts are limited for mutable properties, custom getters, captured variables, and values that can be changed from another execution path. Copy an unstable value into a local `val` when that makes the proof clear:

```kotlin
if (model.current is Ready) {
    val ready = model.current
    // The local value is stable; inspect its actual declared type if needed.
}
```

Do not fight the compiler with repeated `!!`. First understand why the compiler cannot prove stability. The limitation often points to a real concurrency or ownership issue.

## 3. Declaration-site and use-site variance

Covariance (`out T`) means a generic type produces T values. Contravariance (`in T`) means it consumes T values. Invariance means neither substitution is safe.

```kotlin
interface Source<out T> { fun read(): T }
interface Sink<in T> { fun write(value: T) }

open class Animal
class Dog : Animal()

val dogs: Source<Dog> = TODO()
val animals: Source<Animal> = dogs // safe: producer covariance

val animalSink: Sink<Animal> = TODO()
val dogSink: Sink<Dog> = animalSink // safe: consumer contravariance
```

A mutable list is invariant because it both reads and writes T. If a `MutableList<Dog>` could be treated as `MutableList<Animal>`, a caller could insert a Cat and break the original owner's assumptions.

Use-site projections restrict one particular view:

```kotlin
fun copyFrom(source: Array<out Animal>, destination: Array<in Animal>) {
    for (index in source.indices) destination[index] = source[index]
}
```

The source can be read as Animals but not safely written through. The destination can accept Animals, but reading a precise subtype is not safe.

## 4. Star projections are safe unknowns

`Foo<*>` means the type argument is unknown, not simply `Foo<Any?>`. The operations available depend on the declaration's variance and bounds. For an invariant `Foo<T>`, the compiler permits safe reads as the upper bound and restricts writes because the actual T is unknown.

Use star projections when the implementation does not need to know the exact type argument. If it does need runtime type information, pass a serializer, class token, or explicit schema rather than pretending erasure has not happened.

## 5. Bounds and constraints

A generic upper bound says what operations are available:

```kotlin
fun <T : Comparable<T>> maxOfTwo(first: T, second: T): T =
    if (first >= second) first else second

fun <T> ensureDistinct(values: Collection<T>)
    where T : CharSequence,
          T : Comparable<T> {
    // Both constraints are part of the contract.
}
```

Do not add bounds merely to make a signature look advanced. Each constraint narrows the callers that can use the API. Prefer the weakest constraint that expresses the algorithm's actual needs.

## 6. Type erasure, reified types and unchecked casts

On the JVM, generic arguments are mostly erased. A runtime check can usually tell that a value is a List, but not prove that every element is a String.

```kotlin
inline fun <reified T> Any?.isA(): Boolean = this is T

val value: Any = listOf(1, 2, 3)
println(value is List<*>) // true
// A reliable runtime check for List<String> is not available from erasure alone.
```

Reified type parameters let inline code use the substituted type for supported checks and class references. They do not restore arbitrary nested generic information. A serializer or element-by-element validation is needed for structured data.

Unchecked casts should be isolated at a boundary and followed by validation. Do not scatter `as T` across application code.

## 7. Intersection, union-like reasoning and sealed types

Kotlin does not expose general union types in the same way some languages do. A sealed hierarchy is a practical way to model a closed set of alternatives. A value can be narrowed through `when`, `is`, and null checks.

```kotlin
sealed interface ApiResult<out T> {
    data class Success<T>(val value: T) : ApiResult<T>
    data class HttpFailure(val code: Int) : ApiResult<Nothing>
    data object Offline : ApiResult<Nothing>
}
```

Covariance allows failure cases parameterized with Nothing to be used as an ApiResult of any T. This is a useful pattern for result types with no payload in failure branches.

## 8. Platform types and trust boundaries

Java APIs without nullability metadata can appear as flexible platform types. Kotlin allows more operations because it cannot know whether the Java value is nullable. The risk is deferred to runtime.

At an Android boundary:
1. Inspect Java annotations and library contracts.
2. Validate external values once.
3. Convert to a domain type with explicit invariants.
4. Keep platform types out of core business logic.
5. Test null and malformed values from Java/deserialization/reflection paths.

A Kotlin non-null declaration is not a security or data-validation boundary.

## 9. Type inference and API readability

The compiler infers types from expressions and expected types. Inference can become difficult with nested lambdas, generic builders, overloaded methods, and recursive declarations. An explicit type annotation is useful when it improves the public contract or makes an error understandable.

For library APIs, optimize for the caller's ability to understand the type, not for the fewest characters in the declaration.

## 10. Type-system debugging checklist

When a generic call fails:
1. Write down the static type of each expression.
2. Identify producer and consumer positions.
3. Check declaration-site variance and use-site projections.
4. Check bounds and nullability.
5. Check whether the compiler sees a stable value for smart casts.
6. Separate compile-time type information from erased runtime information.
7. Reduce the problem to a small reproducer before adding casts.

## 11. Exercises

- Implement a covariant event source and contravariant event listener.
- Write a function that copies from `Array<out T>` into `Array<in T>`.
- Demonstrate why a mutable collection cannot be widened safely.
- Implement a sealed result type using `Nothing` for payload-free failures.
- Create a Java method with missing nullability annotations and normalize its result at the Kotlin boundary.
- Show a runtime check that succeeds for `List<*>` but cannot prove the element type.

## Senior interview questions

1. Why is Nothing useful beyond throwing exceptions?
2. How does Unit differ from Nothing?
3. Why can a smart cast fail on a property but succeed on a local val?
4. Explain variance using a producer and a consumer.
5. Why are arrays and mutable collections invariant?
6. What exactly does a star projection permit?
7. What does reified solve, and what does it not solve?
8. How do you keep platform types from contaminating domain models?

## References
- [Kotlin type system](https://kotlinlang.org/spec/type-system.html)
- [Kotlin generics](https://kotlinlang.org/docs/generics.html)
- [Kotlin null safety](https://kotlinlang.org/docs/null-safety.html)
