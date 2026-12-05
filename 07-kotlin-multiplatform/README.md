# Kotlin Multiplatform

## Coverage plan

- KMP fundamentals: what to share, platform boundaries, source sets, expect/actual, hierarchy.
- Kotlin/Native compilation, memory management, runtime, garbage collection, and debugging.
- Objective-C/Swift interoperability, exported APIs, framework packaging, and binary compatibility.
- Android/iOS integration and dependency injection at platform boundaries.
- Shared networking, persistence, serialization, concurrency, and testing.
- SDK design, publication, versioning, documentation, and consumer ergonomics.
- Gradle build engineering, CI for Apple targets, signing, XCFrameworks, and release automation.
- Performance, profiling, crash diagnostics, and production rollout.

## Architecture decision

KMP is a spectrum, not an all-or-nothing rewrite. Decide which business rules and infrastructure are worth sharing while keeping platform-specific UX and integrations where they provide value. Evaluate team skills, build/release costs, interop friction, test coverage, and ownership.

## Starting resources

- [Kotlin Multiplatform documentation](https://kotlinlang.org/docs/multiplatform.html)
- [Android Developers: Kotlin Multiplatform](https://developer.android.com/kotlin/multiplatform)
- [Kotlin API references](https://kotlinlang.org/docs/api-references.html)

Detailed internals, integration examples, and interview scenarios will be added in subsequent iterations.
