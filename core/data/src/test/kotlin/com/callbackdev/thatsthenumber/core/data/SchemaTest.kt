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
import com.callbackdev.thatsthenumber.core.data.db.Migration1To2
import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.domain.daily.DayResult
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Operation
import com.callbackdev.thatsthenumber.core.model.TargetState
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
 * hash, and a file of version 1 is opened by the builder the app uses. Version 1 was written anew
 * for the two games before any release (PLANNING.md §5, Open 28); version 2 adds the milestones
 * (Phase 2), the first migration.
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
    fun `today's code takes a file of version 1 to version 2, takes up a game kept in it, and plays it on`() = runTest {
        helper.createDatabase(1).use { db ->
            // 18 December 2026 is epoch day 20805: the base Target of #1, 3 6 7 7 → 55, with 7 × 7 played.
            db.execSQL(
                "INSERT INTO games (id, kind, mode, level, daily_date, numbers, number, clues, helps, status, " +
                    "started_at, started_on, finished_at, `left`, practice) VALUES (1, 'target', 'daily', 1, 20805, " +
                    "'3 6 7 7', 55, NULL, 1, 'playing', 1797625800000, 20805, NULL, 0, 0)",
            )
            db.execSQL("INSERT INTO steps (game_id, position, first, operation, second) VALUES (1, 0, 2, '*', 3)")
            // And its base riddle, hiding 33, with 50 tried.
            db.execSQL(
                "INSERT INTO games (id, kind, mode, level, daily_date, numbers, number, clues, helps, status, " +
                    "started_at, started_on, finished_at, `left`, practice) VALUES (2, 'riddle', 'daily', 1, 20805, " +
                    "NULL, 33, 'below:40 digits:2 tens:3 odd multiple:3 sum:6', 0, 'playing', 1797625800000, 20805, " +
                    "NULL, 0, 0)",
            )
            db.execSQL("INSERT INTO attempts (game_id, position, value) VALUES (2, 0, 50)")
        }
        val database = opened()
        try {
            val repository = GameRepository(database) { DailyCalendar(Clock.systemUTC()) }
            val target = checkNotNull(repository.load(1)).state as TargetState
            assertThat(target.setup.dailyNumber).isEqualTo(1)
            assertThat(target.setup.level).isEqualTo(Level.BASE)
            assertThat(target.table).containsExactly(3, 6, 49).inOrder()
            assertThat(target.helps).isEqualTo(1)
            assertThat(target.status).isEqualTo(GameStatus.PLAYING)

            // Played on: 49 + 6 = 55.
            repository.save(1, target.step(1, Operation.PLUS, 2))
            assertThat(checkNotNull(repository.load(1)).state.status).isEqualTo(GameStatus.WON)
            val riddle = checkNotNull(repository.load(2)).state
            assertThat(riddle.moves).isEqualTo(1)
            // And it is the day's result in the calendar and the streak's first day.
            val month = repository.month(YearMonth.of(2026, 12)).first()
            assertThat(month.map { it.kind to it.result })
                .containsExactly(GameKind.TARGET to DayResult.WON, GameKind.RIDDLE to DayResult.UNDER_WAY)
                .inOrder()
            assertThat(month.first().counts).isTrue()
            assertThat(database.openHelper.readableDatabase.version).isEqualTo(2)
            // Version 2's table is there, empty: the game won reaches no milestone yet.
            assertThat(database.games().milestones()).isEmpty()
        } finally {
            database.close()
        }
    }

    @Test
    fun `the migration from version 1 gives version 2's schema, and keeps every game and move`() {
        helper.createDatabase(1).use { db ->
            db.execSQL(
                "INSERT INTO games (id, kind, mode, level, daily_date, numbers, number, clues, helps, status, " +
                    "started_at, started_on, finished_at, `left`, practice) VALUES (1, 'riddle', 'free', 1, NULL, " +
                    "NULL, 84, 'above:60 not_multiple:5', 0, 'lost', 1797625800000, 20805, 1797626800000, 1, 0)",
            )
            db.execSQL("INSERT INTO attempts (game_id, position, value) VALUES (1, 0, 50)")
        }
        helper.runMigrationsAndValidate(2, listOf(Migration1To2)).use { db ->
            assertThat(db.list("SELECT id, status, `left` FROM games") { "${it.long("id")} ${it.text("status")}" })
                .containsExactly("1 lost")
            assertThat(db.list("SELECT value FROM attempts") { it.long("value") }).containsExactly(50L)
            assertThat(db.list("PRAGMA table_info(`milestones`)", ::column))
                .containsExactly("id TEXT", "unlocked_at INTEGER").inOrder()
            assertThat(db.list("SELECT id FROM milestones") { it.text("id") }).isEmpty()
        }
    }

    @Test
    fun `the tables are the plan's - their columns, the unique index, the moves that go with their game`() {
        helper.createDatabase(1).use { db ->
            assertThat(db.list("PRAGMA table_info(`games`)", ::column)).containsExactly(
                "id INTEGER",
                "kind TEXT",
                "mode TEXT",
                "level INTEGER",
                "daily_date INTEGER?",
                "numbers TEXT?",
                "number INTEGER",
                "clues TEXT?",
                "helps INTEGER",
                "status TEXT",
                "started_at INTEGER",
                "started_on INTEGER",
                "finished_at INTEGER?",
                "left INTEGER",
                "practice INTEGER",
            ).inOrder()
            assertThat(db.list("PRAGMA table_info(`steps`)", ::column)).containsExactly(
                "game_id INTEGER",
                "position INTEGER",
                "first INTEGER",
                "operation TEXT",
                "second INTEGER",
            ).inOrder()
            assertThat(db.list("PRAGMA table_info(`attempts`)", ::column)).containsExactly(
                "game_id INTEGER",
                "position INTEGER",
                "value INTEGER",
            ).inOrder()

            val index = db.list("PRAGMA index_list(`games`)") { "${it.text("name")} unique=${it.long("unique")}" }
            assertThat(index).containsExactly("index_games_kind_level_daily_date_practice unique=1")
            assertThat(db.list("PRAGMA index_info(`index_games_kind_level_daily_date_practice`)") { it.text("name") })
                .containsExactly("kind", "level", "daily_date", "practice")
                .inOrder()
            for (table in listOf("steps", "attempts")) {
                val key = db.list("PRAGMA foreign_key_list(`$table`)") {
                    "${it.text("from")} -> ${it.text("table")}.${it.text("to")}, on delete ${it.text("on_delete")}"
                }
                assertThat(key).containsExactly("game_id -> games.id, on delete CASCADE")
            }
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
        val COMMITTED = mapOf(
            1 to "2329b90d88e06c6a5fbfafd181e15c03",
            2 to "ac64f14a54a29535e60c4f9e022ce0fc",
        )
    }
}
