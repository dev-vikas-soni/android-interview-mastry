# SDK Consumer Contract Testing

A library can pass every test inside its own repository and still fail when another app consumes it. The reason is often that the producer build hides packaging, metadata, minification, threading, or lifecycle problems. This chapter explains how to test the SDK the way customers use it.

## 1. Test the published artifact, not only project source

A project dependency such as `:sdk` can use source substitution and share build configuration with the app. That may hide missing Maven metadata, undeclared transitive dependencies, incorrect variants, and packaging errors.

Create a separate consumer project that depends on the artifact through a local or staging Maven repository. For KMP, include a Swift consumer that imports the produced framework or package.

The consumer fixture should be intentionally small. It should not have access to SDK internals or the producer's dependency graph.

## 2. Contract test layers

| Layer | What it proves |
|---|---|
| Unit tests | Internal logic and edge cases |
| Public API tests | Intended declarations and signatures |
| Kotlin consumer compile | Kotlin source ergonomics |
| Java consumer compile | JVM-facing signatures and annotations |
| Android release consumer | R8, manifest, resources, min SDK, runtime behavior |
| Swift consumer | Generated API, framework linking, cancellation/error mapping |
| Published artifact test | Coordinates, metadata, variants, transitive dependencies |
| Upgrade test | Existing consumer source/binary compatibility promises |

A green unit-test suite does not replace the consumer layers.

## 3. Test lifecycle and threading contracts

For each public operation, define:
- Which thread calls it?
- Which thread invokes callbacks?
- Can callbacks run more than once or concurrently?
- Can callbacks call back into the SDK?
- What cancels work?
- What happens after close?
- Is close idempotent?
- Can two SDK instances coexist?
- What happens if initialization fails halfway through?

Write tests for repeated initialization, close twice, use after close, concurrent calls, callback reentrancy, cancellation during I/O, and cleanup after failure.

## 4. Test error contracts

Callers should not parse exception messages. Expose stable categories and preserve useful causes/diagnostic IDs.

Test invalid input, unauthenticated, unauthorized, rate-limited, offline, timeout, server error, cancellation, and unexpected internal failure. Confirm retryability and whether an error is safe to display to a user.

Cancellation should not be mapped to a normal network failure. Do not accidentally retry a cancelled operation.

## 5. Test binary compatibility

For JVM libraries, maintain an API dump or binary compatibility baseline. Compile representative Kotlin and Java clients against old and new releases. If the promise includes old precompiled clients, run a binary linkage test rather than only recompiling the sample.

Pay special attention to:
- Public inline functions and constants copied into consumer bytecode.
- Default arguments and generated overloads.
- Properties exposed as accessors or fields.
- Generic signature/bridge changes.
- Value class mangling.
- Runtime annotations used by reflection.
- R8 consumer rules.

## 6. Test minified release integration

A debug consumer does not prove release behavior. Build a minified release fixture that uses every reflective/generated integration path. Verify the smallest necessary keep rules, inspect mapping output when failures occur, and ensure consumer rules are packaged correctly.

Avoid blanket keep rules that prevent all shrinking. A library should document why each rule is needed.

## 7. Test dependency and variant selection

Inspect the resolved dependency graph for each consumer configuration. Verify that runtime dependencies are declared, optional dependencies are truly optional, and variant attributes select the intended artifact. Test minimum supported Android/JDK/toolchain versions where feasible.

For KMP, compile every target claimed in the support matrix and inspect the published metadata. A common source-set test does not prove every target has a usable dependency variant.

## 8. Automate a release gate

A practical release workflow:
1. Build from a clean checkout and pinned toolchain.
2. Run unit, integration, and API compatibility tests.
3. Publish to a temporary/staging repository.
4. Build external Kotlin and Java consumers.
5. Build a minified Android release consumer.
6. Build the Swift sample for supported Apple targets.
7. Run smoke tests against produced artifacts.
8. Publish immutable coordinates only after all required targets pass.
9. Retain checksums, symbols, SBOM/provenance, and build metadata.

## 9. Interview scenario

**A customer reports NoClassDefFoundError although the SDK's tests pass.**

Ask for the exact SDK version, app dependency graph, variant, minification setting, and stack trace. Reproduce using the published artifact in a clean app. Inspect POM/module metadata, missing transitive dependencies, R8 rules, and variant selection. Add the customer's consumption shape to the external fixture without importing their private code.

## 10. Practice lab

Build a small Android library with a Kotlin API, a Java-facing API, and one reflection-based integration. Publish it to a local Maven repository. Consume it from a separate app, enable R8, then intentionally remove a runtime dependency and a keep rule. Make the consumer test catch both regressions.

## Interview questions

- Why can project dependency substitution hide a broken artifact?
- What is the difference between source and binary compatibility testing?
- Why should a library have a minified consumer fixture?
- How do you test callback threading and reentrancy?
- What should a release pipeline retain for crash diagnosis?

## Senior-level consumer testing answers

### “Why test a published artifact rather than project dependency?”
Project dependencies and composite builds can substitute local outputs and hide missing metadata, variant attributes, resources, manifest entries or transitive dependencies. A clean consumer that resolves published coordinates validates what users actually receive.

### “What should a contract fixture cover?”
Kotlin and Java source usage, supported Android variants, transitive dependency resolution, manifest/resources, minified release behavior, documented minimum SDK/JDK, and runtime behavior for callbacks/errors/threading. For KMP, include native compilation and Swift import where promised.

## 11. Release-blocking consumer scenarios

### “The SDK works in a sample app but fails for a customer using R8. What do you change?”
I reproduce the exact published coordinates in a separate minified host, inspect the mapping/usage reports and missing classes, and check whether reflection, JNI, serialization or generated registration creates dynamic reachability. I add the narrowest required consumer rules and a regression fixture. I avoid broad keep-all rules because they inflate size and hide the actual contract. I test the final AAR and its transitive metadata, not a project dependency.

### “Why isn't a Kotlin compile test enough?”
Compilation does not prove runtime classpath completeness, manifest merging, resources, native libraries, R8 behavior, ABI loading or callback threading. The contract fixture should exercise the artifact through the same resolution and packaging path as a real consumer.
