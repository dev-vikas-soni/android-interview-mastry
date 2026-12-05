package com.example.offlinefeed.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface FeedRepository {
    fun observe(query: String): Flow<List<FeedPost>>
    suspend fun refresh(query: String): Boolean
    suspend fun loadPage(query: String, page: Int): Boolean
}

class OfflineFirstFeedRepository(
    private val dao: FeedDao,
    private val api: FeedApi,
    private val pageSize: Int = 20,
) : FeedRepository {
    override fun observe(query: String): Flow<List<FeedPost>> =
        dao.observe(query.trim()).map { rows -> rows.map(FeedPostEntity::toDomain) }

    override suspend fun refresh(query: String): Boolean {
        val key = query.trim()
        val remote = api.getPosts(start = 0, limit = pageSize, titleLike = key.ifBlank { null })
            .map(FeedPostDto::toDomain)
        dao.replaceQuery(key, remote.map { it.toEntity(key) })
        return remote.size == pageSize
    }

    override suspend fun loadPage(query: String, page: Int): Boolean {
        require(page >= 1)
        val key = query.trim()
        val remote = api.getPosts(
            start = (page - 1) * pageSize,
            limit = pageSize,
            titleLike = key.ifBlank { null },
        ).map(FeedPostDto::toDomain)
        dao.insertAll(remote.map { it.toEntity(key) })
        return remote.size == pageSize
    }
}
