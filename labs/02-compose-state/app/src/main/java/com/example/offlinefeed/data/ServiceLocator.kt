package com.example.offlinefeed.data

import android.content.Context
import androidx.room.Room
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ServiceLocator {
    @Volatile private var repository: FeedRepository? = null

    fun repository(context: Context): FeedRepository =
        repository ?: synchronized(this) {
            repository ?: buildRepository(context.applicationContext).also { repository = it }
        }

    private fun buildRepository(context: Context): FeedRepository {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
        val api = Retrofit.Builder()
            .baseUrl("https://jsonplaceholder.typicode.com/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(FeedApi::class.java)
        val database = Room.databaseBuilder(
            context, FeedDatabase::class.java, "offline-feed.db"
        ).build()
        return OfflineFirstFeedRepository(database.feedDao(), api)
    }
}
