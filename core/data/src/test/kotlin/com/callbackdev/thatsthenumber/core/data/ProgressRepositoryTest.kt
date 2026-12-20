package com.callbackdev.thatsthenumber.core.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Milestone
import com.callbackdev.thatsthenumber.core.model.RiddleState
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Clock
import java.time.LocalDate

/**
 * What a game leaves, kept (PLANNING.md §4.8, §5): the counted games read back as records, and the
 * milestones unlocked in the transaction that ends a game, once, never by a practice or a game
 * under way.
 */
@RunWith(AndroidJUnit4::class)
class ProgressRepositoryTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val first = LocalDate.of(2026, 12, 18)
    private var clock: Clock = at("2026-12-18T21:30")
    private lateinit var database: ThatsTheNumberDatabase

    @Before
    fun open() {
        database = inMemory(context)
    }

    @After
    fun close() = database.close()

    private fun games() = GameRepository(database) { DailyCalendar(clock) }

    private fun progress() = ProgressRepository(database)

    private suspend fun state(id: Long) = checkNotNull(games().load(id)).state

    /** The day's game of [kind] at [level] played to its win, answering the milestones it unlocked. */
    private suspend fun win(kind: GameKind, level: Level, date: LocalDate = first): Set<Milestone> {
        val id = games().dailyGame(kind, level, date)
        var unlocked = emptySet<Milestone>()
        var state = state(id)
        while (!state.status.finished) {
            state = if (kind == GameKind.TARGET) state.oneMove() else state.won()
            unlocked = unlocked + games().save(id, state)
        }
        return unlocked
    }

    @Test
    fun `the counted games are read back as records - over, not a practice, dailies and free`() = runTest {
        win(GameKind.TARGET, Level.BASE)
        val under = games().dailyGame(GameKind.RIDDLE, Level.BASE, first)
        games().save(under, (state(under) as RiddleState).attempt(20))
        val replay = games().practiceGame(GameKind.TARGET, Level.BASE, first)
        games().save(replay, state(replay).oneMove())
        val free = (games().freeGame(GameKind.RIDDLE, Level.INTERMEDIATE) as Free.Begun).id
        games().save(free, state(free).oneMove())
        games().leave(free)

        val records = progress().games.first()
        assertThat(records.map { Triple(it.kind, it.mode, it.status) }).containsExactly(
            Triple(GameKind.TARGET, GameMode.DAILY, GameStatus.WON),
            Triple(GameKind.RIDDLE, GameMode.FREE, GameStatus.LOST),
        ).inOrder()
        val target = records.first()
        assertThat(target.number).isEqualTo(55)
        assertThat(target.numbers).containsExactly(3, 6, 7, 7).inOrder()
        assertThat(target.moves).isEqualTo(2)
        assertThat(target.date).isEqualTo(first)
        assertThat(records.last().left).isTrue()
        assertThat(records.last().moves).isEqualTo(1)
    }

    @Test
    fun `a game that ends unlocks what it reaches, once, and the page is told`() = runTest {
        assertThat(win(GameKind.TARGET, Level.BASE)).isEmpty()
        // The Riddle won the same day: both in a day.
        assertThat(win(GameKind.RIDDLE, Level.ADVANCED)).containsExactly(Milestone.BOTH_IN_A_DAY)
        val kept = progress().milestones.first()
        assertThat(kept.keys).containsExactly(Milestone.BOTH_IN_A_DAY)
        assertThat(kept.getValue(Milestone.BOTH_IN_A_DAY).toEpochMilli()).isEqualTo(clock.millis())
        // Another day of both: already unlocked, never again, its instant unchanged.
        clock = at("2026-12-19T10:00")
        assertThat(win(GameKind.TARGET, Level.BASE, first.plusDays(1))).isEmpty()
        assertThat(win(GameKind.RIDDLE, Level.BASE, first.plusDays(1))).isEmpty()
        assertThat(progress().milestones.first()).isEqualTo(kept)
    }

    @Test
    fun `a practice and a game under way unlock nothing`() = runTest {
        win(GameKind.TARGET, Level.BASE)
        // A practice of the Riddle's day won: the day holds no Riddle won that counts.
        val riddle = games().dailyGame(GameKind.RIDDLE, Level.BASE, first)
        var state = state(riddle) as RiddleState
        for (x in listOf(1, 2, 3, 4, 5)) state = state.attempt(x)
        assertThat(games().save(riddle, state)).isEmpty()
        val replay = games().practiceGame(GameKind.RIDDLE, Level.BASE, first)
        assertThat(games().save(replay, state(replay).won())).isEmpty()
        // A move that ends nothing answers nothing.
        val under = games().dailyGame(GameKind.RIDDLE, Level.INTERMEDIATE, first)
        assertThat(games().save(under, (state(under) as RiddleState).attempt(1))).isEmpty()
        assertThat(progress().milestones.first()).isEmpty()
    }
}
