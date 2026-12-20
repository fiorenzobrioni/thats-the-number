package com.callbackdev.thatsthenumber.core.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration

/**
 * The player's games and their moves (PLANNING.md §5), in `thatsthenumber.db`. A contract from
 * 0.10.0: the schema is exported to `core/data/schemas/` and committed, every migration has its
 * test, and the database is never dropped to make a migration fit.
 */
@Database(
    entities = [GameEntity::class, StepEntity::class, AttemptEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class ThatsTheNumberDatabase : RoomDatabase() {
    abstract fun games(): GameDao

    companion object {
        /** The file's name, the one the backup's allowlist carries (`data_extraction_rules.xml`). */
        const val NAME = "thatsthenumber.db"

        /** Every migration, in order: the builder takes them all, and the schema's test runs each. */
        val MIGRATIONS: Array<Migration> = emptyArray()
    }
}
