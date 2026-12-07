# Kotlin Coding Practice — Algorithms and Data Structures

## Interview execution loop
Before coding, restate the input/output contract, clarify empty/null/duplicate behavior, bounds, ordering, mutation, and Unicode semantics. Then give a simple approach, improve it, state complexity, implement, and test edge cases aloud.

## Core patterns to recognize
- **Hash map/set:** membership, counts, last-seen indices; expected O(1) operations, with hashing/equality caveats.
- **Two pointers/sliding window:** contiguous ranges with a maintainable invariant.
- **Sorting + scan:** interval merging, scheduling, deduplication; usually O(n log n).
- **Heap:** top-K or streaming extrema; O(n log k) for bounded top-K.
- **BFS/DFS:** reachability and shortest unweighted path; O(V+E).
- **Topological sort:** dependency ordering and cycle detection; O(V+E).
- **Stack/queue:** parsing, monotonic windows, traversal.
- **Binary search:** monotonic predicate, not merely sorted arrays.

## Kotlin-specific correctness
Use immutable inputs unless mutation is part of the contract. Be deliberate about Int overflow, comparator consistency, nullable map lookups, structural equality, mutable-key hazards, and collection allocation. Prefer Long for accumulated values when input bounds can exceed Int. Kotlin/JVM String indexing is UTF-16 code units; Unicode code points and grapheme clusters are different contracts.

## Example: first duplicate-free window
For a string of code points, maintain a left boundary and last-seen map. When a code point was seen inside the active window, move left to one past its previous position. The invariant is that the current window contains no duplicate code point. Expected O(n) time and O(u) space.

## Test matrix
For every problem include empty, singleton, duplicates, already sorted/reverse sorted, boundary values, overflow, malformed input, and large input. Add randomized/property tests against a slower reference implementation where useful.

## Complexity discipline
State expected versus worst-case hash behavior. Include auxiliary memory, recursion depth, and output storage. Do not claim O(1) space if the algorithm allocates a map, output list, or copied array.

## Exercise
Solve merge intervals and top-K frequent elements. Explain tie-breaking, interval endpoint semantics, overflow, and whether output ordering is guaranteed.

**Validation:** problem-solving guide; no new solution code is claimed as compiler-validated.