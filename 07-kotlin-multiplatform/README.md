# Kotlin Multiplatform

## Topic map
- [Source sets and sharing boundaries](01-source-sets-and-boundaries.md)
- [Kotlin/Native and iOS integration](02-native-and-ios-integration.md)
- [Testing and SDK engineering](03-testing-and-sdk-engineering.md)
- [Gradle build and release engineering](04-gradle-build-and-release.md)
- [Official resources](resources.md)
- [Videos and talks](videos-and-talks.md)

![KMP sharing boundaries](../assets/diagrams/kmp-sharing-boundaries.svg)

## Coverage plan
- KMP fundamentals, source sets, expect/actual, and hierarchy.
- Kotlin/Native compilation, memory management, runtime, GC, and debugging.
- Objective-C/Swift interoperability, exported APIs, framework packaging, and compatibility.
- Android/iOS integration, shared networking/persistence/serialization, and testing.
- SDK design, publication, versioning, documentation, CI for Apple targets, and release automation.

## Architecture decision

KMP is a spectrum, not an all-or-nothing rewrite. Decide which business rules and infrastructure are worth sharing while keeping platform-specific UX and integrations where they provide value. Evaluate team skills, build/release costs, interop friction, test coverage, and ownership.
