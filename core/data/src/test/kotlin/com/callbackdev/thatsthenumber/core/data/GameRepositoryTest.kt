package com.callbackdev.thatsthenumber.core.data

import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import com.callbackdev.thatsthenumber.core.data.db.AttemptEntity
import com.callbackdev.thatsthenumber.core.data.db.GameEntity
import com.callbackdev.thatsthenumber.core.data.db.StepEntity
import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.core.domain.daily.Dailies
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.domain.game.Games
import com.callbackdev.thatsthenumber.core.domain.target.Target
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Operation
import com.callbackdev.thatsthenumber.core.model.RiddleState
import com.callbackdev.thatsthenumber.core.model.TargetState
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneId

/**
 * The dailies kept (PLANNING.md §4.4, §4.5, §5): saved after every move, taken up where they
 * were, one counted game a game, a level and a date. The puzzles are the reference's (`Games.kt`).
 */
@RunWith(AndroidJUnit4::class)
class GameRepositoryTest {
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

    /** A fresh repository on [database], reading the time the test has set: the app opened again. */
    private fun repository(database: ThatsTheNumberDatabase = this.database) =
        GameRepository(database) { DailyCalendar(clock) }

    private suspend fun load(id: Long) = checkNotNull(repository().load(id))

    private suspend fun target(id: Long) = load(id).state as TargetState

    private suspend fun riddle(id: Long) = load(id).state as RiddleState

    private suspend fun entity(id: Long): GameEntity = checkNotNull(database.games().game(id)).game

    private suspend fun storedSteps(id: Long): List<String> = checkNotNull(database.games().game(id)).steps
        .sortedBy { it.position }
        .map { "${it.first} ${it.operation} ${it.second}" }

    private suspend fun storedAttempts(id: Long): List<Int> =
        checkNotNull(database.games().game(id)).attempts.sortedBy { it.position }.map { it.value }

    /** What a call was refused with; null when it went through. */
    private suspend fun refusal(call: suspend () -> Unit): Throwable? = try {
        call()
        null
    } catch (failure: IllegalArgumentException) {
        failure
    } catch (failure: IllegalStateException) {
        failure
    }

    @Test
    fun `every game at every level is begun, played, taken up and finished, its puzzle the day's`() = runTest {
        for (kind in GameKind.entries) {
            for (level in Level.entries) {
                val id = repository().dailyGame(kind, level, first)
                val setup = checkNotNull(Dailies.of(kind, level, first))
                val start = load(id)
                assertThat(start.state).isEqualTo(Games.start(setup))
                assertThat(start.startedOn).isEqualTo(first)
                assertThat(start.practice).isEqualTo(0)

                val one = start.state.oneMove()
                repository().save(id, one)
                assertThat(load(id).state).isEqualTo(one)

                val won = one.won()
                repository().save(id, won)
                val kept = load(id)
                assertThat(kept.state).isEqualTo(won)
                assertThat(kept.state.status).isEqualTo(GameStatus.WON)
                assertThat(entity(id).status).isEqualTo("won")
                assertThat(entity(id).finishedAt).isEqualTo(clock.millis())
            }
        }
    }

    @Test
    fun `what the phone holds - the puzzle, the level, the moves by their stored names`() = runTest {
        val target = repository().dailyGame(GameKind.TARGET, Level.BASE, first)
        val riddle = repository().dailyGame(GameKind.RIDDLE, Level.INTERMEDIATE, first)
        with(entity(target)) {
            assertThat(listOf(kind, mode, level, dailyDate, numbers, number, clues, helps, status, left, practice))
                .containsExactly("target", "daily", 1, 20805L, "3 6 7 7", 55, null, 0, "playing", false, 0)
                .inOrder()
        }
        with(entity(riddle)) {
            assertThat(listOf(kind, mode, level, dailyDate, numbers, number, clues))
                .containsExactly("riddle", "daily", 2, 20805L, null, 72, "multiple:3 multiple:9 below:90 even last:2")
                .inOrder()
        }

        // 7 × 7 = 49, then 49 + 6 = 55: the places as the table stood at each step.
        val won = target(target).step(2, Operation.TIMES, 3).step(1, Operation.PLUS, 2)
        assertThat(won.status).isEqualTo(GameStatus.WON)
        repository().save(target, won)
        assertThat(storedSteps(target)).containsExactly("2 * 3", "1 + 2").inOrder()

        val tried = riddle(riddle).attempt(100).attempt(50).attempt(72)
        repository().save(riddle, tried)
        assertThat(storedAttempts(riddle)).containsExactly(100, 50, 72).inOrder()
        assertThat(entity(riddle).status).isEqualTo("won")
    }

    @Test
    fun `a Target's step undone, all of them started again, and the help counted, each kept as it is`() = runTest {
        val id = repository().dailyGame(GameKind.TARGET, Level.INTERMEDIATE, first)
        // 5, 5, 5, 7, 15 → 93.
        val two = target(id).step(0, Operation.PLUS, 4).step(0, Operation.TIMES, 1)
        repository().save(id, two)
        assertThat(storedSteps(id)).containsExactly("0 + 4", "0 * 1").inOrder()

        val undone = Target.undo(two)
        repository().save(id, undone)
        assertThat(storedSteps(id)).containsExactly("0 + 4")
        assertThat(target(id)).isEqualTo(undone)

        // Another step in the undone one's place.
        val other = undone.step(2, Operation.MINUS, 0)
        repository().save(id, other)
        assertThat(storedSteps(id)).containsExactly("0 + 4", "2 - 0").inOrder()
        assertThat(target(id)).isEqualTo(other)

        val (helped, _) = Target.help(other)
        repository().save(id, helped)
        assertThat(entity(id).helps).isEqualTo(1)

        val again = Target.startAgain(helped)
        repository().save(id, again)
        assertThat(storedSteps(id)).isEmpty()
        val kept = target(id)
        assertThat(kept).isEqualTo(again)
        assertThat(kept.helps).isEqualTo(1)
        assertThat(kept.table).containsExactly(5, 5, 5, 7, 15).inOrder()

        // A help is never taken back.
        assertThat(refusal { repository().save(id, again.copy(helps = 0)) }).hasMessageThat().contains("helps")
    }

    @Test
    fun `a Target given up is kept as lost and read back as given up, and a riddle's attempts spent as missed`() =
        runTest {
            val target = repository().dailyGame(GameKind.TARGET, Level.BASE, first)
            val givenUp = Target.giveUp(target(target).step(0, Operation.PLUS, 1))
            repository().save(target, givenUp)
            val kept = target(target)
            assertThat(kept).isEqualTo(givenUp)
            assertThat(kept.givenUp).isTrue()
            assertThat(kept.left).isFalse()
            assertThat(entity(target).status).isEqualTo("lost")
            assertThat(entity(target).left).isFalse()

            // A Target given up with no step is lost all the same.
            val bare = repository().dailyGame(GameKind.TARGET, Level.ADVANCED, first)
            repository().save(bare, Target.giveUp(target(bare)))
            assertThat(target(bare).givenUp).isTrue()

            // The base riddle hides 33: six attempts missed.
            val riddle = repository().dailyGame(GameKind.RIDDLE, Level.BASE, first)
            var state = riddle(riddle)
            for (x in listOf(1, 2, 3, 4, 5, 6)) state = state.attempt(x)
            repository().save(riddle, state)
            val missed = riddle(riddle)
            assertThat(missed.status).isEqualTo(GameStatus.LOST)
            assertThat(missed.left).isFalse()
            assertThat(missed).isEqualTo(state)
        }

    @Test
    fun `a game has one counted game a level and a date, whoever asks and however often`() = runTest {
        val id = repository().dailyGame(GameKind.RIDDLE, Level.BASE, first)
        assertThat(repository().dailyGame(GameKind.RIDDLE, Level.BASE, first)).isEqualTo(id)
        // The start page and the game page asking at once.
        val asked = List(12) { async { repository().dailyGame(GameKind.RIDDLE, Level.BASE, first) } }.awaitAll()
        assertThat(asked.toSet()).containsExactly(id)

        val all = GameKind.entries.flatMap { kind -> Level.entries.map { repository().dailyGame(kind, it, first) } }
        assertThat(all.toSet()).hasSize(6)
        assertThat(all).contains(id)
    }

    @Test
    fun `the unique index refuses a second counted game, and lets a replay, another level and another date be`() =
        runTest {
            val counted = entity(repository().dailyGame(GameKind.TARGET, Level.BASE, first))
            val games = database.games()
            val second = runCatching { games.insertGame(counted.copy(id = 0, number = 54)) }.exceptionOrNull()
            assertThat(second).isInstanceOf(SQLiteConstraintException::class.java)
            games.insertGame(counted.copy(id = 0, practice = 1))
            games.insertGame(counted.copy(id = 0, level = 2))
            games.insertGame(counted.copy(id = 0, dailyDate = counted.dailyDate?.plus(1)))
            // Free games have no date, and NULLs repeat.
            games.insertGame(counted.copy(id = 0, mode = "free", dailyDate = null))
            games.insertGame(counted.copy(id = 0, mode = "free", dailyDate = null))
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
        val target = repository(before).dailyGame(GameKind.TARGET, Level.ADVANCED, first)
        val riddle = repository(before).dailyGame(GameKind.RIDDLE, Level.ADVANCED, first)
        val stepped = checkNotNull(repository(before).load(target)).state.oneMove()
        repository(before).save(target, stepped)
        val tried = (checkNotNull(repository(before).load(riddle)).state as RiddleState).attempt(500)
        repository(before).save(riddle, tried)
        // Nothing of the games is left in memory: the database is closed, and opened anew from its file.
        before.close()

        val after = opened()
        try {
            // A day later: each game begun is found by its kind, its level and its date, still its own day's.
            clock = at("2026-12-19T08:00")
            assertThat(repository(after).dailyGame(GameKind.TARGET, Level.ADVANCED, first)).isEqualTo(target)
            val takenTarget = checkNotNull(repository(after).load(target))
            assertThat(takenTarget.state).isEqualTo(stepped)
            assertThat(takenTarget.startedOn).isEqualTo(first)
            val takenRiddle = checkNotNull(repository(after).load(riddle))
            assertThat(takenRiddle.state).isEqualTo(tried)

            repository(after).save(target, takenTarget.state.won())
            repository(after).save(riddle, takenRiddle.state.won())
            assertThat(checkNotNull(repository(after).load(target)).state.status).isEqualTo(GameStatus.WON)
            assertThat(checkNotNull(repository(after).load(riddle)).state.status).isEqualTo(GameStatus.WON)
        } finally {
            after.close()
            context.deleteDatabase(name)
        }
    }

    @Test
    fun `a game begun before midnight stays its own day's, and the new day has its own`() = runTest {
        clock = at("2026-12-18T23:58")
        val id = repository().dailyGame(GameKind.RIDDLE, Level.BASE, first)
        repository().save(id, riddle(id).attempt(50))

        clock = at("2026-12-19T00:05")
        val kept = riddle(id)
        assertThat(kept.setup.date).isEqualTo(first)
        assertThat(kept.puzzle.number).isEqualTo(33)
        repository().save(id, kept.attempt(33))
        assertThat(riddle(id).status).isEqualTo(GameStatus.WON)
        assertThat(load(id).startedOn).isEqualTo(first)

        val next = repository().dailyGame(GameKind.RIDDLE, Level.BASE, first.plusDays(1))
        assertThat(next).isNotEqualTo(id)
        assertThat(riddle(next).puzzle.number).isEqualTo(51)
        assertThat(load(next).startedOn).isEqualTo(first.plusDays(1))
    }

    @Test
    fun `the date a game is started on is the phone's own, in the zone it is in`() = runTest {
        // 22:00 in Rome on the 19th is the 20th in Tokyo.
        clock = at("2026-12-19T22:00").instant().let { Clock.fixed(it, ZoneId.of("Asia/Tokyo")) }
        val id = repository().dailyGame(GameKind.TARGET, Level.BASE, first.plusDays(2))
        assertThat(load(id).startedOn).isEqualTo(first.plusDays(2))
    }

    @Test
    fun `no game is begun for a day that has not come, or for one before the first daily`() = runTest {
        assertThat(refusal { repository().dailyGame(GameKind.TARGET, Level.BASE, first.plusDays(1)) })
            .hasMessageThat().contains("has not come")
        clock = at("2026-12-19T09:00")
        assertThat(refusal { repository().dailyGame(GameKind.RIDDLE, Level.BASE, first.minusDays(1)) })
            .hasMessageThat().contains("no daily")
        assertThat(refusal { repository().dailyGame(GameKind.RIDDLE, Level.BASE, first) }).isNull()
    }

    @Test
    fun `the clock set back - a game already begun is given back, the same`() = runTest {
        clock = at("2026-12-20T09:00")
        val id = repository().dailyGame(GameKind.TARGET, Level.INTERMEDIATE, first.plusDays(2))
        clock = at("2026-12-18T09:00")
        assertThat(repository().dailyGame(GameKind.TARGET, Level.INTERMEDIATE, first.plusDays(2))).isEqualTo(id)
    }

    @Test
    fun `a game keeps the puzzle it was begun with, whatever the day's says now`() = runTest {
        val id = repository().dailyGame(GameKind.TARGET, Level.BASE, first)
        // As if a generator had changed before it is pinned: the game's own puzzle is what is played.
        database.openHelper.writableDatabase.execSQL("UPDATE games SET numbers = '2 6 6 8', number = 54 WHERE id = $id")
        val kept = target(id)
        assertThat(kept.puzzle.numbers).containsExactly(2, 6, 6, 8).inOrder()
        assertThat(kept.puzzle.target).isEqualTo(54)
        assertThat(kept.table).containsExactly(2, 6, 6, 8).inOrder()
    }

    @Test
    fun `saving twice changes nothing, and a game over is not played on`() = runTest {
        val id = repository().dailyGame(GameKind.RIDDLE, Level.BASE, first)
        val one = riddle(id).attempt(50)
        repository().save(id, one)
        repository().save(id, one)
        assertThat(storedAttempts(id)).containsExactly(50)

        val won = one.attempt(33)
        repository().save(id, won)
        val finishedAt = entity(id).finishedAt
        clock = at("2026-12-18T22:30")
        repository().save(id, won)
        assertThat(entity(id).finishedAt).isEqualTo(finishedAt)
        assertThat(refusal { repository().save(id, one) }).hasMessageThat().contains("is over")
    }

    @Test
    fun `a state that is not the game's own is not saved`() = runTest {
        val id = repository().dailyGame(GameKind.RIDDLE, Level.BASE, first)
        val other = repository().dailyGame(GameKind.RIDDLE, Level.INTERMEDIATE, first)
        repository().save(id, riddle(id).attempt(50))
        assertThat(
            refusal {
                repository().save(id, riddle(other).attempt(60))
            },
        ).hasMessageThat().contains("another game")
        // Attempts other than those kept.
        assertThat(refusal { repository().save(id, RiddleState(riddle(id).setup).attempt(20)) })
            .hasMessageThat().contains("other attempts")
        assertThat(storedAttempts(id)).containsExactly(50)
    }

    @Test
    fun `a game's moves go with it`() = runTest {
        val target = repository().dailyGame(GameKind.TARGET, Level.BASE, first)
        val riddle = repository().dailyGame(GameKind.RIDDLE, Level.BASE, first)
        repository().save(target, target(target).oneMove())
        repository().save(riddle, riddle(riddle).attempt(50))
        database.games().delete(target)
        database.games().delete(riddle)
        val db = database.openHelper.readableDatabase
        for (table in listOf("steps", "attempts")) {
            db.query("SELECT COUNT(*) FROM $table").use {
                it.moveToFirst()
                assertThat(it.getInt(0)).isEqualTo(0)
            }
        }
    }

    @Test
    fun `a game is seen as it is begun and as each move is saved`() = runTest {
        val id = repository().dailyGame(GameKind.RIDDLE, Level.BASE, first)
        repository().game(id).test {
            val start = checkNotNull(awaitItem()).state as RiddleState
            assertThat(start.attempts).isEmpty()
            repository().save(id, start.attempt(50))
            assertThat((checkNotNull(awaitItem()).state as RiddleState).attempts).containsExactly(50)
            cancelAndIgnoreRemainingEvents()
        }
        repository().game(id + 100).test {
            assertThat(awaitItem()).isNull()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `a day's games are seen in the rows' order - Target's levels, then the riddle's`() = runTest {
        assertThat(repository().dailies(first).first()).isEmpty()
        val riddle = repository().dailyGame(GameKind.RIDDLE, Level.BASE, first)
        val advanced = repository().dailyGame(GameKind.TARGET, Level.ADVANCED, first)
        val base = repository().dailyGame(GameKind.TARGET, Level.BASE, first)
        repository().dailies(first).test {
            assertThat(awaitItem().map { it.id }).containsExactly(base, advanced, riddle).inOrder()
            repository().save(riddle, riddle(riddle).attempt(33))
            val day = awaitItem()
            assertThat(day.map { it.id }).containsExactly(base, advanced, riddle).inOrder()
            assertThat(day.last().state.status).isEqualTo(GameStatus.WON)
            cancelAndIgnoreRemainingEvents()
        }
        assertThat(repository().dailies(first.plusDays(1)).first()).isEmpty()
    }

    @Test
    fun `what cannot be a game is an error, never a game made up`() = runTest {
        val target = entity(repository().dailyGame(GameKind.TARGET, Level.BASE, first))
        val riddle = entity(repository().dailyGame(GameKind.RIDDLE, Level.BASE, first))
        var replays = 0

        /** A game written by other hands than the repository's, with its moves, and what reading it says. */
        suspend fun read(
            game: GameEntity,
            steps: List<StepEntity> = emptyList(),
            attempts: List<Int> = emptyList(),
        ): Throwable? {
            val id = database.games().insertGame(game.copy(id = 0, practice = ++replays))
            database.games().insertSteps(
                steps.mapIndexed { position, step ->
                    step.copy(gameId = id, position = position)
                },
            )
            database.games().insertAttempts(
                attempts.mapIndexed { position, value ->
                    AttemptEntity(id, position, value)
                },
            )
            return refusal { repository().load(id) }
        }
        fun step(first: Int, operation: String, second: Int) = StepEntity(0, 0, first, operation, second)

        assertThat(read(target, listOf(step(2, "*", 3)))).isNull()
        assertThat(read(riddle, attempts = listOf(50))).isNull()
        assertThat(read(target.copy(dailyDate = null))).hasMessageThat().contains("without its date")
        assertThat(read(target.copy(kind = "factors"))).hasMessageThat().contains("factors")
        assertThat(read(target.copy(mode = "DAILY"))).hasMessageThat().contains("DAILY")
        assertThat(read(target.copy(level = 4))).hasMessageThat().contains("4")
        assertThat(read(target.copy(numbers = null))).hasMessageThat().contains("without its numbers")
        assertThat(read(target.copy(numbers = "3 6 x 7"))).hasMessageThat().contains("3 6 x 7")
        assertThat(read(riddle.copy(clues = "below:40 runes"))).hasMessageThat().contains("runes")
        assertThat(read(riddle.copy(numbers = "1 2"))).hasMessageThat().contains("with numbers")
        // A step off the table, an operation not known, a step that makes zero, a step after the win.
        assertThat(read(target, listOf(step(2, "*", 9)))).isInstanceOf(IllegalArgumentException::class.java)
        assertThat(read(target, listOf(step(2, "^", 3)))).hasMessageThat().contains("^")
        assertThat(read(target, listOf(step(2, "-", 3)))).isInstanceOf(IllegalArgumentException::class.java)
        assertThat(read(target.copy(status = "won"), listOf(step(2, "*", 3), step(1, "+", 2), step(0, "+", 1))))
            .hasMessageThat().contains("over")
        // A status the moves do not lead to; a Target with attempts; a riddle with steps; one tried twice.
        assertThat(read(target.copy(status = "won"), listOf(step(2, "*", 3)))).hasMessageThat().contains("kept as")
        assertThat(read(target, attempts = listOf(50))).hasMessageThat().contains("attempts")
        assertThat(read(riddle, listOf(step(0, "+", 1)))).hasMessageThat().contains("Target's moves")
        assertThat(read(riddle, attempts = listOf(50, 50))).hasMessageThat().contains("twice")
        // A daily left: a daily is never left.
        assertThat(
            read(riddle.copy(status = "lost", left = true), attempts = listOf(50)),
        ).hasMessageThat().contains("never left")
    }
}
