# Kotlin/Native & iOS Integration

## 1. Compilation and runtime mental model

Kotlin/Native compiles Kotlin code to native binaries for supported targets. The compiler, runtime, memory management, and Objective-C/Swift interop are distinct concerns. Do not describe Kotlin/Native as Kotlin running on the JVM; there is no JVM on iOS.

## 2. Memory management

Modern Kotlin/Native uses a tracing garbage collector and shared heap model; older descriptions of mandatory freezing and the legacy memory manager are obsolete for current Kotlin versions. Be precise about Kotlin version when discussing memory behavior, GC pauses, object lifetime, and interop.

Practical guidance:
- Avoid retaining large object graphs from long-lived native references.
- Be deliberate about callbacks and lifecycle ownership.
- Profile allocations and GC behavior on actual devices.
- Do not assume ARC and Kotlin GC have identical ownership semantics.
- Keep concurrency and thread-safety contracts explicit at interop boundaries.

## 3. Objective-C and Swift interop

Kotlin declarations exported to Objective-C/Swift have naming and type-mapping constraints. The exported API is not identical to idiomatic Swift source. Review generated headers/framework interfaces and design a deliberate facade rather than exposing the entire internal module.

Consider nullability mapping, generic type export limitations and boxing, Kotlin exceptions and NSError/Swift error handling, suspend interop, collections and value types, API naming, overloads, binary compatibility, and main-thread expectations for UI-facing callbacks.

## 4. iOS consumption workflow

~~~mermaid
flowchart TD
    A[Shared KMP module] --> B[Compile Apple target]
    B --> C[Framework or XCFramework artifact]
    C --> D[Xcode project integration]
    D --> E[Swift facade / app layer]
    E --> F[Native UI and platform APIs]
    G[CI macOS runner] --> B
~~~

The packaging/integration route depends on Gradle plugin version, Xcode setup, and distribution model. Validate a clean Xcode consumer build, not only Gradle compilation.

## 5. Debugging cross-language failures

1. Capture Kotlin and native stack traces plus symbolication artifacts.
2. Record target architecture, Kotlin version, Xcode version, and framework build mode.
3. Reproduce in a minimal Swift caller.
4. Inspect generated headers and exception mapping.
5. Check callback retention/cancellation and object ownership.
6. Test debug and release artifacts; optimization can expose different issues.

## 6. Interview questions

- Why does Kotlin/Native not use the JVM?
- How do ARC and Kotlin GC interact conceptually?
- What changes when exposing suspend APIs to Swift?
- How would you design a stable Swift-facing SDK?
- How do you diagnose a crash crossing Swift and Kotlin frames?
- What belongs in a Swift facade rather than the shared module?

## References
- [Kotlin/Native overview](https://kotlinlang.org/docs/native-overview.html)
- [Objective-C and Swift interoperability](https://kotlinlang.org/docs/native-objc-interop.html)
- [Kotlin Multiplatform documentation](https://kotlinlang.org/docs/multiplatform.html)
