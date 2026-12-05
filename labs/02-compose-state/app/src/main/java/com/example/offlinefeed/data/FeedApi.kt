package com.example.offlinefeed.data

import retrofit2.http.GET
import retrofit2.http.Query

interface FeedApi {
    @GET("posts")
    suspend fun getPosts(
        @Query("_start") start: Int,
        @Query("_limit") limit: Int,
        @Query("title_like") titleLike: String?,
    ): List<FeedPostDto>
}

data class FeedPostDto(
    val id: Int,
    val title: String,
    val body: String,
) {
    fun toDomain() = FeedPost(id, title, body)
}
