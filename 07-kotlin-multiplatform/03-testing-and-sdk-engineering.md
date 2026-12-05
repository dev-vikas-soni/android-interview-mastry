# KMP Testing & Shared SDK Engineering

## 1. Test by source set and boundary

- **commonTest:** business rules, serialization contracts, state reducers, deterministic use cases.
- **androidTest / JVM tests:** Android-specific integration, database/network adapters, framework behavior.
- **iosTest:** Apple-target behavior, native interop, framework consumption, lifecycle and callback boundaries.
- **Consumer sample apps:** validate the artifact as an actual Android and iOS integrator would use it.

Common tests prove shared logic, not the correctness of every platform adapter. Keep platform-specific tests for platform-specific risk.

## 2. Design the public SDK facade

Treat the shared module as an implementation detail and expose a deliberate consumer API. Avoid exporting internal DTOs, implementation classes, mutable state, and dependencies unnecessarily.

A good SDK defines:
- Initialization and configuration.
- Threading and callback guarantees.
- Lifecycle and resource ownership.
- Error model and cancellation behavior.
- Logging/diagnostics controls.
- Compatibility and deprecation policy.
- Authentication and data handling responsibilities.

## 3. Swift-facing facade

Keep the exported surface small and idiomatic enough for Swift consumers. Validate the generated Objective-C header, nullability, suspend bridging, exception behavior, and naming. A thin Swift wrapper can improve ergonomics without duplicating business logic.

## 4. Release checklist

1. Build all supported targets from a clean checkout.
2. Run common and platform tests.
3. Build Android artifact and Apple framework/XCFramework as applicable.
4. Validate sample consumer projects.
5. Check API/binary compatibility where tooling supports it.
6. Generate checksums, release notes, and provenance.
7. Publish immutable versioned artifacts.
8. Test installation from the actual Maven/package repository.
9. Verify symbols and crash diagnostics for native builds.

## 5. Interview scenario

**A KMP SDK works in the sample app but fails for an external iOS customer.**

Check whether sample integration bypasses the published artifact path, whether generated headers differ, whether framework architecture/slice is missing, and whether Xcode/Gradle/Kotlin versions differ. Reproduce in a minimal external consumer project and document the supported toolchain matrix.

## References
- [Kotlin Multiplatform testing](https://kotlinlang.org/docs/multiplatform-run-tests.html)
- [Objective-C and Swift interoperability](https://kotlinlang.org/docs/native-objc-interop.html)
- [Kotlin Multiplatform documentation](https://kotlinlang.org/docs/multiplatform.html)
