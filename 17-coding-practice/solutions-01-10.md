# Kotlin Coding Solutions — 01 to 10

Contracts are explicit. Interviewers assess whether you clarify these details rather than silently assuming them.

## 01. Longest substring without repeating characters

Contract: return the maximum number of Unicode code points in a contiguous substring with no repeated code point.

~~~kotlin
fun longestUniqueCodePointSubstringLength(value: String): Int {
    val points = value.codePoints().toArray()
    val lastSeen = HashMap<Int, Int>()
    var left = 0
    var best = 0
    for (right in points.indices) {
        val previous = lastSeen[points[right]]
        if (previous != null && previous >= left) left = previous + 1
        lastSeen[points[right]] = right
        best = maxOf(best, right - left + 1)
    }
    return best
}
~~~

Invariant: the active window contains no duplicate code point. O(n) expected time and O(u) space. Grapheme clusters (user-perceived characters) require a different segmentation strategy.

Tests: empty, all equal, no duplicates, repeated suffix, supplementary Unicode symbol.

## 02. Merge overlapping intervals

Contract: closed intervals [start, end]; touching intervals overlap. Reject malformed intervals.

~~~kotlin
data class Interval(val start: Int, val end: Int) {
    init { require(start <= end) }
}

fun mergeIntervals(input: List<Interval>): List<Interval> {
    if (input.isEmpty()) return emptyList()
    val sorted = input.sortedWith(compareBy<Interval> { it.start }.thenBy { it.end })
    val result = ArrayList<Interval>()
    var start = sorted[0].start
    var end = sorted[0].end
    for (i in 1 until sorted.size) {
        val next = sorted[i]
        if (next.start <= end) end = maxOf(end, next.end)
        else {
            result += Interval(start, end)
            start = next.start
            end = next.end
        }
    }
    result += Interval(start, end)
    return result
}
~~~

O(n log n) time, O(n) output space. For half-open intervals [start, end), touching endpoints usually do not overlap. The contract determines the comparison.

## 03. Top K frequent elements

Contract: return up to k distinct values, descending by frequency, ties by ascending integer value.

~~~kotlin
fun topKFrequent(values: IntArray, k: Int): List<Int> {
    if (k <= 0 || values.isEmpty()) return emptyList()
    return values.asSequence().groupingBy { it }.eachCount().entries
        .sortedWith(compareByDescending<Map.Entry<Int, Int>> { it.value }
            .thenBy { it.key })
        .take(k).map { it.key }
}
~~~

This is O(n + u log u), where u is distinct values. A size-k heap gives O(n log k); frequency buckets can give O(n) expected time. Explain memory and deterministic tie behavior.

## 04. LRU cache

Contract: capacity is non-negative; get promotes a hit; put updates; least-recently-used entry is evicted. Null values are not supported.

~~~kotlin
class LruCache<K : Any, V : Any>(private val capacity: Int) {
    init { require(capacity >= 0) }
    private val entries = LinkedHashMap<K, V>(16, 0.75f, true)
    operator fun get(key: K): V? = entries[key]
    fun put(key: K, value: V) {
        if (capacity == 0) return
        entries[key] = value
        if (entries.size > capacity) {
            val iterator = entries.entries.iterator()
            iterator.next()
            iterator.remove()
        }
    }
    val size: Int get() = entries.size
}
~~~

O(1) average operations. Not thread-safe: define confinement or synchronization if callers are concurrent. Test zero capacity, update, hit promotion, eviction, and miss.

## 05. Debounced search coordinator

Contract: latest query wins; new input cancels previous debounce/request; empty input clears results; cancellation propagates.

~~~kotlin
class SearchCoordinator<T>(
    private val scope: kotlinx.coroutines.CoroutineScope,
    private val debounceMillis: Long = 300,
    private val search: suspend (String) -> T,
) {
    private val _results = kotlinx.coroutines.flow.MutableStateFlow<T?>(null)
    val results: kotlinx.coroutines.flow.StateFlow<T?> = _results
    private var job: kotlinx.coroutines.Job? = null

    fun submit(rawQuery: String) {
        val query = rawQuery.trim()
        job?.cancel()
        job = scope.launch {
            if (query.isEmpty()) {
                _results.value = null
                return@launch
            }
            kotlinx.coroutines.delay(debounceMillis)
            _results.value = search(query)
        }
    }
}
~~~

Add import kotlinx.coroutines.launch. The caller owns the scope; never create GlobalScope. In production model loading/error/success explicitly. If a dependency ignores cancellation, guard publication with a request generation token. Test using runTest and virtual time, including deliberately reordered completions.

## 06. Bounded concurrent mapper

Contract: preserve input order, bound active transforms, fail-fast, propagate caller cancellation.

~~~kotlin
suspend fun <A, B> mapBounded(
    values: List<A>,
    parallelism: Int,
    transform: suspend (A) -> B,
): List<B> = kotlinx.coroutines.coroutineScope {
    require(parallelism > 0)
    val semaphore = kotlinx.coroutines.sync.Semaphore(parallelism)
    values.map { value ->
        async { semaphore.withPermit { transform(value) } }
    }.awaitAll()
}
~~~

Imports: async, awaitAll, coroutineScope, and kotlinx.coroutines.sync.withPermit. O(n) task/result bookkeeping; at most parallelism transforms active, but n child coroutines are still created. For huge or unbounded input, use a bounded worker/channel design. awaitAll returns results in deferred-list order, not completion order.

## 07. TTL cache

Contract: expire when now >= expiresAt. Inject a monotonic clock; wall-clock time can jump.

~~~kotlin
class TtlCache<K : Any, V : Any>(
    private val ttlMillis: Long,
    private val nowMillis: () -> Long,
) {
    init { require(ttlMillis >= 0) }
    private data class Entry<V>(val value: V, val expiresAt: Long)
    private val values = HashMap<K, Entry<V>>()

    fun put(key: K, value: V) {
        val now = nowMillis()
        val expiry = if (Long.MAX_VALUE - now < ttlMillis) Long.MAX_VALUE
            else now + ttlMillis
        values[key] = Entry(value, expiry)
    }
    fun get(key: K): V? {
        val entry = values[key] ?: return null
        if (nowMillis() >= entry.expiresAt) {
            values.remove(key)
            return null
        }
        return entry.value
    }
}
~~~

The clock must be monotonic and non-negative for this overflow guard. Production implementations should define ticker wraparound behavior, thread-safety, and cleanup of cold expired entries.

## 08. Group anagrams

Contract: group by sorted UTF-16 Char sequence; preserve first-seen group order and input order within each group.

~~~kotlin
fun groupAnagrams(words: List<String>): List<List<String>> =
    words.groupBy { word ->
        word.toCharArray().also { it.sort() }.concatToString()
    }.values.toList()
~~~

O(m * k log k), with m words and average length k. For lowercase English only, a 26-count key is O(k). Clarify case, normalization, and Unicode equivalence.

## 09. First non-repeating character

Contract: first UTF-16 Char with frequency one, or null.

~~~kotlin
fun firstUniqueChar(value: String): Char? {
    val counts = value.groupingBy { it }.eachCount()
    return value.firstOrNull { counts[it] == 1 }
}
~~~

O(n) expected time, O(u) space. If code points are required, change the API and iteration model.

## 10. Retry with exponential backoff

Contract: retry only classified transient failures, maxAttempts counts total attempts, cancellation is never retried, delay policy is injected.

~~~kotlin
suspend fun <T> retry(
    maxAttempts: Int,
    shouldRetry: (Throwable) -> Boolean,
    delayBeforeRetry: suspend (failedAttempt: Int) -> Unit,
    block: suspend () -> T,
): T {
    require(maxAttempts >= 1)
    var attempt = 1
    while (true) {
        try {
            return block()
        } catch (cancelled: kotlinx.coroutines.CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            if (attempt >= maxAttempts || !shouldRetry(failure)) throw failure
            delayBeforeRetry(attempt)
            attempt++
        }
    }
}
~~~

Use capped exponential backoff with jitter, honor Retry-After, propagate an overall deadline, and prevent retries multiplying across layers. Catching Exception avoids converting fatal JVM Errors into retries. Inject delay for deterministic tests.

## Cross-cutting tests

Test empty/singleton input, duplicate values, deterministic ties, cancellation during delay and network work, a dependency that ignores cancellation, exact TTL boundary, clock limits, large inputs, and concurrent access only when thread-safety is part of the contract.
