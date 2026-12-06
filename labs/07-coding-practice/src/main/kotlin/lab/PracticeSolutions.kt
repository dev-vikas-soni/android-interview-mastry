package lab

import java.net.URI
import java.net.URLDecoder
import java.util.Locale

 data class CommentNode(val id: String, val text: String, val replies: List<CommentNode>)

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

class SlidingWindowRateLimiter(
    private val limit: Int,
    private val windowMillis: Long,
    private val nowMillis: () -> Long,
) {
    init { require(limit > 0); require(windowMillis > 0) }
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

data class CursorPage<T>(val items: List<T>, val nextCursor: String?)

class PageAccumulator<T, ID : Any>(private val idOf: (T) -> ID) {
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
        require(nextCursor == requestCursor) { "Page cursor does not match expected cursor" }
        require(consumedCursors.add(requestCursor)) { "Cursor was already consumed" }
        page.items.forEach { items.putIfAbsent(idOf(it), it) }
        nextCursor = page.nextCursor
    }

    fun snapshot(): List<T> = items.values.toList()
}

fun topologicalOrder(nodes: List<String>, dependencies: Map<String, List<String>>): List<String> {
    val known = nodes.toSet()
    require(dependencies.keys.all { it in known } && dependencies.values.flatten().all { it in known }) {
        "Dependency references an unknown node"
    }
    val state = HashMap<String, Int>()
    val result = ArrayList<String>()
    val path = ArrayList<String>()

    fun visit(node: String) {
        when (state[node] ?: 0) {
            2 -> return
            1 -> {
                val start = path.indexOf(node)
                throw IllegalArgumentException("Dependency cycle: " + (path.drop(start) + node).joinToString(" -> "))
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

fun normalizeProductLink(raw: String, allowedHosts: Set<String>): URI? {
    if (raw.length > 4096) return null
    val parsed = runCatching { URI(raw) }.getOrNull() ?: return null
    if (!parsed.scheme.equals("https", ignoreCase = true)) return null
    if (parsed.rawUserInfo != null) return null
    if (parsed.port != -1 && parsed.port != 443) return null
    val host = parsed.host?.lowercase(Locale.ROOT) ?: return null
    if (host !in allowedHosts.map { it.lowercase(Locale.ROOT) }.toSet()) return null
    val rawPath = parsed.rawPath.orEmpty()
    if (Regex("%2f|%5c", RegexOption.IGNORE_CASE).containsMatchIn(rawPath)) return null
    val decodedPath = runCatching {
        URLDecoder.decode(rawPath.replace("+", "%2B"), Charsets.UTF_8)
    }.getOrNull() ?: return null
    if (decodedPath.contains('%')) return null
    if (decodedPath.split('/').any { it == "." || it == ".." }) return null
    if (!decodedPath.startsWith("/products/")) return null
    val normalized = URI("https", null, host, -1, decodedPath, null, null).normalize()
    if (!normalized.path.startsWith("/products/")) return null
    return normalized
}
