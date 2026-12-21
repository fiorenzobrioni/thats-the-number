package com.callbackdev.thatsthenumber.core.data

import com.callbackdev.thatsthenumber.core.data.db.SlideEntity
import com.callbackdev.thatsthenumber.core.data.db.SlideRecordRow
import com.callbackdev.thatsthenumber.core.domain.slide.Slide
import com.callbackdev.thatsthenumber.core.model.QuotientsBoard
import com.callbackdev.thatsthenumber.core.model.SlideBoard
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.SlideProblem
import com.callbackdev.thatsthenumber.core.model.SlideRecord
import com.callbackdev.thatsthenumber.core.model.SlideSetup
import com.callbackdev.thatsthenumber.core.model.SlideState
import com.callbackdev.thatsthenumber.core.model.SlideTiles
import java.time.LocalDate

/*
 * Slide's rows and the domain's types, each made of the other (PLANNING.md §5), for the repository and for the backup's
 * check alike. A row that cannot be a game is an error, never a game made up.
 */

/** The setup a Slide game was begun with, from its row: its puzzle is its own, never asked of the files again. */
internal fun slideSetupOf(game: SlideEntity): SlideSetup {
    val mode = Stored.slideMode(game.mode)
    val puzzle = if (mode.leveled) {
        check(game.seed == null) { "a $mode was kept with a seed" }
        val board = SlideBoard(Stored.numbers(kept(game, "board", game.board)))
        val fewest = kept(game, "fewest", game.fewest)
        val way = Stored.pushes(kept(game, "way", game.way))
        if (mode == SlideMode.PROBLEM) {
            val queue = Stored.numbers(kept(game, "tiles to come", game.queue))
            SlideProblem(board, queue, kept(game, "goal", game.goal), fewest, way)
        } else {
            check(game.queue == null && game.goal == null) { "a board to empty was kept with a Problem's" }
            QuotientsBoard(board, fewest, way)
        }
    } else {
        check(listOf(game.puzzle, game.board, game.queue, game.goal, game.fewest, game.way).all { it == null }) {
            "drawn tiles were kept with a puzzle"
        }
        SlideTiles(kept(game, "seed", game.seed))
    }
    return SlideSetup(
        mode = mode,
        level = Stored.slideLevel(game.level),
        date = game.dailyDate?.let(LocalDate::ofEpochDay),
        place = game.puzzle,
        puzzle = puzzle,
    )
}

/**
 * A Slide game played again from its row's pushes into the status it was kept with. The score and
 * the highest tile it was kept with must be the ones its pushes make.
 */
internal fun slideStateOf(game: SlideEntity): SlideState {
    val state =
        Slide.resume(slideSetupOf(game), Stored.pushes(game.pushes), Stored.slideStatus(game.status), game.left)
    check(state.score == game.score && state.top == game.top) {
        "Slide ${game.id} was kept with ${game.score} and ${game.top}, its pushes make ${state.score} and ${state.top}"
    }
    return state
}

/** The row of a Slide game just begun, [start], with its puzzle whole. */
internal fun slideEntityOf(start: SlideState, practice: Int, startedAt: Long, startedOn: LocalDate): SlideEntity {
    val setup = start.setup
    val puzzle = setup.puzzle
    return SlideEntity(
        mode = Stored.of(setup.mode),
        level = Stored.slideLevel(setup.level),
        dailyDate = setup.date?.toEpochDay(),
        puzzle = setup.place,
        board = when (puzzle) {
            is SlideProblem -> Stored.numbers(puzzle.board.cells)
            is QuotientsBoard -> Stored.numbers(puzzle.board.cells)
            is SlideTiles -> null
        },
        queue = (puzzle as? SlideProblem)?.let { Stored.numbers(it.queue) },
        goal = (puzzle as? SlideProblem)?.goal,
        fewest = setup.fewest,
        way = setup.way?.let(Stored::pushes),
        seed = (puzzle as? SlideTiles)?.seed,
        pushes = Stored.pushes(start.pushes),
        status = Stored.of(start.status),
        left = start.left,
        score = start.score,
        top = start.top,
        startedAt = startedAt,
        startedOn = startedOn.toEpochDay(),
        finishedAt = null,
        practice = practice,
    )
}

/** A counted Slide game (PLANNING.md §4.10), as the records and the milestones read it. */
internal fun slideRecordOf(row: SlideRecordRow): SlideRecord = SlideRecord(
    id = row.id,
    mode = Stored.slideMode(row.mode),
    level = Stored.slideLevel(row.level),
    date = row.dailyDate?.let(LocalDate::ofEpochDay),
    startedOn = LocalDate.ofEpochDay(row.startedOn),
    status = Stored.slideStatus(row.status),
    left = row.left,
    moves = row.moves,
    fewest = row.fewest,
    score = row.score,
    top = row.top,
    finishedAt = checkNotNull(row.finishedAt) { "Slide ${row.id} is over and was kept without its end" },
)

private fun <T : Any> kept(game: SlideEntity, what: String, value: T?): T =
    checkNotNull(value) { "Slide ${game.id}, a ${game.mode}, was kept without its $what" }
