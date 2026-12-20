package com.callbackdev.thatsthenumber.core.model

import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertThrows
import org.junit.Test
import java.time.LocalDate

class GameTest {
    private val date = LocalDate.of(2026, 12, 18)
    private val target = TargetPuzzle(listOf(3, 6, 7, 7), 55)
    private val riddle = RiddlePuzzle(33, listOf(Clue.Below(40), Clue.DigitCount(2)))

    private val daily = GameSetup(GameKind.TARGET, GameMode.DAILY, Level.BASE, date, 1, target)

    @Test
    fun `the kinds, the modes, the levels, the statuses and the operations keep their order`() {
        // The data names each one in its own words (Stored, PLANNING.md §5): the order is the pages'.
        assertThat(GameKind.entries).containsExactly(GameKind.TARGET, GameKind.RIDDLE).inOrder()
        assertThat(GameMode.entries).containsExactly(GameMode.DAILY, GameMode.FREE, GameMode.GUIDED).inOrder()
        assertThat(Level.entries).containsExactly(Level.BASE, Level.INTERMEDIATE, Level.ADVANCED).inOrder()
        assertThat(
            Operation.entries,
        ).containsExactly(Operation.PLUS, Operation.MINUS, Operation.TIMES, Operation.DIVIDED).inOrder()
        assertThat(GameStatus.entries.filter { it.finished }).containsExactly(GameStatus.WON, GameStatus.LOST)
    }

    @Test
    fun `a setup's kind is its puzzle's`() {
        assertThrows(IllegalArgumentException::class.java) { daily.copy(kind = GameKind.RIDDLE) }
        assertThrows(IllegalArgumentException::class.java) { daily.copy(puzzle = riddle) }
        assertThat(daily.copy(kind = GameKind.RIDDLE, puzzle = riddle).kind).isEqualTo(GameKind.RIDDLE)
    }

    @Test
    fun `a daily has its date and its number, from 1, and a free game has neither`() {
        assertThrows(IllegalArgumentException::class.java) { daily.copy(dailyNumber = null) }
        assertThrows(IllegalArgumentException::class.java) { daily.copy(date = null) }
        assertThrows(IllegalArgumentException::class.java) { daily.copy(date = null, dailyNumber = null) }
        assertThrows(IllegalArgumentException::class.java) { daily.copy(dailyNumber = 0) }
        assertThrows(IllegalArgumentException::class.java) { daily.copy(mode = GameMode.FREE) }
        val free = daily.copy(mode = GameMode.FREE, date = null, dailyNumber = null)
        assertThat(free.date).isNull()
    }

    @Test
    fun `a game begins at the puzzle's numbers, with no move, and given up is lost and not left`() {
        val state = TargetState(daily)
        assertThat(state.table).isEqualTo(listOf(3, 6, 7, 7))
        assertThat(state.moves).isEqualTo(0)
        assertThat(state.status).isEqualTo(GameStatus.PLAYING)
        assertThat(state.givenUp).isFalse()
        assertThat(state.copy(status = GameStatus.LOST).givenUp).isTrue()
        assertThat(state.copy(status = GameStatus.LOST, left = true).givenUp).isFalse()
        val guessed = RiddleState(daily.copy(kind = GameKind.RIDDLE, puzzle = riddle), attempts = listOf(50, 20))
        assertThat(guessed.moves).isEqualTo(2)
        assertThat(guessed.puzzle.number).isEqualTo(33)
    }
}
