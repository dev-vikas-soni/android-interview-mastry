package com.example.offlinefeed.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [FeedPostEntity::class], version = 1, exportSchema = false)
abstract class FeedDatabase : RoomDatabase() {
    abstract fun feedDao(): FeedDao
}
