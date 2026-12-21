package com.callbackdev.thatsthenumber.feature.slide

import com.callbackdev.thatsthenumber.core.domain.slide.Slide
import com.callbackdev.thatsthenumber.core.domain.slide.SlideGames
import com.callbackdev.thatsthenumber.core.domain.slide.SlidePlay
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Push
import com.callbackdev.thatsthenumber.core.model.QuotientsBoard
import com.callbackdev.thatsthenumber.core.model.SlideBoard
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.SlideProblem
import com.callbackdev.thatsthenumber.core.model.SlideSetup
import com.callbackdev.thatsthenumber.core.model.SlideState
import java.time.LocalDate

/** Slide's games the tests draw and play: 14 January 2027's, #28, free ones, and boards made to a point. */
internal object SlideGame {
    val DAY: LocalDate = LocalDate.of(2027, 1, 14)

    fun problem(level: Level = Level.ADVANCED): SlideState =
        Slide.start(SlideGames.daily(SlideMode.PROBLEM, level, DAY))

    fun quotients(level: Level = Level.ADVANCED): SlideState =
        Slide.start(SlideGames.daily(SlideMode.QUOTIENTS, level, DAY))

    fun day(): SlideState = Slide.start(SlideGames.day(DAY))

    /** The classic of seed 37: its 256 at the 173rd push of the corner's player, its 512 at the 270th. */
    fun classic(): SlideState = Slide.start(SlideGames.classic(37))

    fun free(mode: SlideMode, level: Level = Level.BASE): SlideState = Slide.start(SlideGames.free(mode, level, 0))

    /** A classic standing on [cells], as if played there: the engine pushes it on. */
    fun classicOn(vararg cells: Int, score: Int = 0, pushes: Int = 1): SlideState = SlideState(
        setup = SlideGames.classic(37),
        board = SlideBoard(cells.toList()),
        pushes = List(pushes) { Push.LEFT },
        score = score,
    )

    /** A Problem of our own: [cells], a goal, the tiles to come. */
    fun problemOn(vararg cells: Int, goal: Int, queue: List<Int>): SlideState = Slide.start(
        SlideSetup(
            mode = SlideMode.PROBLEM,
            level = Level.BASE,
            date = DAY,
            place = 0,
            puzzle = SlideProblem(
                SlideBoard(cells.toList()),
                queue,
                goal,
                queue.size - 1,
                List(queue.size - 1) { Push.LEFT },
            ),
        ),
    )

    fun quotientsOn(vararg cells: Int): SlideState = Slide.start(
        SlideSetup(
            mode = SlideMode.QUOTIENTS,
            level = Level.BASE,
            date = DAY,
            place = 0,
            puzzle = QuotientsBoard(SlideBoard(cells.toList()), 1, listOf(Push.LEFT)),
        ),
    )

    fun SlideState.play(vararg pushes: Push): SlideState = pushes.fold(this) { state, push -> state.moved(push).state }

    fun SlideState.moved(push: Push): SlidePlay.Moved = Slide.push(this, push) as SlidePlay.Moved

    /** A Problem or a board played to its end along its fewest way, or in more pushes ([over]). */
    fun solved(from: SlideState, over: Boolean = false): SlideState {
        if (!over) return from.play(*checkNotNull(from.setup.way).toTypedArray())
        // One push more than the fewest, whatever the way: the nearest end of that length.
        val length = checkNotNull(from.setup.fewest) + 1
        fun search(state: SlideState): SlideState? {
            if (state.status.finished) return state.takeIf { it.moves == length }
            if (state.moves == length) return null
            return Push.entries.firstNotNullOfOrNull { push ->
                (Slide.push(state, push) as? SlidePlay.Moved)?.let { search(it.state) }
            }
        }
        return checkNotNull(search(from))
    }

    /** The first pushes that spend a Problem's moves without its goal. */
    fun spent(from: SlideState): SlideState {
        fun search(state: SlideState): SlideState? {
            if (state.status.finished) return null
            if (Slide.spent(state)) return state
            return Push.entries.firstNotNullOfOrNull { push ->
                (Slide.push(state, push) as? SlidePlay.Moved)?.let { search(it.state) }
            }
        }
        return checkNotNull(search(from))
    }

    /** A classic played toward its corner by whoever keeps left and down, for [pushes] pushes. */
    fun corner(from: SlideState, pushes: Int): SlideState {
        var state = from
        repeat(pushes) {
            val play = listOf(Push.LEFT, Push.DOWN, Push.RIGHT, Push.UP)
                .firstNotNullOfOrNull { Slide.push(state, it) as? SlidePlay.Moved }
            state = play?.state ?: return state
        }
        return state
    }

    /** The page after [push] on [game], as the view model makes it: the tiles followed, the push its moment. */
    fun after(before: SlideUiState, push: Push, id: Int = 1, pieces: Pieces = Pieces.of(before.game.board)): Pushed {
        val play = before.game.moved(push)
        val top = play.state.top.takeIf { it > before.game.top }
        val moved = pieces.after(play)
        val moment = SlideMoment(id, SlideMoment.Moved(push, play.pushed.joins, play.entered, top))
        return Pushed(SlideUiState.of(play.state, moved, moment = moment), moved)
    }

    data class Pushed(val page: SlideUiState, val pieces: Pieces)
}
