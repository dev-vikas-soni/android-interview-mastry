# Inline Functions, Value Classes & JVM Interop

## 1. Inline functions

Inlining substitutes function body and eligible lambda code at call sites. It can reduce lambda allocation/dispatch overhead in some patterns and enables reified type parameters and non-local returns from inline lambdas. It also increases generated code size and should not be applied mechanically.

- noinline keeps a lambda as a regular value.
- crossinline prevents non-local returns when the lambda may execute in another context.
- Use inline when the API benefits from these semantics or measurement supports it.

## 2. Value classes

Value classes model a value with a distinct type while often allowing representation without a wrapper in eligible contexts. Boxing can still occur depending on generic use, nullable representation, interfaces, and ABI boundaries.

~~~kotlin
@JvmInline
value class UserId(val value: String)

fun loadUser(id: UserId) { /* domain-specific API */ }
~~~

They improve type safety but do not guarantee zero allocation in every call path. Inspect bytecode/benchmarks when performance matters and understand Java interop naming/mangling behavior.

## 3. JVM interoperability

Understand:
- Nullability annotations and platform types.
- Checked exception expectations (Kotlin does not enforce Java checked exceptions).
- Static exposure via companion/object and @JvmStatic.
- Field/property exposure and @JvmField.
- Overloads and @JvmOverloads.
- Signature clashes and @JvmName.
- Default arguments and generated synthetic methods.

## 4. ABI and API design

A Kotlin source-level change may affect generated JVM signatures. Public libraries should validate binary compatibility and test from Java consumers when Java interoperability is part of the contract.

## Interview questions

- When would you use inline, and what are the trade-offs?
- Why might a value class allocate despite being a value class?
- How do Kotlin default arguments appear to Java callers?
- What are platform types and why are they dangerous?
- How do you maintain binary compatibility for a Kotlin library?
