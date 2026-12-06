# Kotlin Properties, Delegation & Initialization

Properties are more than fields. A Kotlin property may be backed by a field, computed by accessors, delegated to another object, or mapped to JVM accessors. Understanding the difference matters for Android lifecycle code, API compatibility, and memory behavior.

## 1. Property versus field

A property is a language-level contract with a getter and optionally a setter. A backing field is storage used by the generated accessor. A property does not always have a backing field.

```kotlin
class Temperature(celsius: Double) {
    var celsius: Double = celsius
        set(value) {
            require(value >= -273.15)
            field = value
        }

    val fahrenheit: Double
        get() = celsius * 9.0 / 5.0 + 32.0
}
```

Inside an accessor, `field` refers to the backing field. Referring to the property name itself would call the accessor again and cause recursion. A computed property such as `fahrenheit` has no backing field.

## 2. Initialization order

For a class with a primary constructor, initialization follows the order in which property initializers and `init` blocks appear in the class body. Secondary constructors delegate to the primary constructor, directly or through another secondary constructor.

```kotlin
class Account(val rawId: String) {
    val normalizedId = rawId.trim()

    init {
        require(normalizedId.isNotEmpty())
    }

    val label = "account:$normalizedId"
}
```

Avoid calling open members from constructors or property initializers. A subclass may not have initialized its state when the base constructor invokes an overridden method. This can expose partially initialized objects.

Constructor work should be cheap and deterministic. Do not start network calls, access Views, or depend on Android lifecycle state during object construction.

## 3. lateinit versus lazy versus nullable

- `lateinit var`: a non-null reference property whose assignment is intentionally delayed. Reading it too early throws `UninitializedPropertyAccessException`.
- `by lazy`: a read-only property computed on first access and then cached. The default JVM mode is synchronized; other modes have different thread-safety guarantees.
- Nullable property: use when absence is a valid state, not merely because initialization is inconvenient.

```kotlin
class Controller {
    lateinit var adapter: FeedAdapter
    val parser by lazy(LazyThreadSafetyMode.NONE) { FeedParser() }
    var selectedId: String? = null
}
```

Use `LazyThreadSafetyMode.NONE` only when access is confined to one thread. For Android UI objects that are main-thread confined, document that assumption. A lazy value can retain the object graph captured by its initializer for the lifetime of the owner.

## 4. Delegated properties: protocol

A delegated property `val x by delegate` asks the delegate for the value through an operator function such as `getValue`; a mutable property can also use `setValue`. The delegate may be a library-provided object or your own class.

```kotlin
class LoggedValue<T>(private var stored: T) {
    operator fun getValue(thisRef: Any?, property: KProperty<*>): T {
        println("read ${property.name}")
        return stored
    }

    operator fun setValue(thisRef: Any?, property: KProperty<*>, value: T) {
        println("write ${property.name}")
        stored = value
    }
}

class Settings {
    var volume by LoggedValue(5)
}
```

The delegate receives the owning object (or null for some top-level cases) and property metadata. That makes delegates powerful, but reflection metadata and generic delegation can have costs. Do not create a delegate for a trivial assignment unless it provides a real reusable policy.

## 5. Standard delegates

### lazy

Computes once on first access and caches the result. Understand the thread-safety mode and the captured references.

### observable and vetoable

`Delegates.observable(initial)` calls a callback after a value changes. `Delegates.vetoable(initial)` asks a callback before accepting a new value. They are useful for small local policies, not a substitute for a robust state stream when many consumers need lifecycle-aware observation.

### map-backed properties

A property can read/write values from a map. This can help with simple dynamic records, but it weakens compile-time guarantees and makes key typos/runtime type mismatches possible.

## 6. Android view binding and lifecycle ownership

A Fragment instance can outlive its View. A binding that holds references to Views must be cleared when the view lifecycle ends.

```kotlin
class FeedFragment : Fragment(R.layout.feed) {
    private var _binding: FeedFragmentBinding? = null
    private val binding get() = checkNotNull(_binding)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _binding = FeedFragmentBinding.bind(view)
        binding.recyclerView.adapter = adapter
    }

    override fun onDestroyView() {
        binding.recyclerView.adapter = null
        _binding = null
        super.onDestroyView()
    }
}
```

Do not use `by lazy` for a View binding in a Fragment: the first View can be destroyed while the Fragment remains alive, leaving the lazy property pointing to the old View tree. The correct owner is the view lifecycle.

## 7. Interface delegation

Kotlin can forward an interface implementation to another object:

```kotlin
interface Analytics {
    fun track(name: String)
}

class AnalyticsDecorator(
    private val delegate: Analytics
) : Analytics by delegate {
    fun trackScreen(name: String) {
        delegate.track("screen:$name")
    }
}
```

This is composition with compiler-generated forwarding methods. It reduces boilerplate, but overrides and added methods still need careful thought. It does not automatically intercept calls made internally by the delegate.

## 8. JVM and Java interop

A Kotlin property normally appears as getter/setter methods to Java. `@JvmField` can expose a field in selected cases, while `@JvmStatic` affects static access for members in objects/companions. These annotations change the Java-facing API and should be driven by real consumers.

Changing a public property can be a binary compatibility change even if Kotlin call sites look similar. Check generated signatures and API dumps for libraries.

## 9. Failure modes to recognize

- Recursive custom getter/setter because the accessor references the property instead of `field`.
- `lateinit` read before assignment.
- Lazy initializer captures an Activity or View and is retained by a longer-lived object.
- Fragment binding remains set after `onDestroyView`.
- Base constructor calls an open method before subclass initialization.
- `LazyThreadSafetyMode.NONE` is accessed from multiple threads.
- Delegate performs expensive I/O unexpectedly during a property read.

## 10. Practice lab

1. Implement a validated property with a custom setter.
2. Add a lazy parser and test its initialization count.
3. Write a delegate that rejects blank identifiers.
4. Create a Fragment test that verifies binding is cleared after the view is destroyed.
5. Inspect Java-visible accessors for a Kotlin library property using `javap`.

## Senior interview questions

- What is the difference between a property and a backing field?
- In what order do property initializers and init blocks run?
- Why is calling an open function from a constructor dangerous?
- When would you use lateinit, lazy, or a nullable property?
- Why is a lazy View binding unsafe in a Fragment?
- How does a delegated property work at the language level?
- What does interface delegation generate, and what does it not do?

## References
- [Kotlin properties](https://kotlinlang.org/docs/properties.html)
- [Kotlin delegated properties](https://kotlinlang.org/docs/delegated-properties.html)
- [Kotlin delegation](https://kotlinlang.org/docs/delegation.html)
