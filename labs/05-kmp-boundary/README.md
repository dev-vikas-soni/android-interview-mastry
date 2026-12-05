# Lab 05 — KMP sharing boundary and platform integration

## Objective

Create a small shared domain module while keeping platform-specific capabilities behind explicit interfaces. Prove the shared contract on JVM and compile the Apple target on macOS.

## Suggested source layout

```text
shared/
  src/commonMain/kotlin/
  src/commonTest/kotlin/
  src/androidMain/kotlin/
  src/iosMain/kotlin/
  src/iosTest/kotlin/
```

## Contract exercise

Define a common interface for a clock or identifier provider and provide platform implementations only when behavior genuinely differs. Keep business policy in common code; keep UIKit, Android framework, Keychain/Keystore, and platform lifecycle integrations in platform modules.

## Tasks

1. Configure targets and source sets using the current Kotlin Multiplatform Gradle plugin documentation.
2. Add common tests for domain behavior.
3. Implement one platform-specific adapter with `actual` only where the abstraction needs it.
4. Export a deliberately small Swift-facing API; avoid leaking deeply generic or awkward Kotlin types.
5. Document nullability, error mapping, coroutine interop, threading, and binary compatibility expectations.
6. Build the Apple framework on a macOS runner and add a Swift smoke test for the exported API.

## Validation matrix

| Check | Environment |
|---|---|
| common tests | JVM/host CI |
| Android compilation and tests | Android CI |
| iOS simulator compilation/tests | macOS CI |
| Swift import and API smoke test | Xcode/macOS CI |
| Framework artifact and symbols | release pipeline |

## Runnable project

This directory now includes a Kotlin Multiplatform library with commonMain/commonTest, JVM, Android, and iOS source sets, a small expect/actual platform adapter, and static iOS framework configuration. See [RUNNABLE-LAB.md](RUNNABLE-LAB.md) for host, Android, and macOS commands. CI runs JVM tests and links the iOS simulator framework.

## Interview probes

- What belongs in commonMain and what should remain native?
- How do you avoid creating an abstraction solely to satisfy expect/actual?
- What changes in the Swift API when a Kotlin declaration changes?
- How do you debug Kotlin/Native memory, freezes (legacy code), GC pauses, or interop issues with the current memory model?
- What does a trustworthy multiplatform release matrix look like?
