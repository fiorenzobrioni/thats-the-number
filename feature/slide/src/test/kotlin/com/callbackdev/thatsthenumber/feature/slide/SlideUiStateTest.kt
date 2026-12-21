package com.callbackdev.thatsthenumber.feature.slide

import com.callbackdev.thatsthenumber.core.designsystem.page.WhatNext
import com.callbackdev.thatsthenumber.core.domain.slide.Slide
import com.callbackdev.thatsthenumber.core.domain.slide.SlidePlay
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Milestone
import com.callbackdev.thatsthenumber.core.model.Push
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.feature.slide.SlideGame.moved
import com.callbackdev.thatsthenumber.feature.slide.SlideGame.play
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test
import kotlin.random.Random

/**
 * The board's page made from its game (PLANNING.md §7.25): the tiles followed by what they are, the
 * labels of the tile to come, what counts, the line at its moment, the tones.
 */
class SlideUiStateTest {
    // -- The tiles followed ---------------------------------------------------------------------

    @Test
    fun `a tile keeps what it is as it slides, and a join makes a new one of two`() {
        val game = SlideGame.problemOn(0, 0, 0, 8, 0, 4, 0, 4, 0, 0, 0, 0, 0, 0, 0, 0, goal = 16, queue = listOf(2, 2))
        val before = Pieces.of(game.board)
        assertThat(before.standing).containsExactly(Piece(0, 3, 8), Piece(1, 5, 4), Piece(2, 7, 4)).inOrder()
        val after = before.after(game.moved(Push.LEFT))
        // The 8 went to the wall, the two 4s met in the second row's first cell, and a 2 entered.
        assertThat(after.standing).containsExactly(Piece(0, 0, 8), Piece(3, 4, 8), Piece(4, 3, 2)).inOrder()
        assertThat(after.leaving).containsExactly(Piece(1, 4, 4), Piece(2, 4, 4))
        assertThat(after.made).containsExactly(3)
        assertThat(after.entered).isEqualTo(4)
        assertThat(after.atRest().leaving).isEmpty()
    }

    @Test
    fun `a pair that vanishes leaves with nothing made, and of three equal tiles the two nearest the wall go`() {
        val game = SlideGame.quotientsOn(2, 2, 2, 5, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0)
        val right = Pieces.of(game.board).after(game.moved(Push.LEFT))
        assertThat(right.leaving.map { it.id }).containsExactly(0, 1)
        assertThat(right.made).isEmpty()
        assertThat(right.standing.map { it.id }).containsExactly(2, 3)
        // Pushed the other way the 5 stands at the wall, and it is the last two that meet first.
        val left = Pieces.of(game.board).after(game.moved(Push.RIGHT))
        assertThat(left.leaving.map { it.id }).containsExactly(1, 2)
        assertThat(left.standing).containsExactly(Piece(0, 2, 2), Piece(3, 3, 5))
    }

    @Test
    fun `the tiles are the board's after every push, in every mode, each numbered once`() {
        val random = Random(4)
        val games = listOf(SlideGame.classic(), SlideGame.day()) +
            Level.entries.flatMap { listOf(SlideGame.problem(it), SlideGame.quotients(it)) }
        for (start in games) {
            repeat(10) {
                var state = start
                var pieces = Pieces.of(state.board)
                // A Quotients board nothing enters may slide about for ever: a game is walked so far.
                while (!state.status.finished && state.moves < WALK) {
                    val play = Push.entries.shuffled(random).firstNotNullOfOrNull {
                        Slide.push(state, it) as? SlidePlay.Moved
                    } ?: break
                    val before = pieces
                    pieces = pieces.after(play)
                    state = play.state
                    // [Pieces.after] checks each against its cell; what stays is what was there.
                    assertThat(pieces.standing.map { it.id }).containsNoDuplicates()
                    val new = pieces.made + setOfNotNull(pieces.entered)
                    assertThat(pieces.standing.map { it.id }.toSet() - new).isEqualTo(
                        before.standing.map { it.id }.toSet() - pieces.leaving.map { it.id }.toSet(),
                    )
                }
                if (start.setup.mode.leveled) {
                    assertThat(Pieces.replayed(state.setup, state.pushes)).isEqualTo(pieces.atRest())
                }
            }
        }
    }

    @Test
    fun `a push taken back finds every tile as it was`() {
        val game = SlideGame.problem()
        val way = checkNotNull(game.setup.way)
        val three = Pieces.replayed(game.setup, way.take(3))
        val four = Pieces.replayed(game.setup, way.take(4))
        val stayed = three.standing.map { it.id }.toSet() intersect four.standing.map { it.id }.toSet()
        assertThat(stayed).isNotEmpty()
        assertThat(Pieces.replayed(game.setup, way.take(3))).isEqualTo(three)
    }

    // -- What is drawn --------------------------------------------------------------------------

    @Test
    fun `where the next tile would enter is one label a cell, with every push that brings it there`() {
        for (level in Level.entries) {
            val game = SlideGame.problem(level)
            val page = SlideUiState.of(game)
            val entering = Slide.entering(game)
            assertThat(
                page.entries.flatMap { entry ->
                    entry.pushes.map { it to entry.cell }
                }.toMap(),
            ).isEqualTo(entering)
            assertThat(page.entries.map { it.cell }).containsNoDuplicates()
            for (entry in page.entries) {
                assertThat(entry.value).isEqualTo(game.next)
                assertThat(entry.empty).isEqualTo(game.board[entry.cell] == 0)
                assertThat(page.cells[entry.cell].pushes).isEqualTo(entry.pushes)
            }
        }
        // Nothing enters a Quotients board, and the classic's tile is not known before its push.
        assertThat(SlideUiState.of(SlideGame.quotients()).entries).isEmpty()
        assertThat(SlideUiState.of(SlideGame.classic()).entries).isEmpty()
        // Nor once the moves are spent.
        assertThat(SlideUiState.of(SlideGame.spent(SlideGame.problem())).entries).isEmpty()
    }

    @Test
    fun `what counts is the mode's`() {
        val problem = SlideGame.problem(Level.BASE)
        val counts = SlideUiState.of(problem.play(problem.setup.way!!.first())).counts as SlideCounts.Problem
        assertThat(listOf(counts.moves, counts.allowed, counts.fewest)).containsExactly(1, 6, 5).inOrder()
        assertThat(counts.queue).hasSize(6)
        assertThat(counts.next).isEqualTo(1)
        val won = problem.play(*problem.setup.way!!.toTypedArray())
        assertWithMessage(
            "no next tile once it is over",
        ).that((SlideCounts.of(won) as SlideCounts.Problem).next).isNull()

        val board = SlideGame.quotients(Level.BASE)
        assertThat(SlideCounts.of(board)).isEqualTo(SlideCounts.Quotients(6, 0, board.setup.fewest!!))
        assertThat(SlideCounts.of(SlideGame.day())).isInstanceOf(SlideCounts.Day::class.java)
        val classic = SlideGame.corner(SlideGame.classic(), 200)
        assertThat(SlideCounts.of(classic)).isEqualTo(SlideCounts.Classic(classic.score, classic.top))
    }

    @Test
    fun `a day's Problem and board offer the three levels, a free one and the others none`() {
        assertThat(SlideUiState.of(SlideGame.problem()).levels).isEqualTo(Level.entries)
        assertThat(SlideUiState.of(SlideGame.free(SlideMode.QUOTIENTS)).levels).isEmpty()
        assertThat(SlideUiState.of(SlideGame.day()).levels).isEmpty()
        assertThat(SlideUiState.of(SlideGame.day()).number).isEqualTo(28)
        assertThat(SlideUiState.of(SlideGame.free(SlideMode.PROBLEM)).number).isNull()
    }

    @Test
    fun `a tile's tone is how many primes make it`() {
        assertThat(listOf(2, 4, 8, 16, 32, 64, 128, 256, 512, 1024, 2048, 4096).map(::toneOf))
            .isEqualTo((0..11).toList())
        // Quotients' (PLANNING.md §7.2): a prime the lightest, and a 1 with it.
        assertThat(listOf(1, 7, 25, 28, 24, 36, 80, 72, 64, 96).map(::toneOf))
            .containsExactly(0, 0, 1, 2, 3, 3, 4, 4, 5, 5).inOrder()
    }

    // -- The line -------------------------------------------------------------------------------

    @Test
    fun `a Problem with its moves spent says so, and an undo unsays it`() {
        val spent = SlideGame.spent(SlideGame.problem())
        val goal = (SlideCounts.of(spent) as SlideCounts.Problem).goal
        assertThat(SlideUiState.of(spent).line).isEqualTo(SlideLine.Spent(goal))
        assertThat(SlideUiState.of(Slide.undo(spent)).line).isNull()
        assertThat(SlideUiState.of(Slide.seeTheWay(spent)).line).isNull()
    }

    @Test
    fun `a board that no push changes says so, of either puzzle`() {
        val stuck = SlideGame.quotientsOn(5, 7, 0, 0, 7, 5, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0).play(Push.RIGHT, Push.DOWN)
        // Four tiles in a corner, none dividing its neighbour: they still slide away.
        assertThat(SlideLine.of(stuck)).isNotEqualTo(SlideLine.Stuck)
        val full = SlideGame.quotientsOn(5, 7, 5, 7, 7, 5, 7, 5, 5, 7, 5, 7, 7, 5, 7, 5)
        assertThat(SlideLine.of(full)).isEqualTo(SlideLine.Stuck)
        val problem = SlideGame.problemOn(
            2, 4, 2, 4, 4, 2, 4, 2, 2, 4, 2, 4, 4, 2, 4, 2,
            goal = 8,
            queue = listOf(2, 2),
        )
        assertThat(SlideLine.of(problem)).isEqualTo(SlideLine.Stuck)
    }

    @Test
    fun `a board that can no longer be emptied is said once, at the push that made it so`() {
        val game = SlideGame.quotientsOn(2, 6, 3, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 5)
        assertThat(Slide.hopeless(game)).isTrue()
        // Hopeless from the start (the 5 has no pair) it says so before any push.
        assertThat(SlideLine.of(game)).isEqualTo(SlideLine.Hopeless)
        assertThat(SlideLine.of(game.play(Push.LEFT))).isNull()

        // A board of the files, played until a push loses it.
        val random = Random(9)
        var found = 0
        while (found < 5) {
            var state = SlideGame.quotients(Level.entries.random(random))
            while (!state.status.finished && state.moves < WALK) {
                val before = state
                state = (
                    Push.entries.shuffled(random).firstNotNullOfOrNull {
                        Slide.push(state, it) as? SlidePlay.Moved
                    } ?: break
                    ).state
                if (state.status.finished || Slide.blocked(state)) break
                val newly = Slide.hopeless(state) && !Slide.hopeless(before)
                assertThat(SlideLine.of(state) == SlideLine.Hopeless).isEqualTo(newly)
                if (newly) found++
            }
        }
    }

    @Test
    fun `a power past 2048 is greeted at its push and at no other, and 2048 itself is not`() {
        val game = SlideGame.classicOn(2048, 2048, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0)
        val made = SlideGame.after(SlideUiState.of(game), Push.LEFT)
        assertThat(made.page.line).isEqualTo(SlideLine.Summit(4096))
        val next = SlideGame.after(made.page, Push.DOWN, id = 2, pieces = made.pieces)
        assertThat(next.page.line).isNull()
        val summit = SlideGame.classicOn(1024, 1024, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0)
        assertThat(SlideGame.after(SlideUiState.of(summit), Push.LEFT).page.line).isNull()
    }

    @Test
    fun `a game over asks nothing and says no milestone in the line's place`() {
        val won = SlideGame.problem(Level.BASE).let { it.play(*it.setup.way!!.toTypedArray()) }
        val page = SlideUiState.of(
            won,
            asking = true,
            note = Milestone.TILE_256,
            milestones = listOf(Milestone.TILE_256),
        )
        assertThat(page.asking).isFalse()
        assertThat(page.note).isNull()
        assertThat(page.milestones).containsExactly(Milestone.TILE_256)
    }

    // -- The end --------------------------------------------------------------------------------

    @Test
    fun `a Problem's end says the fewest, the push more with its way, or the way seen`() {
        val problem = SlideGame.problem(Level.BASE)
        assertThat(SlideUiState.of(problem).end).isNull()
        val perfect = checkNotNull(SlideUiState.of(SlideGame.solved(problem), dayToPlay = Level.ADVANCED).end)
        assertThat(perfect.line).isEqualTo(EndLine.Perfect)
        assertThat(perfect.won).isTrue()
        assertThat(perfect.number).isEqualTo((SlideCounts.of(problem) as SlideCounts.Problem).goal)
        assertWithMessage("the goal was given: no card of it").that(perfect.carded).isFalse()
        assertThat(perfect.way).isNull()
        assertThat(perfect.next).isEqualTo(WhatNext(practice = true, level = Level.ADVANCED, another = false))

        val longer = checkNotNull(SlideUiState.of(SlideGame.solved(problem, over = true)).end)
        assertThat(longer.line).isEqualTo(EndLine.Solved(6, 5))
        assertThat(longer.way).isEqualTo(problem.setup.way)

        val seen = checkNotNull(SlideUiState.of(Slide.seeTheWay(problem)).end)
        assertThat(seen.line).isEqualTo(EndLine.TheWay(5))
        assertThat(seen.won).isFalse()
        assertThat(seen.way).isEqualTo(problem.setup.way)
    }

    @Test
    fun `a board's end has no number, and a free one offers another`() {
        val board = SlideGame.free(SlideMode.QUOTIENTS)
        val empty = checkNotNull(SlideUiState.of(SlideGame.solved(board), dayToPlay = Level.BASE).end)
        assertThat(empty.line).isEqualTo(EndLine.Empty)
        assertThat(empty.number).isNull()
        assertThat(empty.next).isEqualTo(WhatNext(practice = false, level = null, another = true))
        val fewest = checkNotNull(board.setup.fewest)
        val emptied = checkNotNull(SlideUiState.of(SlideGame.solved(board, over = true)).end)
        assertThat(emptied.line).isEqualTo(EndLine.Emptied(fewest + 1, fewest))
        assertThat(emptied.way).isEqualTo(board.setup.way)
    }

    @Test
    fun `Make the 256 and the classic end on their highest tile and its card, never on a way`() {
        val classic = SlideGame.corner(SlideGame.classic(), 1_000)
        val over = checkNotNull(SlideUiState.of(classic).end)
        assertThat(over.line).isEqualTo(EndLine.Over)
        assertWithMessage("never won, never lost").that(over.won).isFalse()
        assertThat(over.number).isEqualTo(512)
        assertThat(over.carded).isTrue()
        assertThat(over.way).isNull()
        assertThat(over.next).isEqualTo(WhatNext(practice = false, level = null, another = true))
        assertWithMessage("its score is not shared (Open 74)").that(SlideUiState.of(classic).shareable).isFalse()

        val day = SlideGame.corner(SlideGame.day(), 1_000)
        assertThat(day.status.finished).isTrue()
        val end = checkNotNull(SlideUiState.of(day).end)
        val line = if (end.won) EndLine.Made(day.moves) else EndLine.Blocked(day.moves)
        assertThat(end.line).isEqualTo(line)
        assertThat(end.number).isEqualTo(day.top)
        assertThat(end.next.practice).isTrue()
        assertThat(SlideUiState.of(day).shareable).isTrue()
        assertThat(SlideUiState.of(day, practice = true).shareable).isFalse()
    }

    private companion object {
        /** How many pushes of a game are walked, at most. */
        const val WALK = 60
    }
}
