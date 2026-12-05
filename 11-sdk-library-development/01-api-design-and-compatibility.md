# SDK API Design & Compatibility

## 1. Design for consumers, not implementers

A public API should make correct usage easy and misuse difficult. Minimize surface area, use explicit configuration, document lifecycle/threading, and expose actionable errors. Avoid leaking internal models and transitive implementation details.

## 2. Compatibility dimensions

| Dimension | Breaking change example |
|---|---|
| Source | Removing or changing a public method signature |
| Binary | Changing JVM descriptors or removing referenced classes/methods |
| Behavioral | Changing retry, threading, ordering, or default behavior |
| Wire/data | Changing serialized schema incompatibly |
| Platform | Dropping a target, ABI, or minimum OS/toolchain |

Semantic versioning is a communication convention; it does not automatically detect compatibility. Use binary/API validation tooling where applicable and maintain consumer tests.

## 3. Deprecation strategy

1. Introduce replacement API.
2. Document migration and behavioral differences.
3. Deprecate old API with useful message and timeline.
4. Keep compatibility for the promised support window.
5. Remove only at an announced breaking release.
6. Validate downstream migration in sample/consumer projects.

## 4. Threading and lifecycle contract

Document whether initialization is synchronous, whether methods are thread-safe, which callbacks are main-thread, how cancellation works, and who closes resources. Ambiguity here becomes integration bugs.

## 5. Distribution checklist

- Stable coordinates and immutable version.
- Correct POM/module metadata and transitive dependencies.
- Consumer ProGuard/R8 rules only when required.
- Sources and documentation artifacts.
- Checksums/signatures and provenance where supported.
- Sample application tested against published artifact.
- Release notes and migration guide.
- Reproducible release process and protected credentials.

## Interview scenario

**A customer reports a crash after upgrading your SDK.** Identify exact SDK/app/runtime versions, compare public API and behavior, reproduce with their integration shape, inspect minification/consumer rules and lifecycle/threading assumptions, and provide mitigation. Add a regression test and compatibility guard before publishing a patch.
