# KMP Source Sets & Sharing Boundaries

## 1. Decide what to share

Share code when behavior is valuable to keep consistent and can be expressed without leaking platform assumptions. Typical candidates include domain rules, serialization, networking, persistence abstractions, validation, and deterministic business logic.

Keep platform-specific where native UX, OS APIs, lifecycle, permissions, UI conventions, or specialized SDKs provide better integration. KMP does not require sharing the UI. Optimize for business value and total ownership cost, not a percentage target for common code. Shared code that forces awkward platform wrappers or blocks native capabilities can cost more than duplicated, well-tested platform code.

A useful boundary question is: can the behavior be specified in platform-neutral terms, and can each target provide the required implementation without semantic mismatch? Date/time, filesystem, cryptography, background scheduling, and locale behavior often hide platform assumptions.

## 2. Source set model

```mermaid
flowchart TD
    C[commonMain] --> A[androidMain]
    C --> I[iosMain]
    I --> IX[iosX64 / iosArm64 / iosSimulatorArm64]
    A --> AT[androidTest]
    C --> CT[commonTest]
    I --> IT[iosTest]
```

Actual source-set hierarchy depends on targets and Gradle configuration. Intermediate source sets let multiple targets share code while retaining platform-specific APIs. The hierarchy template creates default relationships for supported targets; manually wiring source sets can create conflicts or unexpected dependency visibility. Understand the target graph and inspect the configured hierarchy rather than assuming every source set exists.

Source sets have dependency scopes and compilations. commonMain cannot depend on Android or Apple frameworks. A platform source set can depend on common code and its platform libraries. Tests also have target-specific source sets; commonTest tests portable behavior while platform tests validate actual integration.

## 3. expect/actual

Use expect/actual when common code needs a platform-specific declaration with platform implementations. It is not the only abstraction strategy: interfaces with dependency injection can be more flexible and easier to test.

```kotlin
// commonMain
expect fun platformName(): String

// androidMain
actual fun platformName(): String = "Android"

// iosMain
actual fun platformName(): String = "iOS"
```

Keep expect/actual surface small. Overuse creates compile-time coupling between common code and platform implementation structure. Prefer constructor-injected interfaces when callers should choose implementations, when multiple implementations may exist on one platform, or when tests need easy substitution. expect/actual is suitable for narrow platform primitives whose implementation is selected by target compilation.

## 4. Dependency injection boundary

Common code can define interfaces and use cases; platform entry points provide implementations. Keep construction explicit enough that tests can substitute dependencies and platform-specific dependencies do not leak into commonMain. Avoid service locators hidden in global objects: they make initialization order and tests harder to reason about, especially across native framework boundaries.

For a shared SDK, expose a small facade that owns initialization and lifecycle. Do not force Swift consumers to construct a deep graph of Kotlin internal types. Provide platform-specific adapters where ergonomics or lifecycle semantics differ.

## 5. Sharing decision matrix

| Candidate | Usually share? | Reason |
|---|---|---|
| Validation/business rules | Yes | Consistency and deterministic tests |
| API DTOs/serialization | Often | Avoid duplicated contract logic |
| Networking | Often | Shared behavior, if library/platform fit is good |
| Database layer | Depends | Evaluate driver, migrations, performance, platform constraints |
| Navigation and platform lifecycle | Usually platform-owned | UX and OS integration differ |
| UI | Optional | Compose Multiplatform may fit, but is not required for KMP |

For database sharing, evaluate driver maturity, migration workflow, transaction semantics, concurrency, file location, encryption, and performance on actual devices. For networking, evaluate TLS/certificate requirements, proxy behavior, logging, cancellation, and platform-specific authentication. A shared abstraction should not erase required platform capabilities.

## 6. Build and dependency implications

KMP multiplies compilation targets and toolchain interactions. Target configuration affects build time, artifact size, CI matrix, and which source sets are compiled. Keep platform-specific dependencies out of commonMain and verify transitive dependencies are available for every target. Pin Kotlin, Gradle, Android Gradle Plugin, Xcode, and library versions as a tested compatibility set.

Avoid adding every possible Apple target to every developer build if the team does not need them locally; use CI to validate the supported matrix. But do not silently omit a production target from validation. Document minimum supported OS versions and architecture slices.

## 7. Interview framing

Explain the boundary by business value, not by target percentage of shared code. Include team capability, platform integration cost, build complexity, debugging, release pipeline, and ownership. A small well-chosen shared core can be more successful than maximizing common code.

## 8. Interview questions with answer signals

- **What belongs in commonMain?** Logic whose semantics are genuinely portable and whose dependencies support every configured target.
- **expect/actual or interface injection?** expect/actual for narrow target-selected primitives; interfaces for runtime substitution, multiple implementations, and testability.
- **Should UI be shared?** It is an independent product/UX decision, not a KMP requirement.
- **How do you evaluate shared database code?** Driver, migrations, concurrency, performance, encryption, lifecycle, and operational support on each target.
- **How do you prevent platform leakage?** Compile-time source-set boundaries, dependency graph checks, and small shared public APIs.

## 9. Senior/Staff scenario

A company wants to share 80% of its mobile code. Challenge the metric. Identify business rules and data behavior with high consistency value, then evaluate UI, navigation, background execution, and SDK integration separately. Propose a pilot with measurable outcomes: defect reduction, feature lead time, build/CI cost, iOS developer experience, and support burden. Define a rollback path if shared boundaries become a bottleneck.

## 10. Practice lab

Create a KMP module with common domain validation, a repository interface, and platform-specific clock/storage implementations. Test common logic with commonTest and verify actual platform adapters on Android and iOS. Add a dependency-graph check that fails if commonMain imports a platform-only library.

## References
- [Kotlin Multiplatform documentation](https://kotlinlang.org/docs/multiplatform.html)
- [Expected and actual declarations](https://kotlinlang.org/docs/multiplatform/multiplatform-expect-actual.html)
- [Android Developers: Kotlin Multiplatform](https://developer.android.com/kotlin/multiplatform)

## Senior-level KMP boundary answers

### “Should all business logic be shared?”
No. Share logic where semantics and product behavior are genuinely common and the target APIs support it. Keep platform-specific UI, permissions, lifecycle, storage integrations and platform services behind expect/actual or injected interfaces when that preserves native behavior. The goal is shared policy, not maximum shared line count.

### “What belongs in commonMain?”
Pure domain rules, portable models, use cases and abstractions that do not require platform APIs. Dependencies must support every target in that source set. Platform implementations belong in platform source sets, with common contracts only where they add value.

### “How do you avoid a lowest-common-denominator API?”
Design around the domain contract and expose platform capabilities through narrow abstractions. Allow platform-specific extensions when necessary instead of forcing awkward universal interfaces. Validate the API from actual Android and Swift consumers.
