# Kotlin Coding Practice Bank

Senior Android coding rounds reward correctness, clear invariants, idiomatic Kotlin, tests, and production judgment—not puzzle volume.

## Practice index

| # | Problem | Signal |
|---|---|---|
| 01 | Longest substring without repeating characters | Sliding window, Unicode |
| 02 | Merge overlapping intervals | Sorting, boundary semantics |
| 03 | Top K frequent elements | Hashing, heap/bucket trade-off |
| 04 | LRU cache | Data structures, API invariants |
| 05 | Debounced search coordinator | Cancellation, stale results |
| 06 | Bounded concurrent mapper | Structured concurrency, ordering |
| 07 | TTL cache | Monotonic time, expiry |
| 08 | Group anagrams | Canonical keys |
| 09 | First non-repeating character | Counting and ordering |
| 10 | Retry with backoff | Cancellation, retry classification |
| 11 | Flatten nested comments | Iterative traversal, cycles |
| 12 | Sliding-window rate limiter | Monotonic time, concurrency |
| 13 | Paginated accumulator | Duplicate pages, cursor invariants |
| 14 | Detect dependency cycle | DFS/topological reasoning |
| 15 | Parse and normalize deep links | Validation, security |

Reference implementations for 01–10: [solutions](solutions-01-10.md). Additional reference implementations for 11–15: [solutions](solutions-11-15.md). Solve each prompt before reading the solution and add your own tests.

## Practice protocol

Spend 5 minutes clarifying requirements, 20–30 minutes implementing, 10 minutes testing, and 5 minutes discussing complexity and alternatives. Clarify nullability, duplicates, ordering, overflow, Unicode semantics, and thread-safety. State an invariant before coding. Prefer immutable APIs unless mutation is part of the contract.

For Android-facing exercises, explain lifecycle ownership, dispatcher choice, main-safety, cancellation, and how the logic is tested without Android dependencies.

## Scoring rubric (20 points)

| Dimension | Points | Evidence |
|---|---:|---|
| Correctness and edge cases | 0–6 | Contract, duplicates, boundaries, failures |
| Algorithm/data structure | 0–4 | Appropriate complexity and invariant |
| Kotlin quality | 0–3 | Readable, idiomatic, explicit contracts |
| Tests | 0–3 | Deterministic meaningful coverage |
| Communication | 0–2 | Clarifies and responds to probes |
| Production judgment | 0–2 | Concurrency, memory, lifecycle, observability |

A Senior-ready performance is consistently 15+/20 with no correctness or cancellation failure. Staff-level performance also explains API design, migration, operational behavior, and cross-team consequences.


## Android machine coding

Practice product-shaped timed exercises in [Android machine-coding exercises](android-machine-coding.md): search, offline feed, cart/checkout, and messaging. The offline-first feed has a runnable Compose reference project.
