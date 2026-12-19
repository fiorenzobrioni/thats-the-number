package com.callbackdev.thatsthenumber.core.data

import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import com.callbackdev.thatsthenumber.core.data.db.GameEntity
import com.callbackdev.thatsthenumber.core.data.db.RowEntity
import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.domain.scripts.daily.Dailies
import com.callbackdev.thatsthenumber.core.domain.scripts.game.Game
import com.callbackdev.thatsthenumber.core.domain.scripts.game.Play
import com.callbackdev.thatsthenumber.core.domain.scripts.script.NumeralsScript
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.scripts.Family
import com.callbackdev.thatsthenumber.core.model.scripts.GameState
import com.callbackdev.thatsthenumber.core.model.scripts.Mark
import com.callbackdev.thatsthenumber.core.model.scripts.Refusal
import com.callbackdev.thatsthenumber.core.model.scripts.Script
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * The games kept (PLANNING.md §4.3, §5): saved after every row, taken up where they were, one
 * counted game a script a date. The numbers are the first dailies', the reference's
 * (`tools/reference/daily.py`): on 18 December 2026 Factors hides 20 230 = 2 · 5 · 7 · 17 · 17,
 * Digits 3969, a square, and Numerals 717 = DCCXVII.
 */
@RunWith(AndroidJUnit4::class)
class GameRepositoryTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val rome = ZoneId.of("Europe/Rome")
    private val tokyo = ZoneId.of("Asia/Tokyo")
    private val first = LocalDate.of(2026, 12, 18)
    private var clock: Clock = at("2026-12-18T21:30")
    private lateinit var database: ThatsTheNumberDatabase

    private fun at(text: String, zone: ZoneId = rome): Clock =
        Clock.fixed(LocalDateTime.parse(text).atZone(zone).toInstant(), zone)

    @Before
    fun open() {
        database = Room.inMemoryDatabaseBuilder(context, ThatsTheNumberDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun close() = database.close()

    /** A fresh repository on [database], reading the time the test has set: the app opened again. */
    private fun repository(database: ThatsTheNumberDatabase = this.database) =
        GameRepository(database) { DailyCalendar(clock) }

    private fun played(state: GameState, row: List<Int>): Play.Accepted = Game.play(state, row) as Play.Accepted

    private fun numeral(number: Long): List<Int> = NumeralsScript.spell(number)

    /** What a call was refused with; null when it went through. */
    private suspend fun refusal(call: suspend () -> Unit): Throwable? = try {
        call()
        null
    } catch (failure: IllegalArgumentException) {
        failure
    } catch (failure: IllegalStateException) {
        failure
    }

    private fun count(table: String): Int =
        database.openHelper.readableDatabase.query("SELECT COUNT(*) FROM `$table`").use {
            it.moveToFirst()
            it.getInt(0)
        }

    private suspend fun entity(id: Long): GameEntity = checkNotNull(database.games().game(id)).game

    private suspend fun storedRows(id: Long): List<String> =
        checkNotNull(database.games().game(id)).rows.sortedBy { it.position }.map { "${it.kind}: ${it.tiles}" }

    @Test
    fun `a daily is saved row by row and read back, to its end`() = runTest {
        val id = repository().dailyGame(Script.NUMERALS, first)
        val start = checkNotNull(repository().load(id))
        assertThat(start.id).isEqualTo(id)
        assertThat(start.state).isEqualTo(Game.start(checkNotNull(Dailies.of(Script.NUMERALS, first))))
        assertThat(start.state.setup.hidden).isEqualTo(717L)
        assertThat(start.state.setup.dailyNumber).isEqualTo(1)
        assertThat(start.startedOn).isEqualTo(first)
        assertThat(entity(id).status).isEqualTo("playing")

        // MMMDXIX against DCCXVII: saved, and the app closed in the middle.
        val one = played(start.state, numeral(3519))
        repository().save(id, one.state)
        val again = checkNotNull(repository().load(id))
        assertThat(again.state).isEqualTo(one.state)
        assertThat(Game.marks(again.state).single()).isEqualTo(one.marks)
        assertThat(again.state.status).isEqualTo(GameStatus.PLAYING)
        assertThat(entity(id).status).isEqualTo("playing")
        assertThat(entity(id).finishedAt).isNull()

        val two = played(again.state, numeral(1518))
        repository().save(id, two.state)
        val won = played(checkNotNull(repository().load(id)).state, numeral(717))
        repository().save(id, won.state)

        val finished = checkNotNull(repository().load(id))
        assertThat(finished.state).isEqualTo(won.state)
        assertThat(finished.state.status).isEqualTo(GameStatus.WON)
        assertThat(finished.state.attemptsUsed).isEqualTo(3)
        assertThat(Game.marks(finished.state).last()).containsExactlyElementsIn(List(7) { Mark.RIGHT })
        assertThat(entity(id).status).isEqualTo("won")
        assertThat(entity(id).finishedAt).isEqualTo(clock.millis())
        // What the phone holds: the rows as they were played, a letter by its place in IVXLCDM.
        assertThat(storedRows(id)).containsExactly(
            "attempt: 6 6 6 5 2 0 2",
            "attempt: 6 5 2 1 0 0 0",
            "attempt: 5 4 4 2 1 0 0",
        ).inOrder()
    }

    @Test
    fun `each script's daily is kept as its own - a family, a row put in order, a zero`() = runTest {
        val factors = repository().dailyGame(Script.FACTORS, first)
        val digits = repository().dailyGame(Script.DIGITS, first)
        assertThat(entity(factors).family).isNull()
        assertThat(entity(factors).hidden).isEqualTo(20_230L)
        assertThat(entity(digits).family).isEqualTo("squares")
        assertThat(entity(digits).hidden).isEqualTo(3969L)

        // Typed out of order: Factors keeps the row as it was played, ascending.
        val typed = played(checkNotNull(repository().load(factors)).state, listOf(11, 2, 23, 3, 5))
        repository().save(factors, typed.state)
        assertThat(storedRows(factors)).containsExactly("attempt: 2 3 5 11 23")
        assertThat(checkNotNull(repository().load(factors)).state).isEqualTo(typed.state)

        val square = played(checkNotNull(repository().load(digits)).state, listOf(1, 0, 2, 4))
        repository().save(digits, square.state)
        assertThat(storedRows(digits)).containsExactly("attempt: 1 0 2 4")
        val kept = checkNotNull(repository().load(digits))
        assertThat(kept.state.setup.family).isEqualTo(Family.SQUARES)
        assertThat(kept.state).isEqualTo(square.state)
        assertThat(Game.marks(kept.state).single()).isEqualTo(square.marks)
    }

    @Test
    fun `a game that ends without its number is kept as missed`() = runTest {
        val id = repository().dailyGame(Script.NUMERALS, first)
        var state = checkNotNull(repository().load(id)).state
        for (number in listOf(3519L, 1518L, 1217L, 335L)) {
            state = played(state, numeral(number)).state
            repository().save(id, state)
        }
        val lost = checkNotNull(repository().load(id))
        assertThat(lost.state.status).isEqualTo(GameStatus.LOST)
        assertThat(lost.state.attemptsLeft).isEqualTo(0)
        assertThat(entity(id).status).isEqualTo("lost")
        assertThat(entity(id).finishedAt).isEqualTo(clock.millis())
        assertThat(Game.play(lost.state, numeral(717))).isEqualTo(Play.Refused(Refusal.Finished))
    }

    @Test
    fun `a script has one counted game a date, whoever asks and however often`() = runTest {
        val id = repository().dailyGame(Script.DIGITS, first)
        assertThat(repository().dailyGame(Script.DIGITS, first)).isEqualTo(id)
        // The start page and the game page asking at once.
        val asked = List(12) { async { repository().dailyGame(Script.DIGITS, first) } }.awaitAll()
        assertThat(asked.toSet()).containsExactly(id)

        val others = listOf(Script.FACTORS, Script.NUMERALS).map { repository().dailyGame(it, first) }
        assertThat((others + id).toSet()).hasSize(3)
    }

    @Test
    fun `the unique index refuses a second counted game, and lets a replay and another date be`() = runTest {
        val id = repository().dailyGame(Script.DIGITS, first)
        val counted = entity(id)

        assertThrows(SQLiteConstraintException::class.java) {
            database.openHelper.writableDatabase.execSQL(
                "INSERT INTO games (script, mode, daily_date, hidden, tiles, attempts, hard, status, started_at, " +
                    "started_on, practice) SELECT script, mode, daily_date, hidden, tiles, attempts, hard, status, " +
                    "started_at, started_on, practice FROM games WHERE id = $id",
            )
        }
        val second = runCatching { database.games().insertGame(counted.copy(id = 0, hidden = 1024L)) }
        assertThat(second.exceptionOrNull()).isInstanceOf(SQLiteConstraintException::class.java)
        assertThat(count("games")).isEqualTo(1)

        // Phase 2's replays of a finished day, and every other date and script, are other games.
        val replay = database.games().insertGame(counted.copy(id = 0, practice = 1))
        val nextDay = database.games().insertGame(counted.copy(id = 0, dailyDate = first.toEpochDay() + 1))
        val other = database.games().insertGame(counted.copy(id = 0, script = "numerals"))
        assertThat(setOf(id, replay, nextDay, other)).hasSize(4)
        // The counted game is still the one that is given.
        assertThat(repository().dailyGame(Script.DIGITS, first)).isEqualTo(id)
        assertThat(checkNotNull(repository().load(id)).state.rows).isEmpty()
    }

    @Test
    fun `a game is taken up after the process is gone, from the file alone`() = runTest {
        val name = "taken-up.db"
        context.deleteDatabase(name)
        fun opened() = Room.databaseBuilder(context, ThatsTheNumberDatabase::class.java, name)
            .addMigrations(*ThatsTheNumberDatabase.MIGRATIONS)
            .allowMainThreadQueries()
            .build()

        val before = opened()
        val id = repository(before).dailyGame(Script.FACTORS, first)
        val one = played(checkNotNull(repository(before).load(id)).state, listOf(2, 3, 5, 7, 11))
        repository(before).save(id, one.state)
        val two = played(one.state, listOf(2, 5, 7, 13, 17))
        repository(before).save(id, two.state)
        // Nothing of the game is left in memory: the database is closed, and opened anew from its file.
        before.close()

        val after = opened()
        try {
            // A day later: the game begun is found by its script and its date, and it is still its own day's.
            clock = at("2026-12-19T08:00")
            assertThat(repository(after).dailyGame(Script.FACTORS, first)).isEqualTo(id)
            val taken = checkNotNull(repository(after).load(id))
            assertThat(taken.state).isEqualTo(two.state)
            assertThat(Game.marks(taken.state)).containsExactly(one.marks, two.marks).inOrder()
            assertThat(Game.keys(taken.state)).isEqualTo(Game.keys(two.state))
            assertThat(taken.startedOn).isEqualTo(first)

            val won = played(taken.state, listOf(2, 5, 7, 17, 17))
            repository(after).save(id, won.state)
            assertThat(checkNotNull(repository(after).load(id)).state.status).isEqualTo(GameStatus.WON)
        } finally {
            after.close()
            context.deleteDatabase(name)
        }
    }

    @Test
    fun `a game begun before midnight stays its own day's, and the new day has its own`() = runTest {
        clock = at("2026-12-18T23:58")
        val begun = clock.millis()
        val id = repository().dailyGame(Script.NUMERALS, first)
        val one = played(checkNotNull(repository().load(id)).state, numeral(3519))
        repository().save(id, one.state)

        clock = at("2026-12-19T00:05")
        val won = played(checkNotNull(repository().load(id)).state, numeral(717))
        repository().save(id, won.state)
        val kept = checkNotNull(repository().load(id))
        assertThat(kept.state.setup.date).isEqualTo(first)
        assertThat(kept.state.setup.dailyNumber).isEqualTo(1)
        assertThat(kept.startedOn).isEqualTo(first)
        assertThat(entity(id).startedAt).isEqualTo(begun)
        assertThat(entity(id).finishedAt).isEqualTo(clock.millis())

        val next = repository().dailyGame(Script.NUMERALS, first.plusDays(1))
        assertThat(next).isNotEqualTo(id)
        val tomorrow = checkNotNull(repository().load(next))
        assertThat(tomorrow.state.setup.hidden).isEqualTo(3519L)
        assertThat(tomorrow.state.setup.dailyNumber).isEqualTo(2)
        assertThat(tomorrow.startedOn).isEqualTo(first.plusDays(1))
    }

    @Test
    fun `the date a game is started on is the phone's own, in the zone it is in`() = runTest {
        // 23:30 in Rome is 07:30 of the 19th in Tokyo: the same instant, another local date.
        clock = at("2026-12-19T07:30", tokyo)
        val late = repository().dailyGame(Script.DIGITS, first)
        assertThat(entity(late).startedAt).isEqualTo(at("2026-12-18T23:30").millis())
        assertThat(checkNotNull(repository().load(late)).startedOn).isEqualTo(first.plusDays(1))
        assertThat(checkNotNull(repository().load(late)).state.setup.date).isEqualTo(first)
        // Read again in another zone, it is the date that was written, not the instant's.
        clock = at("2026-12-20T10:00")
        assertThat(checkNotNull(repository().load(late)).startedOn).isEqualTo(first.plusDays(1))
    }

    @Test
    fun `no game is begun for a day that has not come, or for one before the first daily`() = runTest {
        assertThat(refusal { repository().dailyGame(Script.FACTORS, first.plusDays(1)) })
            .hasMessageThat().contains("has not come")

        clock = at("2026-12-17T12:00")
        assertThat(refusal { repository().dailyGame(Script.FACTORS, first.minusDays(1)) })
            .hasMessageThat().contains("no daily")
        assertThat(refusal { repository().dailyGame(Script.FACTORS, first) }).hasMessageThat().contains("has not come")
        assertThat(count("games")).isEqualTo(0)
    }

    @Test
    fun `the clock set back - a game already begun is given back, the same`() = runTest {
        val id = repository().dailyGame(Script.NUMERALS, first)
        val one = played(checkNotNull(repository().load(id)).state, numeral(1518))
        repository().save(id, one.state)

        clock = at("2026-12-17T12:00")
        assertThat(repository().dailyGame(Script.NUMERALS, first)).isEqualTo(id)
        assertThat(checkNotNull(repository().load(id)).state).isEqualTo(one.state)
    }

    @Test
    fun `a game keeps the number it was begun with, whatever the order says now`() = runTest {
        // A game of the first daily begun when the order gave another number: CLXIX, five tiles.
        val id = database.games().insertGame(
            GameEntity(
                script = "numerals",
                mode = "daily",
                dailyDate = first.toEpochDay(),
                level = null,
                family = null,
                hidden = 169L,
                tiles = 5,
                attempts = 4,
                hard = false,
                status = "playing",
                startedAt = clock.millis(),
                startedOn = first.toEpochDay(),
                finishedAt = null,
                practice = 0,
            ),
        )
        assertThat(repository().dailyGame(Script.NUMERALS, first)).isEqualTo(id)
        val kept = checkNotNull(repository().load(id))
        assertThat(kept.state.setup.hidden).isEqualTo(169L)
        assertThat(kept.state.setup.tiles).isEqualTo(5)
        assertThat(kept.state.setup.mode).isEqualTo(GameMode.DAILY)

        val won = played(kept.state, numeral(169))
        repository().save(id, won.state)
        assertThat(checkNotNull(repository().load(id)).state.status).isEqualTo(GameStatus.WON)
    }

    @Test
    fun `saving twice changes nothing, and a row is never written over`() = runTest {
        val id = repository().dailyGame(Script.NUMERALS, first)
        val start = checkNotNull(repository().load(id)).state
        val one = played(start, numeral(3519)).state
        repository().save(id, one)
        repository().save(id, one)
        assertThat(storedRows(id)).containsExactly("attempt: 6 6 6 5 2 0 2")

        // Two rows not saved yet are saved together.
        val three = played(played(one, numeral(1518)).state, numeral(717)).state
        repository().save(id, three)
        assertThat(checkNotNull(repository().load(id)).state).isEqualTo(three)
        val finishedAt = entity(id).finishedAt
        clock = at("2026-12-18T22:45")
        repository().save(id, three)
        assertThat(entity(id).finishedAt).isEqualTo(finishedAt)
        assertThat(storedRows(id)).hasSize(3)
    }

    @Test
    fun `a state that is not the game's own is not saved`() = runTest {
        val numerals = repository().dailyGame(Script.NUMERALS, first)
        val digits = repository().dailyGame(Script.DIGITS, first)
        val start = checkNotNull(repository().load(numerals)).state
        repository().save(numerals, played(start, numeral(3519)).state)

        // A state from before the row kept, another first row than it, another game's state, no game at all.
        assertThat(refusal { repository().save(numerals, start) }).hasMessageThat().contains("other rows")
        assertThat(refusal { repository().save(numerals, played(start, numeral(1518)).state) })
            .hasMessageThat().contains("other rows")
        assertThat(refusal { repository().save(digits, start) }).hasMessageThat().contains("another game")
        assertThat(refusal { repository().save(99, start) }).hasMessageThat().contains("no game 99")
        assertThat(storedRows(numerals)).containsExactly("attempt: 6 6 6 5 2 0 2")
        assertThat(storedRows(digits)).isEmpty()
    }

    @Test
    fun `a game's rows go with it`() = runTest {
        val id = repository().dailyGame(Script.NUMERALS, first)
        repository().save(id, played(checkNotNull(repository().load(id)).state, numeral(3519)).state)
        assertThat(count("rows")).isEqualTo(1)
        // A row cannot be without its game.
        assertThrows(SQLiteConstraintException::class.java) {
            database.openHelper.writableDatabase.execSQL(
                "INSERT INTO `rows` (game_id, position, kind, tiles) VALUES (99, 0, 'attempt', '1 0 2 4')",
            )
        }
        database.openHelper.writableDatabase.execSQL("DELETE FROM games WHERE id = $id")
        assertThat(count("rows")).isEqualTo(0)
        assertThat(repository().load(id)).isNull()
    }

    @Test
    fun `a script's game of a date is seen as it is begun and as each row is saved`() = runTest {
        val repository = repository()
        repository.daily(Script.DIGITS, first).test {
            assertThat(awaitItem()).isNull()

            val id = repository.dailyGame(Script.DIGITS, first)
            val begun = checkNotNull(awaitItem())
            assertThat(begun.id).isEqualTo(id)
            assertThat(begun.state.rows).isEmpty()

            // Another script's game, and another date's, are not this one's news.
            repository.dailyGame(Script.NUMERALS, first)
            val one = played(begun.state, listOf(1, 0, 2, 4)).state
            repository.save(id, one)
            assertThat(checkNotNull(awaitItem()).state).isEqualTo(one)

            val won = played(one, listOf(3, 9, 6, 9)).state
            repository.save(id, won)
            assertThat(checkNotNull(awaitItem()).state.status).isEqualTo(GameStatus.WON)
            cancelAndIgnoreRemainingEvents()
        }
        repository.game(99).test {
            assertThat(awaitItem()).isNull()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `a day's games are seen by their script - none, under way, found, missed`() = runTest {
        val repository = repository()
        repository.dailies(first).test {
            assertThat(awaitItem()).isEmpty()

            val digits = repository.dailyGame(Script.DIGITS, first)
            assertThat(awaitItem().keys).containsExactly(Script.DIGITS)

            val won = played(checkNotNull(repository.load(digits)).state, listOf(3, 9, 6, 9)).state
            repository.save(digits, won)
            assertThat(awaitItem().getValue(Script.DIGITS).state.status).isEqualTo(GameStatus.WON)

            repository.dailyGame(Script.FACTORS, first)
            val day = awaitItem()
            assertThat(day.keys).containsExactly(Script.DIGITS, Script.FACTORS)
            assertThat(day.getValue(Script.FACTORS).state.status).isEqualTo(GameStatus.PLAYING)
            assertThat(day.getValue(Script.DIGITS).state.attemptsUsed).isEqualTo(1)
            cancelAndIgnoreRemainingEvents()
        }
        // Another day's page shows nothing of this one.
        clock = at("2026-12-19T09:00")
        repository.dailies(first.plusDays(1)).test {
            assertThat(awaitItem()).isEmpty()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `what cannot be a game is an error, never a game made up`() = runTest {
        val counted = entity(repository().dailyGame(Script.DIGITS, first))
        var replays = 0

        /** A game written by other hands than the repository's, with its rows, and what reading it says. */
        suspend fun read(game: GameEntity, vararg rows: String): Throwable? {
            val id = database.games().insertGame(game.copy(id = 0, practice = ++replays))
            rows.forEachIndexed { position, tiles ->
                database.games().insertRow(RowEntity(id, position, Stored.ATTEMPT, tiles))
            }
            return refusal { repository().load(id) }
        }
        assertThat(read(counted, "1 0 2 4")).isNull()
        assertThat(read(counted.copy(dailyDate = null))).hasMessageThat().contains("without its date")
        assertThat(read(counted.copy(script = "runes"))).hasMessageThat().contains("runes")
        assertThat(read(counted.copy(mode = "DAILY"))).hasMessageThat().contains("DAILY")
        assertThat(read(counted.copy(family = "cubes"))).hasMessageThat().contains("cubes")
        // Digits without its family, a number outside it, a number of another length.
        assertThat(read(counted.copy(family = null))).isInstanceOf(IllegalArgumentException::class.java)
        assertThat(read(counted.copy(hidden = 3970L))).hasMessageThat().contains("3970")
        assertThat(read(counted.copy(hidden = 961L))).hasMessageThat().contains("961")
        // A short row, a tile that is no number, a tile that is no key, a row after the end.
        assertThat(read(counted, "1 0 2")).hasMessageThat().contains("3 tiles")
        assertThat(read(counted, "1 0 2 x")).hasMessageThat().contains("1 0 2 x")
        assertThat(read(counted, "1 0 2 11")).hasMessageThat().contains("not a key")
        assertThat(read(counted, "3 9 6 9", "1 0 2 4")).hasMessageThat().contains("was over")
    }
}
