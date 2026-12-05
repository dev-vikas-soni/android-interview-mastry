# SDK Publishing & Release Engineering

## 1. Publication is a consumer contract

A successful local build is not sufficient. Validate metadata, transitive dependencies, variant selection, platform artifacts, and consumer rules from a clean external sample project.

## 2. Android artifacts

For Android libraries, validate AAR contents, Maven coordinates, Gradle module metadata, POM dependencies, variant attributes, sources/Javadoc artifacts where expected, and consumer R8 rules. Test both debug/release consumption if variants differ.

## 3. KMP artifacts

Publish all intended target variants consistently. A release must not expose a version where some targets are missing or built from a different source revision. Validate Gradle metadata and at least one real Android and iOS consumer path.

## 4. Release workflow

~~~mermaid
flowchart TD
    A[Tag source revision] --> B[Clean reproducible build]
    B --> C[Unit and integration tests]
    C --> D[API and compatibility checks]
    D --> E[Build target artifacts]
    E --> F[Consumer sample validation]
    F --> G[Sign and publish immutable version]
    G --> H[Release notes and support window]
~~~

## 5. Operational ownership

Define who owns vulnerability reports, dependency upgrades, compatibility questions, release cadence, deprecation, and end-of-life. An SDK without a support policy creates hidden risk for consuming teams.

## Interview prompt

**A release artifact works in the producer project but fails for a consumer.** Reproduce from the published repository and exact coordinates. Inspect metadata, variant selection, transitive dependencies, minification rules, and toolchain compatibility. Add a consumer fixture to CI so the same failure cannot recur.
