package com.callbackdev.thatsthenumber.core.domain.slide

import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Push
import com.callbackdev.thatsthenumber.core.model.Push.DOWN
import com.callbackdev.thatsthenumber.core.model.Push.LEFT
import com.callbackdev.thatsthenumber.core.model.Push.RIGHT
import com.callbackdev.thatsthenumber.core.model.Push.UP
import com.callbackdev.thatsthenumber.core.model.QuotientsBoard
import com.callbackdev.thatsthenumber.core.model.SlideBoard
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.SlideProblem
import com.callbackdev.thatsthenumber.core.model.SlideSetup
import com.callbackdev.thatsthenumber.core.model.SlideState
import com.callbackdev.thatsthenumber.core.model.SlideStatus
import com.callbackdev.thatsthenumber.core.model.SlideTiles
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Assert.assertThrows
import org.junit.Test
import java.time.LocalDate
import java.util.zip.CRC32

/**
 * Slide's four modes (PLANNING.md §4.10, §4.12's «Slide's entering tiles» and «Slide's modes»). From
 * 1.0.0 the tiles Make the 256 draws are fixed for good (§6.3): see `ContractTest`.
 */
class SlideTest {
    private fun moved(state: SlideState, push: Push): SlidePlay.Moved = Slide.push(state, push) as SlidePlay.Moved

    private fun play(state: SlideState, vararg pushes: Push): SlideState = pushes.fold(state) { s, p ->
        moved(s, p).state
    }

    /** The reference's player: left, down, right or up, the first that changes the board, until the game is over. */
    private fun corner(start: SlideState): SlideState {
        var state = start
        while (!state.status.finished) {
            state = listOf(LEFT, DOWN, RIGHT, UP).firstNotNullOf { (Slide.push(state, it) as? SlidePlay.Moved)?.state }
        }
        return state
    }

    private fun assertGame(state: SlideState, game: SlideReference.Game) {
        val ends = if (state.status == SlideStatus.WON) "made" else "blocked"
        assertThat(ends).isEqualTo(game.ends)
        assertThat(state.moves).isEqualTo(game.pushes)
        assertThat(state.score).isEqualTo(game.score)
        assertThat(state.top).isEqualTo(game.highest)
        assertThat(state.board.toString()).isEqualTo(game.board)
        if (game.way != null) {
            val crc = CRC32().apply {
                update(state.pushes.joinToString("") { WayLetters.of(it).toString() }.toByteArray())
            }
            assertThat(crc.value).isEqualTo(game.way)
        }
    }

    // -- The classic and Make the 256 ----------------------------------------------------------

    @Test
    fun `Make the 256 on seven dates is the reference's, from its first tiles to its end`() {
        for (day in SlideReference.DAYS) {
            val setup = SlideGames.day(day.date)
            assertThat(SlideOrders.daySeed(day.date)).isEqualTo(day.seed)
            val start = Slide.start(setup)
            assertWithMessage("${day.date}").that(start.board.toString()).isEqualTo(day.start)
            val end = corner(start)
            assertGame(end, day.game)
            assertThat(end.status).isEqualTo(if (day.game.ends == "made") SlideStatus.WON else SlideStatus.LOST)
        }
    }

    @Test
    fun `a classic played to its end is the reference's, and ends, never won or lost`() {
        for ((seed, game) in SlideReference.CLASSICS) {
            val end = corner(Slide.start(SlideGames.classic(seed)))
            assertGame(end, game)
            assertThat(end.status).isEqualTo(SlideStatus.ENDED)
            assertThat(Slide.blocked(end)).isTrue()
            assertThat(Slide.push(end, LEFT)).isEqualTo(SlidePlay.Refused)
        }
    }

    @Test
    fun `Make the 256 is won at the push that makes it, with tiles left on the board`() {
        val day = SlideReference.DAYS.first { it.game.ends == "made" }
        val end = corner(Slide.start(SlideGames.day(day.date)))
        assertThat(end.status).isEqualTo(SlideStatus.WON)
        assertThat(end.board.top).isEqualTo(256)
        assertThat(end.board.tiles).isGreaterThan(1)
        assertThat(Slide.blocked(end)).isFalse()
        assertThat(Slide.push(end, LEFT)).isEqualTo(SlidePlay.Refused)
    }

    @Test
    fun `the n-th tile is the same after different pushes, and a game taken up is the one played`() {
        val setup = SlideGames.day(LocalDate.of(2026, 12, 18))
        val start = Slide.start(setup)
        val one = moved(start, LEFT)
        val other = moved(start, RIGHT)
        // The third tile after two pushes: its value the same, and its cell the same place among the empty cells.
        assertThat(one.entered!!.value).isEqualTo(other.entered!!.value)
        assertThat(one.state.board.empties.indexOf(one.entered!!.cell))
            .isEqualTo(other.state.board.empties.indexOf(other.entered!!.cell))
        // The n-th tile whatever came before: a board of fourteen empty cells, two ways.
        val seed = SlideOrders.daySeed(LocalDate.of(2026, 12, 18))
        val a = board("2 0 0 0 / 0 0 0 0 / 0 0 0 0 / 0 0 0 4")
        val b = board("0 0 0 0 / 0 8 2 0 / 0 0 0 0 / 0 0 0 0")
        for (n in 0 until 200) {
            val x = Entry.drawn(a, seed, n)
            val y = Entry.drawn(b, seed, n)
            assertThat(x.value).isEqualTo(y.value)
            assertThat(a.empties.indexOf(x.cell)).isEqualTo(b.empties.indexOf(y.cell))
        }
        assertThrows(IllegalArgumentException::class.java) {
            Entry.drawn(board("2 3 5 7 / 3 5 7 2 / 5 7 2 3 / 7 2 3 5"), seed, 0)
        }

        val played = corner(Slide.start(SlideGames.classic(42)))
        val takenUp = Slide.resume(SlideGames.classic(42), played.pushes, SlideStatus.ENDED, left = false)
        assertThat(takenUp).isEqualTo(played)
        val halfway = Slide.resume(SlideGames.classic(42), played.pushes.take(50), SlideStatus.PLAYING, left = false)
        assertThat(halfway).isEqualTo(play(Slide.start(SlideGames.classic(42)), *played.pushes.take(50).toTypedArray()))
    }

    @Test
    fun `a push that changes nothing is no move, nothing enters, nothing is counted`() {
        // A year on, Make the 256 begins with its two tiles against the left wall.
        val start = Slide.start(SlideGames.day(LocalDate.of(2027, 12, 18)))
        assertThat(start.board.toString()).isEqualTo("2 0 0 0 / 2 0 0 0 / 0 0 0 0 / 0 0 0 0")
        assertThat(Slide.push(start, LEFT)).isEqualTo(SlidePlay.Still)
        assertThat(Slide.push(problemGame(), UP)).isEqualTo(SlidePlay.Still)
        // The next push that moves brings the tile that one would have: none was spent.
        assertThat(moved(start, UP)).isEqualTo(moved(Slide.start(SlideGames.day(LocalDate.of(2027, 12, 18))), UP))
        assertThat(
            moved(start, UP).entered,
        ).isEqualTo(Entry.drawn(moved(start, UP).pushed.board, start.setup.seed(), 2))
    }

    @Test
    fun `the classic's new game ends it as it stands, its score kept, the classic and the day have no undo`() {
        val state = play(Slide.start(SlideGames.classic(7)), LEFT, UP, LEFT, UP)
        val ended = Slide.end(state)
        assertThat(ended.status).isEqualTo(SlideStatus.ENDED)
        assertThat(ended.score).isEqualTo(state.score)
        assertThat(ended.top).isEqualTo(state.top)
        assertThat(Slide.resume(SlideGames.classic(7), state.pushes, SlideStatus.ENDED, left = false)).isEqualTo(ended)
        assertThrows(IllegalArgumentException::class.java) { Slide.end(ended) }
        assertThrows(IllegalArgumentException::class.java) { Slide.undo(state) }
        assertThrows(IllegalArgumentException::class.java) { Slide.startAgain(state) }
        assertThrows(IllegalArgumentException::class.java) { Slide.seeTheWay(state) }
        val day = Slide.start(SlideGames.day(LocalDate.of(2026, 12, 18)))
        assertThrows(IllegalArgumentException::class.java) { Slide.undo(day) }
        assertThrows(IllegalArgumentException::class.java) { Slide.end(day) }
    }

    // -- A Problem ---------------------------------------------------------------------------------

    /** 8 4 4 on the top row, a 16 to make in 2, three tiles to come. */
    private val problem = SlideProblem(
        board = board("8 4 4 0 / 0 0 0 0 / 0 0 0 0 / 0 0 0 0"),
        queue = listOf(4, 2, 2),
        goal = 16,
        fewest = 2,
        way = listOf(LEFT, LEFT),
    )

    private fun problemGame(date: LocalDate? = LocalDate.of(2026, 12, 21)) =
        Slide.start(SlideSetup(SlideMode.PROBLEM, Level.ADVANCED, date, place = 0, puzzle = problem))

    @Test
    fun `the next tile enters in the first free cell of the edge the tiles left`() {
        assertThat(Entry.edge(LEFT)).containsExactly(3, 7, 11, 15).inOrder()
        assertThat(Entry.edge(RIGHT)).containsExactly(0, 4, 8, 12).inOrder()
        assertThat(Entry.edge(UP)).containsExactly(12, 13, 14, 15).inOrder()
        assertThat(Entry.edge(DOWN)).containsExactly(0, 1, 2, 3).inOrder()
        val after = board("2 4 8 16 / 0 0 0 0 / 2 4 8 16 / 0 0 0 0")
        assertThat(Entry.opposite(after, LEFT)).isEqualTo(7)
        assertThat(Entry.opposite(after, RIGHT)).isEqualTo(4)
        assertThrows(IllegalArgumentException::class.java) {
            Entry.opposite(board("2 4 8 16 / 0 0 0 2 / 0 0 0 4 / 0 0 0 8"), LEFT)
        }

        val start = problemGame()
        assertThat(start.next).isEqualTo(4)
        // Where it would enter after each push that changes the board: never after up, which moves nothing.
        assertThat(Slide.entering(start)).containsExactly(LEFT, 3, RIGHT, 0, DOWN, 0)
        val left = moved(start, LEFT)
        assertThat(left.entered).isEqualTo(Entered(3, 4))
        assertThat(left.state.board).isEqualTo(board("8 8 0 4 / 0 0 0 0 / 0 0 0 0 / 0 0 0 0"))
        assertThat(left.state.next).isEqualTo(2)
    }

    @Test
    fun `a Problem is won at N, perfect, and at N + 1`() {
        val perfect = play(problemGame(), LEFT, LEFT)
        assertThat(perfect.status).isEqualTo(SlideStatus.WON)
        assertThat(perfect.moves).isEqualTo(problem.fewest)
        assertThat(perfect.board.toString()).isEqualTo("16 4 0 2 / 0 0 0 0 / 0 0 0 0 / 0 0 0 0")
        assertThat(Slide.entering(perfect)).isEmpty()

        val oneMore = play(problemGame(), DOWN, LEFT, LEFT)
        assertThat(oneMore.status).isEqualTo(SlideStatus.WON)
        assertThat(oneMore.moves).isEqualTo(problem.allowed)
        assertThat(oneMore.board.top).isEqualTo(16)
    }

    @Test
    fun `its pushes spent, a Problem stays under way, and an undo takes back the tile that comes again`() {
        val spent = play(problemGame(), DOWN, UP, RIGHT)
        assertThat(spent.status).isEqualTo(SlideStatus.PLAYING)
        assertThat(Slide.spent(spent)).isTrue()
        assertThat(spent.next).isNull()
        assertThat(Slide.push(spent, LEFT)).isEqualTo(SlidePlay.Refused)

        val undone = Slide.undo(spent)
        assertThat(undone).isEqualTo(play(problemGame(), DOWN, UP))
        assertThat(undone.next).isEqualTo(2)
        assertThat(moved(undone, RIGHT).state).isEqualTo(spent)
        assertThat(Slide.startAgain(spent)).isEqualTo(problemGame())
        assertThat(Slide.undo(problemGame())).isEqualTo(problemGame())

        val seen = Slide.seeTheWay(spent)
        assertThat(seen.status).isEqualTo(SlideStatus.LOST)
        assertThat(seen.waySeen).isTrue()
        assertThat(seen.setup.way).containsExactly(LEFT, LEFT).inOrder()
        assertThat(Slide.push(seen, LEFT)).isEqualTo(SlidePlay.Refused)
        assertThat(Slide.undo(seen)).isEqualTo(seen)
        assertThat(Slide.resume(seen.setup, seen.pushes, SlideStatus.LOST, left = false)).isEqualTo(seen)
    }

    @Test
    fun `a free one under way with a push is left as lost, a day's never is, nor one with no push`() {
        val free = problemGame(date = null)
        assertThat(free.setup.free).isTrue()
        val left = Slide.leave(moved(free, LEFT).state)
        assertThat(left.status).isEqualTo(SlideStatus.LOST)
        assertThat(left.left).isTrue()
        assertThat(left.waySeen).isFalse()
        assertThat(Slide.resume(free.setup, listOf(LEFT), SlideStatus.LOST, left = true)).isEqualTo(left)
        assertThrows(IllegalArgumentException::class.java) { Slide.leave(free) }
        assertThrows(IllegalArgumentException::class.java) { Slide.leave(moved(problemGame(), LEFT).state) }
    }

    @Test
    fun `a game taken up refuses pushes that are not its own and a status they cannot have`() {
        val setup = problemGame().setup
        // Up moves nothing on this board.
        assertThrows(IllegalArgumentException::class.java) {
            Slide.resume(setup, listOf(UP), SlideStatus.PLAYING, false)
        }
        // A push after the win.
        assertThrows(IllegalArgumentException::class.java) {
            Slide.resume(setup, listOf(LEFT, LEFT, DOWN), SlideStatus.WON, false)
        }
        // A push past the allowed.
        assertThrows(IllegalArgumentException::class.java) {
            Slide.resume(setup, listOf(DOWN, UP, RIGHT, LEFT), SlideStatus.PLAYING, false)
        }
        // Won by its pushes, said lost; under way, said won; a day's said left; a Problem said ended.
        assertThrows(IllegalArgumentException::class.java) {
            Slide.resume(setup, listOf(LEFT, LEFT), SlideStatus.LOST, false)
        }
        assertThrows(IllegalArgumentException::class.java) { Slide.resume(setup, listOf(LEFT), SlideStatus.WON, false) }
        assertThrows(IllegalArgumentException::class.java) { Slide.resume(setup, listOf(LEFT), SlideStatus.LOST, true) }
        assertThrows(IllegalArgumentException::class.java) {
            Slide.resume(setup, listOf(LEFT), SlideStatus.ENDED, false)
        }
        // A classic said lost, Make the 256 said ended.
        assertThrows(IllegalArgumentException::class.java) {
            Slide.resume(SlideGames.classic(1), emptyList(), SlideStatus.LOST, false)
        }
        assertThrows(IllegalArgumentException::class.java) {
            Slide.resume(SlideGames.day(LocalDate.of(2026, 12, 18)), emptyList(), SlideStatus.ENDED, false)
        }
    }

    // -- Quotients ---------------------------------------------------------------------------------

    private fun quotients(text: String, fewest: Int, way: List<Push>) = Slide.start(
        SlideSetup(SlideMode.QUOTIENTS, Level.BASE, null, place = 0, puzzle = QuotientsBoard(board(text), fewest, way)),
    )

    @Test
    fun `a board is won when it is empty, nothing enters`() {
        val game = quotients("6 6 0 0 / 0 0 0 0 / 12 0 0 3 / 0 0 0 0", 2, listOf(LEFT, LEFT))
        assertThat(Slide.entering(game)).isEmpty()
        val first = moved(game, LEFT)
        assertThat(first.entered).isNull()
        assertThat(first.state.board.toString()).isEqualTo("0 0 0 0 / 0 0 0 0 / 4 0 0 0 / 0 0 0 0")
        assertThat(first.state.status).isEqualTo(SlideStatus.PLAYING)
        // A lone 4 can never vanish: the board stays under way, its pushes unlimited.
        val lone = play(first.state, RIGHT, DOWN, LEFT, UP, RIGHT, DOWN)
        assertThat(lone.status).isEqualTo(SlideStatus.PLAYING)
        assertThat(lone.moves).isEqualTo(7)
        assertThat(Slide.undo(lone)).isEqualTo(play(first.state, RIGHT, DOWN, LEFT, UP, RIGHT))

        val emptied = play(quotients("6 6 0 0 / 0 0 0 0 / 12 0 0 3 / 4 0 0 0", 2, listOf(LEFT, UP)), LEFT, UP)
        assertThat(emptied.board.toString()).isEqualTo("0 0 0 0 / 0 0 0 0 / 0 0 0 0 / 0 0 0 0")
        assertThat(emptied.status).isEqualTo(SlideStatus.WON)
    }

    @Test
    fun `a board no push changes stays under way, undo, start again or see the way`() {
        val full = quotients("2 3 5 7 / 3 5 7 2 / 5 7 2 3 / 7 2 3 5", 1, listOf(LEFT))
        assertThat(Slide.blocked(full)).isTrue()
        for (push in Push.entries) assertThat(Slide.push(full, push)).isEqualTo(SlidePlay.Still)
        assertThat(full.status).isEqualTo(SlideStatus.PLAYING)
        assertThat(Slide.seeTheWay(full).waySeen).isTrue()
    }

    private fun SlideSetup.seed(): Long = (puzzle as SlideTiles).seed

    companion object {
        fun board(text: String): SlideBoard =
            SlideBoard(text.split('/').flatMap { row -> row.trim().split(' ').map { it.toInt() } })
    }
}
