package com.callbackdev.thatsthenumber.core.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.execSQL

/**
 * The player's games and their moves, Slide's among them (PLANNING.md §5), in `thatsthenumber.db`. A contract from
 * 0.10.0: the schema is exported to `core/data/schemas/` and committed, every migration has its
 * test, and the database is never dropped to make a migration fit.
 */
@Database(
    entities = [GameEntity::class, StepEntity::class, AttemptEntity::class, MilestoneEntity::class, SlideEntity::class],
    version = 3,
    exportSchema = true,
)
abstract class ThatsTheNumberDatabase : RoomDatabase() {
    abstract fun games(): GameDao

    abstract fun slides(): SlideDao

    companion object {
        /** The file's name, the one the backup's allowlist carries (`data_extraction_rules.xml`). */
        const val NAME = "thatsthenumber.db"

        /** Every migration, in order: the builder takes them all, and the schema's test runs each. */
        val MIGRATIONS: Array<Migration> = arrayOf(Migration1To2, Migration2To3)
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

/**
 * Version 3 (Phase 4; PLANNING.md §5): Slide's games, a table of their own. Nothing else changes: the
 * other games, their moves and the milestones stay as they are.
 */
internal object Migration2To3 : Migration(2, 3) {
    private const val CREATE =
        "CREATE TABLE IF NOT EXISTS `slide_games` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
            "`mode` TEXT NOT NULL, `level` INTEGER NOT NULL, `daily_date` INTEGER, `puzzle` INTEGER, `board` TEXT, " +
            "`queue` TEXT, `goal` INTEGER, `fewest` INTEGER, `way` TEXT, `seed` INTEGER, `pushes` TEXT NOT NULL, " +
            "`status` TEXT NOT NULL, `left` INTEGER NOT NULL, `score` INTEGER NOT NULL, `top` INTEGER NOT NULL, " +
            "`started_at` INTEGER NOT NULL, `started_on` INTEGER NOT NULL, `finished_at` INTEGER, " +
            "`practice` INTEGER NOT NULL)"

    private const val INDEX =
        "CREATE UNIQUE INDEX IF NOT EXISTS `index_slide_games_mode_level_daily_date_practice` " +
            "ON `slide_games` (`mode`, `level`, `daily_date`, `practice`)"

    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(CREATE)
        db.execSQL(INDEX)
    }

    override fun migrate(connection: SQLiteConnection) {
        connection.execSQL(CREATE)
        connection.execSQL(INDEX)
    }
}
