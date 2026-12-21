package com.callbackdev.thatsthenumber.core.domain.slide

import com.callbackdev.thatsthenumber.core.model.Push
import com.callbackdev.thatsthenumber.core.model.QuotientsBoard
import com.callbackdev.thatsthenumber.core.model.SlideBoard
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.SlideProblem
import com.callbackdev.thatsthenumber.core.model.SlideSetup
import com.callbackdev.thatsthenumber.core.model.SlideState
import com.callbackdev.thatsthenumber.core.model.SlideStatus
import com.callbackdev.thatsthenumber.core.model.SlideTiles

/** The answer to a push. */
sealed interface SlidePlay {
    /** The push moved the board: the game after it, what the push did, and the tile that entered. */
    data class Moved(val state: SlideState, val pushed: Pushed, val entered: Entered?) : SlidePlay

    /** Nothing moves that way: no move, nothing enters, nothing is counted or stored (the nudge). */
    data object Still : SlidePlay

    /** No push now: the game is over, or a Problem's pushes are spent. */
    data object Refused : SlidePlay
}

/**
 * Slide (PLANNING.md §4.10): an immutable state, and functions from a state and a push to the next.
 * Nothing here remembers anything: a game is saved as its puzzle and its pushes, and taken up by
 * playing them anew.
 *
 * - **The classic**: from its seed, two tiles drawn onto an empty board and one after every push;
 *   ended when no push changes the board. No undo.
 * - **Make the 256**: the same, from the day's seed; won the moment a 256 is made, lost when no push
 *   changes the board before. No undo.
 * - **A Problem**: its tiles to come, one after every push on the edge the tiles left; won the moment
 *   the goal is on the board. Its pushes spent, it stays under way: undo, start again, or see the way.
 * - **Quotients**: nothing enters; won when the board is empty. Stuck or [hopeless], it stays under way too.
 */
object Slide {
    /** The tile Make the 256 is won by. */
    const val DAY_GOAL: Int = 256

    /** A game not yet played: the classic and Make the 256 with their first two tiles drawn. */
    fun start(setup: SlideSetup): SlideState = when (val puzzle = setup.puzzle) {
        is SlideTiles -> {
            val first = Entry.drawn(SlideBoard.EMPTY, puzzle.seed, 0)
            val one = SlideBoard.EMPTY.with(first.cell, first.value)
            val second = Entry.drawn(one, puzzle.seed, 1)
            SlideState(setup, one.with(second.cell, second.value))
        }

        is SlideProblem -> SlideState(setup, puzzle.board)

        is QuotientsBoard -> SlideState(setup, puzzle.board)
    }

    /** One push: [SlidePlay.Moved], or [SlidePlay.Still] when nothing moves, or [SlidePlay.Refused]. */
    fun push(state: SlideState, push: Push): SlidePlay {
        if (state.status.finished || spent(state)) return SlidePlay.Refused
        val setup = state.setup
        val pushed = Slides.push(state.board, push, setup.mode.rule)
        if (!pushed.changed) return SlidePlay.Still
        val entered = when (val puzzle = setup.puzzle) {
            is SlideTiles -> Entry.drawn(pushed.board, puzzle.seed, state.pushes.size + 2)
            is SlideProblem -> Entered(Entry.opposite(pushed.board, push), puzzle.queue[state.pushes.size])
            is QuotientsBoard -> null
        }
        val board = entered?.let { pushed.board.with(it.cell, it.value) } ?: pushed.board
        val after = state.copy(
            board = board,
            pushes = state.pushes + push,
            score = Math.addExact(state.score, pushed.made),
            top = maxOf(state.top, board.top),
        )
        return SlidePlay.Moved(after.copy(status = statusOf(after)), pushed, entered)
    }

    /**
     * Whether no push changes the board: the classic's end, Make the 256 lost; a Problem or a
     * board stuck, still under way.
     */
    fun blocked(state: SlideState): Boolean = !Slides.anyMove(state.board, state.setup.mode.rule)

    /**
     * Whether a Quotients board under way can no longer be emptied, its tiles' values never all
     * going whatever their places (PLANNING.md §4.10; Open 76). True from the push that makes it so
     * and after every push that follows, until an undo: the page says it once, at that push. A board
     * whose places alone keep its tiles apart is not called hopeless, and no other mode ever is.
     */
    fun hopeless(state: SlideState): Boolean = state.setup.mode == SlideMode.QUOTIENTS &&
        state.status == SlideStatus.PLAYING &&
        !Emptying.possible(state.board.cells.filter { it != 0 })

    /** Whether a Problem under way has spent its pushes without its goal. */
    fun spent(state: SlideState): Boolean {
        val puzzle = state.setup.puzzle as? SlideProblem ?: return false
        return state.status == SlideStatus.PLAYING && state.pushes.size >= puzzle.allowed
    }

    /**
     * Where a Problem's next tile would enter after each push that changes the board (PLANNING.md
     * §4.10: always shown); empty when no tile is to come or the game is over.
     */
    fun entering(state: SlideState): Map<Push, Int> {
        if (state.status.finished || state.next == null) return emptyMap()
        return Push.entries.mapNotNull { push ->
            val pushed = Slides.push(state.board, push, state.setup.mode.rule)
            if (pushed.changed) push to Entry.opposite(pushed.board, push) else null
        }.toMap()
    }

    /**
     * The last push taken back, and the tile that entered with it (it comes again with the next
     * push). Nothing to undo at the start, or once the game is over.
     *
     * @throws IllegalArgumentException for the classic and Make the 256, which have no undo.
     */
    fun undo(state: SlideState): SlideState {
        requirePuzzle(state)
        if (state.status.finished || state.pushes.isEmpty()) return state
        return replay(state.setup, state.pushes.dropLast(1))
    }

    /** Every push taken back. Nothing to do at the start, or once the game is over. */
    fun startAgain(state: SlideState): SlideState {
        requirePuzzle(state)
        if (state.status.finished || state.pushes.isEmpty()) return state
        return start(state.setup)
    }

    /** The way seen (PLANNING.md §4.10): a Problem or a board ended as lost, its way shown. */
    fun seeTheWay(state: SlideState): SlideState {
        requirePuzzle(state)
        require(!state.status.finished) { "a game over has its way shown already" }
        return state.copy(status = SlideStatus.LOST)
    }

    /**
     * A free Problem or board left for a new one (PLANNING.md §4.10, as §4.6's free games): ended as
     * lost while under way, a fact its pushes cannot say.
     *
     * @throws IllegalArgumentException for a day's, which is never left; for one with no push, which
     *   gives way instead; for one already over.
     */
    fun leave(state: SlideState): SlideState {
        require(state.setup.free) { "only a free one is left" }
        require(state.pushes.isNotEmpty()) { "one with no push gives way: it is not left" }
        require(!state.status.finished) { "a game over is not left" }
        return state.copy(status = SlideStatus.LOST, left = true)
    }

    /**
     * A classic ended as it stands, for a new one (PLANNING.md §4.10): its score and its highest
     * tile kept. A classic is never missed.
     */
    fun end(state: SlideState): SlideState {
        require(state.setup.mode == SlideMode.CLASSIC) { "only the classic is ended by a new game" }
        require(!state.status.finished) { "a game over is not ended again" }
        return state.copy(status = SlideStatus.ENDED)
    }

    /**
     * A game taken up from what was saved: its [pushes] played anew in their order, and the
     * [status] it was saved with, with whether it was [left]: a Problem's or a board's way seen, a
     * free one left and a classic ended for a new one are facts its pushes cannot say.
     *
     * @throws IllegalArgumentException when the pushes cannot be a game of [setup] (a push that
     *   changes nothing, a push after the end or past a Problem's allowed) or when the status cannot
     *   be theirs.
     */
    fun resume(setup: SlideSetup, pushes: List<Push>, status: SlideStatus, left: Boolean): SlideState {
        val played = replay(setup, pushes)
        return when {
            played.status == status && !left -> played

            played.status != SlideStatus.PLAYING -> throw IllegalArgumentException(
                "${pushes.size} pushes end ${setup.mode} as ${played.status}, not $status",
            )

            status == SlideStatus.LOST && left -> leave(played)

            status == SlideStatus.LOST && setup.way != null -> seeTheWay(played)

            status == SlideStatus.ENDED && setup.mode == SlideMode.CLASSIC -> end(played)

            else -> throw IllegalArgumentException("${setup.mode} under way cannot be $status (left: $left)")
        }
    }

    private fun replay(setup: SlideSetup, pushes: List<Push>): SlideState = pushes.fold(start(setup)) { state, push ->
        when (val play = push(state, push)) {
            is SlidePlay.Moved -> play.state
            else -> throw IllegalArgumentException("$push cannot be played on ${state.board} ($play)")
        }
    }

    private fun statusOf(state: SlideState): SlideStatus = when (val puzzle = state.setup.puzzle) {
        is SlideTiles -> when {
            state.setup.mode == SlideMode.DAY && state.board.top >= DAY_GOAL -> SlideStatus.WON
            blocked(state) -> if (state.setup.mode == SlideMode.DAY) SlideStatus.LOST else SlideStatus.ENDED
            else -> SlideStatus.PLAYING
        }

        is SlideProblem -> if (state.board.top >= puzzle.goal) SlideStatus.WON else SlideStatus.PLAYING

        is QuotientsBoard -> if (state.board.isEmpty) SlideStatus.WON else SlideStatus.PLAYING
    }

    private fun requirePuzzle(state: SlideState) {
        require(state.setup.way != null) { "${state.setup.mode} has no undo and no way" }
    }
}
