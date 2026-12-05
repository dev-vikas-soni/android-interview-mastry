# Run the Kotlin Multiplatform boundary lab

## Requirements

- JDK 17
- Gradle 8.13
- Android SDK Platform 35 for Android target compilation
- macOS with Xcode installed for Apple framework linking
- Network access to resolve Kotlin and Android Gradle plugins

## Host/JVM validation

From this directory:

~~~bash
gradle jvmTest --no-daemon
~~~

## Android target

With Android SDK configured:

~~~bash
gradle compileDebugKotlinAndroid --no-daemon
~~~

## iOS framework

On macOS:

~~~bash
gradle linkDebugFrameworkIosSimulatorArm64 --no-daemon
~~~

The framework base name is Shared. A Swift consumer can import the generated framework and call the exported API in the framework's generated module interface. The Kotlin class is intentionally small to keep the Swift-facing surface predictable:

~~~swift
import Shared

let greeting = GreetingService().greet(name: "Ada")
print(greeting)
~~~

## Sharing boundary

- Greeting policy and input validation live in commonMain.
- Platform identity is the only expect/actual seam in this lab.
- JVM, Android, and iOS implementations remain in their respective source sets.
- The shared API avoids Android/UIKit types and exposes a small String-in/String-out method.

## Production follow-up

This is a boundary demonstration, not a complete production KMP SDK. Before shipping, add:
- Swift compile/import smoke tests and API snapshot review.
- Android instrumentation tests and iOS unit tests.
- Explicit coroutine cancellation/threading contract if suspend APIs are added.
- Error mapping and nullability policy for Swift.
- Framework distribution, signing, XCFramework packaging, versioning, and binary compatibility checks.
- A tested Kotlin/Gradle/AGP/Xcode matrix.

CI runs common/JVM tests on Linux and links the iOS simulator framework on macOS. Android target compilation can be run with the command above; it is not yet a separate CI job.
