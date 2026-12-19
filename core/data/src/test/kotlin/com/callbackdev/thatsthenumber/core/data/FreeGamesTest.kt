package com.callbackdev.thatsthenumber.core.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.domain.level.FreePlay
import com.callbackdev.thatsthenumber.core.domain.target.Target
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.RiddlePuzzle
import com.callbackdev.thatsthenumber.core.model.RiddleState
import com.callbackdev.thatsthenumber.core.model.TargetPuzzle
import com.callbackdev.thatsthenumber.core.model.TargetState
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

/**
 * Free play kept (PLANNING.md §4.6, §5): the n-th game of a kind at a level, one under way a kind,
 * a game untried giving way, a game tried left on the player's yes. The puzzles are the reference's
 * first free games: the base Target's first is 1, 5, 6, 8 → 49 and its second 4, 4, 9, 9 → 32; the
 * base riddle's first hides 15 and its second 45.
 */
@RunWith(AndroidJUnit4::class)
class FreeGamesTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val clock = at("2026-12-18T21:30")
    private lateinit var database: ThatsTheNumberDatabase

    @Before
    fun open() {
        database = inMemory(context)
    }

    @After
    fun close() = database.close()

    private fun repository() = GameRepository(database) { DailyCalendar(clock) }

    private suspend fun load(id: Long) = checkNotNull(repository().load(id))

    private fun count(sql: String): Int = database.openHelper.readableDatabase.query(sql).use {
        it.moveToFirst()
        it.getInt(0)
    }

    private suspend fun refusal(call: suspend () -> Unit): Throwable? = try {
        call()
        null
    } catch (failure: IllegalArgumentException) {
        failure
    }

    @Test
    fun `a free game at each level of each game is begun, played to its end, and the next is the n-th after it`() =
        runTest {
            for (kind in GameKind.entries) {
                for (level in Level.entries) {
                    val begun = repository().freeGame(kind, level)
                    assertThat(begun).isInstanceOf(Free.Begun::class.java)
                    val game = load(begun.id)
                    assertThat(game.state.setup).isEqualTo(FreePlay.setup(kind, level, 0))
                    assertThat(game.state.setup.mode).isEqualTo(GameMode.FREE)
                    assertThat(game.startedOn).isEqualTo(LocalDate.of(2026, 12, 18))

                    repository().save(begun.id, game.state.oneMove().won())
                    assertThat(load(begun.id).state.status).isEqualTo(GameStatus.WON)

                    val next = repository().freeGame(kind, level)
                    assertThat(next).isInstanceOf(Free.Begun::class.java)
                    assertThat(load(next.id).state.setup).isEqualTo(FreePlay.setup(kind, level, 1))
                    // Played out of the way, so the next level begins its own.
                    repository().save(next.id, load(next.id).state.won())
                }
            }
            val baseTarget = FreePlay.setup(GameKind.TARGET, Level.BASE, 1).puzzle as TargetPuzzle
            assertThat(baseTarget.numbers to baseTarget.target).isEqualTo(listOf(4, 4, 9, 9) to 32)
        }

    @Test
    fun `one free game is under way a kind, taken up whatever the level asked`() = runTest {
        val target = repository().freeGame(GameKind.TARGET, Level.BASE)
        val riddle = repository().freeGame(GameKind.RIDDLE, Level.BASE)
        assertThat(riddle.id).isNotEqualTo(target.id)
        val again = repository().freeGame(GameKind.TARGET, Level.ADVANCED)
        assertThat(again).isEqualTo(Free.UnderWay(target.id))
        assertThat(load(again.id).state.setup.level).isEqualTo(Level.BASE)
        assertThat((load(riddle.id).state.setup.puzzle as RiddlePuzzle).number).isEqualTo(15)
    }

    @Test
    fun `the same n is drawn once, by two touches at once`() = runTest {
        val asked = List(8) { async { repository().freeGame(GameKind.RIDDLE, Level.BASE) } }.awaitAll()
        assertThat(asked.map { it.id }.toSet()).hasSize(1)
        assertThat(asked.count { it is Free.Begun }).isEqualTo(1)
        assertThat(count("SELECT COUNT(*) FROM games")).isEqualTo(1)

        val drawn = List(8) { async { repository().newFreeGame(GameKind.RIDDLE, Level.BASE) } }.awaitAll()
        assertThat(drawn.all { it is NewFree.Drawn }).isTrue()
        assertThat(count("SELECT COUNT(*) FROM games")).isEqualTo(1)
        // Each gave way untried before the next: the puzzle is the first again.
        val kept = repository().freeGame(GameKind.RIDDLE, Level.BASE)
        assertThat(kept).isInstanceOf(Free.UnderWay::class.java)
        assertThat((load(kept.id).state.setup.puzzle as RiddlePuzzle).number).isEqualTo(15)
    }

    @Test
    fun `an untried free game gives way, and its puzzle comes again`() = runTest {
        val first = repository().freeGame(GameKind.TARGET, Level.BASE)
        val drawn = repository().newFreeGame(GameKind.TARGET, Level.ADVANCED)
        assertThat(drawn).isInstanceOf(NewFree.Drawn::class.java)
        assertThat(repository().load(first.id)).isNull()
        assertThat(load(drawn.id).state.setup).isEqualTo(FreePlay.setup(GameKind.TARGET, Level.ADVANCED, 0))

        // The base level's first is still to come: it was never played.
        repository().newFreeGame(GameKind.TARGET, Level.BASE)
        val base = repository().freeGame(GameKind.TARGET, Level.BASE)
        assertThat(load(base.id).state.setup).isEqualTo(FreePlay.setup(GameKind.TARGET, Level.BASE, 0))
        assertThat(count("SELECT COUNT(*) FROM games")).isEqualTo(1)
    }

    @Test
    fun `a Target undone to no step is untried again, and gives way`() = runTest {
        val begun = repository().freeGame(GameKind.TARGET, Level.BASE)
        val stepped = load(begun.id).state.oneMove() as TargetState
        repository().save(begun.id, stepped)
        assertThat(repository().newFreeGame(GameKind.TARGET, Level.BASE)).isEqualTo(NewFree.Tried(begun.id))
        repository().save(begun.id, Target.undo(stepped))
        assertThat(repository().newFreeGame(GameKind.TARGET, Level.BASE)).isInstanceOf(NewFree.Drawn::class.java)
        assertThat(repository().load(begun.id)).isNull()
    }

    @Test
    fun `a tried free game is asked about, left on the yes, and read back as left`() = runTest {
        val begun = repository().freeGame(GameKind.RIDDLE, Level.BASE)
        val tried = (load(begun.id).state as RiddleState).attempt(50)
        repository().save(begun.id, tried)

        val asked = repository().newFreeGame(GameKind.RIDDLE, Level.INTERMEDIATE)
        assertThat(asked).isEqualTo(NewFree.Tried(begun.id))
        assertThat(load(begun.id).state).isEqualTo(tried)

        repository().leave(begun.id)
        val left = load(begun.id).state as RiddleState
        assertThat(left.status).isEqualTo(GameStatus.LOST)
        assertThat(left.left).isTrue()
        assertThat(left.attempts).containsExactly(50)
        assertThat(checkNotNull(database.games().game(begun.id)).game.left).isTrue()

        // The next is the level's second: the one left counts as played.
        val next = repository().newFreeGame(GameKind.RIDDLE, Level.BASE)
        assertThat((load(next.id).state.setup.puzzle as RiddlePuzzle).number).isEqualTo(45)
    }

    @Test
    fun `a Target left is read back as left, not given up`() = runTest {
        val begun = repository().freeGame(GameKind.TARGET, Level.INTERMEDIATE)
        repository().save(begun.id, load(begun.id).state.oneMove())
        repository().leave(begun.id)
        val left = load(begun.id).state as TargetState
        assertThat(left.left).isTrue()
        assertThat(left.givenUp).isFalse()
        assertThat(left.steps).hasSize(1)
    }

    @Test
    fun `a daily is never left, nor a free game with no move`() = runTest {
        val daily = repository().dailyGame(GameKind.RIDDLE, Level.BASE, LocalDate.of(2026, 12, 18))
        repository().save(daily, (load(daily).state as RiddleState).attempt(50))
        assertThat(refusal { repository().leave(daily) }).hasMessageThat().contains("never left")
        val free = repository().freeGame(GameKind.TARGET, Level.BASE)
        assertThat(refusal { repository().leave(free.id) }).hasMessageThat().contains("no step")
        assertThat(load(free.id).state.status).isEqualTo(GameStatus.PLAYING)
    }

    @Test
    fun `a level counts its own games`() = runTest {
        val base = repository().freeGame(GameKind.RIDDLE, Level.BASE)
        repository().save(base.id, load(base.id).state.won())
        val advanced = repository().freeGame(GameKind.RIDDLE, Level.ADVANCED)
        assertThat(load(advanced.id).state.setup).isEqualTo(FreePlay.setup(GameKind.RIDDLE, Level.ADVANCED, 0))
        repository().save(advanced.id, load(advanced.id).state.won())
        val second = repository().freeGame(GameKind.RIDDLE, Level.BASE)
        assertThat(load(second.id).state.setup).isEqualTo(FreePlay.setup(GameKind.RIDDLE, Level.BASE, 1))
    }

    @Test
    fun `the free games under way are seen by their kind, and the kind played last`() = runTest {
        repository().latestFreeKind().test {
            assertThat(awaitItem()).isNull()
            repository().freeGame(GameKind.RIDDLE, Level.BASE)
            assertThat(awaitItem()).isEqualTo(GameKind.RIDDLE)
            cancelAndIgnoreRemainingEvents()
        }
        val target = repository().freeGame(GameKind.TARGET, Level.BASE)
        repository().freeUnderWay().test {
            assertThat(awaitItem().keys).containsExactly(GameKind.TARGET, GameKind.RIDDLE)
            repository().save(target.id, load(target.id).state.won())
            assertThat(awaitItem().keys).containsExactly(GameKind.RIDDLE)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
