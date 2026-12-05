# Run the Kotlin Multiplatform boundary lab

## Requirements

- JDK 17
- Gradle 8.13
- Android SDK Platform 35 for Android target compilation
- macOS with Xcode installed for Apple framework and Swift consumer validation

## Host/JVM and API validation

```bash
gradle jvmTest apiCheck --no-daemon
```

When intentionally changing the exported Kotlin API, review the diff and update the baseline with:

```bash
gradle apiDump --no-daemon
```

Commit the reviewed `api/` snapshot in the same change. Never update the snapshot merely to make CI green.

## Android target

```bash
gradle compileDebugKotlinAndroid --no-daemon
```

## iOS framework and Swift consumer

On macOS:

```bash
gradle linkDebugFrameworkIosSimulatorArm64 --no-daemon
swiftc -target arm64-apple-ios13.0-simulator \
  -sdk "$(xcrun --sdk iphonesimulator --show-sdk-path)" \
  -F build/bin/iosSimulatorArm64/debugFramework \
  -framework Shared swift-consumer/SmokeTest.swift -o /tmp/kmp-swift-smoke
```

The Swift consumer imports the generated framework and calls the exported API:

```swift
import Shared

let greeting = GreetingService().greet(name: "Ada")
precondition(greeting.contains("Ada"))
```

The framework base name is `Shared`. The Kotlin class is intentionally small to keep the Swift-facing surface predictable.

## Sharing boundary

- Greeting policy and input validation live in commonMain.
- Platform identity is the only expect/actual seam in this lab.
- JVM, Android, and iOS implementations remain in their respective source sets.
- The shared API avoids Android/UIKit types and exposes a small String-in/String-out method.

This is a boundary and compatibility lab, not a complete production SDK. Add XCFramework packaging/signing, a distribution channel, iOS unit tests, coroutine cancellation/threading contracts for suspend APIs, and a tested Kotlin/Gradle/Xcode matrix before shipping.
