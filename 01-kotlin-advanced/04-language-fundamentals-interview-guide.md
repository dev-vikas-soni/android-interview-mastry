# Kotlin Language Fundamentals — Senior Interview Questions

## In simple terms

Kotlin gives us safer ways to describe values, objects, and behaviour. In a senior interview, the important part is not remembering a keyword. It is explaining what the keyword guarantees, what it does not guarantee, and what happens when Kotlin code meets Java, Android, or the JVM.

This chapter expands the language-fundamentals question set into practical answers. It complements the deeper chapters on [types and generics](01-type-system-and-generics.md), [inline functions and value classes](02-inline-value-classes-and-jvm-interop.md), and [functions and compiler behaviour](03-functions-collections-and-compiler.md).

## 1. val vs var

- **val** means the variable cannot be assigned a different value after initialization.
- **var** means it can be assigned again.

A val does not make the object immutable.

~~~kotlin
val names = mutableListOf("Ada")
names.add("Grace")       // allowed: the list object changed
// names = mutableListOf() // not allowed: the reference cannot be replaced

var selectedUser = "user-1"
selectedUser = "user-2"  // allowed
~~~

**Interview answer:** "I use val by default because it prevents accidental reassignment. But val is not deep immutability. If it points to a mutable object, that object's contents can still change."

## 2. const val vs val

const val is known at compile time. It is limited to primitive types and String, and it must be declared at top level or inside an object/companion object.

~~~kotlin
const val PAGE_SIZE = 20
val createdAt = System.currentTimeMillis()
~~~

A const value is inlined into consuming code. This matters for libraries: changing a public const value does not update already compiled callers until they recompile. Use ordinary val when the value is computed at runtime or should be read through an accessor.

## 3. lateinit vs lazy

They both help when a value is not ready at object construction, but they solve different problems.

| | lateinit | by lazy |
|---|---|---|
| Property | var | val |
| Who supplies the value? | Another part of the code/framework | The property's lambda |
| When? | Assigned later | Computed on first read |
| Before initialization | Reading throws | First read runs the lambda |

~~~kotlin
class ProfileFragment : Fragment() {
    private lateinit var adapter: ProfileAdapter
    private val formatter by lazy { DateTimeFormatter.ISO_DATE }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        adapter = ProfileAdapter()
    }
}
~~~

Do not use lateinit to hide a value that can genuinely be absent. Use a nullable type for real absence. In a Fragment, view binding must follow the view lifecycle; a nullable binding cleared in onDestroyView is safer than lateinit because the Fragment can outlive its view.

## 4. == vs ===

- **==** checks whether two values are equal. Kotlin calls equals safely, including null handling.
- **===** checks whether both references point to the exact same object.

~~~kotlin
val first = String(charArrayOf('c', 'a', 't'))
val second = String(charArrayOf('c', 'a', 't'))

println(first == second)  // true: same text
println(first === second) // false: different String objects
~~~

**Interview answer:** "Kotlin's == is structural equality, similar to Java's equals. Kotlin's === is reference identity, similar to Java's == for objects."

When overriding equals, also implement hashCode consistently. If two objects are equal, they must have the same hash code or HashMap/HashSet lookups can fail.

## 5. Elvis operator and null safety

The Elvis operator supplies a fallback when the value on its left is null.

~~~kotlin
val displayName = user.name?.takeIf { it.isNotBlank() } ?: "Guest"
~~~

Prefer checking and converting nullable data at system boundaries: API responses, Java libraries, databases, reflection, and SDK callbacks. Avoid spreading nullable types through the whole app when a value can be validated once.

Use !! only when failure is truly impossible and the reason is clear. Otherwise it turns a known boundary problem into a crash at a less useful location.

## 6. Visibility: public, private, protected, internal

| Modifier | Meaning |
|---|---|
| public | Visible to callers everywhere; default in Kotlin |
| private | Visible only inside the declaring class, or file for a top-level declaration |
| protected | Visible in the declaring class and its subclasses |
| internal | Visible inside the same Kotlin module |

A module is usually a Gradle module/compilation unit, not the whole Android application. Use private first, then widen visibility only when another caller needs access.

For libraries, public is a promise to external consumers. Avoid exposing implementation types unless you intend to support them.

## 7. open, abstract, final and inheritance

Kotlin classes and methods are final by default. A class or method must be marked open before another class can inherit or override it. Abstract classes and abstract members are open by definition.

~~~kotlin
open class BaseRepository {
    open suspend fun refresh() = Unit
}

class UserRepository : BaseRepository() {
    override suspend fun refresh() {
        // implementation
    }
}
~~~

This prevents accidental inheritance. Making a public class open creates an extension point that you may need to support for years. Prefer interfaces and composition when callers only need a contract.

## 8. init block and constructor order

The primary constructor declares inputs. Property initializers and init blocks run in the order they appear in the class body. Secondary constructors eventually delegate to the primary constructor.

~~~kotlin
class Session(val userId: String) {
    val normalizedId = userId.trim()

    init {
        require(normalizedId.isNotEmpty()) { "userId is required" }
    }
}
~~~

Use init to validate invariants that must always be true. Do not put slow I/O or Android lifecycle work in constructors; object creation should be predictable and easy to test.

## 9. Companion object vs object declaration

An object declaration creates one singleton instance. A companion object is a singleton associated with a class and is often used for factories or constants.

~~~kotlin
class User private constructor(val id: String) {
    companion object {
        fun create(rawId: String): User {
            require(rawId.isNotBlank())
            return User(rawId.trim())
        }
    }
}

object AppBuildInfo {
    const val CHANNEL = "production"
}
~~~

A companion object is not exactly a Java static class. Java callers may need @JvmStatic or @JvmField for a more Java-like API. Kotlin object instances are process-local; they are not shared across separate app processes.

## 10. Data classes and copy()

A data class asks the compiler to generate useful value-based methods from properties in the primary constructor: equals, hashCode, toString, componentN, and copy.

~~~kotlin
data class User(val id: String, val name: String) {
    var lastSeen: Long = 0
}

val a = User("1", "Ada").apply { lastSeen = 10 }
val b = User("1", "Ada").apply { lastSeen = 99 }
println(a == b) // true: lastSeen is outside the primary constructor
~~~

The generated methods ignore properties declared only in the class body.

**copy() is shallow.** It creates a new outer object but reuses nested references.

~~~kotlin
data class Cart(val items: MutableList<String>)
val original = Cart(mutableListOf("book"))
val copied = original.copy()
copied.items.add("pen")
println(original.items) // [book, pen]
~~~

For UI state and domain models, prefer immutable nested values or make defensive copies at ownership boundaries.

## 11. Sealed class/interface vs enum

An enum is a fixed list of named constants where every value has the same shape. A sealed hierarchy is a fixed family of types where each case can carry different data.

~~~kotlin
enum class Theme { LIGHT, DARK, SYSTEM }

sealed interface LoadState {
    data object Loading : LoadState
    data class Success(val users: List<User>) : LoadState
    data class Failure(val cause: Throwable) : LoadState
}
~~~

Use sealed types when each case needs different information and you want the compiler to help check every case in a when expression. Use enums for simple fixed choices.

## 12. Value classes

A value class gives a primitive value a meaningful type.

~~~kotlin
@JvmInline
value class UserId(val value: String)

@JvmInline
value class OrderId(val value: String)

fun loadUser(id: UserId) { /* ... */ }
~~~

This prevents accidentally passing an OrderId where a UserId is expected. The compiler can often avoid a wrapper allocation, but not in every context. Nullable values, generics, interfaces, reflection, and Java interop can require boxing. Do not promise that value classes are always allocation-free.

## 13. String, StringBuilder and StringBuffer

String is immutable: changing it creates another String. StringBuilder is a mutable buffer. StringBuffer is similar but synchronizes its methods.

~~~kotlin
val names = users.joinToString(separator = ", ") { it.name }
~~~

Use joinToString for a simple collection conversion. Use buildString/StringBuilder for a more complex loop. StringBuffer is rarely needed in Android app code; sharing one mutable builder across threads is usually a design problem.

Do not claim every + allocates a new builder. The compiler optimizes simple concatenation expressions. Repeated concatenation inside a loop is the common case where an explicit builder helps.

## 14. String pool and immutability

The JVM can reuse String literals through its string pool. Two equal literals may refer to the same object, but code should compare String contents with ==, not rely on identity with ===.

Immutability makes sharing safe: one caller cannot change a String and surprise another caller holding the same instance.

## 15. Annotations and custom annotations

An annotation adds metadata to code. A compiler plugin, annotation processor, framework, or reflection code must read that metadata for it to have an effect.

~~~kotlin
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class Audited(val value: String)
~~~

Choose retention based on who needs the annotation:
- SOURCE: only source/compiler tooling needs it.
- BINARY: keep it in compiled output, but not necessarily available through runtime reflection.
- RUNTIME: code reads it at runtime.

Runtime reflection may need R8 keep rules. For Android libraries, code generation through KSP or compiler plugins is often safer and faster than broad reflection.

## 16. OOP: encapsulation, abstraction, inheritance and polymorphism

- **Encapsulation:** keep an object's state private and expose safe operations.
- **Abstraction:** show what a caller can do without exposing implementation details.
- **Inheritance:** build a subtype from a base class.
- **Polymorphism:** call the same contract and get different implementations.

~~~kotlin
interface UserSource {
    suspend fun load(id: UserId): User
}

class NetworkUserSource(private val api: UserApi) : UserSource {
    override suspend fun load(id: UserId) = api.load(id.value)
}

class CachedUserSource(private val cache: UserCache) : UserSource {
    override suspend fun load(id: UserId) = cache.get(id)
}
~~~

The app can depend on UserSource without knowing which implementation it received. That is abstraction and polymorphism. Prefer composition over deep inheritance trees.

## 17. Abstract class vs interface

An interface defines a contract and can provide default method bodies, but it cannot hold per-instance backing state or define a constructor. An abstract class can have constructor parameters, initialized state, and shared implementation. A class can implement several interfaces but extend only one class.

Use an interface for a role/capability. Use an abstract class when related implementations genuinely share state or a base implementation.

## 18. Overloading vs overriding

- **Overloading:** same function name, different parameter lists. The compiler chooses based on the call's types.
- **Overriding:** a subclass replaces an open/abstract parent method. Runtime dispatch chooses the implementation.

~~~kotlin
fun format(value: Int) = value.toString()
fun format(value: Instant) = value.toString()

open class Screen {
    open fun onRefresh() = Unit
}
class FeedScreen : Screen() {
    override fun onRefresh() { /* reload feed */ }
}
~~~

Return type alone cannot distinguish overloads. Kotlin's named and default arguments often remove the need for many overloads.

## 19. Generics, variance and type erasure

Generics let a function or class work with different types while keeping compile-time checks. Variance says when one generic type can safely be used in place of another.

- **out T:** produces T values; callers can read them.
- **in T:** consumes T values; callers can pass them in.
- **Invariant:** can both read and write T, so the type must match exactly.

On the JVM, generic type arguments are usually erased at runtime. Reified type parameters work only in inline functions and do not restore every nested generic type.

See [the dedicated generics chapter](01-type-system-and-generics.md) for the full examples and constraints.

## 20. Java primitives and Kotlin boxing

The JVM has primitive types such as int, long, boolean and double. Kotlin presents these as types such as Int and Boolean, and the compiler uses JVM primitives when it can.

Boxing wraps a primitive in an object. It may happen for nullable values, generic type arguments, and some Java/API boundaries.

~~~kotlin
val count: Int = 3       // can compile to primitive int
val maybeCount: Int? = 3 // boxed representation is needed
val counts: List<Int> = listOf(1, 2, 3) // generic collection stores objects
~~~

For large hot paths, primitive arrays such as IntArray can avoid boxing. Measure before changing a clear API for a theoretical saving.

## 21. Pass by value vs pass by reference

Java and Kotlin pass arguments by value. For an object, the value being copied is the reference.

~~~kotlin
data class Box(var value: Int)

fun change(box: Box) {
    box.value = 10             // changes the shared object
    // box = Box(20)            // only changes this local parameter
}

val box = Box(1)
change(box)
println(box.value) // 10
~~~

The function receives a copy of the reference. Both references point to the same object, so the object can be changed. Reassigning the local parameter does not reassign the caller's variable.

## 22. try, catch, finally and Kotlin exceptions

Kotlin exceptions are unchecked: the compiler does not force callers to catch or declare them. Use try/catch when the caller can recover or translate the error. Use finally or use{} for cleanup.

~~~kotlin
val text = try {
    file.readText()
} catch (error: IOException) {
    report(error)
    return
}
~~~

throw raises an exception. @Throws can declare exceptions for Java/Objective-C interoperability, but it does not make Kotlin enforce checked exceptions.

Do not catch Throwable for routine error handling. It includes serious VM errors that the app usually cannot recover from.

## 23. Reflection and code generation

Reflection inspects types and members at runtime. It is useful for frameworks, debugging tools, and dynamic systems, but it can be slower, less type-safe, and harder for R8 to analyze.

KSP and compiler plugins generate code at build time. Prefer generated adapters/serializers when the library supports them. Keep reflection at a boundary and add the required keep rules when runtime names matter.

## 24. Common interview traps

| Question | Weak answer | Better answer |
|---|---|---|
| Does val make an object immutable? | Yes | It prevents reassignment; the object may still be mutable |
| Is data class copy deep? | Yes | No, nested references are shared |
| Is == reference equality? | Yes | No, == uses equals; === checks identity |
| Is lazy the same as lateinit? | Yes | lazy computes and caches; lateinit is assigned later |
| Is internal package-private? | Yes | It is module visibility |
| Are Kotlin classes open by default? | Yes | No, they are final by default |
| Are value classes always allocation-free? | Yes | No, boxing can happen |
| Are generic arguments always available at runtime? | Yes | Usually erased on the JVM |
| Does Kotlin pass objects by reference? | Yes | It passes a copy of the object reference |
| Does Base64 protect a secret? | Yes | No, Base64 is encoding, not encryption |

## 25. How to answer a language question in a senior interview

Use this four-step answer:

1. Give the simple meaning.
2. Show a small example.
3. Explain the important limitation or runtime detail.
4. Connect it to an Android decision.

Example for data class copy:

"copy() creates another data-class instance with selected properties changed. It is a shallow copy, so nested objects are still shared. If the nested list is mutable, changing it through the copy also changes what the original sees. For UI state, I prefer immutable nested models so that state changes are explicit and predictable."

## Practice questions

1. Why can a val MutableList still change?
2. What happens if a data class property is declared outside its primary constructor?
3. Why can a Kotlin non-null property still receive null from Java or reflection?
4. When would you choose sealed interface over enum?
5. Why can a value class still allocate?
6. What changes when a public const val in a library changes?
7. How does a Kotlin default argument appear to a Java caller?
8. Why can reflection break in a minified release build?
9. What is the difference between an object declaration and an object expression?
10. Why is a mutable object dangerous as a key in a HashMap?

## References

- [Kotlin language documentation](https://kotlinlang.org/docs/home.html)
- [Kotlin classes and inheritance](https://kotlinlang.org/docs/inheritance.html)
- [Kotlin equality](https://kotlinlang.org/docs/equality.html)
- [Kotlin generics](https://kotlinlang.org/docs/generics.html)
- [Kotlin annotations](https://kotlinlang.org/docs/annotations.html)
- [Android R8 optimization](https://developer.android.com/topic/performance/app-optimization/enable-app-optimization)
- [Kotlin/JVM interoperability](https://kotlinlang.org/docs/java-to-kotlin-interop.html)
