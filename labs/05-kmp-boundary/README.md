# KMP boundary lab

This lab demonstrates common Kotlin business logic, platform-specific expect/actual adapters, and a small Swift-facing API.

## Validation

See [RUNNABLE-LAB.md](RUNNABLE-LAB.md) for JVM, Android, and iOS framework commands. CI additionally compiles a Swift consumer against the generated iOS simulator framework and checks the Kotlin public API against the committed binary compatibility snapshot.

The Swift smoke test verifies that a consumer can import `Shared`, instantiate `GreetingService`, and call `greet(name:)`. Binary API validation catches accidental public API changes; it does not guarantee semantic compatibility or validate an app's full integration.

Before shipping a real SDK, add XCFramework packaging/signing, distribution through Swift Package Manager or another chosen channel, iOS unit tests, nullability/error mapping review, and a supported Kotlin/Gradle/Xcode matrix.


## CI validation scope

The authoritative test commands and exact evidence boundaries for this lab are recorded in the repository [validation matrix](../../VALIDATION.md). A green workflow proves only the commands executed by that workflow; it does not establish production readiness or validate omitted platform/backend behavior.
