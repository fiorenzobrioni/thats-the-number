package com.callbackdev.thatsthenumber.core.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import com.callbackdev.thatsthenumber.core.data.db.GameEntity
import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.domain.scripts.daily.CountedGame
import com.callbackdev.thatsthenumber.core.domain.scripts.daily.DayResult
import com.callbackdev.thatsthenumber.core.domain.scripts.daily.Streaks
import com.callbackdev.thatsthenumber.core.domain.scripts.game.Game
import com.callbackdev.thatsthenumber.core.domain.scripts.game.Play
import com.callbackdev.thatsthenumber.core.domain.scripts.script.NumberScript
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.scripts.GameState
import com.callbackdev.thatsthenumber.core.model.scripts.Script
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.ZoneId

/**
 * The days kept (PLANNING.md §4.4, §4.8, §4.15, §5): the archive's games caught up later, practice
 * replays, a month's results, Hard written into a game as it is opened. The numbers are the first
 * dailies' (`tools/reference/daily.py`): Numerals hides 717 = DCCXVII on 18 December 2026, 3519 =
 * MMMDXIX on the 19th and 169 = CLXIX on the 20th.
 */
@RunWith(AndroidJUnit4::class)
class DaysTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val rome = ZoneId.of("Europe/Rome")
    private val first = LocalDate.of(2026, 12, 18)
    private val december = YearMonth.of(2026, 12)
    private var clock: Clock = at("2026-12-20T18:00")
    private lateinit var database: ThatsTheNumberDatabase

    private fun at(text: String): Clock = Clock.fixed(LocalDateTime.parse(text).atZone(rome).toInstant(), rome)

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

    /** Rows played and saved, each the spelling of a number. */
    private suspend fun play(id: Long, vararg numbers: Long): GameState {
        var state = load(id).state
        for (number in numbers) {
            state = (Game.play(state, NumberScript.of(state.setup).spell(number)) as Play.Accepted).state
            repository().save(id, state)
        }
        return state
    }

    private suspend fun refused(call: suspend () -> Unit): Throwable? = runCatching { call() }.exceptionOrNull()

    @Test
    fun `a past date's counted game begun from the archive is stored as caught up`() = runTest {
        val id = repository().dailyGame(Script.NUMERALS, first)
        val kept = load(id)
        assertThat(kept.state.setup.hidden).isEqualTo(717L)
        assertThat(kept.state.setup.dailyNumber).isEqualTo(1)
        assertThat(kept.startedOn).isEqualTo(LocalDate.of(2026, 12, 20))
        assertThat(entity(id).dailyDate).isEqualTo(first.toEpochDay())
        assertThat(entity(id).startedOn).isEqualTo(LocalDate.of(2026, 12, 20).toEpochDay())

        // Opened and not played: not played, nothing caught up.
        assertThat(repository().month(december).first().single().result).isEqualTo(DayResult.NOT_PLAYED)
        assertThat(repository().month(december).first().single().caughtUp).isFalse()
        play(id, 717)
        val day = repository().month(december).first().single()
        assertThat(day.result).isEqualTo(DayResult.FOUND)
        assertThat(day.caughtUp).isTrue()
        assertThat(day.counts).isFalse()
    }

    @Test
    fun `a missed day caught up does not mend the streak`() = runTest {
        // The day before yesterday missed on its day, yesterday caught up and found today, today found.
        clock = at("2026-12-18T20:00")
        play(repository().dailyGame(Script.NUMERALS, first), 1518, 1518, 1518, 1518)
        clock = at("2026-12-20T09:00")
        play(repository().dailyGame(Script.NUMERALS, first.plusDays(1)), 3519)
        play(repository().dailyGame(Script.NUMERALS, first.plusDays(2)), 169)

        val today = first.plusDays(2)
        val games = repository().counted(first, today).first()
        assertThat(games.map { it.result }).containsExactly(DayResult.MISSED, DayResult.FOUND, DayResult.FOUND)
        assertThat(Streaks.current(Script.NUMERALS, games, today)).isEqualTo(1)
        assertThat(Streaks.current(Script.FACTORS, games, today)).isEqualTo(0)
    }

    @Test
    fun `a practice replay is numbered after the day's others, with the counted game's number, and taken up`() =
        runTest {
            val counted = repository().dailyGame(Script.NUMERALS, first)
            play(counted, 1518, 717)

            val one = repository().practiceGame(Script.NUMERALS, first, hard = true)
            val replay = load(one)
            assertThat(replay.practice).isEqualTo(1)
            assertThat(replay.state.setup).isEqualTo(load(counted).state.setup.copy(hard = true))
            assertThat(replay.state.rows).isEmpty()
            assertThat(replay.startedOn).isEqualTo(LocalDate.of(2026, 12, 20))
            assertThat(entity(one).level).isNull()

            // Asked again while under way, it is taken up.
            play(one, 1518)
            assertThat(repository().practiceGame(Script.NUMERALS, first, hard = false)).isEqualTo(one)

            play(one, 717)
            val two = repository().practiceGame(Script.NUMERALS, first, hard = false)
            assertThat(two).isNotEqualTo(one)
            assertThat(load(two).practice).isEqualTo(2)
            assertThat(load(two).state.setup.hard).isFalse()

            // The day keeps its first result, and the replays are in no month.
            assertThat(load(counted).state.rows).hasSize(2)
            val month = repository().month(december).first()
            assertThat(
                month,
            ).containsExactly(CountedGame(Script.NUMERALS, first, LocalDate.of(2026, 12, 20), GameStatus.WON, 2))
            assertThat(repository().daily(Script.NUMERALS, first).first()?.id).isEqualTo(counted)
        }

    @Test
    fun `a day with no result has no replay`() = runTest {
        assertThat(refused { repository().practiceGame(Script.FACTORS, first, hard = false) })
            .isInstanceOf(IllegalArgumentException::class.java)
        val id = repository().dailyGame(Script.NUMERALS, first)
        assertThat(refused { repository().practiceGame(Script.NUMERALS, first, hard = false) })
            .isInstanceOf(IllegalArgumentException::class.java)
        play(id, 1518)
        assertThat(refused { repository().practiceGame(Script.NUMERALS, first, hard = false) })
            .isInstanceOf(IllegalArgumentException::class.java)
        play(id, 1518, 1518, 1518)
        assertThat(load(id).state.status).isEqualTo(GameStatus.LOST)
        // A day missed can be replayed too.
        assertThat(load(repository().practiceGame(Script.NUMERALS, first, hard = false)).practice).isEqualTo(1)
    }

    @Test
    fun `a month's counted games are seen as they are begun and played`() = runTest {
        repository().month(december).test {
            assertThat(awaitItem()).isEmpty()
            val id = repository().dailyGame(Script.NUMERALS, first.plusDays(1))
            assertThat(awaitItem().single().result).isEqualTo(DayResult.NOT_PLAYED)
            play(id, 1518)
            assertThat(awaitItem().single().result).isEqualTo(DayResult.UNDER_WAY)
            play(id, 3519)
            val found = awaitItem().single()
            assertThat(
                found,
            ).isEqualTo(CountedGame(Script.NUMERALS, first.plusDays(1), first.plusDays(2), GameStatus.WON, 2))
            repository().dailyGame(Script.FACTORS, first)
            assertThat(awaitItem().map { it.script }).containsExactly(Script.NUMERALS, Script.FACTORS)
            cancelAndIgnoreRemainingEvents()
        }
        // A month is its own dates: January's flow holds nothing of December's.
        clock = at("2027-01-02T09:00")
        repository().dailyGame(Script.DIGITS, LocalDate.of(2027, 1, 1))
        assertThat(
            repository().month(YearMonth.of(2027, 1)).first().map {
                it.date
            },
        ).containsExactly(LocalDate.of(2027, 1, 1))
        assertThat(repository().month(december).first()).hasSize(2)
        assertThat(repository().counted(first, LocalDate.of(2027, 1, 2)).first()).hasSize(3)
    }

    @Test
    fun `Hard is written into an untried game as it is opened, and not into a tried one`() = runTest {
        val id = repository().dailyGame(Script.NUMERALS, first)
        assertThat(load(id).state.setup.hard).isFalse()
        repository().takeUp(id, hard = true)
        assertThat(load(id).state.setup.hard).isTrue()
        repository().takeUp(id, hard = false)
        assertThat(load(id).state.setup.hard).isFalse()

        play(id, 1518)
        repository().takeUp(id, hard = true)
        assertThat(load(id).state.setup.hard).isFalse()
        assertThat(entity(id).hard).isFalse()

        // A game begun in Hard keeps it, the setting turned off or not.
        val other = repository().dailyGame(Script.FACTORS, first)
        repository().takeUp(other, hard = true)
        play(other, 2 * 2 * 2 * 2 * 2)
        repository().takeUp(other, hard = false)
        assertThat(load(other).state.setup.hard).isTrue()
    }
}
