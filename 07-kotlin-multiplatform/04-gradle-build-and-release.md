# KMP Gradle Build & Release Engineering

## 1. Treat target matrix as a product contract

List supported Kotlin targets, architectures, minimum OS versions, compiler/Gradle/AGP/Xcode versions, and supported dependency variants. A target that compiles locally but is absent from CI is not a supported target in practice.

## 2. Build graph and source sets

Keep common dependencies in common source sets only when they support every participating target. Put platform libraries in platform-specific source sets. Avoid forcing a dependency into commonMain merely because one platform can compile it.

## 3. Apple build pipeline

~~~mermaid
flowchart TD
    A[Commit and version] --> B[Gradle validation]
    B --> C[Common and Android tests]
    C --> D[macOS Apple-target compilation]
    D --> E[Build framework/XCFramework]
    E --> F[Swift consumer sample build]
    F --> G[Publish immutable artifact]
    G --> H[Release notes and symbols]
~~~

Use macOS runners for Apple target compilation and Xcode consumer validation. Cache Gradle safely, but do not assume cached native artifacts are portable across incompatible toolchains.

## 4. Release concerns

- Pin and document toolchain versions.
- Validate all target artifacts from a clean checkout.
- Test the published artifact from a consumer project.
- Preserve dSYM and native symbol artifacts for crash diagnosis.
- Version frameworks and Maven publications immutably.
- Avoid publishing partial target sets under one version.
- Keep signing and publishing credentials outside source control.
- Define support windows for Kotlin, Xcode, and minimum OS versions.

## 5. Common failure classes

- Kotlin/Gradle/AGP incompatibility.
- Missing Apple architecture slice.
- Xcode project integration drift.
- Exported API changes not covered by Android-only tests.
- Dependency available on Android but not native target.
- Native crash without matching symbols.
- CI cache contamination or non-reproducible artifact.

## Interview prompt

**Android builds pass but iOS framework compilation fails.** Check the exact target and dependency graph, inspect source-set placement, reproduce on the supported macOS/Xcode image, compare Kotlin/Native and Xcode versions, and isolate the first failing compiler/linker stage. Add a clean CI matrix and Swift consumer smoke test so the failure is caught before publication.

## References
- [Kotlin Multiplatform documentation](https://kotlinlang.org/docs/multiplatform.html)
- [Kotlin/Native overview](https://kotlinlang.org/docs/native-overview.html)
- [Objective-C and Swift interoperability](https://kotlinlang.org/docs/native-objc-interop.html)
