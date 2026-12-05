# Coroutines & Flow

Coroutines are not merely syntax for background work. At senior/staff level, reason about ownership, cancellation, exception propagation, resource lifetime, concurrency limits, stream semantics, and deterministic tests.

## Topic map
- [Mental model and structured concurrency](01-mental-model-and-structured-concurrency.md)
- [Flow semantics and operators](02-flow-semantics.md)
- [Android lifecycle integration](03-android-lifecycle-integration.md)
- [Testing and debugging](04-testing-and-debugging.md)
- [Interview scenarios](05-interview-scenarios.md)
- [Official resources](resources.md)
- [Videos and talks](videos-and-talks.md)

## Core interview questions
1. What does suspend guarantee, and what does it not guarantee?
2. How does the Job hierarchy determine cancellation and failure?
3. When should a function be main-safe, and who owns dispatcher selection?
4. What changes when a cold Flow becomes StateFlow or SharedFlow?
5. How do buffering, conflation, and collectLatest change delivery semantics?
6. How do you test time, cancellation, retries, and hot streams?

## Staff-level lens

A coroutine design is a resource-lifetime design. Identify who owns the scope, what cancels work, whether concurrency is bounded, what happens when a child fails, and how behavior is observed and tested.
