package com.hasancbngl.markdownapp.core.database

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.hasancbngl.markdownapp.core.database.dao.NoteDao
import com.hasancbngl.markdownapp.core.database.entity.NoteEntity
import com.hasancbngl.markdownapp.core.database.entity.NoteFtsEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

/**
 * The single local database shared by all features. Schema history is exported to
 * `core/database/schemas/`; every version bump needs a migration (prefer `AutoMigration`).
 */
@Database(
    entities = [NoteEntity::class, NoteFtsEntity::class],
    version = 1,
    exportSchema = true,
)
@ConstructedBy(MarkyDatabaseConstructor::class)
abstract class MarkyDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao

    companion object {
        const val FILE_NAME = "marky.db"
    }
}

// Room's KSP processor generates the actual implementations.
@Suppress("KotlinNoActualForExpect")
expect object MarkyDatabaseConstructor : RoomDatabaseConstructor<MarkyDatabase> {
    override fun initialize(): MarkyDatabase
}

/** Finishes a platform builder: bundled SQLite on both platforms, queries off the main thread. */
fun createMarkyDatabase(builder: RoomDatabase.Builder<MarkyDatabase>): MarkyDatabase = builder
    .setDriver(BundledSQLiteDriver())
    .setQueryCoroutineContext(Dispatchers.IO)
    .build()
