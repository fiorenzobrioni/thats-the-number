package com.callbackdev.thatsthenumber.feature.game.riddle

import com.callbackdev.thatsthenumber.core.data.SavedGame
import com.callbackdev.thatsthenumber.core.designsystem.page.WhatNext
import com.callbackdev.thatsthenumber.core.domain.riddle.Riddle
import com.callbackdev.thatsthenumber.core.domain.target.Target
import com.callbackdev.thatsthenumber.core.model.Clue
import com.callbackdev.thatsthenumber.core.model.Direction
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.RiddleRefusal
import com.callbackdev.thatsthenumber.feature.game.Said
import com.callbackdev.thatsthenumber.feature.game.nearestToPlay
import com.callbackdev.thatsthenumber.feature.game.riddle.Riddles.DAY
import com.callbackdev.thatsthenumber.feature.game.riddle.Riddles.free
import com.callbackdev.thatsthenumber.feature.game.riddle.Riddles.refusal
import com.callbackdev.thatsthenumber.feature.game.riddle.Riddles.start
import com.callbackdev.thatsthenumber.feature.game.riddle.Riddles.tried
import com.callbackdev.thatsthenumber.feature.game.target.Targets
import com.google.common.truth.Truth.assertThat
import org.junit.Test

/**
 * The Riddle's page as a state (PLANNING.md §7.4, §7.5): the board's rows and cells from the
 * directions and the hand, the clues shown, the keypad's digits, the line, and the end card, from
 * the day's games of 14 January 2027.
 */
class RiddleUiStateTest {
    private fun cell(page: RiddleUiState, number: Int): CellUi =
        page.rows.flatMap { it.cells }.first { it.number == number }

    @Test
    fun `the day's Base as it opens`() {
        val page = RiddleUiState.of(start(Level.BASE))
        assertThat(page.range).isEqualTo(1..100)
        assertThat(page.attemptsTotal).isEqualTo(5)
        assertThat(page.attemptsLeft).isEqualTo(5)
        assertThat(page.clues).containsExactly(Clue.Odd, Clue.Below(40)).inOrder()
        assertThat(page.cluesTotal).isEqualTo(6)
        assertThat(page.clueToCome).isTrue()
        assertThat(page.keypad).isFalse()
        assertThat(page.typed).isNull()
        assertThat(page.rows.map { it.first }).isEqualTo((1..91 step 10).toList())
        assertThat(page.rows.all { row -> row.cells.size == 10 && !row.folded }).isTrue()
        assertThat(page.rows.flatMap { it.cells }.map { it.look }.toSet()).containsExactly(CellLook.OPEN)
        assertThat(page.end).isNull()
    }

    @Test
    fun `the day's Intermediate is twenty rows`() {
        val page = RiddleUiState.of(start(Level.INTERMEDIATE))
        assertThat(page.rows).hasSize(20)
        assertThat(page.rows.last().cells.last().number).isEqualTo(200)
        assertThat(page.clues).containsExactly(Clue.MultipleOf(3))
    }

    @Test
    fun `an attempt missed rules out a side, folds its rows, and brings a clue`() {
        val page = RiddleUiState.of(start(Level.BASE).tried(50))
        assertThat(page.attempts).containsExactly(AttemptUi(50, Direction.LOWER))
        assertThat(page.bounds).isEqualTo(1..49)
        assertThat(cell(page, 50)).isEqualTo(CellUi(50, CellLook.TRIED, Direction.LOWER))
        assertThat(cell(page, 49).look).isEqualTo(CellLook.OPEN)
        assertThat(cell(page, 51).look).isEqualTo(CellLook.RULED_OUT)
        // The row of 41 to 50 holds numbers still possible; the ones above it are out whole.
        assertThat(page.rows.filter { it.folded }.map { it.first }).containsExactly(51, 61, 71, 81, 91).inOrder()
        assertThat(page.clues.last()).isEqualTo(Clue.NotMultipleOf(3))
        assertThat(page.attemptsLeft).isEqualTo(4)
    }

    @Test
    fun `a row with the tried number in it folds when nothing in it is possible`() {
        val page = RiddleUiState.of(start(Level.BASE).tried(50, 20))
        assertThat(page.bounds).isEqualTo(21..49)
        assertThat(cell(page, 20)).isEqualTo(CellUi(20, CellLook.TRIED, Direction.HIGHER))
        assertThat(page.rows.filter { it.folded }.map { it.first }).containsExactly(1, 11, 51, 61, 71, 81, 91).inOrder()
        assertThat(page.clues).hasSize(4)
    }

    @Test
    fun `a number crossed out is crossed while it is possible`() {
        val page = RiddleUiState.of(start(Level.BASE).tried(50), crossOut = true, crossed = setOf(25, 60))
        assertThat(page.crossOut).isTrue()
        assertThat(cell(page, 25).look).isEqualTo(CellLook.CROSSED)
        // Ruled out by the directions, it is said so: the hand's mark is not what is known.
        assertThat(cell(page, 60).look).isEqualTo(CellLook.RULED_OUT)
    }

    @Test
    fun `the keypad's level types its number`() {
        val opening = RiddleUiState.of(start(Level.ADVANCED), typed = "55")
        assertThat(opening.keypad).isTrue()
        assertThat(opening.rows).isEmpty()
        assertThat(opening.typed).isEqualTo("55")
        assertThat(opening.canTry).isFalse()
        assertThat(opening.bounds).isEqualTo(100..999)
        assertThat(RiddleUiState.of(start(Level.ADVANCED), typed = "551").canTry).isTrue()

        val played = RiddleUiState.of(start(Level.ADVANCED).tried(550))
        assertThat(played.bounds).isEqualTo(551..999)
        assertThat(played.typed).isEmpty()
        // The toggle is the board's: the keypad has none.
        assertThat(RiddleUiState.of(start(Level.ADVANCED), crossOut = true).crossOut).isFalse()
    }

    @Test
    fun `a refusal says what is known`() {
        val game = start(Level.BASE).tried(50, 20)
        assertThat(RiddleLine.of(game.refusal(70), 70)).isEqualTo(RiddleLine.Below(50))
        assertThat(RiddleLine.of(game.refusal(10), 10)).isEqualTo(RiddleLine.Above(20))
        assertThat(RiddleLine.of(game.refusal(50), 50)).isEqualTo(RiddleLine.Tried(50))
        assertThat(RiddleLine.of(RiddleRefusal.Tried, 40)).isEqualTo(RiddleLine.Tried(40))
        assertThat(RiddleLine.of(RiddleRefusal.OutOfRange, 40)).isNull()
        assertThat(RiddleLine.of(RiddleRefusal.Finished, 40)).isNull()
    }

    @Test
    fun `the number found ends the game with the clues it took`() {
        val won = start(Level.BASE).tried(50, 20, 31)
        val page = RiddleUiState.of(won, dayToPlay = Level.ADVANCED)
        assertThat(page.status).isEqualTo(GameStatus.WON)
        assertThat(page.found).isEqualTo(31)
        assertThat(cell(page, 31).look).isEqualTo(CellLook.FOUND)
        // Every clue is shown once the game is over.
        assertThat(page.clues).hasSize(6)
        assertThat(page.clueToCome).isFalse()
        val end = checkNotNull(page.end)
        assertThat(end.won).isTrue()
        assertThat(end.number).isEqualTo(31)
        // A prime: no line of factors under it.
        assertThat(end.factors).isEmpty()
        assertThat(end.attempts).isEqualTo(3)
        // Two at the start, one for each of the two misses.
        assertThat(end.clues).isEqualTo(4)
        assertThat(end.next).isEqualTo(WhatNext(practice = true, level = Level.ADVANCED, another = false))
    }

    @Test
    fun `found at once, a prime, in a free game`() {
        val game = Riddle.start(free(Level.INTERMEDIATE)).tried(43)
        val end = checkNotNull(RiddleUiState.of(game, dayToPlay = Level.BASE).end)
        assertThat(end.factors).isEmpty()
        assertThat(end.attempts).isEqualTo(1)
        assertThat(end.clues).isEqualTo(1)
        assertThat(end.next).isEqualTo(WhatNext(practice = false, level = null, another = true))
    }

    @Test
    fun `missed, with every attempt spent`() {
        val lost = start(Level.BASE).tried(50, 20, 40, 25, 35)
        val page = RiddleUiState.of(
            lost,
            typed = "1",
            crossOut = true,
            said = Said(RiddleLine.Tried(40), 2),
            asking = true,
        )
        assertThat(page.status).isEqualTo(GameStatus.LOST)
        assertThat(page.found).isNull()
        assertThat(page.said).isNull()
        assertThat(page.crossOut).isFalse()
        assertThat(page.asking).isFalse()
        assertThat(page.clues).hasSize(6)
        val end = checkNotNull(page.end)
        assertThat(end.won).isFalse()
        assertThat(end.left).isFalse()
        assertThat(end.number).isEqualTo(31)
    }

    @Test
    fun `a free game left`() {
        val left = Riddle.leave(Riddle.start(free(Level.BASE)).tried(50))
        val end = checkNotNull(RiddleUiState.of(left).end)
        assertThat(end.left).isTrue()
        assertThat(end.won).isFalse()
    }

    @Test
    fun `the day's nearest Riddle still to play counts the Riddle's games alone`() {
        val riddleOver = SavedGame(1, Riddle.start(Riddles.daily(Level.BASE)).tried(31), DAY)
        val targetOver = SavedGame(2, Target.giveUp(Targets.start(Level.INTERMEDIATE)), DAY)
        assertThat(nearestToPlay(GameKind.RIDDLE, Level.BASE, listOf(riddleOver, targetOver)))
            .isEqualTo(Level.INTERMEDIATE)
    }
}
