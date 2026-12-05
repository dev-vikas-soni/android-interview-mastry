package com.example.offlinefeed.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
abstract class FeedDao {
    @Query("SELECT * FROM feed_posts WHERE queryKey = :queryKey ORDER BY postId")
    abstract fun observe(queryKey: String): Flow<List<FeedPostEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertAll(posts: List<FeedPostEntity>)

    @Query("DELETE FROM feed_posts WHERE queryKey = :queryKey")
    abstract suspend fun deleteQuery(queryKey: String)

    @Transaction
    open suspend fun replaceQuery(queryKey: String, posts: List<FeedPostEntity>) {
        deleteQuery(queryKey)
        insertAll(posts)
    }
}
