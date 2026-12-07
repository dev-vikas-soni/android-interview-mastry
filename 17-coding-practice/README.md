# Kotlin Coding Practice

These problems prepare you for Android coding interviews. The goal is not to solve as many puzzles as possible. The goal is to write correct, readable Kotlin, explain your choices, and test the cases that can break your solution.

## Problem list

| # | Problem | What it practises |
|---|---|---|
| 01 | Longest substring without repeating characters | Sliding window and Unicode |
| 02 | Merge overlapping intervals | Sorting and boundary cases |
| 03 | Top K frequent elements | Maps, heaps, and buckets |
| 04 | LRU cache | Data structures and API rules |
| 05 | Debounced search coordinator | Cancellation and stale results |
| 06 | Bounded concurrent mapper | Coroutines, limits, and ordering |
| 07 | TTL cache | Time and expiry |
| 08 | Group anagrams | Map keys |
| 09 | First non-repeating character | Counting and order |
| 10 | Retry with backoff | Cancellation and retry rules |
| 11 | Flatten nested comments | Tree traversal and cycles |
| 12 | Sliding-window rate limiter | Time and concurrency |
| 13 | Paginated accumulator | Duplicate pages and cursors |
| 14 | Detect dependency cycle | Graph traversal |
| 15 | Parse and normalize deep links | Input checks and security |

Solutions: [Problems 01–10](solutions-01-10.md) · [Problems 11–15](solutions-11-15.md). Try each problem before reading the solution. Add tests for empty input, duplicates, boundaries, and failures.

## Output-prediction practice

- [Kotlin, Coroutines & Flow output prediction drills](04-kotlin-coroutines-flow-output-prediction.md) — trace coroutine ownership, join/await, failure propagation, StateFlow conflation, combine vs zip, catch, and collectLatest. The answers distinguish guaranteed behavior from scheduler-dependent ordering.

## Suggested timing

Spend about 5 minutes clarifying the problem, 20–30 minutes coding, 10 minutes testing, and 5 minutes explaining complexity and other options. Say your assumptions out loud. Agree on how nulls, duplicates, ordering, overflow, Unicode, and thread-safety should work before coding.

For Android problems, also explain who owns the work, which thread it uses, what happens when the screen closes, and how you test it without needing a real device.

## Score yourself (20 points)

| Area | Points | What a good answer shows |
|---|---:|---|
| Correctness | 0–6 | Handles the stated rules and edge cases |
| Algorithm | 0–4 | Uses a suitable approach and explains its cost |
| Kotlin | 0–3 | Clear names, simple code, clear contracts |
| Tests | 0–3 | Useful tests that can be repeated reliably |
| Communication | 0–2 | Asks questions and explains decisions |
| Production thinking | 0–2 | Considers concurrency, memory, lifecycle, and monitoring |

A Senior-level answer should usually score 15 or more, with no major correctness or cancellation issue. A Staff-level answer should also cover API design, rollout, team ownership, and long-term maintenance.

## Android machine coding

Practise product-style timed tasks in [Android machine-coding exercises](android-machine-coding.md): search, offline feed, cart/checkout, and messaging.

### Executable validation

Solutions 01–15 have Kotlin/JVM counterparts under [labs/07-coding-practice](../labs/07-coding-practice/README.md). The fixtures exercise Unicode code-point windows, interval boundaries, deterministic top-K ties, LRU promotion/eviction, debounced cancellation, bounded concurrency, TTL expiry, anagram ordering, retry cancellation, tree traversal, rate-limit boundaries, pagination deduplication, graph cycles and deep-link validation. These fixtures validate JVM counterparts and selected edge cases; they do not replace Android instrumentation, Swift consumer tests, distributed-system tests or fuzz/property testing.
## Foundational practice paths
1. [Algorithms and data structures](01-algorithms-and-data-structures.md) — patterns, Kotlin correctness, complexity, and edge-case testing.
2. [Kotlin concurrency and API contracts](02-kotlin-concurrency-and-api-design.md) — bounded concurrency, cancellation, retry, and deterministic tests.
3. [Android feature implementation](03-android-feature-implementation.md) — state, lifecycle, vertical-slice delivery, and machine-coding execution.
