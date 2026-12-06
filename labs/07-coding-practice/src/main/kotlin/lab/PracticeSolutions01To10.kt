package lab

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import java.util.LinkedHashMap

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

data class Interval(val start: Int, val end: Int) {
    init { require(start <= end) }
}

fun mergeIntervals(input: List<Interval>): List<Interval> {
    if (input.isEmpty()) return emptyList()
    val sorted = input.sortedWith(compareBy<Interval> { it.start }.thenBy { it.end })
    val result = ArrayList<Interval>()
    var start = sorted.first().start
    var end = sorted.first().end
    for (next in sorted.drop(1)) {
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

fun topKFrequent(values: IntArray, k: Int): List<Int> {
    if (k <= 0 || values.isEmpty()) return emptyList()
    return values.asSequence().groupingBy { it }.eachCount().entries
        .sortedWith(compareByDescending<Map.Entry<Int, Int>> { it.value }.thenBy { it.key })
        .take(k).map { it.key }
}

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

class SearchCoordinator<T>(
    private val scope: CoroutineScope,
    private val debounceMillis: Long = 300,
    private val search: suspend (String) -> T,
) {
    init { require(debounceMillis >= 0) }
    private val _results = MutableStateFlow<T?>(null)
    val results: StateFlow<T?> = _results
    private var job: Job? = null
    private var generation = 0L

    @Synchronized
    fun submit(rawQuery: String) {
        val query = rawQuery.trim()
        val requestGeneration = ++generation
        job?.cancel()
        if (query.isEmpty()) {
            _results.value = null
            job = null
            return
        }
        job = scope.launchSearch {
            delay(debounceMillis)
            val result = search(query)
            synchronized(this@SearchCoordinator) {
                if (requestGeneration == generation) _results.value = result
            }
        }
    }

    @Synchronized
    fun cancel() {
        generation++
        job?.cancel()
        job = null
    }
}

private fun CoroutineScope.launchSearch(block: suspend () -> Unit): Job =
    kotlinx.coroutines.launch(this, block = { block() })

suspend fun <A, B> mapBounded(
    values: List<A>,
    parallelism: Int,
    transform: suspend (A) -> B,
): List<B> = coroutineScope {
    require(parallelism > 0)
    val semaphore = Semaphore(parallelism)
    values.map { value -> async { semaphore.withPermit { transform(value) } } }.awaitAll()
}

class TtlCache<K : Any, V : Any>(
    private val ttlMillis: Long,
    private val nowMillis: () -> Long,
) {
    init { require(ttlMillis >= 0) }
    private data class Entry<V>(val value: V, val expiresAt: Long)
    private val values = HashMap<K, Entry<V>>()

    fun put(key: K, value: V) {
        val now = nowMillis()
        require(now >= 0) { "clock must be non-negative and monotonic" }
        val expiry = if (Long.MAX_VALUE - now < ttlMillis) Long.MAX_VALUE else now + ttlMillis
        values[key] = Entry(value, expiry)
    }

    fun get(key: K): V? {
        val now = nowMillis()
        require(now >= 0) { "clock must be non-negative and monotonic" }
        val entry = values[key] ?: return null
        if (now >= entry.expiresAt) {
            values.remove(key)
            return null
        }
        return entry.value
    }
}

fun groupAnagrams(words: List<String>): List<List<String>> =
    words.groupBy { word -> word.toCharArray().also { it.sort() }.concatToString() }.values.toList()

fun firstUniqueChar(value: String): Char? {
    val counts = value.groupingBy { it }.eachCount()
    return value.firstOrNull { counts[it] == 1 }
}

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
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            if (attempt >= maxAttempts || !shouldRetry(failure)) throw failure
            delayBeforeRetry(attempt)
            attempt++
        }
    }
}
