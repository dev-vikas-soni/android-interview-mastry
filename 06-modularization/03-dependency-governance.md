# Dependency Governance

## 1. Why dependency governance matters

Dependencies affect security exposure, binary size, build performance, licensing, API compatibility, and operational support. A version catalog centralizes coordinates; it does not by itself govern whether a library is safe or appropriate.

Define ownership for dependency selection, upgrades, vulnerability response, license review, and deprecation. Governance should reduce risk without turning every routine patch into a committee process.

## 2. Version catalogs and constraints

Use a version catalog for discoverability and consistent aliases. Use dependency constraints/platforms when a family of modules must align. Avoid forcing unrelated dependencies to share a version merely because they appear in one catalog.

Understand version selection: Gradle resolves conflicts according to metadata, constraints, platforms, and resolution strategy. Dynamic versions and changing modules reduce reproducibility and should generally be avoided in release builds. Lock resolved versions where appropriate and verify dependency verification/checksums for supply-chain assurance.

## 3. Upgrade policy

Classify updates:
- Security patch: prioritize based on exploitability and exposure.
- Bug fix: evaluate issue relevance and regression risk.
- Minor feature: assess API/behavior changes.
- Major version: plan migration, compatibility, and rollback.

Automate routine update PRs but require meaningful validation. A green compile does not prove runtime compatibility. Test critical flows, startup, binary size, transitive dependency changes, and platform-specific behavior.

## 4. Supply-chain controls

- Restrict repositories to approved sources.
- Pin or lock dependency versions for reproducible builds.
- Verify artifacts/checksums where supported.
- Scan direct and transitive dependencies.
- Review licenses and provenance.
- Protect publishing credentials and CI tokens.
- Avoid downloading arbitrary scripts during builds.
- Generate and retain an SBOM where required.

A vulnerability scanner finding is an input, not the complete risk decision. Assess whether the vulnerable code path is present, reachable, exploitable in the app context, and fixed by an available version. Document accepted risk and expiry.

## 5. Transitive dependency analysis

Use Gradle dependencyInsight/dependencies to understand why a version is selected and which component brings it in. Exclusions can hide a symptom while creating runtime linkage failures. Prefer upgrading or aligning the owning dependency. If exclusion is necessary, add tests proving the missing transitive capability is not required.

Watch for duplicate libraries, conflicting Kotlin metadata, native artifacts with incompatible targets, and Android manifest/resource contributions. Dependency graphs differ by variant and target; inspect the actual configuration used by release builds.

## 6. Internal library governance

For internal libraries, define owner, supported platforms, compatibility policy, release cadence, deprecation process, security contact, and migration guide. Avoid shared libraries with unclear ownership or a single maintainer who becomes a bottleneck. Measure adoption and support burden.

## 7. Build reproducibility

A reproducible build requires controlled toolchains, dependency resolution, generated inputs, environment, and signing separation. Pin JDK/Gradle/AGP/Kotlin/Xcode versions and document supported combinations. Keep secrets out of source and avoid build logic that depends on local machine state.

## 8. Interview questions and answer signals

- **What does a version catalog solve?** Centralized coordinates and aliases, not policy or complete reproducibility.
- **How respond to a transitive CVE?** Identify path/version/reachability, evaluate exposure, upgrade or mitigate, validate release variants, document decision.
- **Why avoid dynamic versions?** Non-deterministic resolution can make builds change without source changes.
- **Why can exclusions be dangerous?** They can remove runtime-required classes/resources and create delayed failures.
- **What is an SBOM for?** Inventory and traceability of included components for security/compliance response.

## 9. Staff scenario

A critical CVE appears in a transitive dependency used by multiple apps and a KMP SDK. Build an inventory of affected artifacts and versions, identify exposure and exploitability, coordinate owners, publish a patched compatible release, and track adoption. Establish automated reporting and a service-level objective for critical dependency remediation without creating noisy alerts for irrelevant findings.

## 10. Practice lab

Create a sample multi-module project with a version catalog, dependency locking, verification metadata, and dependencyInsight report. Introduce a vulnerable transitive dependency, trace its origin, upgrade the owner, and prove the release graph no longer contains the affected artifact.

## Senior-level dependency governance answers

### “How do you prevent dependency drift?”
Centralize versions and repository policy, use dependency locking/verification where appropriate, and automate dependency updates with review and CI. A version catalog centralizes declarations but does not by itself lock resolved transitive versions or verify artifact checksums.

### “How do you decide whether to upgrade a major dependency?”
Assess security fixes, API/ABI changes, toolchain compatibility, transitive graph changes, runtime behavior and migration cost. Upgrade in a branch with targeted regression tests and a rollback path. Do not equate latest with safest for a production release.

## 11. Architecture-review drills

### “A shared :core module now has 40 dependencies and every feature depends on it. What do you do?”
I do not split it by package name. I inspect the dependency graph and ownership: which APIs are genuinely cross-cutting, which implementations have leaked, and which dependencies are pulled only by a few consumers. I separate stable contracts from implementations, move feature-specific dependencies closer to their owners, and use architecture tests to prevent new reverse edges. I migrate one consumer slice at a time and compare build impact and API churn. A large core module is a symptom to investigate, not proof that it must be divided.

### “Should every module publish an interface?”
No. An interface is useful when it expresses a stable boundary, multiple implementations, independent testing, or a consumer-owned abstraction. An interface that mirrors a single implementation without hiding volatility can add indirection and make navigation harder. I decide based on expected change and ownership, then verify that the dependency direction is actually enforced.

### “How do you handle a dependency used by only one feature but declared in the root?”
Move the declaration to the narrowest owning module or convention plugin that genuinely owns the policy. Root build logic should centralize versions and common configuration, not make every dependency available to every module. Verify the resolved graph, not just the declarations.
