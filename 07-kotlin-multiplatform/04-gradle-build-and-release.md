# KMP Gradle Build & Release Engineering

## 1. Target matrix is a product contract

Document Kotlin targets, architectures, minimum OS versions, compiler/Gradle/AGP/Xcode versions, supported dependency variants, and artifact formats. A target absent from CI is not meaningfully supported. Every additional target increases compilation, testing, release, and support cost.

Separate developer convenience from release guarantees: local builds may compile only Android and the active Apple simulator, while CI validates all declared production targets. Never publish a version if only part of its promised target set succeeded.

## 2. Source sets and dependency resolution

Keep common dependencies in common source sets only if every participating target supports them. Put Android frameworks, Apple frameworks, and target-specific libraries in platform source sets. Inspect the resolved graph per target; a dependency that works on Android may have no native variant or may transitively pull incompatible artifacts.

Understand source-set hierarchy and compilation relationships. Avoid custom hierarchy wiring unless the default template cannot express the intended sharing. Keep target-specific code small and test platform adapters independently.

## 3. Gradle build performance

Measure configuration time, Kotlin compilation, native compilation, linking, code generation, and packaging separately. Use configuration cache/build cache only after validating plugin compatibility and task correctness. Avoid tasks that access Project state at execution time or perform network work during configuration. Keep task inputs/outputs declared so Gradle can determine up-to-date and cache behavior.

KMP native compilation can dominate CI; use appropriate macOS runners and avoid sharing incompatible native cache outputs across toolchains. Cache dependency downloads and safe build outputs, but treat cache as an optimization—not a correctness dependency.

## 4. Apple pipeline

```mermaid
flowchart TD
 A[Commit and version] --> B[Gradle validation]
 B --> C[Common and Android tests]
 C --> D[macOS Apple target compilation]
 D --> E[Framework / XCFramework]
 E --> F[Swift consumer build]
 F --> G[API and artifact checks]
 G --> H[Publish immutable release]
 H --> I[Symbols and release notes]
```

Validate device and simulator slices, minimum deployment target, framework embedding, transitive native libraries, Xcode integration, and signing requirements. Run a clean Xcode consumer build to detect stale DerivedData and local path assumptions.

## 5. Publishing model

For Android/JVM consumers, publish versioned Maven artifacts with POM/module metadata, sources/docs where appropriate, checksums, and immutable coordinates. For Apple consumers, distribute framework/XCFramework through the supported integration route (direct integration, CocoaPods, Swift Package Manager wrapper, or artifact delivery) and document exact setup.

Avoid publishing mutable snapshots as production releases. Keep credentials in CI secret storage with least privilege and rotation. Separate signing keys from build execution where feasible.

## 6. Compatibility and rollback

Pin and test Kotlin, Gradle, AGP, JDK, Xcode, and dependency versions as a matrix. Publish a compatibility table and support window. Preserve previous artifact versions; rollback usually means reverting consumers to a known-good immutable artifact, not overwriting a release.

Store dSYM/native symbols alongside release metadata. Record commit SHA, compiler versions, target list, build flags, and artifact checksums so customer crashes can be tied to the exact binary.

## 7. Common failure diagnosis

- Kotlin/Gradle/AGP incompatibility: isolate plugin/configuration stage and compare supported matrix.
- Missing architecture slice: inspect framework binary metadata and build target configuration.
- Android-only dependency in commonMain: inspect target resolution and move dependency to correct source set.
- Xcode integration drift: clean consumer build and compare generated framework/header.
- Cache-only failure: reproduce with cache disabled and verify task inputs.
- Native crash without symbols: restore matching dSYM and compiler/build metadata.

## 8. Interview questions and answer signals

- **What should CI validate?** Every declared target and actual consumer integration, not only common compilation.
- **How optimize KMP CI?** Profile stages, use compatible caches, parallelize independent targets, avoid redundant builds, retain correctness gates.
- **Why is a green Gradle build insufficient?** It may not prove Xcode embedding, Swift API shape, slices, or published artifact correctness.
- **How handle toolchain drift?** Pin versions, test supported matrix, publish compatibility table, and update deliberately.
- **What makes release reproducible?** Controlled toolchains/dependencies/inputs and recorded artifact provenance.

## 9. Practice lab

Create CI jobs for common tests, Android tests, Apple target compilation, XCFramework assembly, Swift sample build, and artifact publication. Break one target dependency and one framework slice deliberately. Verify each failure is caught before publishing.

## References
- [Kotlin Multiplatform documentation](https://kotlinlang.org/docs/multiplatform.html)
- [Kotlin/Native overview](https://kotlinlang.org/docs/native-overview.html)
- [Gradle build cache](https://docs.gradle.org/current/userguide/build_cache.html)
- [Gradle configuration cache](https://docs.gradle.org/current/userguide/configuration_cache.html)

## 10. Senior/Staff release answers

### “Why isn't a green commonTest job enough to call a KMP release ready?”

Common tests validate shared logic on the targets they actually execute; they do not prove native compilation, linking, framework slices, Swift naming, cancellation, or Xcode embedding. I define a target support matrix and require CI coverage for every promised production target. I also build a clean Swift consumer against the produced artifact. If a target is intentionally not validated in a release, I remove it from the support promise rather than silently assuming compatibility.

### “How do you optimize native CI without making it fragile?”

I measure configuration, common compilation, native compilation, linking, framework packaging and consumer build separately. I parallelize independent targets and cache only outputs whose task inputs/toolchain are compatible. I keep cache misses correct and run a clean release validation periodically. I avoid sharing native caches across incompatible Xcode/Kotlin toolchains and do not let a cache hit substitute for an artifact/consumer check.

### “How do you make a release reproducible?”

Pin the Kotlin Gradle plugin, Gradle wrapper, AGP, JDK, Xcode and dependency versions; use dependency verification/locking where appropriate; build from a tagged commit in a clean environment; and record target list, flags, commit SHA, checksums and symbols. Publish immutable coordinates. Reproducibility also requires controlling generated inputs and credentials/signing steps, not merely pinning the compiler.

### “What happens if one target fails after another target's artifact has been published?”

The release pipeline should stage outputs and publish only after all required targets and consumer checks pass. Treat publication as an atomic promotion step as far as the repository supports it. Never overwrite a partially published version with different bytes; abandon that candidate and publish a new version after the complete matrix passes.

## 11. Build-engineering precision

- Configuration cache and build cache solve different problems: configuration cache reuses configured build state; build cache reuses task outputs. Plugin/task correctness and declared inputs/outputs are prerequisites.
- Native compilation and linking are toolchain-sensitive. Cache keys must include relevant compiler, SDK, architecture and build-mode inputs.
- A successful XCFramework assembly does not itself prove a consumer app links, embeds, signs, launches, or handles runtime callbacks correctly.
- Release gates should validate immutable published artifacts from a separate consumer project, not rely only on project dependency substitution.

## 12. Release-readiness interview drills

### “The Android target passes but the iOS framework fails on a clean machine. What do you inspect?”
I compare the exact Kotlin/Native, Xcode, SDK, architecture and linker versions; inspect the failing task and compiler/linker diagnostics; and verify the framework target and binary distribution settings. I check whether a developer's local derived data or Gradle cache masked a missing input. Then I reproduce in a clean CI environment and test the produced XCFramework from a separate Xcode consumer. I do not infer Swift usability from successful Kotlin compilation.

### “Can a KMP library promise a stable Swift API?”
Only if the exported surface is deliberately designed and tested. Kotlin declarations, generics, suspend functions, sealed hierarchies and Flow do not all map to idiomatic Swift constructs automatically. I define a narrow facade where needed, document ownership and cancellation, and compile a Swift consumer fixture against the published framework. I version the Swift-facing contract separately from internal shared implementation assumptions.

### “What is the difference between a framework build and a release?”
A build proves that a target produced an artifact in that environment. A release additionally requires the complete target matrix, symbols, metadata, signing/notarization where applicable, immutable publication, checksums/provenance, consumer integration and a tested rollback/forward-release procedure.
