package com.example.offlinesync

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "notes", primaryKeys = ["accountId", "id"])
data class NoteEntity(
    val accountId: String,
    val id: String,
    val title: String,
    val revision: Long,
    val syncState: String,
    @ColumnInfo(defaultValue = "0") val lastEditedAtMillis: Long = 0,
)

@Entity(
    tableName = "outbox",
    primaryKeys = ["accountId", "idempotencyKey"],
    indices = [Index(value = ["accountId", "noteId", "revision"], unique = true), Index(value = ["accountId", "status", "createdAtMillis"])],
)
data class OutboxEntity(
    val accountId: String,
    val idempotencyKey: String,
    val noteId: String,
    val title: String,
    val revision: Long,
    val createdAtMillis: Long,
    val attempts: Int = 0,
    val status: String = "PENDING",
    val serverTitle: String? = null,
    val serverRevision: Long? = null,
    val lastError: String? = null,
)
