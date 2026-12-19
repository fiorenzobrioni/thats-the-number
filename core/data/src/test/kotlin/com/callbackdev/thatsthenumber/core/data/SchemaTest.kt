package com.callbackdev.thatsthenumber.core.data

import android.content.Context
import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteStatement
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.sqlite.execSQL
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.domain.scripts.daily.DayResult
import com.callbackdev.thatsthenumber.core.domain.scripts.game.Game
import com.callbackdev.thatsthenumber.core.domain.scripts.game.Play
import com.callbackdev.thatsthenumber.core.domain.scripts.script.NumeralsScript
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.json.JSONObject
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Clock
import java.time.YearMonth

/**
 * The database is a contract (PLANNING.md §5): the schemas committed in `core/data/schemas/` are
 * the ones phones have, and today's code opens every one of them. A new version adds its number
 * and its hash to [COMMITTED], its migration to the database's list, and a test here that takes a
 * file of the version before, with something in it, through the migration.
 *
 * Room's helper checks a file against the schemas' own files, never against the code, and Room
 * writes the current version's file anew at every build: so the code is asked here for its own
 * hash, and the first release's file is opened by the builder the app uses.
 *
 * The helper is given the database's file and a driver: asked for it by name, it compares the
 * file's path with the name by its `/`, which is no separator on every machine that builds this.
 */
@RunWith(AndroidJUnit4::class)
class SchemaTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @get:Rule
    val helper = MigrationTestHelper(
        instrumentation = instrumentation,
        file = context.getDatabasePath(NAME),
        driver = AndroidSQLiteDriver(),
        databaseClass = ThatsTheNumberDatabase::class,
    )

    @After
    fun delete() {
        context.deleteDatabase(NAME)
    }

    /** The app's own way to its database, on the test's file. */
    private fun opened(): ThatsTheNumberDatabase =
        Room.databaseBuilder(context, ThatsTheNumberDatabase::class.java, NAME)
            .addMigrations(*ThatsTheNumberDatabase.MIGRATIONS)
            .allowMainThreadQueries()
            .build()

    @Test
    fun `every version's schema is the one that was committed, and the code's is the last`() {
        for ((version, hash) in COMMITTED) {
            val schema = instrumentation.context.assets
                .open("${ThatsTheNumberDatabase::class.java.name}/$version.json")
                .bufferedReader()
                .use { JSONObject(it.readText()).getJSONObject("database") }
            assertThat(schema.getInt("version")).isEqualTo(version)
            assertWithMessage("version $version's schema is a contract: a change is a new version, never an edit")
                .that(schema.getString("identityHash"))
                .isEqualTo(hash)
        }

        // What the code itself writes in a new phone's file.
        val database = Room.inMemoryDatabaseBuilder(context, ThatsTheNumberDatabase::class.java).build()
        try {
            val db = database.openHelper.readableDatabase
            val hash = db.query("SELECT identity_hash FROM room_master_table").use {
                it.moveToFirst()
                it.getString(0)
            }
            assertThat(db.version).isEqualTo(COMMITTED.keys.max())
            assertWithMessage("the entities changed: that is a new version, with its migration and its test")
                .that(hash)
                .isEqualTo(COMMITTED.getValue(db.version))
        } finally {
            database.close()
        }
    }

    @Test
    fun `today's code opens the first release's file, and takes up a game kept in it, and plays it on`() = runTest {
        helper.createDatabase(1).use { db ->
            // 18 December 2026 is epoch day 20805: Numerals' first daily, DCCXVII, with MMMDXIX played.
            db.execSQL(
                "INSERT INTO games (id, script, mode, daily_date, level, family, hidden, tiles, attempts, hard, " +
                    "status, started_at, started_on, finished_at, practice) VALUES (1, 'numerals', 'daily', 20805, " +
                    "NULL, NULL, 717, 7, 4, 0, 'playing', 1797625800000, 20805, NULL, 0)",
            )
            db.execSQL("INSERT INTO `rows` (game_id, position, kind, tiles) VALUES (1, 0, 'attempt', '6 6 6 5 2 0 2')")
        }
        val database = opened()
        try {
            val kept = checkNotNull(GameRepository(database) { DailyCalendar(Clock.systemUTC()) }.load(1))
            assertThat(kept.state.setup.hidden).isEqualTo(717L)
            assertThat(kept.state.setup.dailyNumber).isEqualTo(1)
            assertThat(kept.state.rows).containsExactly(listOf(6, 6, 6, 5, 2, 0, 2))
            assertThat(kept.state.status).isEqualTo(GameStatus.PLAYING)
            // A daily of 1.0.0 keeps no level and no Hard: it is the intermediate level, without Hard.
            assertThat(kept.state.setup.level).isEqualTo(Level.INTERMEDIATE)
            assertThat(kept.state.setup.hard).isFalse()
            assertThat(kept.practice).isEqualTo(0)

            // Version 1.10.0 plays it on, on the same schema: DCCXVII found at the second attempt.
            val repository = GameRepository(database) { DailyCalendar(Clock.systemUTC()) }
            val won = Game.play(kept.state, NumeralsScript.spell(717)) as Play.Accepted
            repository.save(1, won.state)
            val ended = checkNotNull(repository.load(1))
            assertThat(ended.state.status).isEqualTo(GameStatus.WON)
            assertThat(ended.state.rows).hasSize(2)
            // And it is the day's result in the calendar and the streak's first day.
            val month = repository.month(YearMonth.of(2026, 12)).first().single()
            assertThat(month.result).isEqualTo(DayResult.FOUND)
            assertThat(month.counts).isTrue()
            assertThat(database.openHelper.readableDatabase.version).isEqualTo(1)
        } finally {
            database.close()
        }
    }

    @Test
    fun `the tables are the plan's - their columns, the unique index, the rows that go with their game`() {
        helper.createDatabase(1).use { db ->
            assertThat(db.list("PRAGMA table_info(`games`)", ::column)).containsExactly(
                "id INTEGER",
                "script TEXT",
                "mode TEXT",
                "daily_date INTEGER?",
                "level INTEGER?",
                "family TEXT?",
                "hidden INTEGER",
                "tiles INTEGER",
                "attempts INTEGER",
                "hard INTEGER",
                "status TEXT",
                "started_at INTEGER",
                "started_on INTEGER",
                "finished_at INTEGER?",
                "practice INTEGER",
            ).inOrder()
            assertThat(db.list("PRAGMA table_info(`rows`)", ::column)).containsExactly(
                "game_id INTEGER",
                "position INTEGER",
                "kind TEXT",
                "tiles TEXT",
            ).inOrder()

            val index = db.list("PRAGMA index_list(`games`)") { "${it.text("name")} unique=${it.long("unique")}" }
            assertThat(index).containsExactly("index_games_script_daily_date_practice unique=1")
            assertThat(db.list("PRAGMA index_info(`index_games_script_daily_date_practice`)") { it.text("name") })
                .containsExactly("script", "daily_date", "practice")
                .inOrder()
            val key = db.list("PRAGMA foreign_key_list(`rows`)") {
                "${it.text("from")} -> ${it.text("table")}.${it.text("to")}, on delete ${it.text("on_delete")}"
            }
            assertThat(key).containsExactly("game_id -> games.id, on delete CASCADE")
        }
    }

    /** A column as the file has it: its name, its type, and a question mark where NULL is allowed. */
    private fun column(row: Row): String =
        "${row.text("name")} ${row.text("type")}${if (row.long("notnull") == 1L) "" else "?"}"

    /** A row of a query's answer, read by its columns' names. */
    private class Row(private val statement: SQLiteStatement) {
        private val names = statement.getColumnNames()

        fun text(column: String): String = statement.getText(names.indexOf(column))

        fun long(column: String): Long = statement.getLong(names.indexOf(column))
    }

    private fun <T> SQLiteConnection.list(sql: String, read: (Row) -> T): List<T> = prepare(sql).use { statement ->
        buildList {
            val row = Row(statement)
            while (statement.step()) add(read(row))
        }
    }

    private companion object {
        const val NAME = "schema-test.db"

        /** Every version's identity hash, as Room wrote it in the schema that was committed. */
        val COMMITTED = mapOf(1 to "3245bc1896c20d2148c21d5da8af02fc")
    }
}
