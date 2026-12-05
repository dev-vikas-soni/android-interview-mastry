# KMP Source Sets & Sharing Boundaries

## 1. Decide what to share

Share code when behavior is valuable to keep consistent and can be expressed without leaking platform assumptions. Typical candidates include domain rules, serialization, networking, persistence abstractions, validation, and deterministic business logic.

Keep platform-specific where native UX, OS APIs, lifecycle, permissions, UI conventions, or specialized SDKs provide better integration. KMP does not require sharing the UI.

## 2. Source set model

~~~mermaid
flowchart TD
    C[commonMain] --> A[androidMain]
    C --> I[iosMain]
    I --> IX[iosX64 / iosArm64 / iosSimulatorArm64]
    A --> AT[androidTest]
    C --> CT[commonTest]
    I --> IT[iosTest]
~~~

Actual source-set hierarchy depends on targets and Gradle configuration. Intermediate source sets let multiple targets share code while retaining platform-specific APIs.

## 3. expect/actual

Use expect/actual when common code needs a platform-specific declaration with platform implementations. It is not the only abstraction strategy: interfaces with dependency injection can be more flexible and easier to test.

~~~kotlin
// commonMain
expect fun platformName(): String

// androidMain
actual fun platformName(): String = "Android"

// iosMain
actual fun platformName(): String = "iOS"
~~~

Keep expect/actual surface small. Overuse creates compile-time coupling between common code and platform implementation structure.

## 4. Dependency injection boundary

Common code can define interfaces and use cases; platform entry points provide implementations. Keep construction explicit enough that tests can substitute dependencies and platform-specific dependencies do not leak into commonMain.

## 5. Sharing decision matrix

| Candidate | Usually share? | Reason |
|---|---|---|
| Validation/business rules | Yes | Consistency and deterministic tests |
| API DTOs/serialization | Often | Avoid duplicated contract logic |
| Networking | Often | Shared behavior, if library/platform fit is good |
| Database layer | Depends | Evaluate driver, migrations, performance, platform constraints |
| Navigation and platform lifecycle | Usually platform-owned | UX and OS integration differ |
| UI | Optional | Compose Multiplatform may fit, but is not required for KMP |

## 6. Interview framing

Explain the boundary by business value, not by target percentage of shared code. Include team capability, platform integration cost, build complexity, debugging, release pipeline, and ownership. A small well-chosen shared core can be more successful than maximizing common code.

## References
- [Kotlin Multiplatform documentation](https://kotlinlang.org/docs/multiplatform.html)
- [Expected and actual declarations](https://kotlinlang.org/docs/multiplatform/multiplatform-expect-actual.html)
- [Android Developers: Kotlin Multiplatform](https://developer.android.com/kotlin/multiplatform)
