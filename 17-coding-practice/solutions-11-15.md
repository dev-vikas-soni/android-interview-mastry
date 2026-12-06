# Kotlin Coding Solutions — 11 to 15

## 11. Flatten nested comments safely

Contract: preorder traversal; preserve sibling order; ignore repeated IDs so malformed cycles or shared child references cannot loop forever. IDs must uniquely identify logical comments.

~~~kotlin
data class CommentNode(
    val id: String,
    val text: String,
    val replies: List<CommentNode>,
)

fun flattenComments(roots: List<CommentNode>): List<CommentNode> {
    val result = ArrayList<CommentNode>()
    val seen = HashSet<String>()
    val stack = ArrayDeque<CommentNode>()
    roots.asReversed().forEach(stack::addLast)

    while (stack.isNotEmpty()) {
        val node = stack.removeLast()
        if (!seen.add(node.id)) continue
        result += node
        node.replies.asReversed().forEach(stack::addLast)
    }
    return result
}
~~~

O(V + E) time for the visited graph and O(V) worst-case auxiliary space. An iterative traversal avoids stack overflow on deeply nested threads. Clarify whether duplicate IDs are invalid input or should be deduplicated.

## 12. Per-key sliding-window rate limiter

Contract: allow at most limit events in the rolling interval; timestamps exactly at now-window are expired. The injected clock is monotonic, non-decreasing, and non-negative (for Android, elapsedRealtime is suitable).

~~~kotlin
class SlidingWindowRateLimiter(
    private val limit: Int,
    private val windowMillis: Long,
    private val nowMillis: () -> Long,
) {
    init {
        require(limit > 0)
        require(windowMillis > 0)
    }

    private val events = HashMap<String, ArrayDeque<Long>>()
    private var lastObservedNow = 0L

    @Synchronized
    fun allow(key: String): Boolean {
        val now = nowMillis()
        require(now >= lastObservedNow) { "clock must be monotonic and non-negative" }
        lastObservedNow = now
        val cutoff = now - windowMillis
        val queue = events.getOrPut(key) { ArrayDeque() }
        while (queue.isNotEmpty() && queue.first() <= cutoff) queue.removeFirst()
        if (queue.isEmpty()) events.remove(key)
        if (queue.size >= limit) return false
        events.getOrPut(key) { ArrayDeque() }.addLast(now)
        return true
    }
}
~~~

O(1) amortized per call, O(active events) memory. The implementation removes a key as soon as its queue becomes empty after expiry, then creates a fresh queue only when accepting the new event. This bounds retained per-key state for keys that are used again; a production implementation may also need periodic cleanup for keys that never receive another request. Synchronization makes this instance thread-safe but serializes all keys; consider striped locks or per-key state for high contention. A distributed limiter requires shared atomic state.

## 13. Cursor page accumulator with deduplication

Contract: reset starts a new generation. Appending a page deduplicates by stable ID, preserves first-seen order, and rejects a repeated non-null cursor to prevent infinite loops.

~~~kotlin
data class CursorPage<T>(
    val items: List<T>,
    val nextCursor: String?,
)

class PageAccumulator<T, ID : Any>(
    private val idOf: (T) -> ID,
) {
    private val items = LinkedHashMap<ID, T>()
    private val consumedCursors = HashSet<String>()
    var nextCursor: String? = null
        private set

    fun reset(firstPage: CursorPage<T>) {
        items.clear()
        consumedCursors.clear()
        firstPage.items.forEach { items.putIfAbsent(idOf(it), it) }
        nextCursor = firstPage.nextCursor
    }

    fun append(page: CursorPage<T>, requestCursor: String) {
        require(nextCursor == requestCursor) { "Page cursor does not match the expected cursor" }
        require(consumedCursors.add(requestCursor)) { "Cursor was already consumed" }
        page.items.forEach { items.putIfAbsent(idOf(it), it) }
        nextCursor = page.nextCursor
    }

    fun snapshot(): List<T> = items.values.toList()
}
~~~

O(n) expected time across n received items, O(unique IDs + consumed cursors) memory. In production, make page append transactional with its cursor checkpoint in the database; otherwise process death can repeat or skip a page. The caller must not call append when nextCursor is null.

## 14. Topological ordering with cycle detection

Contract: edges point from a dependency to its dependent; return a stable ordering based on input order, or throw with one cycle path.

~~~kotlin
fun topologicalOrder(
    nodes: List<String>,
    dependencies: Map<String, List<String>>,
): List<String> {
    val known = nodes.toSet()
    require(dependencies.keys.all { it in known } && dependencies.values.flatten().all { it in known }) {
        "Dependency references an unknown node"
    }

    val state = HashMap<String, Int>() // 0/unseen, 1/visiting, 2/done
    val result = ArrayList<String>()
    val path = ArrayList<String>()

    fun visit(node: String) {
        when (state[node] ?: 0) {
            2 -> return
            1 -> {
                val start = path.indexOf(node)
                throw IllegalArgumentException(
                    "Dependency cycle: " + (path.drop(start) + node).joinToString(" -> ")
                )
            }
        }
        state[node] = 1
        path += node
        dependencies[node].orEmpty().forEach(::visit)
        path.removeAt(path.lastIndex)
        state[node] = 2
        result += node
    }

    nodes.forEach(::visit)
    return result
}
~~~

This code treats dependencies[node] as prerequisites and therefore appends a node after its prerequisites; it returns dependency-first order. O(V + E) time and O(V) space. For very deep graphs, replace recursive DFS with an explicit stack to avoid stack overflow. A production build graph should also define deterministic diagnostics and duplicate-edge handling.

## 15. Validate and normalize an external deep link

Contract: accept HTTPS only, exact allowlisted hosts, no credentials, no non-standard port, no encoded slash/backslash, and no dot-segment traversal. This returns a canonical URI or null.

~~~kotlin
import java.net.URI
import java.util.Locale

fun normalizeProductLink(raw: String, allowedHosts: Set<String>): URI? {
    val parsed = runCatching { URI(raw) }.getOrNull() ?: return null
    if (!parsed.scheme.equals("https", ignoreCase = true)) return null
    if (parsed.rawUserInfo != null) return null
    if (parsed.port != -1 && parsed.port != 443) return null

    val host = parsed.host?.lowercase(Locale.ROOT) ?: return null
    if (host !in allowedHosts.map { it.lowercase(Locale.ROOT) }.toSet()) return null

    val rawPath = parsed.rawPath.orEmpty()
    if (Regex("%2f|%5c", RegexOption.IGNORE_CASE).containsMatchIn(rawPath)) return null
    val decodedPath = runCatching {
        java.net.URLDecoder.decode(rawPath.replace("+", "%2B"), Charsets.UTF_8)
    }.getOrNull() ?: return null
    if (decodedPath.contains('%')) return null // reject double-encoded path components
    if (decodedPath.split('/').any { it == "." || it == ".." }) return null
    if (!decodedPath.startsWith("/products/")) return null

    // Query and fragment are intentionally stripped; callers must not forward untrusted tracking or action parameters.
    val normalized = URI("https", null, host, -1, decodedPath, null, null).normalize()
    if (!normalized.path.startsWith("/products/")) return null
    return normalized
}
~~~

This is a narrow allowlist example, not a universal URL sanitizer. A production handler should also validate query parameter names/values, reject ambiguous duplicate parameters, bound input length, define ID syntax, and route only to internal destinations. Do not use string-prefix host checks (evil-example.com can mimic example.com); compare parsed hostnames exactly.

## Additional test matrix

- 11: deeply nested input, sibling ordering, repeated ID cycle, empty forest.
- 12: exact cutoff boundary, per-key isolation, concurrent calls, clock contract, empty-key cleanup.
- 13: duplicate item across pages, repeated cursor, reset, empty page with next cursor, persisted cursor transaction.
- 14: disconnected graph, multiple valid orders, self-cycle, multi-node cycle, unknown dependency.
- 15: HTTP rejected, userinfo rejected, deceptive hostname rejected, encoded slash rejected, dot traversal rejected, valid canonical link accepted.
