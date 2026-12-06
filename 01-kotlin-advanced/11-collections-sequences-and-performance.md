# Kotlin Collections, Sequences & Performance

Collections are one of the most common places where Kotlin code looks simple but hides work. A senior engineer should know whether an operation copies data, allocates intermediate lists, changes ownership, or can stop early.

## 1. Interfaces do not tell the whole story

Kotlin exposes read-only interfaces such as `List<T>` and mutable interfaces such as `MutableList<T>`. Read-only means the reference does not expose mutation methods. It does not mean the object is deeply immutable or safe to share between threads.

```kotlin
val mutable = mutableListOf("a")
val readOnly: List<String> = mutable
mutable += "b"
println(readOnly) // [a, b]
```

If data crosses a module or thread boundary, define ownership. Options include immutable value objects, defensive copies, persistent immutable collections, or a single owner that publishes snapshots.

## 2. Common collection implementations

On Kotlin/JVM, common implementations often map to Java collection implementations, but do not make implementation assumptions from the interface type alone.

- `ArrayList`: fast indexed reads and append amortized over time; insertion/removal near the front shifts elements.
- `LinkedList`: indexed access is slow; node allocation and pointer chasing often make it a poor default.
- `HashMap`: average constant-time lookup under healthy hashing; worst-case behavior and memory overhead depend on implementation and keys.
- `LinkedHashMap`: preserves iteration order with extra bookkeeping; useful for LRU-style policies.
- `HashSet`: uniqueness backed by hashing; equality/hashCode must remain consistent.
- `TreeMap` / sorted structures: ordered operations with logarithmic behavior, at additional cost.

Choose based on access pattern and measured workload. Do not choose a linked list because insertion is theoretically O(1) if finding the insertion point dominates the operation.

## 3. Complexity is about the whole pipeline

| Operation | Typical cost | Hidden consideration |
|---|---:|---|
| ArrayList get(index) | O(1) | Bounds check |
| ArrayList append | Amortized O(1) | Occasional resize/copy |
| ArrayList insert/remove middle | O(n) | Shifts following elements |
| HashMap get/put | Average O(1) | Hashing, collisions, resizing |
| Sorting | O(n log n) | Comparator cost and allocations |
| List contains | O(n) | Equality cost |
| Set contains | Average O(1) | Hash/equality quality |

If equality walks a large object graph, a nominally O(1) map lookup can still be expensive. If a comparator parses dates on every comparison, sorting cost includes that repeated work.

## 4. Eager collection operations

Most standard collection transformations are eager. Each transformation usually creates a result collection.

```kotlin
val names = users
    .filter { it.active }
    .map { it.name }
    .take(20)
```

This may filter the full source, create an intermediate list of active users, map it to another list, and then take 20. If the input is large and the first 20 matches appear early, a sequence can avoid processing the entire source.

## 5. Sequences: lazy does not always mean faster

A Sequence runs operations as elements are requested. It can avoid intermediate collections and stop early. It also adds iterator and lambda dispatch overhead.

```kotlin
val firstNames = users.asSequence()
    .filter(User::active)
    .map(User::name)
    .take(20)
    .toList()
```

For a large source with multiple transformations or early termination, this may reduce allocations and work. For a small list, eager operations can be faster and easier to read.

Do not add `asSequence()` to every chain. Benchmark the real collection size, transformation count, capture behavior, and terminal operation. Use a benchmark harness with warmup and repeated measurements.

## 6. Operator order changes work

```kotlin
val a = values.filter(::isValid).map(::convert).take(10)
val b = values.take(10).filter(::isValid).map(::convert)
```

These are not equivalent. The first returns up to ten valid converted values from the whole source. The second examines at most ten source values and may return fewer than ten results. Optimization must preserve product semantics.

For sequences, operator order also affects how many elements are visited. For example, `take(1)` before a costly map may avoid mapping most elements, but moving it before a filter changes which result is selected.

## 7. Grouping, flattening and terminal operations

- `map`: one output per input.
- `flatMap`: each input can produce zero or more outputs; results are flattened one level.
- `associateBy`: creates a map and later duplicate keys replace earlier values.
- `groupBy`: stores a list of values per key and can use substantial memory.
- `fold`: carries an explicit accumulator.
- `reduce`: uses the first element as the initial accumulator and fails on an empty collection unless using a nullable/optional alternative.
- `first` / `single`: express different cardinality expectations; `single` checks that exactly one item exists.

Choose an operator whose name communicates the invariant. Do not use `associateBy` when duplicate keys should be reported as data corruption.

## 8. Mutable keys and equality contracts

A map uses `hashCode` to find a bucket and `equals` to identify a key. If a key changes in a way that changes its hash code after insertion, lookup may fail because the map searches a different bucket.

Use immutable key types. Ensure `equals` and `hashCode` describe the same identity. Avoid using mutable data classes as keys when their equality fields can change.

## 9. Android-specific performance traps

- Rebuilding a large list on every UI event when only one item changed.
- Running sorting/grouping on the main thread during recomposition or binding.
- Keeping both raw and transformed copies without a memory budget.
- Using `groupBy` on an unbounded event stream.
- Publishing a mutable list through StateFlow and mutating it in place, so observers do not receive a new state value.
- Comparing large data classes whose generated equality traverses nested collections.
- Using object-heavy collections for large primitive datasets without measuring boxing/allocation cost.

For UI state, prefer immutable snapshots and explicit updates. For large datasets, page data, compute off Main, and keep the source of truth clear.

## 10. Interview exercise: choose a data structure

A feed has 100,000 records. The UI frequently looks up an item by ID, appends pages, and occasionally removes an item. A list alone makes ID lookup O(n). A map gives fast lookup but loses ordering unless an ordered structure or separate order list is maintained.

A reasonable design may use an ordered list of IDs plus a map of ID to item. But every update must keep both structures consistent. If the data source already supplies stable ordering and paging, avoid duplicating state without a measured need.

## 11. How to benchmark responsibly

1. Define the workload and realistic input size.
2. Compare equivalent semantics and output.
3. Use a benchmark framework with warmup and repeated runs.
4. Avoid logging and allocation of test data inside the timed section unless that is part of the workload.
5. Measure allocations as well as time.
6. Run on representative Android devices and build variants.
7. Report median/distribution and device/toolchain details.
8. Keep the simpler implementation if the measured difference is irrelevant.

## 12. Interview questions

- Why is Kotlin List not necessarily immutable?
- When does Sequence help, and when can it be slower?
- Why does operator order matter?
- What happens when associateBy sees duplicate keys?
- Why is a mutable map key dangerous?
- What is the difference between fold and reduce?
- How would you design fast ordered lookup for a feed?
- How would you prove a collection optimization helps Android users?

## References
- [Kotlin collections overview](https://kotlinlang.org/docs/collections-overview.html)
- [Kotlin sequences](https://kotlinlang.org/docs/sequences.html)
- [Kotlin collection operations](https://kotlinlang.org/docs/collection-operations.html)

## Senior-level performance answers

### “Are sequences faster than collections?”
Not automatically. Sequences can avoid intermediate collections in multi-stage pipelines, but add iterator/delegation overhead and can be slower for small collections or simple transformations. Eager collection operations may benefit from optimized loops and predictable allocation. I benchmark the real input size and pipeline rather than replacing every chain with asSequence.

### “When is a mutable collection appropriate?”
When mutation is local, ownership is clear and the API does not expose aliases that can mutate it unexpectedly. I often build a result with a local mutable buffer and return an immutable/read-only view or copy. Kotlin's List is a read-only interface, not a guarantee that the underlying object is immutable.

### “How do you avoid accidental quadratic work?”
Inspect nested scans, repeated contains on lists, repeated sorting, string concatenation in loops and repeated transformations. Choose a data structure based on access/update complexity and memory trade-offs; for repeated membership checks a set may be appropriate. Profile before optimizing and test ordering and duplicate behavior.

### “Does List<T> guarantee thread safety?”
No. Read-only access through the interface does not make the backing object immutable or safe for concurrent mutation. Publish immutable snapshots or synchronize ownership explicitly.
