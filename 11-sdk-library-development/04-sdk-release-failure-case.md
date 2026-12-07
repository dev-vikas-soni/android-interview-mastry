# SDK Case Study — Release That Breaks Only Consumer Apps

## Incident
A Kotlin SDK release compiles and passes producer tests, but a customer's minified Android app crashes because a reflective serializer model was removed by R8. Another consumer reports a missing transitive runtime dependency. The producer project did not reproduce either failure.

## Triage
Establish affected coordinates, versions, variants, Android/Gradle/R8 versions, minification settings, and exact stack traces. Reproduce from the published artifact in a clean external app. Do not rely on project source dependency substitution, which can hide Maven metadata and packaging defects.

## Diagnose the contract layer
Inspect AAR contents, manifest, consumer R8 rules, generated code, native libraries, POM and Gradle module metadata, variant attributes, transitive dependencies, and minimum SDK/desugaring requirements. Confirm whether reflection is actually required; prefer generated/explicit adapters over broad keep rules where feasible.

Consumer rules should preserve only symbols required for library correctness. Avoid blanket keep-all rules, which can inflate apps and hide design issues. Test a minified release consumer.

## Compatibility dimensions
- Source compatibility: callers still compile.
- Binary compatibility: already compiled clients can link.
- Behavioral compatibility: threading, cancellation, callbacks, retry, defaults and errors retain documented meaning.
- Wire/data compatibility: persisted or network formats remain readable.
- Packaging compatibility: artifact metadata and variants resolve for consumers.

A semantic change can break users without changing a method signature.

## Release gates
- Publish to staging/local Maven and install from an independent consumer.
- Compile Kotlin and Java callers where supported.
- Run minified release build and verify consumer rules.
- Check API/binary compatibility against the previous release.
- Verify transitive dependency metadata and variant selection.
- Test supported Android and KMP target matrix.
- Generate checksums/provenance and immutable release notes.
- Promote the exact validated artifact; do not rebuild a different binary for production.

## Rollback and remediation
If the artifact is already published, do not silently replace immutable coordinates. Publish a patch version, communicate affected versions and workarounds, and provide a migration note. If severe, coordinate with consumers and repository policy for deprecation/yanking while recognizing already-resolved artifacts may remain cached.

## Interview answer
"Producer tests are necessary but not sufficient. I would reproduce with the published artifact in a clean, minified consumer, inspect metadata and R8 behavior, then add a permanent consumer fixture to the release pipeline. I'd ship an immutable patch and document the compatibility impact."

## Exercise
Create a consumer validation checklist for a JVM/Android SDK and explain why each test cannot be replaced by compiling the producer module.

**Validation:** incident case study; no actual SDK artifact was built or published.