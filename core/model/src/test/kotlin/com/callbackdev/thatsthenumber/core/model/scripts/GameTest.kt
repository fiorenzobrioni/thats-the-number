package com.callbackdev.thatsthenumber.core.model.scripts

import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertThrows
import org.junit.Test
import java.time.LocalDate

class GameTest {
    private val date = LocalDate.of(2026, 12, 18)

    private val factors = GameSetup(
        script = Script.FACTORS,
        mode = GameMode.DAILY,
        date = date,
        dailyNumber = 1,
        hidden = 20_230,
        tiles = 5,
        attempts = 6,
    )

    private val digits = factors.copy(script = Script.DIGITS, hidden = 3969, tiles = 4, family = Family.SQUARES)

    @Test
    fun `the scripts, the families, the modes and the statuses keep their names - a game is saved with them`() {
        assertThat(Script.entries.map { it.name }).containsExactly("FACTORS", "DIGITS", "NUMERALS").inOrder()
        assertThat(Family.entries.map { it.name }).containsExactly(
            "MULTIPLES_OF_9",
            "MULTIPLES_OF_11",
            "MULTIPLES_OF_7",
            "TRIANGULAR",
            "SQUARES",
            "MULTIPLES_OF_13",
            "PRIMES",
        ).inOrder()
        assertThat(GameMode.entries.map { it.name }).containsExactly("DAILY", "FREE").inOrder()
        assertThat(Level.entries.map { it.name }).containsExactly("BASE", "INTERMEDIATE", "ADVANCED").inOrder()
        assertThat(GameStatus.entries.map { it.name }).containsExactly("PLAYING", "WON", "LOST").inOrder()
    }

    @Test
    fun `a family of multiples says what of, and the others say nothing`() {
        assertThat(Family.entries.associateWith { it.multipleOf }).containsExactly(
            Family.MULTIPLES_OF_9, 9,
            Family.MULTIPLES_OF_11, 11,
            Family.MULTIPLES_OF_7, 7,
            Family.TRIANGULAR, null,
            Family.SQUARES, null,
            Family.MULTIPLES_OF_13, 13,
            Family.PRIMES, null,
        )
    }

    @Test
    fun `Digits has a family, and Digits alone`() {
        assertThat(digits.family).isEqualTo(Family.SQUARES)
        assertThrows(IllegalArgumentException::class.java) { digits.copy(family = null) }
        assertThrows(IllegalArgumentException::class.java) { factors.copy(family = Family.PRIMES) }
        assertThrows(IllegalArgumentException::class.java) {
            factors.copy(script = Script.NUMERALS, family = Family.PRIMES)
        }
    }

    @Test
    fun `a daily has its date and its number, from 1`() {
        assertThrows(IllegalArgumentException::class.java) { factors.copy(date = null, dailyNumber = null) }
        assertThrows(IllegalArgumentException::class.java) { factors.copy(date = null) }
        assertThrows(IllegalArgumentException::class.java) { factors.copy(dailyNumber = null) }
        assertThrows(IllegalArgumentException::class.java) { factors.copy(dailyNumber = 0) }
    }

    @Test
    fun `a daily is the intermediate level, and a free number belongs to no day`() {
        assertThat(factors.level).isEqualTo(Level.INTERMEDIATE)
        assertThat(factors.hard).isFalse()
        assertThrows(IllegalArgumentException::class.java) { factors.copy(level = Level.BASE) }
        assertThrows(IllegalArgumentException::class.java) { factors.copy(level = Level.ADVANCED) }
        assertThat(factors.copy(hard = true).hard).isTrue()

        val free = factors.copy(mode = GameMode.FREE, date = null, dailyNumber = null, level = Level.ADVANCED)
        assertThat(free.level).isEqualTo(Level.ADVANCED)
        assertThrows(IllegalArgumentException::class.java) { free.copy(date = date, dailyNumber = 1) }
    }

    @Test
    fun `a game has a positive number, a tile and an attempt`() {
        assertThrows(IllegalArgumentException::class.java) { factors.copy(hidden = 0) }
        assertThrows(IllegalArgumentException::class.java) { factors.copy(hidden = -20_230) }
        assertThrows(IllegalArgumentException::class.java) { factors.copy(tiles = 0) }
        assertThrows(IllegalArgumentException::class.java) { factors.copy(attempts = 0) }
    }

    @Test
    fun `a state counts its attempts from its rows`() {
        val state = GameState(factors, rows = listOf(listOf(2, 2, 3, 5, 7), listOf(2, 3, 3, 7, 11)))
        assertThat(state.status).isEqualTo(GameStatus.PLAYING)
        assertThat(state.attemptsUsed).isEqualTo(2)
        assertThat(state.attemptsLeft).isEqualTo(4)
        assertThat(GameState(factors).attemptsLeft).isEqualTo(6)
    }

    @Test
    fun `a state holds full rows, and no more of them than attempts`() {
        val row = listOf(2, 2, 3, 5, 7)
        assertThrows(IllegalArgumentException::class.java) { GameState(factors, rows = listOf(listOf(2, 2, 3, 5))) }
        assertThrows(IllegalArgumentException::class.java) { GameState(factors, rows = listOf(row + 11)) }
        assertThrows(IllegalArgumentException::class.java) { GameState(factors, rows = List(7) { row }) }
        assertThat(GameState(factors, rows = List(6) { row }, status = GameStatus.LOST).attemptsLeft).isEqualTo(0)
    }

    @Test
    fun `a game is left when it is lost with attempts still to play`() {
        val row = listOf(2, 2, 3, 5, 7)
        assertThat(GameState(factors, rows = listOf(row), status = GameStatus.LOST).left).isTrue()
        assertThat(GameState(factors, rows = List(6) { row }, status = GameStatus.LOST).left).isFalse()
        assertThat(GameState(factors, rows = listOf(row)).left).isFalse()
        assertThat(GameState(factors, rows = listOf(row), status = GameStatus.WON).left).isFalse()
    }

    @Test
    fun `only a game still played is not finished`() {
        assertThat(GameStatus.PLAYING.finished).isFalse()
        assertThat(GameStatus.WON.finished).isTrue()
        assertThat(GameStatus.LOST.finished).isTrue()
    }
}
