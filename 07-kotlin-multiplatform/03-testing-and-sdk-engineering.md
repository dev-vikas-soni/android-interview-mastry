# KMP Testing & Shared SDK Engineering

## 1. Test by contract and target

A common test proves portable logic behaves as expected; it does not prove a native framework links, a Swift callback is released, a database driver works on iOS, or Android lifecycle integration is correct.

| Layer | Validate |
|---|---|
| commonTest | Domain rules, reducers, serialization, shared algorithms |
| androidUnitTest/androidInstrumentedTest | Android adapters, database, lifecycle, permissions |
| iosTest | Apple target behavior and native runtime boundaries |
| Swift sample consumer | Generated API shape, cancellation, errors, framework linking |
| Published-artifact consumer | Repository coordinates, transitive dependencies, actual distribution |

Run tests on the exact target matrix you claim to support. Simulator success does not prove device architecture packaging, and Android JVM tests do not validate Kotlin/Native behavior.

## 2. Public SDK facade

Treat the shared module as an implementation detail. Expose a deliberate facade with stable types, initialization, configuration, error semantics, threading guarantees, lifecycle/close behavior, cancellation, logging controls, and compatibility policy.

Avoid exporting internal DTOs, mutable implementation objects, DI containers, or third-party dependency types. Keep API surface small because every public declaration becomes a compatibility obligation. Prefer value-like request/response models and explicit lifecycle handles.

## 3. Swift ergonomics and interop

Review generated headers, nullability, generic mapping, naming, exception behavior, suspend bridging, Flow adaptation, and callback threading. A Kotlin API that is elegant to Kotlin callers may be awkward in Swift; design a thin facade or wrapper for idiomatic native consumption.

For Flow, define a subscription object or adapter with explicit cancellation and release. State whether it is hot or cold, whether it replays, how terminal errors are surfaced, and which queue/thread invokes callbacks. Test cancellation while collection is suspended and after the consumer disappears.

## 4. Contract and compatibility testing

Maintain a minimal Android and Swift consumer app. Compile them against the release artifact, not project source substitution. For public SDKs, snapshot API surface or use binary/API validation tools where applicable. Test old consumer source against candidate releases when compatibility is promised.

Compatibility has several dimensions: Kotlin source compatibility, Swift source compatibility through generated Objective-C API, binary compatibility, behavioral compatibility, and artifact/distribution compatibility. State which are guaranteed.

## 5. Failure-oriented tests

Test initialization twice, close twice, use after close, cancellation races, callback reentrancy, concurrent calls, invalid configuration, authentication expiry, native object retention, process restart, and target-specific serialization. Test that exceptions do not cross an unsafe boundary without deliberate mapping.

## 6. Release checklist

1. Clean checkout with pinned toolchain.
2. Run common and platform tests.
3. Compile every supported target/architecture.
4. Build Android artifact and Apple framework/XCFramework.
5. Build Swift and Android sample consumers.
6. Check public API/binary compatibility.
7. Generate checksums, SBOM/provenance where required, release notes, and symbols.
8. Publish immutable artifacts.
9. Install from the actual repository and run smoke tests.
10. Retain dSYM/native symbols and exact toolchain metadata.

## 7. Interview scenario

**SDK passes internal sample but fails at an external iOS customer.** Determine whether the sample bypasses the published artifact, compare generated headers, framework slices, minimum OS, Xcode/Kotlin versions, transitive native dependencies, and signing/embedding. Reproduce with a clean external consumer. Add the actual distribution path to CI.

## 8. Interview questions and answer signals

- **Why are common tests insufficient?** They do not exercise target-specific runtime, interop, linker, or consumer integration.
- **How do you make Flow usable in Swift?** Explicit adapter with cancellation, ownership, threading, replay, and error contract.
- **What compatibility do you promise?** Name source, binary, behavioral, and artifact dimensions separately.
- **Why keep the facade small?** Public declarations become long-term migration and support obligations.
- **How test release artifacts?** Build external sample consumers against published coordinates/framework outputs.

## 9. Practice lab

Publish a KMP library locally, then consume it from a clean Android sample and a minimal Swift app. Expose suspend and Flow operations, add cancellation/error adapters, inspect headers, and run repeated init/close tests. Change internal implementation types and verify the public API remains stable.

## References
- [Kotlin Multiplatform testing](https://kotlinlang.org/docs/multiplatform-run-tests.html)
- [Objective-C and Swift interoperability](https://kotlinlang.org/docs/native-objc-interop.html)
- [Kotlin library authors' guidelines](https://kotlinlang.org/docs/api-guidelines-intro.html)

## Senior-level KMP testing answers

### “Does commonTest prove the SDK works on iOS?”
No. It validates common tests on the targets where they actually execute. Native compilation/linking, Objective-C export, Swift naming, ARC/GC lifetime, callback threading and Xcode integration need native and Swift consumer tests.

### “How do you test expect/actual behavior?”
Keep shared contract tests in commonTest and add platform-specific tests for implementation details and platform invariants. Run them on each supported target in CI. Do not let a JVM-only test stand in for a native implementation.

### “What is your SDK compatibility gate?”
Compile clean consumers for each promised platform against the produced artifact, test public API evolution, and verify transitive dependencies, symbols, packaging and documented minimum toolchains. A successful library build is not the same as a usable SDK.
