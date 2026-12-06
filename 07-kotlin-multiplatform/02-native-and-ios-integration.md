# Kotlin/Native & iOS Integration

## In simple terms

Kotlin/Native turns shared Kotlin code into native code for platforms such as iOS. It does not run on the JVM on an iPhone. Swift calls the shared code through the framework or library that Kotlin exports. You must test both the Kotlin build and a real Swift app that imports and uses the result.


## 1. Compilation and runtime mental model

Kotlin/Native compiles Kotlin code to native binaries for supported targets. The compiler, runtime, memory management, and Objective-C/Swift interop are distinct concerns. Do not describe Kotlin/Native as Kotlin running on the JVM; there is no JVM on iOS.

Kotlin/Native compilation includes frontend analysis, platform-specific code generation, linking, and framework/library packaging. Native target builds depend on the Apple toolchain and target architecture. Debug and release configurations can differ in optimization, symbols, binary size, and diagnostic behavior. A successful Gradle compilation is not sufficient evidence that the final Xcode consumer can link and run the artifact.

## 2. Memory management

Modern Kotlin/Native uses a tracing garbage collector and shared heap model; older descriptions of mandatory freezing and the legacy memory manager are obsolete for current Kotlin versions. Be precise about Kotlin version when discussing memory behavior, GC pauses, object lifetime, and interop.

Practical guidance:
- Avoid retaining large object graphs from long-lived native references.
- Be deliberate about callbacks and lifecycle ownership.
- Profile allocations and GC behavior on actual devices.
- Do not assume ARC and Kotlin GC have identical ownership semantics.
- Keep concurrency and thread-safety contracts explicit at interop boundaries.

Swift/Objective-C objects are generally managed by ARC; Kotlin objects are managed by Kotlin/Native GC. Interop wrappers and references bridge these ownership systems. A Swift closure retained by Kotlin can keep a reference cycle alive if Kotlin stores the closure and the closure captures an owner that in turn retains the Kotlin object. Define explicit unregister/close APIs and tie callbacks to lifecycle. Do not assume releasing a Swift variable immediately collects the corresponding Kotlin object.

The current memory manager supports a shared heap and removes the old mandatory freezing model, but this does not mean all mutable state is automatically thread-safe. Data races remain a correctness issue. Use synchronization or actor/queue confinement at boundaries and document whether callbacks can arrive concurrently.

## 3. Objective-C and Swift interop

Kotlin declarations exported to Objective-C/Swift have naming and type-mapping constraints. The exported API is not identical to idiomatic Swift source. Review generated headers/framework interfaces and design a deliberate facade rather than exposing the entire internal module.

Consider nullability mapping, generic type export limitations and boxing, Kotlin exceptions and NSError/Swift error handling, suspend interop, collections and value types, API naming, overloads, binary compatibility, and main-thread expectations for UI-facing callbacks.

Swift-facing APIs should be designed for Swift callers, not merely exported mechanically. Use stable names, avoid leaking deeply nested Kotlin generics, provide clear error semantics, and document callback threading. Use @ObjCName or export annotations only when supported by the project's Kotlin version and with a compatibility plan. Inspect generated headers after API changes.

## 4. Suspend functions and asynchronous APIs

A Kotlin suspend function exported to Objective-C/Swift is bridged using completion-handler conventions in the generated interface; newer toolchains and interop approaches may offer additional Swift concurrency integration. Exact behavior depends on Kotlin version and export configuration. Do not promise that every Kotlin Flow becomes a native AsyncSequence automatically.

For Flow, provide an explicit Swift-friendly adapter or facade with clear subscription and cancellation ownership. The adapter must stop collection when the Swift task/token is cancelled or the consumer releases its subscription. Define how errors and completion are delivered and whether the stream is hot/cold. Test cancellation from Swift, not only from Kotlin tests.

## 5. iOS consumption workflow

```mermaid
flowchart TD
    A[Shared KMP module] --> B[Compile Apple target]
    B --> C[Framework or XCFramework artifact]
    C --> D[Xcode project integration]
    D --> E[Swift facade / app layer]
    E --> F[Native UI and platform APIs]
    G[CI macOS runner] --> B
```

The packaging/integration route depends on Gradle plugin version, Xcode setup, and distribution model. Validate a clean Xcode consumer build, not only Gradle compilation. Framework integration may use direct Gradle/Xcode integration, CocoaPods, or XCFramework distribution; choose one supported workflow and document how artifacts are generated, versioned, and embedded.

Check architectures and simulator/device slices, minimum deployment target, signing/embedding requirements, transitive native dependencies, and framework search paths. Ensure CI reproduces the consumer's clean build rather than relying on a developer's cached DerivedData.

## 6. API and binary compatibility

Treat the shared framework as a public SDK if multiple app teams consume it. Changes to exported declarations can affect Swift source compatibility, Objective-C headers, binary symbols, and generated names. Keep internal Kotlin implementation details hidden behind a small facade. Add a Swift sample consumer to CI and compile it against the release artifact. Maintain a changelog and define deprecation windows.

## 7. Debugging cross-language failures

1. Capture Kotlin and native stack traces plus symbolication artifacts.
2. Record target architecture, Kotlin version, Xcode version, and framework build mode.
3. Reproduce in a minimal Swift caller.
4. Inspect generated headers and exception mapping.
5. Check callback retention/cancellation and object ownership.
6. Test debug and release artifacts; optimization can expose different issues.

Also inspect crash reports for missing dSYM/symbols, native linker errors, duplicate framework embedding, ABI mismatch, and initialization order. For concurrency issues, log thread/queue identity and operation IDs without logging sensitive payloads.

## 8. Interview questions with answer signals

- **Why does Kotlin/Native not use the JVM?** It compiles to native target binaries and uses Kotlin/Native runtime/toolchain rather than JVM bytecode execution.
- **How do ARC and Kotlin GC interact conceptually?** They manage different object domains with interop references; cycles and callback retention need explicit lifecycle management.
- **What changes when exposing suspend APIs to Swift?** The exported shape is a completion-handler bridge or supported Swift concurrency facade; cancellation/error semantics must be designed and tested.
- **How would you design a stable Swift-facing SDK?** Small facade, idiomatic naming, explicit errors/threading/lifecycle, compatibility tests against generated headers.
- **How do you diagnose a crash crossing Swift and Kotlin frames?** Symbolicate both sides, capture toolchain/build metadata, reduce to minimal Swift caller, inspect ownership and callback paths.
- **What belongs in a Swift facade?** Native ergonomics, lifecycle adaptation, platform APIs, and type conversions that should not pollute common code.

## 9. Senior/Staff scenario

A shared SDK is adopted by three iOS teams, but every release causes integration churn because generated APIs expose internal Kotlin types. Propose a stable facade and compatibility policy. Add a Swift sample app to CI, define semantic versioning/deprecation, track integration failures, and coordinate rollout. Discuss how to support older app versions while the shared module evolves.

## 10. Practice lab

Build a KMP library exposing one suspend operation and one Flow. Consume both from a minimal Swift app. Add cancellation, error mapping, callback release, and repeated subscription tests. Inspect generated headers and framework slices. Then change an internal Kotlin type and prove the Swift-facing API remains unchanged.

## References
- [Kotlin/Native overview](https://kotlinlang.org/docs/native-overview.html)
- [Objective-C and Swift interoperability](https://kotlinlang.org/docs/native-objc-interop.html)
- [Kotlin Multiplatform documentation](https://kotlinlang.org/docs/multiplatform.html)

## 11. Senior-level answers and interop traps

### “Does Kotlin/Native use ARC?”

No. Kotlin/Native manages Kotlin objects with its tracing garbage collector; Swift/Objective-C objects are managed by ARC. Interop references bridge the two memory-management domains. The important engineering consequence is not to assume identical lifetime or prompt deallocation semantics. A Kotlin object that retains a Swift closure can keep a Swift owner alive if that closure captures the owner and the owner retains the Kotlin object. I expose explicit unregister/close operations, tie subscriptions to lifecycle, and test repeated create/cancel/release cycles on iOS.

### “Is the modern Kotlin/Native memory manager fully thread-safe?”

No. A shared heap and removal of mandatory freezing do not make arbitrary mutable state safe for concurrent access. I define actor/queue confinement or synchronization, document callback threading, and avoid assuming that a callback arrives on the main queue. I test race-sensitive boundaries on the native target.

### “Can Swift consume Flow as AsyncSequence automatically?”

Do not assume so. The exported API and Swift concurrency integration depend on Kotlin version and the interop mechanism. I provide an explicit adapter with a defined subscription lifetime, cancellation propagation, error mapping, completion behavior, and callback executor. Then I test the adapter from Swift. A Kotlin-side Flow test cannot prove Swift Task cancellation reaches the collector.

### “What is the minimum evidence before publishing an XCFramework?”

A successful Kotlin Gradle task proves only the build stages it ran. I verify device and simulator architectures, minimum deployment target, generated headers, transitive frameworks, clean Xcode integration, signing/embedding, and a Swift sample that imports and exercises the public API. I preserve matching dSYM files and artifact provenance. CI must use a clean DerivedData state so cached local products cannot mask a missing slice or dependency.

### “How do you evolve a Swift-facing API?”

I treat generated Objective-C headers and Swift import names as a public contract. I expose a small facade with stable names and domain-level errors, avoid leaking internal generic graphs, and keep implementation types internal. I compile a Swift consumer against both the current and candidate artifact, document source/binary compatibility expectations, and deprecate before removal where possible.

## 12. Version-sensitive precision

- Kotlin/Native memory-management behavior changed materially with the new memory manager; avoid applying legacy freezing rules to modern projects.
- Suspend and Flow interop capabilities evolve. State the Kotlin version, export mechanism and adapter library when describing Swift concurrency support.
- Framework/XCFramework packaging and Xcode integration options vary by Kotlin Gradle plugin and distribution setup. Verify generated artifacts rather than assuming one universal output path.
- ARC/GC interop does not guarantee immediate reclamation when one runtime still holds a reference. Explicitly end callback/subscription lifetimes.
