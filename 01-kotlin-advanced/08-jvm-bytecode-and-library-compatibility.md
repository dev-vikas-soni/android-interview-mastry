# Kotlin/JVM Bytecode, Interoperability & Library Compatibility

Kotlin source code is not the runtime contract. On Android/JVM, the compiler produces class files and the Android toolchain later transforms them into DEX. Senior engineers must understand the generated surface when debugging Java interop, reflection, shrinking, and library upgrades.

## 1. From Kotlin source to JVM class files

The Kotlin/JVM compiler translates Kotlin source into JVM bytecode plus metadata. The Android build then runs additional tools such as D8 and R8 to produce optimized DEX for the app. These are separate stages:

1. Kotlin compiler: source to JVM class files.
2. Java compiler: Java source to JVM class files.
3. D8: class files to DEX, including desugaring where configured.
4. R8: shrinking, optimization, and obfuscation for release builds.

A problem can therefore belong to the Kotlin compiler, bytecode shape, D8/R8, runtime verifier, or reflection configuration. Capture the exact toolchain versions before diagnosing it.

## 2. Primitive and boxed representations

Kotlin's `Int`, `Long`, and `Boolean` can compile to JVM primitives in suitable contexts. Nullable values and generic type arguments commonly require boxed objects.

```kotlin
fun total(values: IntArray): Long = values.sumOf { it.toLong() }

fun boxed(values: List<Int>): Int = values.sum()
```

`IntArray` maps to a primitive int array; `Array<Int>` and `List<Int>` use boxed references. This can matter in large numeric loops, but API clarity and measured profiles should guide optimization.

## 3. Function signatures, bridges and erasure

The JVM identifies methods by owner, name, and descriptor. Generic arguments are erased from many descriptors. The compiler may generate bridge methods to preserve overriding behavior across erased generic signatures or covariant returns.

When a Java caller sees an unexpected method or a reflection lookup fails, inspect the generated class rather than guessing from Kotlin syntax.

Useful commands:

```bash
javap -classpath build/classes/kotlin/main -p -s com.example.Repository
javap -classpath app/build/tmp/kotlin-classes/debug -c -p com.example.SomeClass
```

The exact output path depends on the Gradle plugin and build variant. Use Gradle task output or locate the class file rather than relying on a hard-coded path.

## 4. Default arguments and overloads

Kotlin default arguments are represented using compiler-generated helper methods on the JVM. Java callers do not use Kotlin's default-argument syntax. `@JvmOverloads` generates Java overloads for trailing defaulted parameters.

Adding defaults may be source-compatible for Kotlin callers but does not automatically create every overload a Java client expects. Adding overloads can also introduce ambiguous calls. Compile a Java fixture as part of a public library's compatibility tests.

## 5. Properties, fields and static access

Kotlin properties normally compile to accessor methods. `@JvmField` can expose a field in supported declarations. `@JvmStatic` generates a static bridge for selected members in objects/companions. `const val` is a compile-time constant and can be inlined into clients.

Changing a property to a different JVM shape can break Java consumers or reflection-based frameworks even if Kotlin source appears unchanged.

## 6. Value classes and mangled names

A value class wraps one underlying value at the language level. The compiler can use the underlying representation in eligible contexts and box it where required. JVM method names may be mangled to avoid signature collisions. Java-facing libraries should provide a deliberate facade when the generated method names are awkward.

Do not promise zero allocation. Verify nullable, generic, interface, reflection, and interop call paths with bytecode and allocation profiling.

## 7. Exceptions and Java/Objective-C consumers

Kotlin does not enforce checked exceptions. Java callers can still receive runtime exceptions. `@Throws` adds declared exception information for Java and Objective-C interop where applicable; it does not make Kotlin callers handle the exception.

For SDKs, define stable failure contracts. Avoid making consumers depend on incidental implementation exceptions.

## 8. Source, binary and behavioral compatibility

- **Source compatibility:** existing consumer source still compiles after the library change.
- **Binary compatibility:** already compiled consumers still link and run against the new library.
- **Behavioral compatibility:** the same calls retain expected behavior.
- **Serialization compatibility:** persisted or transmitted representations remain readable.

These are different promises. A change can preserve source compatibility while breaking a precompiled app. A public inline body is copied into consumer bytecode, so consumers may need recompilation to pick up its new implementation. A public const value may also be copied into callers.

Potentially breaking changes include:
- Removing or changing a public method descriptor.
- Changing a property accessor or field shape.
- Changing generic bounds or nullability contracts.
- Removing a bridge method through hierarchy changes.
- Changing inline function behavior.
- Renaming classes/members used by reflection or serialization.
- Changing enum/sealed API assumptions in downstream code.

## 9. Reflection, R8 and keep rules

Reflection depends on runtime-visible classes, methods, fields, and annotations. R8 can rename or remove code it cannot see is used dynamically. Prefer generated adapters or explicit registration when possible. If reflection is required, add the narrowest correct keep rules and test a minified release build.

Do not add broad keep-all rules as the first response: they reduce optimization and can hide an incomplete integration contract.

## 10. Compatibility test strategy for an SDK

For a library consumed by Android apps:
1. Publish an API dump or binary compatibility baseline.
2. Compile Kotlin and Java consumer fixtures.
3. Keep a fixture that uses default arguments, properties, value classes, and annotations.
4. Test minified release integration if reflection or generated code is involved.
5. Run serialization compatibility tests for persisted/network models.
6. Document the minimum Kotlin, AGP, Gradle, and Android versions.
7. Treat changes to public inline functions and constants as special cases.

## 11. Interview scenarios

**A Kotlin library update compiles in the library but crashes in an older host app.** Ask whether the host was recompiled, inspect the changed JVM descriptor, check inline/const usage, inspect R8 mappings, and reproduce with the previous binary consumer.

**Reflection works in debug but fails in release.** Compare minified and non-minified builds, inspect mapping files, verify annotation retention, and add narrow keep rules or replace reflection with generated code.

**A Java team cannot call a Kotlin API naturally.** Inspect `javap`, add a Java-friendly facade, consider `@JvmStatic`, `@JvmOverloads`, `@JvmName`, and explicit nullability annotations, then compile a Java fixture.

## References
- [Calling Kotlin from Java](https://kotlinlang.org/docs/java-to-kotlin-interop.html)
- [Kotlin/JVM compiler options](https://kotlinlang.org/docs/compiler-reference.html)
- [Android app optimization and R8](https://developer.android.com/topic/performance/app-optimization/enable-app-optimization)
- [D8 and R8](https://developer.android.com/tools)
