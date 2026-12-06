# Kotlin Functions, Lambdas, Dispatch & API Design

This chapter goes beyond syntax. It explains how Kotlin decides which function runs, how lambdas are represented, and how these choices affect Android APIs and library design.

## 1. Function types are values

A function type describes inputs and output. `(A, B) -> R` means a function that accepts A and B and returns R. A nullable function type is written `(() -> Unit)?`; this is different from a function that returns a nullable value, `() -> Unit?`.

```kotlin
typealias UserLoader = suspend (UserId) -> User

class ProfilePresenter(
    private val loadUser: UserLoader,
    private val report: (Throwable) -> Unit
)
```

A function reference such as `::loadUser` can be passed where a compatible function type is expected. A lambda can capture local variables; a function reference generally refers to an existing callable. Do not assume they have identical allocation or adaptation costs in every compiler version.

**Android use:** callbacks, reducers, event handlers, validation rules, retry policies, and test seams. Prefer a named interface when the contract has several operations, lifecycle, identity, or a meaningful Java-facing API. Prefer a function type for one small behavior.

## 2. Lambda syntax and receiver lambdas

A normal lambda has parameters and a body. A receiver lambda behaves as if the receiver were the implicit `this` inside the block.

```kotlin
val normal: Request.() -> Unit = {
    timeoutMs = 2_000
    headers["X-App"] = "android"
}

fun request(block: Request.() -> Unit): Request =
    Request().apply(block)
```

Receiver lambdas are the basis of builders and DSLs. They do not create a new object or automatically validate the configuration. The API author must decide which operations are legal and how invalid combinations are rejected.

Nested receivers can make implicit `this` confusing. Use labels or explicit receiver names when there is more than one plausible target:

```kotlin
outer@ forEach { group ->
    group.items.forEach inner@ { item ->
        if (item.isInvalid) return@inner
        // group is still available by its name
    }
}
```

## 3. Extension functions: static selection, not virtual dispatch

An extension function is resolved using the declared type of the receiver at the call site. It does not add a member to the class and does not override a member function.

```kotlin
open class Shape
class Circle : Shape()

fun Shape.label() = "shape"
fun Circle.label() = "circle"

val shape: Shape = Circle()
println(shape.label()) // shape
```

Member functions take precedence over extensions with the same applicable signature. A member extension has two receivers: the dispatch receiver (the class that owns the extension) and the extension receiver. The dispatch receiver can be virtual; the extension receiver selection remains static.

**Interview trap:** saying that extension functions use runtime polymorphism is incorrect. Use extensions for discoverable convenience APIs, not to pretend you can add state or override behavior on a third-party type.

## 4. Overload resolution and default arguments

Overloads are selected at compile time using the static types and available candidates. Return type alone cannot distinguish overloads. Named arguments improve readability but are not generally available when calling Java methods.

Default arguments are a Kotlin source-language feature. On the JVM, the compiler normally emits a method plus a synthetic helper that carries a bit mask indicating which defaults should be used. Java callers do not get Kotlin's named/default-argument syntax. `@JvmOverloads` can generate overloads for trailing default parameters, but it expands the public API.

```kotlin
fun connect(host: String, port: Int = 443, secure: Boolean = true) { }

@JvmOverloads
fun createClient(name: String, retries: Int = 2) { }
```

When designing a library, test overloads from Java as well as Kotlin. Be careful adding overloads that make existing calls ambiguous.

## 5. Inline functions and control-flow semantics

Inlining copies eligible function/lambda code into the call site. It can remove some function-object and virtual-call overhead, enables reified parameters, and permits non-local returns from eligible lambdas. It can also increase code size and make public API evolution harder.

```kotlin
inline fun <T> measure(block: () -> T): T {
    val start = System.nanoTime()
    return try {
        block()
    } finally {
        println(System.nanoTime() - start)
    }
}
```

- `noinline`: this parameter remains a normal function value and can be stored or passed elsewhere.
- `crossinline`: the lambda may be invoked from another execution context, so a non-local return is prohibited.
- `reified`: the compiler substitutes the type argument at an inline call site for supported type operations.
- `@PublishedApi internal`: allows public inline code to call an internal declaration; that declaration becomes part of the effective compatibility surface.

A non-local return exits the caller, not merely the lambda. That can be surprising in a helper that appears to be a normal callback. Add `crossinline` when the implementation cannot safely support that control flow.

**Do not inline by habit.** Measure hot paths, inspect generated bytecode, and consider code size. Public inline bodies are copied into consumers; updating the library does not rewrite already compiled consumer bytecode.

## 6. Contracts: compiler promises, not runtime checks

Contracts can tell the compiler about behavior such as a lambda being called exactly once or a condition implying a value is non-null. They do not insert runtime validation. A false contract can make smart-cast reasoning unsound.

```kotlin
@OptIn(ExperimentalContracts::class)
inline fun requireNotNullValue(value: Any?) {
    contract {
        returns() implies (value != null)
    }
    require(value != null)
}
```

Use contracts only when the implementation really guarantees the declared behavior. Treat contract syntax and stability as compiler-version-sensitive; check the Kotlin version used by the project.

## 7. Callable references and adaptation

Callable references can target top-level functions, members, constructors, and properties. Bound references retain their receiver:

```kotlin
val formatter = userFormatter::format
val factory: (String) -> User = ::User
```

A bound reference can keep an object alive as long as the reference is retained. In Android, avoid storing callbacks or bound references that capture an Activity, Fragment, View, or large screen graph in a longer-lived singleton or repository.

## 8. Practical API design decisions

| Need | Usually choose | Reason |
|---|---|---|
| One small callback | Function type | Small and easy to pass/fake |
| Several related operations | Interface | Named contract and multiple methods |
| Configure a new object | Receiver lambda / builder | Reads naturally as configuration |
| Add convenience to an existing type | Extension | No inheritance required; static resolution |
| Runtime behavior varies by implementation | Interface/member override | Real polymorphic dispatch |
| Generic type operation | Inline + reified, if justified | Type is available at call site |

## 9. Debugging and performance exercise

Create two versions of a list transformation: one using a capturing lambda and one using a named function. Compile both with the Kotlin/JVM compiler used by your project. Inspect the output with `javap -c -p`. Then benchmark realistic list sizes with a proper benchmark harness; do not use a single wall-clock loop as proof.

Questions to answer:
1. Which generated classes or invokedynamic sites appear for your compiler version?
2. Does the lambda capture a receiver or local variable?
3. Does inlining increase the caller's bytecode?
4. Is the operation hot enough for the difference to matter?
5. Does the simpler source remain easier to maintain?

## 10. Senior interview prompts

- Why is an extension function not a replacement for a virtual member?
- What is the difference between `() -> Unit` and `() -> Unit?`?
- When would you use a function type instead of an interface?
- Explain non-local return, `crossinline`, and `noinline`.
- Why can changing a public inline function require consumers to recompile?
- How can a bound callable reference cause an Android memory leak?
- What problem does a DSL solve, and how do you stop receiver confusion?

A strong senior answer explains the source-level behavior, the generated/runtime consequence, and the API trade-off. It does not claim a performance win without measurement.

## References
- [Kotlin higher-order functions and lambdas](https://kotlinlang.org/docs/lambdas.html)
- [Kotlin inline functions](https://kotlinlang.org/docs/inline-functions.html)
- [Kotlin extensions](https://kotlinlang.org/docs/extensions.html)
- [Kotlin type-safe builders](https://kotlinlang.org/docs/type-safe-builders.html)
