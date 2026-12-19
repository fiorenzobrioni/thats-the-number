package com.callbackdev.thatsthenumber.core.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.core.domain.daily.ArchiveMonth
import com.callbackdev.thatsthenumber.core.domain.daily.CountedGame
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.domain.daily.DayResult
import com.callbackdev.thatsthenumber.core.domain.daily.Streaks
import com.callbackdev.thatsthenumber.core.domain.target.Target
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.RiddleState
import com.callbackdev.thatsthenumber.core.model.TargetState
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Clock
import java.time.LocalDate
import java.time.YearMonth

/**
 * The days kept (PLANNING.md §4.8, §4.13, §5): the archive's games caught up later, practice
 * replays, a month's counted games for the calendar and the streaks. The puzzles are the
 * reference's: the base riddle hides 33 on 18 December 2026, 51 on the 19th and 27 on the 20th.
 */
@RunWith(AndroidJUnit4::class)
class DaysTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val first = LocalDate.of(2026, 12, 18)
    private val december = YearMonth.of(2026, 12)
    private var clock: Clock = at("2026-12-20T18:00")
    private lateinit var database: ThatsTheNumberDatabase

    @Before
    fun open() {
        database = inMemory(context)
    }

    @After
    fun close() = database.close()

    private fun repository() = GameRepository(database) { DailyCalendar(clock) }

    private suspend fun load(id: Long) = checkNotNull(repository().load(id))

    private suspend fun riddle(id: Long) = load(id).state as RiddleState

    private suspend fun refusal(call: suspend () -> Unit): Throwable? = try {
        call()
        null
    } catch (failure: IllegalArgumentException) {
        failure
    }

    /** A day's riddle at [level] begun and won now. */
    private suspend fun win(date: LocalDate, level: Level = Level.BASE): Long {
        val id = repository().dailyGame(GameKind.RIDDLE, level, date)
        repository().save(id, load(id).state.won())
        return id
    }

    @Test
    fun `a past date's counted game begun from the archive is stored as caught up`() = runTest {
        val id = win(first)
        val game = repository().month(december).first().single()
        assertThat(game).isEqualTo(
            CountedGame(GameKind.RIDDLE, Level.BASE, first, first.plusDays(2), GameStatus.WON, moves = 1),
        )
        assertThat(game.lateStart).isTrue()
        assertThat(game.counts).isFalse()
        assertThat(load(id).startedOn).isEqualTo(first.plusDays(2))
    }

    @Test
    fun `a missed day caught up does not mend the streak, and a day won at one level and lost at another counts`() =
        runTest {
            clock = at("2026-12-18T20:00")
            win(first)
            clock = at("2026-12-20T09:00")
            // The 19th, missed on its day, is caught up on the 20th.
            win(first.plusDays(1))
            // The 20th: base lost, advanced won.
            val lost = repository().dailyGame(GameKind.RIDDLE, Level.BASE, first.plusDays(2))
            var state = riddle(lost)
            for (x in listOf(1, 2, 3, 4, 5, 6)) state = state.attempt(x)
            repository().save(lost, state)
            win(first.plusDays(2), Level.ADVANCED)

            val games = repository().counted(first, first.plusDays(2)).first()
            assertThat(Streaks.current(GameKind.RIDDLE, games, first.plusDays(2))).isEqualTo(1)
            assertThat(Streaks.current(GameKind.TARGET, games, first.plusDays(2))).isEqualTo(0)
            val month = ArchiveMonth.of(december, games, first.plusDays(2))
            val days = month.days.drop(17).take(3)
            assertThat(days.map { it.games.first { game -> game.kind == GameKind.RIDDLE }.result })
                .containsExactly(DayResult.WON, DayResult.WON, DayResult.WON)
                .inOrder()
            assertThat(days.map { it.caughtUp }).containsExactly(false, true, false).inOrder()
        }

    @Test
    fun `a practice replay is numbered after the level's others, with the counted game's puzzle, and taken up`() =
        runTest {
            val counted = win(first)
            val replay = repository().practiceGame(GameKind.RIDDLE, Level.BASE, first)
            val kept = load(replay)
            assertThat(kept.practice).isEqualTo(1)
            assertThat(kept.state.setup).isEqualTo(load(counted).state.setup)
            assertThat(kept.state.moves).isEqualTo(0)
            assertThat(kept.startedOn).isEqualTo(first.plusDays(2))

            // Asked again while under way: taken up, the same.
            repository().save(replay, riddle(replay).attempt(50))
            assertThat(repository().practiceGame(GameKind.RIDDLE, Level.BASE, first)).isEqualTo(replay)
            repository().save(replay, riddle(replay).attempt(33))
            val second = repository().practiceGame(GameKind.RIDDLE, Level.BASE, first)
            assertThat(load(second).practice).isEqualTo(2)

            // A replay counts nowhere: the month holds the counted game alone.
            assertThat(repository().month(december).first().map { it.moves }).containsExactly(1)
            assertThat(repository().dailies(first).first().map { it.id }).containsExactly(counted)
        }

    @Test
    fun `a practice replay of a Target starts from its numbers, with no help counted`() = runTest {
        val counted = repository().dailyGame(GameKind.TARGET, Level.BASE, first)
        val (helped, _) = Target.help(load(counted).state as TargetState)
        repository().save(counted, Target.giveUp(helped))
        val replay = load(repository().practiceGame(GameKind.TARGET, Level.BASE, first)).state as TargetState
        assertThat(replay.helps).isEqualTo(0)
        assertThat(replay.status).isEqualTo(GameStatus.PLAYING)
        assertThat(replay.table).containsExactly(3, 6, 7, 7).inOrder()
    }

    @Test
    fun `a day with no result has no replay`() = runTest {
        assertThat(refusal { repository().practiceGame(GameKind.RIDDLE, Level.BASE, first) })
            .hasMessageThat().contains("no result")
        val id = repository().dailyGame(GameKind.RIDDLE, Level.BASE, first)
        repository().save(id, riddle(id).attempt(50))
        assertThat(refusal { repository().practiceGame(GameKind.RIDDLE, Level.BASE, first) })
            .hasMessageThat().contains("no result")
        // Another level's result is not this level's.
        win(first, Level.INTERMEDIATE)
        assertThat(refusal { repository().practiceGame(GameKind.RIDDLE, Level.BASE, first) }).isNotNull()
    }

    @Test
    fun `a month's counted games are seen as they are begun and played, every kind and level`() = runTest {
        repository().month(december).test {
            assertThat(awaitItem()).isEmpty()
            val target = repository().dailyGame(GameKind.TARGET, Level.ADVANCED, first)
            assertThat(awaitItem().single().result).isEqualTo(DayResult.NOT_PLAYED)
            repository().save(target, load(target).state.oneMove())
            val underWay = awaitItem().single()
            assertThat(underWay.level).isEqualTo(Level.ADVANCED)
            assertThat(underWay.result).isEqualTo(DayResult.UNDER_WAY)
            repository().save(target, Target.undo(load(target).state as TargetState))
            assertThat(awaitItem().single().result).isEqualTo(DayResult.NOT_PLAYED)
            cancelAndIgnoreRemainingEvents()
        }
        win(first.plusDays(1), Level.INTERMEDIATE)
        val two = repository().month(december).first()
        assertThat(two.map { it.kind to it.level })
            .containsExactly(GameKind.TARGET to Level.ADVANCED, GameKind.RIDDLE to Level.INTERMEDIATE)
            .inOrder()
        assertThat(two.last().result).isEqualTo(DayResult.WON)
        // A game of another month is in its own month.
        assertThat(repository().month(YearMonth.of(2027, 1)).first()).isEmpty()
    }
}
