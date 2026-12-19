package com.callbackdev.thatsthenumber.core.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import com.callbackdev.thatsthenumber.core.data.db.GameEntity
import com.callbackdev.thatsthenumber.core.data.db.RowEntity
import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.domain.scripts.game.Game
import com.callbackdev.thatsthenumber.core.domain.scripts.game.Play
import com.callbackdev.thatsthenumber.core.domain.scripts.level.FreePlay
import com.callbackdev.thatsthenumber.core.domain.scripts.level.Levels
import com.callbackdev.thatsthenumber.core.domain.scripts.script.NumberScript
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.scripts.GameState
import com.callbackdev.thatsthenumber.core.model.scripts.Script
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Clock
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * Free play kept (PLANNING.md §4.14, §5): a script's one free game under way, the n-th number of
 * its level, a number given way or left. The numbers are `tools/reference/free.py`'s: at Factors'
 * base level the first free games hide 875 = 5 · 5 · 5 · 7, then 5929 = 7 · 7 · 11 · 11.
 */
@RunWith(AndroidJUnit4::class)
class FreeGamesTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val rome = ZoneId.of("Europe/Rome")
    private var clock: Clock = Clock.fixed(LocalDateTime.parse("2026-12-20T10:15").atZone(rome).toInstant(), rome)
    private lateinit var database: ThatsTheNumberDatabase

    @Before
    fun open() {
        database = Room.inMemoryDatabaseBuilder(context, ThatsTheNumberDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun close() = database.close()

    private fun repository() = GameRepository(database) { DailyCalendar(clock) }

    private suspend fun load(id: Long): SavedGame = checkNotNull(repository().load(id))

    private suspend fun entity(id: Long): GameEntity = checkNotNull(database.games().game(id)).game

    private fun count(sql: String): Int = database.openHelper.readableDatabase.query(sql).use {
        it.moveToFirst()
        it.getInt(0)
    }

    /** One row played and saved: [row] if given, else the hidden number's own, which wins. */
    private suspend fun play(id: Long, row: List<Int>? = null): GameState {
        val state = load(id).state
        val played = Game.play(state, row ?: NumberScript.of(state.setup).spell(state.setup.hidden)) as Play.Accepted
        repository().save(id, played.state)
        return played.state
    }

    /** A row of the game's level that is well written and is not the hidden number: a miss. */
    private fun miss(state: GameState): List<Int> {
        val setup = state.setup
        val rules = Levels.of(setup.script, setup.level)
        val numbers = rules.pools.first { it.family == setup.family }.pool.numbers
        val other = numbers.first { it != setup.hidden && rules.numberScript.spell(it).size == setup.tiles }
        return rules.numberScript.spell(other)
    }

    @Test
    fun `a free game at each level of each script is begun, played to its end, and the next is the n-th after it`() =
        runTest {
            for (script in Script.entries) {
                for (level in Level.entries) {
                    for (n in 0..1) {
                        val begun = repository().freeGame(script, level, hard = false)
                        assertThat(begun).isInstanceOf(Free.Begun::class.java)
                        val kept = load(begun.id)
                        assertThat(kept.state).isEqualTo(Game.start(FreePlay.setup(script, level, n)))
                        assertThat(kept.state.setup.mode).isEqualTo(GameMode.FREE)
                        assertThat(kept.startedOn).isEqualTo(LocalDate.of(2026, 12, 20))
                        val entity = entity(begun.id)
                        assertThat(entity.mode).isEqualTo("free")
                        assertThat(entity.level).isEqualTo(Stored.of(level))
                        assertThat(entity.dailyDate).isNull()
                        assertThat(entity.practice).isEqualTo(0)

                        assertThat(play(begun.id).status).isEqualTo(GameStatus.WON)
                        assertThat(load(begun.id).state.status).isEqualTo(GameStatus.WON)
                        assertThat(entity(begun.id).status).isEqualTo("won")
                    }
                }
            }
            assertThat(count("SELECT COUNT(*) FROM games")).isEqualTo(18)
            assertThat(load(1).state.setup.hidden).isEqualTo(875L)
            assertThat(load(2).state.setup.hidden).isEqualTo(5929L)
        }

    @Test
    fun `one free game is under way a script, taken up whatever the level asked`() = runTest {
        val base = repository().freeGame(Script.FACTORS, Level.BASE, hard = false)
        val asked = repository().freeGame(Script.FACTORS, Level.ADVANCED, hard = true)
        assertThat(asked).isEqualTo(Free.UnderWay(base.id))
        assertThat(load(base.id).state.setup.level).isEqualTo(Level.BASE)
        assertThat(load(base.id).state.setup.hard).isFalse()
        // Another script has its own.
        val numerals = repository().freeGame(Script.NUMERALS, Level.ADVANCED, hard = true)
        assertThat(numerals).isInstanceOf(Free.Begun::class.java)
        assertThat(load(numerals.id).state.setup.hard).isTrue()
        assertThat(load(numerals.id).state.setup.hidden).isEqualTo(1891L)
    }

    @Test
    fun `the same n is drawn once, by two touches at once`() = runTest {
        val asked = List(8) { async { repository().freeGame(Script.DIGITS, Level.BASE, hard = false) } }.awaitAll()
        assertThat(asked.map { it.id }.toSet()).hasSize(1)
        assertThat(asked.count { it is Free.Begun }).isEqualTo(1)
        assertThat(count("SELECT COUNT(*) FROM games")).isEqualTo(1)
        assertThat(load(asked.first().id).state.setup.hidden).isEqualTo(729L)

        val drawn = List(8) { async { repository().newFreeGame(Script.DIGITS, Level.BASE, hard = false) } }.awaitAll()
        assertThat(drawn.all { it is NewFree.Drawn }).isTrue()
        assertThat(count("SELECT COUNT(*) FROM games")).isEqualTo(1)
        // Each gave way untried before the next: the number is the first again.
        val kept = repository().freeGame(Script.DIGITS, Level.BASE, hard = false)
        assertThat(kept).isInstanceOf(Free.UnderWay::class.java)
        assertThat(kept.id).isIn(drawn.map { it.id })
        assertThat(load(kept.id).state.setup.hidden).isEqualTo(729L)
    }

    @Test
    fun `an untried free game gives way, and its number comes again`() = runTest {
        val first = repository().freeGame(Script.FACTORS, Level.BASE, hard = false)
        val drawn = repository().newFreeGame(Script.FACTORS, Level.ADVANCED, hard = false)
        assertThat(drawn).isInstanceOf(NewFree.Drawn::class.java)
        assertThat(repository().load(first.id)).isNull()
        assertThat(count("SELECT COUNT(*) FROM games")).isEqualTo(1)
        assertThat(load(drawn.id).state.setup.hidden).isEqualTo(1224L)

        val again = repository().newFreeGame(Script.FACTORS, Level.BASE, hard = false)
        assertThat(load(again.id).state.setup.hidden).isEqualTo(875L)
        // With none under way a new number is simply drawn.
        play(again.id)
        assertThat(
            repository().newFreeGame(Script.FACTORS, Level.BASE, hard = false).let {
                load(it.id)
            }.state.setup.hidden,
        )
            .isEqualTo(5929L)
    }

    @Test
    fun `a tried free game is asked about, left on the yes, and read back as left`() = runTest {
        val begun = repository().freeGame(Script.NUMERALS, Level.BASE, hard = false)
        val one = play(begun.id, miss(load(begun.id).state))
        assertThat(one.status).isEqualTo(GameStatus.PLAYING)

        val asked = repository().newFreeGame(Script.NUMERALS, Level.BASE, hard = false)
        assertThat(asked).isEqualTo(NewFree.Tried(begun.id))
        assertThat(load(begun.id).state).isEqualTo(one)

        repository().leave(begun.id)
        val left = load(begun.id)
        assertThat(left.state.left).isTrue()
        assertThat(left.state.status).isEqualTo(GameStatus.LOST)
        assertThat(left.state.rows).isEqualTo(one.rows)
        assertThat(left.state.attemptsLeft).isEqualTo(4)
        assertThat(entity(begun.id).status).isEqualTo("lost")
        assertThat(entity(begun.id).finishedAt).isNotNull()

        // The left one is counted: the next is the second number.
        val next = repository().newFreeGame(Script.NUMERALS, Level.BASE, hard = false)
        assertThat(next).isInstanceOf(NewFree.Drawn::class.java)
        assertThat(load(next.id).state.setup.hidden).isEqualTo(1700L)
    }

    @Test
    fun `a daily is never left, nor a free game with no row`() = runTest {
        val daily = repository().dailyGame(Script.NUMERALS, LocalDate.of(2026, 12, 18))
        play(daily, NumberScript.daily(Script.NUMERALS).spell(1518))
        assertThat(
            runCatching {
                repository().leave(daily)
            }.exceptionOrNull(),
        ).isInstanceOf(IllegalArgumentException::class.java)
        assertThat(entity(daily).status).isEqualTo("playing")

        val free = repository().freeGame(Script.FACTORS, Level.BASE, hard = false)
        assertThat(
            runCatching {
                repository().leave(free.id)
            }.exceptionOrNull(),
        ).isInstanceOf(IllegalArgumentException::class.java)
        assertThat(entity(free.id).status).isEqualTo("playing")
    }

    @Test
    fun `a daily kept as lost with attempts left is an error, never a game made up`() = runTest {
        val id = database.games().insertGame(
            GameEntity(
                script = "numerals", mode = "daily", dailyDate = LocalDate.of(2026, 12, 18).toEpochDay(), level = null,
                family = null, hidden = 717, tiles = 7, attempts = 4, hard = false, status = "lost", startedAt = 0,
                startedOn = LocalDate.of(2026, 12, 18).toEpochDay(), finishedAt = 1, practice = 0,
            ),
        )
        database.games().insertRow(RowEntity(id, 0, "attempt", "6 6 6 5 2 0 2"))
        assertThat(
            runCatching {
                repository().load(id)
            }.exceptionOrNull(),
        ).isInstanceOf(IllegalArgumentException::class.java)
        // A free game without its level is no game either.
        val free = database.games().insertGame(
            entity(id).copy(id = 0, mode = "free", dailyDate = null, status = "playing"),
        )
        assertThat(
            runCatching {
                repository().load(free)
            }.exceptionOrNull(),
        ).isInstanceOf(IllegalStateException::class.java)
    }

    @Test
    fun `a level counts its own games, and Hard is the game's`() = runTest {
        val base = repository().freeGame(Script.FACTORS, Level.BASE, hard = true)
        assertThat(load(base.id).state.setup.hard).isTrue()
        assertThat(entity(base.id).hard).isTrue()
        play(base.id)
        val advanced = repository().freeGame(Script.FACTORS, Level.ADVANCED, hard = false)
        assertThat(load(advanced.id).state.setup.hidden).isEqualTo(1224L)
        play(advanced.id)
        assertThat(load(repository().freeGame(Script.FACTORS, Level.BASE, hard = false).id).state.setup.hidden)
            .isEqualTo(5929L)
    }

    @Test
    fun `the free games under way are seen by their script, and the script played last`() = runTest {
        repository().freeUnderWay().test {
            assertThat(awaitItem()).isEmpty()
            val begun = repository().freeGame(Script.DIGITS, Level.ADVANCED, hard = false)
            assertThat(awaitItem().keys).containsExactly(Script.DIGITS)
            play(begun.id, miss(load(begun.id).state))
            assertThat(awaitItem().getValue(Script.DIGITS).state.rows).hasSize(1)
            play(begun.id)
            assertThat(awaitItem()).isEmpty()
            cancelAndIgnoreRemainingEvents()
        }
        repository().latestFreeScript().test {
            assertThat(awaitItem()).isEqualTo(Script.DIGITS)
            clock = Clock.offset(clock, Duration.ofMinutes(5))
            repository().freeGame(Script.NUMERALS, Level.BASE, hard = false)
            assertThat(awaitItem()).isEqualTo(Script.NUMERALS)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
