# KMP Case Study — Shipping a Shared Authentication SDK

## Product contract first
Assume an SDK provides token exchange, session state, and authenticated API access to Android and iOS host apps. Clarify supported OS versions, identity provider, refresh semantics, logout guarantees, offline behavior, data residency, and whether the SDK owns persistence. Do not begin with a target matrix or a percentage of shared code.

## Share policy, preserve platform integration
Good common candidates include token/session domain rules, request/response models, deterministic validation, serialization, and protocol-independent state transitions. Platform-specific secure storage, browser authentication, app lifecycle integration, keychain/Keystore access, and native UI remain behind narrow platform interfaces.

expect/actual is appropriate for a small platform capability whose contract is genuinely shared. It is not a mechanism to disguise different platform semantics behind a fake common abstraction.

## Public facade
Expose a small Kotlin API designed for Kotlin and Swift consumers. Avoid leaking internal DI, HTTP client, database, and provider-specific types. Document initialization, callback/async behavior, threading, cancellation, error mapping, logout, and close/dispose semantics. Test the generated Objective-C/Swift surface; do not assume Kotlin naming and nullability map to an ideal Swift API.

StateFlow is not automatically a Swift AsyncSequence. Choose and document an explicit observation bridge and define cancellation/observer release. A suspend function's exported shape is toolchain/version-sensitive; inspect generated headers and compile a Swift consumer.

## Memory and concurrency boundaries
Modern Kotlin/Native uses a tracing garbage collector and shared heap; do not repeat legacy freezing rules as current requirements. Still define which thread invokes callbacks, whether concurrent calls are supported, and how Swift/Objective-C references are retained/released. Avoid callbacks that capture long-lived host objects indefinitely.

## Release pipeline
- Pin and record Kotlin, Gradle, AGP, Xcode, and deployment target versions.
- Build every promised Apple architecture on supported macOS runners.
- Run common tests, Android tests, native tests, and a real Swift consumer fixture.
- Validate XCFramework contents, architecture slices, symbols, generated headers, and minimum OS.
- Publish immutable coordinates and verify installation from a clean external consumer.
- Compare public API/binary compatibility and document migration notes.

A successful commonTest job proves only common behavior. It does not prove Apple linking, Swift ergonomics, device packaging, or consumer integration.

## Failure drill
A release compiles for Android but fails in a clean Xcode app. Inspect generated framework headers, architecture slices, linker flags, exported dependencies, deployment target, and Xcode/Kotlin compatibility. Reproduce with the minimal consumer fixture before changing shared source.

## Interview answer
"I would treat the supported target matrix and Swift facade as product promises. I would share deterministic session policy, keep secure storage and authentication presentation native, and gate releases on actual Android and Swift consumer builds. I would only advertise target combinations that CI continuously validates."

## Exercise
Design the public facade, list platform implementations, create a Swift consumer test plan, and define release-blocking criteria for missing architecture slices or changed error behavior.

**Validation:** architecture case study; not compiled against an actual KMP toolchain or Xcode project.