# Kotlin Type System & Generics

## 1. Nullability

Kotlin's type system distinguishes nullable and non-nullable references. Platform types from Java interop weaken that guarantee because nullability may be unknown at compile time. Treat Java boundaries defensively and annotate Java APIs accurately.

## 2. Variance

- **out T:** producer; callers can safely read T.
- **in T:** consumer; callers can safely pass T.
- **Invariant T:** both input and output positions may be used.

~~~kotlin
interface Producer<out T> {
    fun next(): T
}

interface Consumer<in T> {
    fun accept(value: T)
}
~~~

Use-site projections can express variance for a particular parameter even when a type is invariant. Star projections mean the exact type argument is unknown; they do not mean Any? in every position.

## 3. Type erasure and reified parameters

On the JVM, generic type arguments are generally erased at runtime. Inline functions with reified type parameters allow selected type operations because the compiler substitutes the concrete type at call sites.

~~~kotlin
inline fun <reified T> Any?.isType(): Boolean = this is T
~~~

Reified does not make arbitrary nested generic type information fully available at runtime. For example, checking a value against List<String> still cannot reliably inspect the erased element type.

## 4. Sealed hierarchies

Sealed classes/interfaces constrain direct subclasses and enable exhaustive when expressions within the language's visibility/module rules. Use them for closed domain states such as loading/success/failure, not for extension points that must remain open.

## 5. Interview questions

- Explain declaration-site versus use-site variance.
- Why is MutableList invariant?
- What is a platform type and how do you contain risk at Java boundaries?
- What does type erasure mean for runtime checks?
- When does a sealed hierarchy become a maintenance problem?
- How can variance reduce unsafe casts in an API?
