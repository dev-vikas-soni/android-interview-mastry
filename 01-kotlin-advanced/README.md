# Kotlin — Advanced Topics

This is a deep interview track, not a quick syntax cheat sheet. Study the language rules first, then the JVM/compiler consequences, then practise explaining the trade-offs in Android and SDK code.

## Recommended learning order

1. [Language fundamentals](04-language-fundamentals-interview-guide.md) — variables, initialization, classes, equality, null safety, exceptions, reflection and common traps.
2. [Type system and generics](01-type-system-and-generics.md) — nullability, variance, projections, erasure, sealed types and API modelling.
3. [Type system deep dive](07-type-system-deep-dive.md) — Any/Unit/Nothing, smart casts, star projections, bounds, reified types and type inference.
4. [Functions, collections and compiler concepts](03-functions-collections-and-compiler.md) — collection pipelines, scope functions, DSLs, contracts, KSP/KAPT and profiling.
5. [Functions, lambdas and dispatch](05-functions-lambdas-and-dispatch.md) — function types, receiver lambdas, extension dispatch, overloads, inline control flow and API design.
6. [Properties, delegation and initialization](06-properties-delegation-and-initialization.md) — backing fields, initialization order, lazy/lateinit, delegates, interface delegation and Fragment view ownership.
7. [Inline functions, value classes and JVM interop](02-inline-value-classes-and-jvm-interop.md) — boxing, reified, name mangling, Java callers and binary compatibility.
8. [JVM bytecode and library compatibility](08-jvm-bytecode-and-library-compatibility.md) — class files, bridges, descriptors, D8/R8, reflection and compatibility testing.
9. [Compiler and code generation](09-kotlin-compiler-and-code-generation.md) — K2, IR, lowering, compiler plugins, KSP/KAPT and generated-code debugging.
10. [Collections, sequences and performance](11-collections-sequences-and-performance.md) — collection implementation trade-offs, complexity, lazy pipelines, ownership, mutability and Android performance.
11. [Senior interview drills](10-senior-kotlin-interview-drills.md) — output prediction, debugging scenarios, API design and answer-quality rubric.
12. [Official learning resources](resources.md).

## How to study each topic

For every feature, be able to:
- Explain the language rule in plain English.
- Write a small example without looking it up.
- Predict output and identify compile-time errors.
- Separate Kotlin language guarantees from JVM/compiler/toolchain details.
- Describe a real Android or SDK use case.
- Explain the trade-off, failure mode, and alternative.
- Show how you would test or inspect the behavior.

## Senior/Staff expectation

Do not stop at definitions. Be ready to discuss API compatibility, Java consumers, R8/minified builds, memory retention, concurrency, build performance, migration risk, and how to prove a performance claim. Use `javap`, compiler diagnostics, tests, profilers, and reproducible benchmarks when implementation details matter.

## Coverage note

The original four chapters provide the foundations. Chapters 05–11 deepen specific areas with additional examples and exercises. This is a broad interview track, not a claim that every Kotlin compiler feature or every platform target is covered. Verify version-sensitive behavior against the Kotlin version used by the project.
