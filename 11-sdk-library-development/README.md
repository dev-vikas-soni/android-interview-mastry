# SDK & Library Development

An SDK is code that another app or team uses. A good SDK should be easy to add, safe to upgrade, and clear about how it must be used. Study API design first, then artifact publishing, then test the way a real consumer integrates the library.

## Learning path

1. [API design and compatibility](01-api-design-and-compatibility.md) — public surface, lifecycle, errors, threading, deprecation and compatibility dimensions.
2. [Publishing and release engineering](02-publishing-and-release-engineering.md) — AAR/KMP metadata, immutable artifacts, staged publication, symbols and release ownership.
3. [Consumer contract testing](03-consumer-contract-testing.md) — separate Kotlin/Java/Android/Swift consumers, R8, binary compatibility, variant selection and release gates.

## Interview scenarios

- The library builds internally but fails when consumed from Maven.
- A Java customer cannot call a Kotlin API naturally.
- A callback is delivered on an unexpected thread and causes a crash.
- A release changes behavior without changing a method signature.
- R8 removes a class used by reflection.
- A KMP framework links in the producer project but not in a customer's Xcode build.

For each scenario, explain the consumer impact, evidence you need, mitigation, compatibility promise, and regression test. A producer build passing is not proof that a published SDK is usable.
## Integrated practice
- [SDK release failure in consumer apps](04-sdk-release-failure-case.md) — R8, Maven metadata, compatibility dimensions, consumer fixtures, and immutable remediation.
