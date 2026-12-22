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
import com.callbackdev.thatsthenumber.core.data.db.Migration2To3
import com.callbackdev.thatsthenumber.core.data.db.Migration3To4
import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.domain.daily.DayResult
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Milestone
import com.callbackdev.thatsthenumber.core.model.Operation
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.SlideStatus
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
import java.time.Instant
import java.time.LocalDate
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
 * (Phase 2), the first migration; version 3 Slide's games (Phase 4); version 4 the
 * Lattice's (Phase 5).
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
    fun `today's code takes a file of version 1 to the last, takes up a game kept in it, and plays it on`() = runTest {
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
            assertThat(database.openHelper.readableDatabase.version).isEqualTo(COMMITTED.keys.max())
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

    /** A version 2 file with a game of each kind, one over and one under way, and a milestone in it. */
    private fun fillVersion2(db: SQLiteConnection) {
        // #1's base Target won in two steps, and its base riddle with 50 tried.
        db.execSQL(
            "INSERT INTO games (id, kind, mode, level, daily_date, numbers, number, clues, helps, status, " +
                "started_at, started_on, finished_at, `left`, practice) VALUES (1, 'target', 'daily', 1, 20805, " +
                "'3 6 7 7', 55, NULL, 0, 'won', 1797625800000, 20805, 1797625900000, 0, 0)",
        )
        db.execSQL("INSERT INTO steps (game_id, position, first, operation, second) VALUES (1, 0, 2, '*', 3)")
        db.execSQL("INSERT INTO steps (game_id, position, first, operation, second) VALUES (1, 1, 1, '+', 2)")
        db.execSQL(
            "INSERT INTO games (id, kind, mode, level, daily_date, numbers, number, clues, helps, status, " +
                "started_at, started_on, finished_at, `left`, practice) VALUES (2, 'riddle', 'daily', 1, 20805, " +
                "NULL, 33, 'below:40 digits:2 tens:3 odd multiple:3 sum:6', 0, 'playing', 1797625800000, 20805, " +
                "NULL, 0, 0)",
        )
        db.execSQL("INSERT INTO attempts (game_id, position, value) VALUES (2, 0, 50)")
        db.execSQL("INSERT INTO milestones (id, unlocked_at) VALUES ('seven_in_a_row', 1797625900000)")
    }

    @Test
    fun `today's code takes a file of version 2 to the last, keeps all it held, and plays on, Slide too`() = runTest {
        helper.createDatabase(2).use(::fillVersion2)
        val database = opened()
        try {
            val now = Clock.fixed(Instant.ofEpochMilli(1_797_626_000_000), ROME)
            val games = GameRepository(database) { DailyCalendar(now) }
            assertThat(checkNotNull(games.load(1)).state.status).isEqualTo(GameStatus.WON)
            val riddle = checkNotNull(games.load(2)).state
            assertThat(riddle.moves).isEqualTo(1)
            // Played on: the riddle found, and both games won in a day.
            assertThat(games.save(2, riddle.won())).containsExactly(Milestone.BOTH_IN_A_DAY)
            assertThat(database.games().milestones().map { it.id }).containsExactly("seven_in_a_row", "both_in_a_day")
            assertThat(database.openHelper.readableDatabase.version).isEqualTo(COMMITTED.keys.max())

            // Version 3's table is there, empty, and takes a game that is taken up.
            assertThat(database.slides().everything()).isEmpty()
            val slides = SlideRepository(database) { DailyCalendar(now) }
            val problem = checkNotNull(slides.problem(Level.BASE, LocalDate.of(2026, 12, 18)))
            val won = checkNotNull(slides.load(problem)).state.alongTheWay()
            slides.save(problem, won)
            assertThat(checkNotNull(slides.load(problem)).state).isEqualTo(won)
        } finally {
            database.close()
        }
    }

    @Test
    fun `the migration from version 2 gives version 3's schema, and changes nothing else`() {
        helper.createDatabase(2).use(::fillVersion2)
        helper.runMigrationsAndValidate(3, listOf(Migration2To3)).use { db ->
            assertThat(db.list("SELECT id, status FROM games") { "${it.long("id")} ${it.text("status")}" })
                .containsExactly("1 won", "2 playing")
            assertThat(db.list("SELECT operation FROM steps ORDER BY position") { it.text("operation") })
                .containsExactly("*", "+").inOrder()
            assertThat(db.list("SELECT value FROM attempts") { it.long("value") }).containsExactly(50L)
            assertThat(db.list("SELECT id FROM milestones") { it.text("id") }).containsExactly("seven_in_a_row")
            assertThat(db.list("SELECT id FROM slide_games") { it.long("id") }).isEmpty()

            assertThat(db.list("PRAGMA table_info(`slide_games`)", ::column)).containsExactly(
                "id INTEGER",
                "mode TEXT",
                "level INTEGER",
                "daily_date INTEGER?",
                "puzzle INTEGER?",
                "board TEXT?",
                "queue TEXT?",
                "goal INTEGER?",
                "fewest INTEGER?",
                "way TEXT?",
                "seed INTEGER?",
                "pushes TEXT",
                "status TEXT",
                "left INTEGER",
                "score INTEGER",
                "top INTEGER",
                "started_at INTEGER",
                "started_on INTEGER",
                "finished_at INTEGER?",
                "practice INTEGER",
            ).inOrder()
            assertThat(db.list("PRAGMA index_list(`slide_games`)") { "${it.text("name")} unique=${it.long("unique")}" })
                .containsExactly("index_slide_games_mode_level_daily_date_practice unique=1")
            assertThat(
                db.list("PRAGMA index_info(`index_slide_games_mode_level_daily_date_practice`)") { it.text("name") },
            ).containsExactly("mode", "level", "daily_date", "practice").inOrder()
        }
    }

    /** A version 3 file: version 2's games and milestone, and a Slide game of each mode, one of them over. */
    private fun fillVersion3(db: SQLiteConnection) {
        fillVersion2(db)
        val columns = "id, mode, level, daily_date, puzzle, board, queue, goal, fewest, way, seed, pushes, status, " +
            "`left`, score, top, started_at, started_on, finished_at, practice"
        val problem = "394, '8 4 8 0 0 0 0 4 4 0 0 2 0 2 0 0', '2 4 4 2 2 2', 32, 5, 'ulull', NULL"
        val board = "720, '8 0 0 0 0 0 12 5 5 3 0 0 32 0 0 0', NULL, NULL, 5, 'ururl', NULL"
        for (
        row in listOf(
            "1, 'classic', 0, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 37, 'llll', 'playing', 0, 4, 4, " +
                "1797625800000, 20805, NULL, 0",
            "2, 'day', 0, 20805, NULL, NULL, NULL, NULL, NULL, NULL, 2581275344896, 'll', 'playing', 0, 4, 4, " +
                "1797625800000, 20805, NULL, 0",
            "3, 'problem', 1, 20805, $problem, 'ulull', 'won', 0, 84, 32, 1797625800000, 20805, 1797625900000, 0",
            "4, 'quotients', 1, 20805, $board, 'l', 'playing', 0, 0, 32, 1797625800000, 20805, NULL, 0",
        )
        ) {
            db.execSQL("INSERT INTO slide_games ($columns) VALUES ($row)")
        }
        db.execSQL("INSERT INTO milestones (id, unlocked_at) VALUES ('tile_256', 1797625900000)")
    }

    @Test
    fun `today's code takes a file of version 3 to the last, keeps all it held, and plays on, the Lattice too`() =
        runTest {
            helper.createDatabase(3).use(::fillVersion3)
            val database = opened()
            try {
                val now = Clock.fixed(Instant.ofEpochMilli(1_797_626_000_000), ROME)
                val games = GameRepository(database) { DailyCalendar(now) }
                assertThat(checkNotNull(games.load(1)).state.status).isEqualTo(GameStatus.WON)
                assertThat(games.save(2, checkNotNull(games.load(2)).state.won()))
                    .containsExactly(Milestone.BOTH_IN_A_DAY)

                // Slide's four, each played on from where it stood.
                val slides = SlideRepository(database) { DailyCalendar(now) }
                val kept = (1L..4L).map { checkNotNull(slides.load(it)).state }
                assertThat(kept.map { it.setup.mode }).isEqualTo(SlideMode.entries)
                assertThat(kept.map { it.moves }).containsExactly(4, 2, 5, 1).inOrder()
                assertThat(kept[2].status).isEqualTo(SlideStatus.WON)
                for (id in listOf(1L, 2L, 4L)) {
                    val on = kept[id.toInt() - 1].corner()
                    slides.save(id, on)
                    assertThat(checkNotNull(slides.load(id)).state).isEqualTo(on)
                }

                // Version 4's table is there, empty, and takes a grid that is taken up and solved.
                assertThat(database.lattices().everything()).isEmpty()
                val lattices = LatticeRepository(database) { DailyCalendar(now) }
                val grid = lattices.grid(36, Level.ADVANCED, 0)
                lattices.save(grid, checkNotNull(lattices.load(grid)).state.oneRight())
                val solved = checkNotNull(lattices.load(grid)).state.filled()
                assertThat(lattices.save(grid, solved)).containsExactly(Milestone.GREAT_LATTICE)
                assertThat(checkNotNull(lattices.load(grid)).state).isEqualTo(solved)
                assertThat(database.games().milestones().map { it.id })
                    .containsExactly("seven_in_a_row", "tile_256", "both_in_a_day", "great_lattice")
                assertThat(database.openHelper.readableDatabase.version).isEqualTo(COMMITTED.keys.max())
            } finally {
                database.close()
            }
        }

    @Test
    fun `the migration from version 3 gives version 4's schema, and changes nothing else`() {
        helper.createDatabase(3).use(::fillVersion3)
        helper.runMigrationsAndValidate(4, listOf(Migration3To4)).use { db ->
            assertThat(db.list("SELECT id, status FROM games") { "${it.long("id")} ${it.text("status")}" })
                .containsExactly("1 won", "2 playing")
            assertThat(db.list("SELECT operation FROM steps ORDER BY position") { it.text("operation") })
                .containsExactly("*", "+").inOrder()
            assertThat(db.list("SELECT value FROM attempts") { it.long("value") }).containsExactly(50L)
            assertThat(db.list("SELECT id FROM milestones") { it.text("id") })
                .containsExactly("seven_in_a_row", "tile_256")
            assertThat(db.list("SELECT mode, pushes FROM slide_games") { "${it.text("mode")} ${it.text("pushes")}" })
                .containsExactly("classic llll", "day ll", "problem ulull", "quotients l")
            assertThat(db.list("SELECT id FROM lattice_games") { it.long("id") }).isEmpty()

            assertThat(db.list("PRAGMA table_info(`lattice_games`)", ::column)).containsExactly(
                "id INTEGER",
                "number INTEGER",
                "level INTEGER",
                "place INTEGER",
                "grid TEXT",
                "given TEXT",
                "moves TEXT",
                "helps INTEGER",
                "status TEXT",
                "started_at INTEGER",
                "started_on INTEGER",
                "played_at INTEGER?",
                "finished_at INTEGER?",
                "practice INTEGER",
            ).inOrder()
            assertThat(
                db.list("PRAGMA index_list(`lattice_games`)") { "${it.text("name")} unique=${it.long("unique")}" },
            ).containsExactly("index_lattice_games_number_level_place_practice unique=1")
            assertThat(
                db.list("PRAGMA index_info(`index_lattice_games_number_level_place_practice`)") { it.text("name") },
            ).containsExactly("number", "level", "place", "practice").inOrder()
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
            3 to "f59d1e4be3ec61e9a9c975e947fed591",
            4 to "1edd24a486c1829ec5c8ecdc3612fbf7",
        )
    }
}
