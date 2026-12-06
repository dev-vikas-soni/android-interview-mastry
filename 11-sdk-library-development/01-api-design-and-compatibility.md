# SDK API Design & Compatibility

## 1. Design for consumers

A public API should make correct usage easy and misuse difficult. Minimize surface area, use explicit configuration, document lifecycle/threading, and expose actionable errors. Avoid leaking internal models, transport DTOs, implementation classes, and transitive dependencies.

Design from consumer workflows: initialize, authenticate/configure, invoke, observe progress/results, cancel, close, and diagnose. Provide sensible defaults without hiding expensive behavior. Make ownership explicit: who creates the SDK, who closes it, and whether multiple clients share resources.

## 2. API contract dimensions

| Dimension | Breaking change |
|---|---|
| Source | Remove/change public signature |
| Binary | Change JVM descriptor or remove referenced symbol |
| Behavioral | Change retry, ordering, threading, timeout, defaults |
| Wire/data | Incompatible serialized schema |
| Platform | Drop target, ABI, minimum OS, or toolchain |
| Operational | Change credential, logging, telemetry, or support policy |

Semantic versioning communicates intent; it does not detect compatibility. Use API/binary validation tools where applicable and compile representative consumers against candidate releases.

## 3. Type and error design

Prefer small immutable request/response models and explicit configuration objects. Avoid boolean parameter explosions and ambiguous nullable arguments. Use sealed result/error models when callers need to branch on stable categories; preserve causes/diagnostic identifiers without exposing sensitive internals.

Distinguish validation, authentication, authorization, rate limiting, transient transport, server, cancellation, and programming failures. Document retryability. Never make callers parse exception messages to determine behavior.

## 4. Threading, cancellation, lifecycle

Document whether methods are thread-safe, callback thread/queue, whether callbacks can re-enter the SDK, cancellation behavior, timeout defaults, and close semantics. A callback that may run on an arbitrary thread is a public contract. Ensure cancellation stops underlying work where possible and does not leak listeners/jobs.

Avoid blocking APIs on UI threads. Provide suspend/async APIs appropriate to each platform, and design Swift-facing wrappers deliberately for KMP exports.

## 5. Compatibility and deprecation

1. Introduce replacement API.
2. Document behavior and migration.
3. Deprecate old API with useful compiler message and timeline.
4. Maintain compatibility for promised support window.
5. Remove only in announced breaking release.
6. Validate downstream migration with sample consumers.

Deprecation is a migration process, not merely an annotation. Consider consumers that cannot upgrade immediately and define security patch policy for older supported lines.

## 6. Documentation and samples

Document setup, minimal use, advanced configuration, threading, lifecycle, errors, security, troubleshooting, and migration. A sample should use only public API and be built in CI against the published artifact. Avoid examples that rely on internal project wiring.

## 7. Interview scenario

**A customer sees a crash after upgrading your SDK.** Capture exact SDK/app/OS/runtime versions, reproduce their integration shape, inspect minification and consumer rules, lifecycle/threading, and behavioral changes. Provide mitigation and a patched release, then add a consumer regression test and compatibility check.

## 8. Interview questions and answer signals

- **What makes an API good?** Small, explicit, safe defaults, clear lifecycle/errors/threading, and consumer-oriented.
- **Source vs binary compatibility?** Source recompilation contract vs already-compiled linkage contract.
- **Why model retryability?** Consumers need to distinguish transient from permanent failure.
- **Why is callback threading important?** UI safety, synchronization, and reentrancy depend on it.
- **How deprecate responsibly?** Replacement, migration guide, support window, tooling message, and planned removal.

## 9. Practice lab

Design a small analytics/payment-neutral SDK facade with init, configuration, suspend operation, progress stream, cancel, and close. Write API docs and a consumer sample. Change an internal implementation and prove source/API surface remains stable; then introduce a breaking change and write a migration guide.

## References
- [Kotlin library authors' guidelines](https://kotlinlang.org/docs/api-guidelines-intro.html)
- [Android library guidance](https://developer.android.com/studio/projects/android-library)

## Senior-level SDK API answers

### “How do you decide what is public?”
A public symbol creates a compatibility and support obligation. I expose the smallest API that solves the consumer use case, keep implementation types internal, and avoid leaking transport/framework details unless they are part of the contract. I validate Kotlin and Java ergonomics and document threading, lifecycle, errors and ownership.

### “How do you design callback APIs?”
Specify callback thread, ordering, terminal behavior, cancellation/unregistration and whether callbacks can be concurrent or reentrant. Prefer a cancellable handle or structured suspend/Flow adapter where appropriate. A callback API without a clear unregister path can leak consumers.

### “How do you evolve an API safely?”
Use deprecation and migration guidance, preserve binary descriptors where promised, maintain API baselines and compile old consumer fixtures. Treat inline functions, constants, value classes, default arguments and generated members as special compatibility surfaces.
