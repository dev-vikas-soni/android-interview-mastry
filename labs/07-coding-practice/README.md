# Coding Practice JVM Fixture Lab

This lab compiles and tests executable counterparts of coding-practice solutions 01–15. It exists to catch Kotlin compiler errors and exercise the edge cases described in the interview chapter.

## Requirements

- JDK 17
- Gradle 8.14 (or use the GitHub Actions workflow)

## Run

From this directory:

```bash
gradle test --no-daemon
```

## Coverage

- Unicode-code-point sliding window, closed-interval merging, deterministic top-K, and LRU eviction.
- Debounced latest-query search with cancellation, bounded concurrent mapping, monotonic TTL expiry, anagram grouping, first-unique-character lookup, and cancellation-safe retry.
- Iterative preorder comment flattening with duplicate-ID/cycle protection.
- Per-key sliding-window rate limiting, exact cutoff semantics and key isolation.
- Cursor pagination with stable-ID deduplication and repeated-cursor rejection.
- Dependency-first topological ordering, unknown-node validation and cycle detection.
- HTTPS deep-link allowlisting, exact hostname matching, user-info rejection and traversal checks.

The fixture is a JVM executable validation of the algorithms and selected edge cases. It is not a substitute for Android integration tests, a distributed rate limiter, a production URL-routing policy review, or a full property-based/fuzz test suite. See [the coding solutions](../../17-coding-practice/solutions-11-15.md) for the interview contracts and complexity discussion.


## CI validation scope

The authoritative test commands and exact evidence boundaries for this lab are recorded in the repository [validation matrix](../../VALIDATION.md). A green workflow proves only the commands executed by that workflow; it does not establish production readiness or validate omitted platform/backend behavior.
