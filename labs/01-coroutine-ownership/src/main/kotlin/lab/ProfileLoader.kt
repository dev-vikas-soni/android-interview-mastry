package lab

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

data class Profile(val id: String)

/**
 * Loads profiles concurrently while preserving input order and bounding active fetches.
 *
 * Failure policy: fail-fast. A child failure cancels siblings through coroutineScope.
 * Cancellation policy: caller cancellation propagates; fetch must be cooperative.
 */
class ProfileLoader(
    private val fetch: suspend (String) -> Profile,
    private val parallelism: Int = 4,
) {
    init {
        require(parallelism > 0) { "parallelism must be positive" }
    }

    suspend fun loadAll(ids: List<String>): List<Profile> = coroutineScope {
        if (ids.isEmpty()) return@coroutineScope emptyList()

        val permits = Semaphore(parallelism)
        ids.map { id ->
            async {
                permits.withPermit { fetch(id) }
            }
        }.awaitAll()
    }
}
