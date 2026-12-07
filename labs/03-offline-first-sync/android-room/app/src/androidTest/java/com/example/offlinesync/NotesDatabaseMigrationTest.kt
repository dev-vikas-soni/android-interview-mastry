package com.example.offlinesync

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NotesDatabaseMigrationTest {
    private lateinit var context: Context
    private val databaseName = "notes-migration-test.db"
    private var database: NotesDatabase? = null

    @Before fun prepareLegacyDatabase() {
        context = ApplicationProvider.getApplicationContext()
        context.deleteDatabase(databaseName)
        val legacyConfig = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(databaseName)
            .callback(object : SupportSQLiteOpenHelper.Callback(1) {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    db.execSQL(
                        """CREATE TABLE IF NOT EXISTS notes (
                            accountId TEXT NOT NULL,
                            id TEXT NOT NULL,
                            title TEXT NOT NULL,
                            revision INTEGER NOT NULL,
                            syncState TEXT NOT NULL,
                            PRIMARY KEY(accountId, id)
                        )""".trimIndent(),
                    )
                    db.execSQL(
                        """CREATE TABLE IF NOT EXISTS outbox (
                            accountId TEXT NOT NULL,
                            idempotencyKey TEXT NOT NULL,
                            noteId TEXT NOT NULL,
                            title TEXT NOT NULL,
                            revision INTEGER NOT NULL,
                            createdAtMillis INTEGER NOT NULL,
                            attempts INTEGER NOT NULL,
                            status TEXT NOT NULL,
                            serverTitle TEXT,
                            serverRevision INTEGER,
                            lastError TEXT,
                            PRIMARY KEY(accountId, idempotencyKey)
                        )""".trimIndent(),
                    )
                    db.execSQL(
                        "CREATE UNIQUE INDEX IF NOT EXISTS index_outbox_accountId_noteId_revision " +
                            "ON outbox(accountId, noteId, revision)",
                    )
                    db.execSQL(
                        "CREATE INDEX IF NOT EXISTS index_outbox_accountId_status_createdAtMillis " +
                            "ON outbox(accountId, status, createdAtMillis)",
                    )
                    db.execSQL(
                        "INSERT INTO notes(accountId, id, title, revision, syncState) " +
                            "VALUES('account-a', 'note-1', 'legacy title', 7, 'SYNCED')",
                    )
                }

                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
            })
            .build()
        val legacyHelper = FrameworkSQLiteOpenHelperFactory().create(legacyConfig)
        legacyHelper.writableDatabase // Forces onCreate so Room opens a real version-1 file.
        legacyHelper.close()
    }

    @After fun closeDatabase() {
        database?.close()
        context.deleteDatabase(databaseName)
    }

    @Test fun migrationAddsDefaultedColumnAndPreservesExistingRows() = runBlocking {
        database = Room.databaseBuilder(context, NotesDatabase::class.java, databaseName)
            .addMigrations(NotesDatabase.MIGRATION_1_2)
            .allowMainThreadQueries()
            .build()

        val migrated = database!!.notesDao().note("account-a", "note-1")
        assertNotNull(migrated)
        assertEquals("legacy title", migrated?.title)
        assertEquals(7L, migrated?.revision)
        assertEquals(0L, migrated?.lastEditedAtMillis)
    }
}
