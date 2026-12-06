# Senior Kotlin Interview Drills — Output, Debugging & Design

Knowing definitions is not enough. Senior interviews test whether you can reason about code you have not written, find hidden assumptions, and explain trade-offs clearly.

## 1. Output prediction: scope functions

```kotlin
data class Box(var value: Int)

val box = Box(1)
val result = box.apply { value = 2 }.also { it.value = 3 }.let { it.value * 10 }

println(box.value)
println(result)
```

**Answer:** prints 3 and 30.

**Reasoning:** `apply` returns the original Box after changing it to 2. `also` receives that same Box and changes it to 3, then returns it. `let` returns the integer expression 30. The final value of box is 3.

## 2. Output prediction: data-class shallow copy

```kotlin
data class Cart(val items: MutableList<String>)
val first = Cart(mutableListOf("book"))
val second = first.copy()
second.items += "pen"
println(first.items)
```

**Answer:** `[book, pen]`.

**Reasoning:** copy creates a new Cart but reuses the same list reference. It is a shallow copy. Prefer immutable nested state or defensive copies when independent ownership is required.

## 3. Output prediction: extension dispatch

```kotlin
open class Animal
class Dog : Animal()
fun Animal.sound() = "animal"
fun Dog.sound() = "dog"
val pet: Animal = Dog()
println(pet.sound())
```

**Answer:** `animal`.

**Reasoning:** extension resolution uses the declared receiver type at the call site. It is not virtual dispatch. A member function with the same applicable signature would take precedence over an extension.

## 4. Output prediction: Nothing and Elvis

```kotlin
fun missing(): Nothing = error("missing")
fun name(value: String?): String = value ?: missing()
```

If value is non-null, it is returned. If it is null, `missing()` throws and the function does not return normally. Nothing fits the expression because it has no normal result value.

## 5. Diagnose a Fragment leak

A Fragment stores a binding in a non-null lazy property. The user navigates away, the Fragment remains on the back stack, and the old View tree is retained.

**Diagnosis:** the Fragment can outlive its view. The lazy property caches the first binding and does not clear it in `onDestroyView`. Replace it with nullable backing storage, expose a checked getter, and set it to null in `onDestroyView`. Also clear adapters/listeners that retain the View tree when appropriate.

**Follow-up:** a ViewModel should not hold an Activity, Fragment, View, or binding. Its lifetime is intentionally longer than a screen's view.

## 6. Diagnose a Java null crash

A Kotlin property is declared non-null, but a Java dependency returns null. The value later crashes far from the call site.

**Investigation:** inspect the Java method's annotations and actual behavior. Platform types may allow the uncertain value through. Validate and normalize immediately at the boundary, add nullability annotations to the Java API if you own it, and test the Java-to-Kotlin call path.

## 7. Diagnose a release-only reflection failure

A serializer or DI framework looks up a class/member by name. Debug works; minified release fails.

**Investigation sequence:**
1. Reproduce with minification enabled.
2. Inspect the exception and the R8 mapping.
3. Check annotation retention and reflective lookup names.
4. Check whether the class/member was removed or renamed.
5. Add narrow keep rules or replace dynamic lookup with generated/explicit registration.
6. Add a minified release smoke test.

Do not solve every reflection failure with a broad keep-all rule.

## 8. API design exercise: callbacks or interfaces?

You are designing a retry policy for a networking SDK. It needs to decide whether to retry, calculate a delay, and observe the final outcome.

A single function type is probably too small because the policy has multiple related operations and may need state/configuration. Define a named interface with clear threading and error contracts. If it is a one-off predicate such as `(RetryContext) -> Boolean`, a function type is appropriate.

## 9. API compatibility exercise

A library has this public function:

```kotlin
inline fun <reified T> decode(bytes: ByteArray): T = ...
```

The implementation changes in version 2, but an app updates the runtime dependency without recompiling all consumers.

**Answer:** the old inline body may already be copied into consumer bytecode. The new library implementation may not replace it. Inline APIs are part of the consumer compilation contract; publish guidance that requires recompilation where behavior changed, or avoid exposing volatile implementation through public inline code.

## 10. Type-system exercise

Why can `Source<Dog>` be used as `Source<Animal>`, but `MutableList<Dog>` cannot be used as `MutableList<Animal>`?

A source only produces values, so every Dog is safe to read as an Animal. A mutable list also accepts values. If widened, a caller could insert a Cat into the original list of Dogs. Covariance is safe for producers; a mutable producer/consumer is invariant.

## 11. Senior-level discussion prompts

For each prompt, answer in four steps: explain the behavior, show a minimal example, describe runtime/build implications, and connect it to a design decision.

1. A team wants to mark every helper inline. What would you review?
2. A public SDK exposes many value classes. What Java and ABI risks exist?
3. A compiler upgrade increases build time. How do you isolate the cause?
4. A generic API requires repeated unchecked casts. What type-model change might remove them?
5. A KSP migration breaks one generated source set. What would you inspect?
6. A Kotlin read-only List is shared between threads. Is it immutable or thread-safe?
7. A property delegate performs disk I/O in its getter. What problems can this create?
8. A base class calls an open method in init. Why is that unsafe?
9. A function extension and member have the same name. Which one wins?
10. How would you test binary compatibility for an SDK used by old host apps?

## 12. Answer quality rubric

| Level | What the answer sounds like |
|---|---|
| Weak | Recites a definition and stops |
| Developing | Gives a correct example but misses limitations |
| Strong | Explains semantics, edge cases, and a practical use |
| Senior | Connects compiler/runtime behavior to API design, compatibility, performance, and tests |
| Staff | Also explains migration risk, team-wide conventions, observability, and how to validate the decision |

## 13. Practice routine

- Pick five questions.
- Answer each aloud in 60–90 seconds.
- Ask a follow-up that challenges your first answer.
- Write a tiny reproducer for any uncertain behavior.
- Verify compiler/JVM details with documentation or bytecode.
- Record one concise answer and one deeper follow-up answer.
- Revisit weak answers after two days.

The goal is not to memorize every compiler implementation detail. The goal is to know what is guaranteed by the language, what is specific to the JVM/toolchain, and how to verify behavior before making a production decision.

## Staff-level answer framework

For each drill, make the answer operational:
1. State the invariant the API must preserve.
2. Explain the language/runtime guarantee that supports it.
3. Identify where that guarantee stops (Java boundary, concurrency, compiler version, process lifetime).
4. Show a minimal implementation or counterexample.
5. Describe the test that would catch a regression.
6. State the trade-off and what evidence would change the decision.

Avoid saying “Kotlin is safe” without naming the boundary. Null safety, immutability, structured concurrency and type variance are powerful constraints, but they do not replace validation, synchronization, ownership or compatibility testing.
