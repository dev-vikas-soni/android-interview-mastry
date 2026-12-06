# Kotlin Compiler, K2, KSP & Code Generation

A senior Android engineer does not need to write a compiler, but should know where language behavior ends and toolchain behavior begins. This chapter gives a practical map for diagnosing compiler and code-generation problems.

## 1. Compilation pipeline at a useful level

A simplified Kotlin/JVM pipeline is:

1. Parse source files and build syntax structures.
2. Resolve names, imports, overloads, types, and language rules.
3. Build an intermediate representation (IR).
4. Run compiler transformations and plugin extensions.
5. Generate JVM class files and metadata.

The exact internal stages and names depend on compiler version and target. Treat this as a mental model, not a promise about every implementation detail.

For Android, class files are subsequently transformed by D8/R8 into DEX. A Kotlin compilation error, a bytecode verification error, and a runtime DEX issue are different failure classes.

## 2. K1 and K2

K2 is the newer Kotlin compiler frontend architecture. It changes compiler implementation, diagnostics, analysis performance, and plugin integration. It does not mean every language feature has different semantics. A project upgrade must consider compiler version, language/API version, Gradle plugin, IDE support, and compiler plugins together.

When a build changes behavior:
- Record Kotlin and AGP versions.
- Record Gradle and JDK versions.
- Record compiler flags and language/API versions.
- Record KSP/KAPT and Compose compiler/plugin versions.
- Reduce the failure to a small reproducer.
- Compare a clean build with incremental build behavior.

Avoid attributing a compiler bug to Kotlin language semantics without a reproducer.

## 3. IR and lowering

An intermediate representation gives the compiler a structured model that can be transformed before final code generation. Lowering turns higher-level constructs into simpler forms suitable for the target backend.

For example, source-level constructs such as properties, lambdas, suspend functions, and inline classes may not map one-to-one to JVM methods. The compiler transforms them into the target representation.

The practical lesson: source syntax is not a reliable guide to allocation or method shape. Inspect bytecode when the exact generated form matters.

## 4. Compiler plugins

A compiler plugin can inspect or transform compilation and may generate declarations or change how source is represented. Plugins are powerful but tightly coupled to compiler versions and build configuration.

Risks include:
- Compiler-version incompatibility.
- IDE and command-line behavior differences.
- Incremental compilation bugs.
- Configuration-cache or build-cache problems.
- Difficult diagnostics when generated code is not visible in source.
- Build reproducibility and supply-chain concerns.

Use a compiler plugin only when a supported library or a real project requirement justifies the complexity. Prefer standard language features or KSP where they solve the same problem.

## 5. KAPT versus KSP

KAPT adapts Java annotation processing to Kotlin. It generates Java stubs for Kotlin declarations and runs Java annotation processors against them. This compatibility layer can add build work.

KSP is a Kotlin-oriented symbol processing API. It reads symbols and generates source/resources without pretending Kotlin is Java. It is often faster than KAPT for supported processors, but it is not a drop-in replacement for every annotation processor.

Before migrating:
1. Check that every processor supports KSP.
2. Compare generated source and public API.
3. Verify incremental processing behavior.
4. Check multiplatform and target support.
5. Compare clean and incremental build times.
6. Remove KAPT only after all processors have migrated.

KSP processors generally generate code; they do not rewrite arbitrary existing source code.

## 6. Generated code and debugging

Generated code can come from KSP, KAPT, serialization plugins, Room, DI frameworks, Compose compiler transformations, or custom plugins. When debugging:
- Find the generated source/class output directory for the exact variant.
- Inspect the generated method and its call sites.
- Confirm which processor/plugin version generated it.
- Check whether incremental output is stale.
- Rebuild cleanly before concluding that the generator emitted incorrect code.

Generated code is part of the build output, not an invisible implementation detail. It can affect API shape, method count, startup, binary size, and R8 behavior.

## 7. Build performance and reproducibility

Compiler performance is only one part of build time. Measure configuration, dependency resolution, Kotlin compilation, annotation processing, resource processing, dexing, and packaging separately.

Useful practices:
- Pin compatible toolchain versions.
- Avoid unnecessary annotation processors.
- Prefer incremental-capable processors.
- Keep generated output deterministic.
- Avoid tasks that eagerly realize the whole Gradle task graph.
- Compare clean and incremental builds.
- Use Gradle build scans/profiling where available.
- Do not hide nondeterminism behind local caches.

## 8. Common production and CI failures

**Works in IDE, fails in CI:** compare JDK, Gradle, compiler/plugin versions, environment variables, generated files, and case-sensitive file paths.

**Incremental build fails, clean build succeeds:** suspect processor incremental metadata, stale generated outputs, or plugin bugs. Capture a minimal reproducer and report exact versions.

**Compiler plugin breaks after Kotlin upgrade:** check the plugin's supported compiler matrix before changing application code.

**Generated symbol missing:** inspect processor configuration, source-set/variant selection, dependency scope, and generated output for the failing target.

## 9. Interview questions

- Describe the Kotlin compilation pipeline without claiming source maps one-to-one to bytecode.
- What is IR and why does a compiler use it?
- What does K2 change and what does it not automatically change?
- How do KAPT and KSP differ?
- Why is KSP not a universal replacement for KAPT?
- How would you debug code that exists only after code generation?
- How do you prove a compiler upgrade caused a regression?
- What risks does a compiler plugin add to a large Android build?

## 10. Hands-on lab

Create a small Android/Kotlin library with one KSP processor (or a supported library that uses KSP). Record clean and incremental build times. Inspect generated sources and bytecode. Upgrade Kotlin and the processor in a separate change, then compare generated output and compile behavior. Keep the experiment reproducible by recording exact versions and commands.

## References
- [Kotlin compiler](https://kotlinlang.org/docs/compiler-reference.html)
- [Kotlin Symbol Processing](https://kotlinlang.org/docs/ksp-overview.html)
- [KAPT](https://kotlinlang.org/docs/kapt.html)
- [Kotlin compiler plugins](https://kotlinlang.org/docs/compiler-plugins-overview.html)

## Senior-level compiler interview answers

### “What is the difference between language semantics and a compiler implementation detail?”
I rely on documented language/API guarantees for correctness. Generated bytecode shape, optimization choices, synthetic names and exact allocation behavior can vary by compiler version, target and optimization. I inspect bytecode to diagnose a specific artifact, but I do not turn one compiler dump into a universal language rule.

### “How would you investigate an unexpected allocation?”
First make a reproducible benchmark and identify the hot allocation with allocation profiling. Then inspect compiled output for boxing, lambda/object creation, generic boundaries, captured closures, collection intermediates or adapter layers. I change source only if measurement shows a meaningful improvement, and rerun correctness and performance tests on the production compiler/toolchain.

### “How do you validate generated code in a library?”
Compile representative Kotlin and Java consumers against the actual published artifact, inspect API/bytecode where needed, and run binary compatibility checks. If reflection, annotations or generated registration are involved, test the minified release artifact too.
