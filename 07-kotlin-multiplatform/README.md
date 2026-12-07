# Kotlin Multiplatform (KMP)

Kotlin Multiplatform lets an app share selected Kotlin code across platforms such as Android and iOS. It does not mean that every screen or every platform feature must be shared. This section explains what can be shared, what should stay native, and how to ship a library that Swift and Android code can use.

## Read these chapters
- [Source sets and sharing boundaries](01-source-sets-and-boundaries.md)
- [Kotlin/Native and iOS integration](02-native-and-ios-integration.md)
- [Testing and SDK development](03-testing-and-sdk-engineering.md)
- [Gradle builds and releases](04-gradle-build-and-release.md)
- [Official resources](resources.md) · [Talks and videos](videos-and-talks.md)

## Topics covered
Source sets, `expect`/`actual`, Kotlin/Native compilation, memory management, Swift and Objective-C interop, framework packaging, Android/iOS integration, testing, API design, versioning, and release automation.

## How to discuss a KMP decision
Explain which code you would share and why. Also explain what stays native, how Swift calls the shared code, how you test both platforms, and what extra build and release work KMP adds.
## Integrated practice
- [Shipping a shared authentication SDK](05-shipping-a-shared-sdk-case.md) — sharing boundaries, Swift facade, native memory/interoperability, target matrix, and release gates.
