package com.callbackdev.thatsthenumber.core.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.data.db.ThatsTheNumberDatabase
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.domain.slide.Slide
import com.callbackdev.thatsthenumber.core.domain.slide.SlideGames
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Milestone
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.SlideState
import com.callbackdev.thatsthenumber.core.model.SlideStatus
import com.callbackdev.thatsthenumber.core.model.SlideTiles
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

/**
 * Slide's games kept (PLANNING.md §4.10, §4.12, §5), through Room and the real engine. The games are
 * the reference's (`tools/reference/slide.py`): its player makes the 256 of 20 December 2026 at the
 * 182nd push; the classic of seed 37 makes its 256 at the 173rd, its 512 at the 270th, and ends at
 * the 440th with 6212.
 */
@RunWith(AndroidJUnit4::class)
class SlideRepositoryTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val today = LocalDate.of(2026, 12, 20)
    private var clock: Clock = at("2026-12-20T21:30")
    private lateinit var database: ThatsTheNumberDatabase

    @Before
    fun open() {
        database = inMemory(context)
    }

    @After
    fun close() = database.close()

    /** The repository made anew at every ask, as after the process is gone: it holds nothing. */
    private fun repository() = SlideRepository(database) { DailyCalendar(clock) }

    private suspend fun load(id: Long) = checkNotNull(repository().load(id))

    private suspend fun state(id: Long) = load(id).state

    private suspend fun refusal(call: suspend () -> Unit): Throwable? = runCatching { call() }.exceptionOrNull()

    /** The classic of [seed] under way, no push played. */
    private suspend fun classicOf(seed: Long): Long = database.slides().insert(
        slideEntityOf(
            Slide.start(SlideGames.classic(seed)),
            practice = 0,
            startedAt = clock.millis(),
            startedOn = today,
        ),
    )

    @Test
    fun `a day's seven games are begun once each, on their own puzzles, whoever asks`() = runTest {
        val make = List(4) { async { repository().dayGame(today) } }.awaitAll().distinct()
        assertThat(make).hasSize(1)
        assertThat(state(checkNotNull(make.single())).setup).isEqualTo(SlideGames.day(today))
        for (level in Level.entries) {
            val problem = checkNotNull(repository().problem(level, today))
            val board = checkNotNull(repository().quotients(level, today))
            assertThat(repository().problem(level, today)).isEqualTo(problem)
            assertThat(repository().quotients(level, today)).isEqualTo(board)
            // The puzzle is read from the game's own row: the files' line, whole.
            assertThat(state(problem)).isEqualTo(Slide.start(SlideGames.daily(SlideMode.PROBLEM, level, today)))
            assertThat(state(board)).isEqualTo(Slide.start(SlideGames.daily(SlideMode.QUOTIENTS, level, today)))
        }
        assertThat(database.slides().everything()).hasSize(7)
    }

    @Test
    fun `only today's is begun, and one begun before midnight is its own day's and is finished`() = runTest {
        for (other in listOf(today.minusDays(1), today.plusDays(1), LocalDate.of(2026, 12, 17))) {
            assertWithMessage("$other").that(repository().dayGame(other)).isNull()
            assertWithMessage("$other").that(repository().problem(Level.BASE, other)).isNull()
            assertWithMessage("$other").that(repository().quotients(Level.BASE, other)).isNull()
        }
        assertThat(database.slides().everything()).isEmpty()

        clock = at("2026-12-20T23:58")
        val id = checkNotNull(repository().problem(Level.BASE, today))
        clock = at("2026-12-21T00:03")
        assertThat(repository().problem(Level.BASE, today)).isEqualTo(id)
        repository().save(id, state(id).alongTheWay())
        val record = repository().observeCounted().first().single()
        assertThat(record.date).isEqualTo(today)
        assertThat(record.startedOn).isEqualTo(today)
        assertThat(record.finishedAt).isEqualTo(clock.millis())
        // A phone whose clock stands before the first daily has no day to begin, and does not stop.
        clock = at("2026-12-01T10:00")
        assertThat(repository().dayGame(LocalDate.of(2026, 12, 1))).isNull()
    }

    @Test
    fun `a push is kept as it is made and taken up, an undo and a start again too`() = runTest {
        val id = checkNotNull(repository().problem(Level.INTERMEDIATE, today))
        val start = state(id)
        val one = start.corner()
        repository().save(id, one)
        assertThat(state(id)).isEqualTo(one)
        val two = one.corner()
        repository().save(id, two)
        assertThat(state(id)).isEqualTo(two)
        val row = checkNotNull(database.slides().game(id))
        assertThat(row.pushes).isEqualTo(Stored.pushes(two.pushes))
        assertThat(row.score to row.top).isEqualTo(two.score to two.top)

        repository().save(id, Slide.undo(two))
        assertThat(state(id)).isEqualTo(one)
        repository().save(id, Slide.startAgain(one))
        assertThat(state(id)).isEqualTo(start)
        // The same state saved twice changes nothing.
        repository().save(id, start)
        assertThat(state(id)).isEqualTo(start)
        assertThat(load(id).startedOn).isEqualTo(today)
    }

    @Test
    fun `the classic is one under way, from a seed of its own, and a new one ends it with its score`() = runTest {
        val first = repository().classic()
        assertThat(repository().classic()).isEqualTo(first)
        // Untried it gives way and leaves no trace, another seed in its place.
        val second = repository().newClassic()
        assertThat(repository().load(first)).isNull()
        val seed = (state(second).setup.puzzle as SlideTiles).seed
        val played = state(second).corner().corner().corner()
        repository().save(second, played)
        assertThat(state(second)).isEqualTo(played)

        clock = at("2026-12-20T22:00")
        val third = repository().newClassic()
        assertThat((state(third).setup.puzzle as SlideTiles).seed).isNotEqualTo(seed)
        val ended = state(second)
        assertThat(ended.status).isEqualTo(SlideStatus.ENDED)
        assertThat(ended.score to ended.top).isEqualTo(played.score to played.top)
        assertThat(repository().classic()).isEqualTo(third)
        assertThat(repository().observeCounted().first().map { it.id }).containsExactly(second)
        // Over, it is not played on.
        assertThat(refusal { repository().save(second, played.corner()) })
            .isInstanceOf(IllegalArgumentException::class.java)
    }

    @Test
    fun `the classic and Make the 256 have no undo, on disk either`() = runTest {
        for (id in listOf(repository().classic(), checkNotNull(repository().dayGame(today)))) {
            val start = state(id)
            val one = start.corner()
            repository().save(id, one)
            assertThat(refusal { repository().save(id, start) }).isInstanceOf(IllegalArgumentException::class.java)
            assertThat(state(id)).isEqualTo(one)
        }
    }

    @Test
    fun `the n-th free one of a level, one under way a mode, an untried one giving way, a tried one asked about`() =
        runTest {
            val begun = repository().freeProblem(Level.BASE) as Free.Begun
            assertThat(state(begun.id).setup).isEqualTo(SlideGames.free(SlideMode.PROBLEM, Level.BASE, 0))
            assertThat(repository().freeProblem(Level.ADVANCED)).isEqualTo(Free.UnderWay(begun.id))
            // Quotients has its own.
            val board = repository().freeQuotients(Level.BASE) as Free.Begun
            assertThat(state(board.id).setup).isEqualTo(SlideGames.free(SlideMode.QUOTIENTS, Level.BASE, 0))

            // Untried: gone, and its puzzle comes again as the level's first.
            val other = repository().newFreeProblem(Level.ADVANCED) as NewFree.Drawn
            assertThat(repository().load(begun.id)).isNull()
            assertThat(state(other.id).setup).isEqualTo(SlideGames.free(SlideMode.PROBLEM, Level.ADVANCED, 0))

            repository().save(other.id, state(other.id).corner())
            assertThat(repository().newFreeProblem(Level.ADVANCED)).isEqualTo(NewFree.Tried(other.id))
            repository().leave(other.id)
            assertThat(state(other.id).status).isEqualTo(SlideStatus.LOST)
            assertThat(state(other.id).left).isTrue()
            assertThat(state(other.id).waySeen).isFalse()
            val next = repository().newFreeProblem(Level.ADVANCED) as NewFree.Drawn
            assertThat(state(next.id).setup).isEqualTo(SlideGames.free(SlideMode.PROBLEM, Level.ADVANCED, 1))
            // The board was not touched by any of it, and gives way on its own.
            val newBoard = repository().newFreeQuotients(Level.INTERMEDIATE) as NewFree.Drawn
            assertThat(repository().load(board.id)).isNull()
            assertThat(state(newBoard.id).setup.level).isEqualTo(Level.INTERMEDIATE)
        }

    @Test
    fun `a way seen and a free one left are told apart, and a day's is never left`() = runTest {
        val seen = repository().freeQuotients(Level.BASE).id
        repository().save(seen, Slide.seeTheWay(state(seen).corner()))
        val left = repository().freeQuotients(Level.BASE).id
        repository().save(left, state(left).corner())
        repository().leave(left)
        assertThat(repository().observeCounted().first().map { Triple(it.id, it.waySeen, it.left) })
            .containsExactly(Triple(seen, true, false), Triple(left, false, true)).inOrder()

        val day = checkNotNull(repository().quotients(Level.BASE, today))
        repository().save(day, state(day).corner())
        assertThat(refusal { repository().leave(day) }).isInstanceOf(IllegalArgumentException::class.java)
        assertThat(state(day).status).isEqualTo(SlideStatus.PLAYING)
    }

    @Test
    fun `a day's game over is replayed as practice, which counts nowhere`() = runTest {
        val id = checkNotNull(repository().problem(Level.ADVANCED, today))
        assertThat(refusal { repository().practice(SlideMode.PROBLEM, Level.ADVANCED, today) })
            .isInstanceOf(IllegalArgumentException::class.java)
        repository().save(id, Slide.seeTheWay(state(id)))
        val replay = repository().practice(SlideMode.PROBLEM, Level.ADVANCED, today)
        assertThat(repository().practice(SlideMode.PROBLEM, Level.ADVANCED, today)).isEqualTo(replay)
        assertThat(load(replay).practice).isEqualTo(1)
        assertThat(state(replay)).isEqualTo(Slide.start(state(id).setup))
        // Won in its fewest at the advanced level: Perfect shot's own, but a practice.
        assertThat(repository().save(replay, state(replay).alongTheWay())).isEmpty()
        assertThat(load(repository().practice(SlideMode.PROBLEM, Level.ADVANCED, today)).practice).isEqualTo(2)
        assertThat(repository().observeCounted().first().map { it.id }).containsExactly(id)
        assertThat(repository().problem(Level.ADVANCED, today)).isEqualTo(id)
        assertThat(database.games().milestones()).isEmpty()
    }

    @Test
    fun `Make the 256 made is a milestone at its push, and its practice reaches none`() = runTest {
        val id = checkNotNull(repository().dayGame(today))
        val told = play(id)
        assertThat(told).containsExactly(182, setOf(Milestone.TILE_256))
        assertThat(state(id).status).isEqualTo(SlideStatus.WON)
        assertThat(play(repository().practice(SlideMode.DAY, null, today))).isEmpty()
        val record = repository().observeCounted().first().single()
        assertThat(listOf(record.moves, record.score, record.top)).containsExactly(182, 2272, 256).inOrder()
    }

    @Test
    fun `a classic's 256 and 512 are milestones at the push that makes them, once, long before its end`() = runTest {
        val id = classicOf(37)
        assertThat(play(id))
            .containsExactly(173, setOf(Milestone.TILE_256), 270, setOf(Milestone.TILE_512))
        val end = state(id)
        assertThat(end.status).isEqualTo(SlideStatus.ENDED)
        assertThat(end.moves to end.score).isEqualTo(440 to 6212)
        assertThat(database.games().milestones().map { it.id }).containsExactly("tile_256", "tile_512")
        // The same game again: nothing new.
        assertThat(play(classicOf(37))).isEmpty()
    }

    @Test
    fun `Perfect shot and Clean sweep at the advanced level in the fewest, and a Slide game reaches no other's`() =
        runTest {
            // The day's Target and Riddle won, their milestone taken away: a Slide game must not give it back.
            val games = GameRepository(database) { DailyCalendar(clock) }
            for (kind in GameKind.entries) {
                val id = games.dailyGame(kind, Level.BASE, today)
                games.save(id, checkNotNull(games.load(id)).state.won())
            }
            database.games().deleteMilestones()

            suspend fun won(id: Long?) = repository().save(checkNotNull(id), state(id).alongTheWay())
            assertThat(won(repository().problem(Level.INTERMEDIATE, today))).isEmpty()
            assertThat(won(repository().problem(Level.ADVANCED, today))).containsExactly(Milestone.PERFECT_SHOT)
            assertThat(won(repository().quotients(Level.BASE, today))).isEmpty()
            assertThat(won(repository().quotients(Level.ADVANCED, today))).containsExactly(Milestone.CLEAN_SWEEP)
            assertThat(won(repository().freeQuotients(Level.ADVANCED).id)).isEmpty()
        }

    @Test
    fun `a state of another game, or a row that cannot be one, is refused`() = runTest {
        val base = checkNotNull(repository().problem(Level.BASE, today))
        val advanced = checkNotNull(repository().problem(Level.ADVANCED, today))
        assertThat(refusal { repository().save(base, state(advanced)) })
            .isInstanceOf(IllegalArgumentException::class.java)
        assertThat(repository().load(99)).isNull()
        assertThat(refusal { repository().save(99, state(base)) }).isInstanceOf(IllegalStateException::class.java)
        // A score the pushes do not make: an error, never a game made up.
        database.slides().setLine(base, "", score = 4, top = state(base).top)
        assertThat(refusal { repository().load(base) }).isInstanceOf(IllegalStateException::class.java)
    }

    /**
     * Game [id] played to its end by the reference's player, saved after every push: the milestones
     * told, by the push that told them.
     */
    private suspend fun play(id: Long): Map<Int, Set<Milestone>> {
        val told = mutableMapOf<Int, Set<Milestone>>()
        var state: SlideState = state(id)
        val repository = repository()
        while (!state.status.finished) {
            state = state.corner()
            val reached = repository.save(id, state)
            if (reached.isNotEmpty()) told[state.moves] = reached
        }
        assertThat(state(id)).isEqualTo(state)
        return told
    }

    @Test
    fun `a day's games are its counted ones as they change, never a practice nor another day's`() = runTest {
        assertThat(repository().dayGames(today).first()).isEmpty()
        val make = checkNotNull(repository().dayGame(today))
        val problem = checkNotNull(repository().problem(Level.BASE, today))
        repository().classic()
        repository().freeProblem(Level.BASE)
        repository().save(problem, state(problem).alongTheWay())
        repository().practice(SlideMode.PROBLEM, Level.BASE, today)
        val day = repository().dayGames(today).first()
        assertThat(day.map { it.id }).containsExactly(make, problem)
        assertThat(day.single { it.id == problem }.state).isEqualTo(state(problem))
        assertThat(repository().dayGames(today.plusDays(1)).first()).isEmpty()
    }

    @Test
    fun `the games under way are of no day, one a mode, and go as they end`() = runTest {
        repository().dayGame(today)
        assertThat(repository().underWay().first()).isEmpty()
        val classic = repository().classic()
        val problem = (repository().freeProblem(Level.ADVANCED) as Free.Begun).id
        val board = (repository().freeQuotients(Level.BASE) as Free.Begun).id
        assertThat(repository().underWay().first().mapValues { it.value.id }).containsExactly(
            SlideMode.CLASSIC,
            classic,
            SlideMode.PROBLEM,
            problem,
            SlideMode.QUOTIENTS,
            board,
        )
        repository().save(board, state(board).alongTheWay())
        assertThat(repository().underWay().first().keys).containsExactly(SlideMode.CLASSIC, SlideMode.PROBLEM)
    }

    /** The kinds whose first lines are due now: the classic's with Make the 256's, the Problems', Quotients'. */
    private suspend fun due() = SlideMode.entries.filter { repository().linesDue(it) }

    @Test
    fun `a kind's first lines are due until one of its games is over, and never for another's`() = runTest {
        assertThat(due()).containsExactlyElementsIn(SlideMode.entries)
        // Opened and played, still the first; its way seen, it is over.
        val board = checkNotNull(repository().quotients(Level.BASE, today))
        repository().save(board, state(board).corner())
        assertThat(due()).containsExactlyElementsIn(SlideMode.entries)
        repository().save(board, Slide.seeTheWay(state(board)))
        assertThat(due()).containsExactly(SlideMode.CLASSIC, SlideMode.DAY, SlideMode.PROBLEM)
        // Its practice, and the next board, are past them too.
        repository().practice(SlideMode.QUOTIENTS, Level.BASE, today)
        assertThat(repository().linesDue(SlideMode.QUOTIENTS)).isFalse()

        // A free one that gives way untried was no game; one left is.
        repository().freeProblem(Level.BASE)
        val free = (repository().newFreeProblem(Level.BASE) as NewFree.Drawn).id
        assertThat(repository().linesDue(SlideMode.PROBLEM)).isTrue()
        repository().save(free, state(free).corner())
        repository().leave(free)
        assertThat(due()).containsExactly(SlideMode.CLASSIC, SlideMode.DAY)
    }

    @Test
    fun `the classic and Make the 256 are one kind, whichever is over first`() = runTest {
        val classic = repository().classic()
        repository().save(classic, state(classic).corner().corner())
        assertThat(repository().linesDue(SlideMode.DAY)).isTrue()
        repository().newClassic()
        assertThat(due()).containsExactly(SlideMode.PROBLEM, SlideMode.QUOTIENTS)
    }
}
