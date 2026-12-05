package com.example.offlinefeed.data

import androidx.room.Entity
import androidx.room.Index

@Entity(
    tableName = "feed_posts",
    primaryKeys = ["queryKey", "postId"],
    indices = [Index("queryKey")],
)
data class FeedPostEntity(
    val queryKey: String,
    val postId: Int,
    val title: String,
    val body: String,
)

fun FeedPostEntity.toDomain() = FeedPost(postId, title, body)
fun FeedPost.toEntity(queryKey: String) =
    FeedPostEntity(queryKey, id, title, body)
