package com.callbackdev.thatsthenumber.core.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.execSQL

/**
 * The player's games and their moves (PLANNING.md §5), in `thatsthenumber.db`. A contract from
 * 0.10.0: the schema is exported to `core/data/schemas/` and committed, every migration has its
 * test, and the database is never dropped to make a migration fit.
 */
@Database(
    entities = [GameEntity::class, StepEntity::class, AttemptEntity::class, MilestoneEntity::class],
    version = 2,
    exportSchema = true,
)
abstract class ThatsTheNumberDatabase : RoomDatabase() {
    abstract fun games(): GameDao

    companion object {
        /** The file's name, the one the backup's allowlist carries (`data_extraction_rules.xml`). */
        const val NAME = "thatsthenumber.db"

        /** Every migration, in order: the builder takes them all, and the schema's test runs each. */
        val MIGRATIONS: Array<Migration> = arrayOf(Migration1To2)
    }
}

/**
 * Version 2 (Phase 2; PLANNING.md §5): the milestones reached, a table of their own. Nothing else
 * changes, and a phone of version 1 has reached none: the first game it ends after the update
 * unlocks what its games already reach.
 *
 * Written twice, once for each way Room hands a migration its database: the app's own, and the
 * driver the schema's tests open a file with.
 */
internal object Migration1To2 : Migration(1, 2) {
    private const val CREATE =
        "CREATE TABLE IF NOT EXISTS `milestones` (`id` TEXT NOT NULL, `unlocked_at` INTEGER NOT NULL, PRIMARY KEY(`id`))"

    override fun migrate(db: SupportSQLiteDatabase) = db.execSQL(CREATE)

    override fun migrate(connection: SQLiteConnection) = connection.execSQL(CREATE)
}
