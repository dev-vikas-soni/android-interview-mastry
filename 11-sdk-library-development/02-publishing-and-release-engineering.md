# SDK Publishing & Release Engineering

## 1. Publication is a consumer contract

A successful producer-project build is not enough. Validate metadata, transitive dependencies, variant selection, platform artifacts, consumer rules, and installation from a clean external project. Consumer experience is part of product quality.

## 2. Android artifact validation

Inspect AAR contents, Maven coordinates, Gradle module metadata, POM dependencies, variant attributes, manifest/resources, consumer R8 rules, native libraries, and sources/docs artifacts where expected. Test debug/release variants if their behavior or dependencies differ. Verify minimum SDK and desugaring requirements.

Do not ship consumer ProGuard rules that broadly suppress warnings or keep every class. Include only rules necessary for library correctness and explain why they exist.

## 3. KMP artifact validation

Publish all intended target variants consistently. Ensure Gradle metadata selects the correct variant and dependencies are available for each target. A version must not contain artifacts built from different commits or omit a promised platform. Test Android and Swift consumers against the actual release outputs.

## 4. Release pipeline

```mermaid
flowchart TD
 A[Tag immutable source revision] --> B[Clean reproducible build]
 B --> C[Unit and integration tests]
 C --> D[API compatibility checks]
 D --> E[Build all target artifacts]
 E --> F[Consumer sample validation]
 F --> G[Sign and publish immutable version]
 G --> H[Release notes and support window]
 H --> I[Monitor adoption and issues]
```

Keep versioning deterministic and artifacts immutable. Use protected CI environments and least-privilege credentials. Retain checksums, provenance/SBOM where required, build metadata, and native symbols.

## 5. Staged publication and rollback

For internal consumers, publish candidate versions to a staging repository and validate integration before promotion. Once public, do not overwrite a version; publish a new patch. Rollback means consumers return to a known-good immutable version or disable a problematic feature, not mutate artifact contents.

## 6. Operational ownership

Define owner for vulnerability reports, dependency upgrades, compatibility questions, release cadence, deprecation, support windows, and end-of-life. Track adoption and known vulnerable versions where possible. An SDK without support policy creates hidden operational risk for consuming teams.

## 7. Interview scenario

**Artifact works in producer project but fails for a consumer.** Reproduce from published coordinates and clean repository. Inspect POM/module metadata, variant selection, transitive dependencies, R8 rules, min SDK, native ABI, and toolchain. Add a consumer fixture to CI.

## 8. Interview questions and answer signals

- **Why validate published artifact?** Project dependency substitution can hide packaging/metadata defects.
- **What belongs in an AAR check?** Manifest, classes, resources, native libs, metadata, and consumer rules.
- **Why immutable releases?** Reproducibility, cache correctness, incident traceability, and supply-chain trust.
- **How rollback a library?** Publish a new fixed version or have consumers pin/revert to known-good version.
- **What is release provenance?** Evidence tying artifact to source revision, toolchain, dependencies, and build process.

## 9. Practice lab

Publish a sample library to a local Maven repository, consume it from a separate Gradle build, inspect the AAR and metadata, run R8/minified integration, then introduce a missing transitive dependency. Make CI detect the issue before publication.

## References
- [Android library publishing](https://developer.android.com/studio/publish-library)
- [Gradle publishing](https://docs.gradle.org/current/userguide/publishing_setup.html)
- [Kotlin Multiplatform documentation](https://kotlinlang.org/docs/multiplatform.html)
