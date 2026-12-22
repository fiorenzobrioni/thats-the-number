package com.callbackdev.thatsthenumber.core.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.domain.game.LatticeLinesDue
import com.callbackdev.thatsthenumber.core.domain.lattice.Lattice
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticeGrids
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticeLadder
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.LatticeMove.Clear
import com.callbackdev.thatsthenumber.core.model.LatticeMove.Note
import com.callbackdev.thatsthenumber.core.model.LatticeMove.Put
import com.callbackdev.thatsthenumber.core.model.LatticeMove.Strike
import com.callbackdev.thatsthenumber.core.model.LatticeStanding
import com.callbackdev.thatsthenumber.core.model.LatticeState
import com.callbackdev.thatsthenumber.core.model.LatticeStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Milestone
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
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

/** The Lattice's games kept (PLANNING.md §4.11, §4.12, §5), through Room and the real engine. */
@RunWith(AndroidJUnit4::class)
class LatticeRepositoryTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val today = LocalDate.of(2026, 12, 22)
    private var clock: Clock = at("2026-12-22T21:30")
    private lateinit var database: ThatsTheNumberDatabase

    @Before
    fun open() {
        database = inMemory(context)
    }

    @After
    fun close() = database.close()

    /** The repository made anew at every ask, as after the process is gone: it holds nothing. */
    private fun repository() = LatticeRepository(database) { DailyCalendar(clock) }

    private suspend fun load(id: Long) = checkNotNull(repository().load(id))

    private suspend fun state(id: Long) = load(id).state

    private suspend fun ladder() = repository().observeLadder().first()

    private suspend fun solve(number: Int, level: Level, place: Int): Set<Milestone> {
        val id = repository().grid(number, level, place)
        return repository().save(id, state(id).filled())
    }

    private suspend fun refusal(call: suspend () -> Unit): Throwable? = runCatching { call() }.exceptionOrNull()

    @Test
    fun `a grid is begun once, on its file's line, whoever asks, and is the same one once solved`() = runTest {
        val ids = List(4) { async { repository().grid(12, Level.ADVANCED, 6) } }.awaitAll().distinct()
        val id = ids.single()
        assertThat(state(id)).isEqualTo(Lattice.start(LatticeGrids.at(12, Level.ADVANCED, 6)))
        assertThat(load(id).startedOn).isEqualTo(today)
        assertThat(load(id).practice).isEqualTo(0)
        repository().save(id, state(id).filled())
        assertThat(repository().grid(12, Level.ADVANCED, 6)).isEqualTo(id)
        assertThat(state(id).status).isEqualTo(LatticeStatus.SOLVED)
        assertThat(database.lattices().everything()).hasSize(1)
    }

    @Test
    fun `a grid of each number and level is read back from its own row as its file has it`() = runTest {
        for (number in LatticeLadder.NUMBERS) {
            for (level in LatticeLadder.levels(number)) {
                val id = repository().grid(number, level, 0)
                assertThat(state(id)).isEqualTo(Lattice.start(LatticeGrids.at(number, level, 0)))
            }
        }
    }

    @Test
    fun `a grid the ladder has not is refused, and nothing is kept`() = runTest {
        val none = listOf(
            Triple(16, Level.BASE, 0),
            Triple(8, Level.ADVANCED, 0),
            Triple(6, Level.BASE, 10),
            Triple(12, Level.BASE, -1),
        )
        for ((number, level, place) in none) {
            assertWithMessage("$number $level $place").that(refusal { repository().grid(number, level, place) })
                .isInstanceOf(IllegalArgumentException::class.java)
        }
        assertThat(database.lattices().everything()).isEmpty()
    }

    @Test
    fun `every kind of move is kept as it is made and taken up after the process is gone, an undo too`() = runTest {
        // Grid 1 of 12 at the base level: 3 given in cells 14 and 31.
        val id = repository().grid(12, Level.BASE, 0)
        val moves = listOf(
            Note(0, 1),
            Note(0, 4),
            Note(1, 4),
            Put(0, 4),
            Put(0, 2),
            Clear(0),
            Strike(20, 6),
            Strike(20, 6),
            Note(35, 12),
            Clear(35),
            Put(35, 12),
        )
        var played = state(id)
        for (move in moves) {
            played = played.played(move)
            repository().save(id, played)
            assertWithMessage("$move").that(state(id)).isEqualTo(played)
        }
        assertThat(checkNotNull(database.lattices().game(id)).moves)
            .isEqualTo("n000n003n013p003p001c000s324s324n555c550p555")
        // Taken back one by one, to the grid as it began.
        while (played.moves.isNotEmpty()) {
            played = Lattice.undo(played)
            repository().save(id, played)
            assertThat(state(id)).isEqualTo(played)
        }
        assertThat(state(id)).isEqualTo(Lattice.start(LatticeGrids.at(12, Level.BASE, 0)))
    }

    @Test
    fun `a help is kept through an undo and a start again, never taken back, and what it shows is not kept`() =
        runTest {
            val id = repository().grid(12, Level.BASE, 0)
            val helped = Lattice.help(state(id))
            repository().save(id, helped)
            assertThat(state(id)).isEqualTo(helped.copy(hint = null))
            assertThat(state(id).helps).isEqualTo(1)
            val played = helped.oneRight().oneRight()
            repository().save(id, played)
            repository().save(id, Lattice.undo(played))
            assertThat(state(id).helps).isEqualTo(1)
            repository().save(id, Lattice.startAgain(played))
            assertThat(state(id).moves).isEmpty()
            assertThat(state(id).helps).isEqualTo(1)
            assertThat(refusal { repository().save(id, Lattice.start(played.grid)) })
                .isInstanceOf(IllegalArgumentException::class.java)
            assertThat(state(id).helps).isEqualTo(1)
        }

    @Test
    fun `several are under way at once, each as it was left, one only opened still waiting`() = runTest {
        val twelve = repository().grid(12, Level.BASE, 0)
        repository().save(twelve, state(twelve).oneRight())
        clock = at("2026-12-22T21:40")
        val eight = repository().grid(8, Level.BASE, 3)
        repository().save(eight, Lattice.help(state(eight)).oneRight().oneRight())
        val opened = repository().grid(36, Level.ADVANCED, 49)
        val helped = repository().grid(36, Level.ADVANCED, 48)
        repository().save(helped, Lattice.help(state(helped)))

        val played = at("2026-12-22T21:30").millis()
        assertThat(ladder()).containsExactly(
            LatticeStanding(twelve, 12, Level.BASE, 0, 0, LatticeStatus.PLAYING, played),
            LatticeStanding(eight, 8, Level.BASE, 3, 1, LatticeStatus.PLAYING, clock.millis()),
            LatticeStanding(opened, 36, Level.ADVANCED, 49, 0, LatticeStatus.PLAYING, null),
            LatticeStanding(helped, 36, Level.ADVANCED, 48, 1, LatticeStatus.PLAYING, null),
        ).inOrder()
        assertThat(ladder().map { it.underWay }).containsExactly(true, true, false, false).inOrder()
        assertThat(state(twelve).moves).hasSize(1)
        assertThat(state(eight).moves).hasSize(2)

        // Played on it is the last played; taken back whole it waits again.
        clock = at("2026-12-22T21:50")
        repository().save(twelve, state(twelve).oneRight())
        assertThat(ladder().first().playedAt).isEqualTo(clock.millis())
        repository().save(twelve, Lattice.startAgain(state(twelve)))
        assertThat(ladder().first().underWay).isFalse()
        assertThat(ladder().first().playedAt).isNull()
    }

    @Test
    fun `the same state saved twice changes nothing, not even when it was played`() = runTest {
        val id = repository().grid(6, Level.BASE, 0)
        val one = state(id).oneRight()
        repository().save(id, one)
        val kept = database.lattices().game(id)
        clock = at("2026-12-23T08:00")
        repository().save(id, one)
        assertThat(database.lattices().game(id)).isEqualTo(kept)
    }

    @Test
    fun `the last number wrong leaves it under way, put right it is solved and counted`() = runTest {
        val id = repository().grid(12, Level.BASE, 0)
        val almost = generateSequence(state(id)) { if (it.toFill == 1) null else it.oneRight() }.last()
        val open = almost.numbers.indexOf(0)
        val right = almost.grid.solution[open]
        val wrong = almost.played(Put(open, if (right == 1) 2 else 1))
        assertThat(repository().save(id, wrong)).isEmpty()
        assertThat(state(id)).isEqualTo(wrong)
        assertThat(state(id).status).isEqualTo(LatticeStatus.PLAYING)
        assertThat(repository().observeCounted().first()).isEmpty()

        clock = at("2026-12-23T00:05")
        repository().save(id, wrong.played(Put(open, right)))
        val record = repository().observeCounted().first().single()
        assertThat(record.id).isEqualTo(id)
        assertThat(Triple(record.number, record.level, record.place)).isEqualTo(Triple(12, Level.BASE, 0))
        assertThat(record.withoutHelp).isTrue()
        assertThat(record.finishedAt).isEqualTo(clock.millis())
        assertThat(ladder().single().solved).isTrue()
        assertThat(ladder().single().playedAt).isEqualTo(clock.millis())
        assertThat(load(id).startedOn).isEqualTo(today)
    }

    @Test
    fun `a grid solved is replayed as practice, which counts nowhere`() = runTest {
        val id = repository().grid(36, Level.ADVANCED, 0)
        assertThat(refusal { repository().practice(36, Level.ADVANCED, 0) })
            .isInstanceOf(IllegalArgumentException::class.java)
        repository().save(id, state(id).oneRight())
        assertThat(refusal { repository().practice(36, Level.ADVANCED, 0) })
            .isInstanceOf(IllegalArgumentException::class.java)
        // Solved with a help: not the great lattice.
        assertThat(repository().save(id, Lattice.help(state(id)).filled())).isEmpty()
        val solved = state(id)

        val replay = repository().practice(36, Level.ADVANCED, 0)
        assertThat(repository().practice(36, Level.ADVANCED, 0)).isEqualTo(replay)
        assertThat(load(replay).practice).isEqualTo(1)
        assertThat(state(replay)).isEqualTo(Lattice.start(solved.grid))
        // Solved without help this time: a practice, so no milestone and no better result.
        assertThat(repository().save(replay, state(replay).filled())).isEmpty()
        assertThat(database.games().milestones()).isEmpty()
        assertThat(repository().observeCounted().first().single().helps).isEqualTo(1)
        assertThat(ladder().map { it.id }).containsExactly(id)
        assertThat(repository().grid(36, Level.ADVANCED, 0)).isEqualTo(id)
        assertThat(load(repository().practice(36, Level.ADVANCED, 0)).practice).isEqualTo(2)
    }

    @Test
    fun `every shape is told at the seventh number's grid, once, and the great lattice without help`() = runTest {
        val other = LatticeLadder.NUMBERS - 36
        for (number in other) assertWithMessage("$number").that(solve(number, Level.BASE, 0)).isEmpty()
        assertThat(solve(12, Level.ADVANCED, 0)).isEmpty()
        // The seventh number, and its advanced grid at once.
        assertThat(solve(36, Level.ADVANCED, 0)).containsExactly(Milestone.EVERY_SHAPE, Milestone.GREAT_LATTICE)
        assertThat(database.games().milestones().associate { it.id to it.unlockedAt })
            .containsExactly("every_shape", clock.millis(), "great_lattice", clock.millis())
        assertThat(solve(36, Level.ADVANCED, 1)).isEmpty()
    }

    @Test
    fun `the hundredth grid is a milestone, not the ninety-ninth`() = runTest {
        val grids = listOf(Level.BASE, Level.INTERMEDIATE).flatMap { level -> (0 until 50).map { level to it } }
        val told = grids.map { (level, place) -> solve(12, level, place) }
        assertThat(told.take(99).flatten()).isEmpty()
        assertThat(told.last()).containsExactly(Milestone.HUNDRED_GRIDS)
    }

    @Test
    fun `a grid solved gives back none of the daily's milestones, nor a daily the Lattice's`() = runTest {
        val games = GameRepository(database) { DailyCalendar(clock) }
        for (kind in GameKind.entries) {
            val id = games.dailyGame(kind, Level.BASE, today)
            games.save(id, checkNotNull(games.load(id)).state.won())
        }
        database.games().deleteMilestones()
        assertThat(solve(36, Level.ADVANCED, 0)).containsExactly(Milestone.GREAT_LATTICE)
        database.games().deleteMilestones()
        val id = games.dailyGame(GameKind.TARGET, Level.ADVANCED, today)
        assertThat(games.save(id, checkNotNull(games.load(id)).state.won())).doesNotContain(Milestone.GREAT_LATTICE)
    }

    @Test
    fun `a state of another grid, one solved played on, or a row that cannot be one, is refused`() = runTest {
        val one = repository().grid(12, Level.BASE, 0)
        val two = repository().grid(12, Level.BASE, 1)
        val before = state(one)
        assertThat(refusal { repository().save(one, state(two)) }).isInstanceOf(IllegalArgumentException::class.java)
        assertThat(repository().load(99)).isNull()
        assertThat(refusal { repository().save(99, before) }).isInstanceOf(IllegalStateException::class.java)

        val solved = before.filled()
        repository().save(one, solved)
        // The same end again says nothing; anything else is refused.
        assertThat(repository().save(one, solved)).isEmpty()
        val on = listOf<LatticeState>(before, before.oneRight(), solved.copy(helps = 1))
        for (state in on) {
            assertThat(refusal { repository().save(one, state) }).isInstanceOf(IllegalArgumentException::class.java)
        }
        assertThat(state(one)).isEqualTo(solved)

        // Moves that do not lead where the row says, or that are none: an error, never a game made up.
        database.lattices().finish(two, "solved", clock.millis())
        assertThat(refusal { repository().load(two) }).isInstanceOf(IllegalStateException::class.java)
        database.lattices().setLine(one, "p0", 0, clock.millis())
        assertThat(refusal { repository().load(one) }).isInstanceOf(IllegalStateException::class.java)
    }

    @Test
    fun `the first lines are due until a grid is solved, the silent border's until one that has some`() = runTest {
        suspend fun due() = repository().linesDue()
        assertThat(due()).isEqualTo(LatticeLinesDue(first = true, silent = true))
        val id = repository().grid(12, Level.BASE, 0)
        repository().save(id, state(id).oneRight())
        assertThat(due()).isEqualTo(LatticeLinesDue(first = true, silent = true))

        solve(8, Level.BASE, 0)
        assertThat(due()).isEqualTo(LatticeLinesDue(first = false, silent = true))
        val replay = repository().practice(8, Level.BASE, 0)
        repository().save(replay, state(replay).filled())
        assertThat(due()).isEqualTo(LatticeLinesDue(first = false, silent = true))

        // Solved, with a help as without.
        repository().save(id, Lattice.help(state(id)).filled())
        assertThat(due()).isEqualTo(LatticeLinesDue(first = false, silent = false))
    }

    @Test
    fun `a first grid of another number than 8 solved ends them all`() = runTest {
        solve(6, Level.BASE, 3)
        assertThat(repository().linesDue()).isEqualTo(LatticeLinesDue(first = false, silent = false))
    }
}
