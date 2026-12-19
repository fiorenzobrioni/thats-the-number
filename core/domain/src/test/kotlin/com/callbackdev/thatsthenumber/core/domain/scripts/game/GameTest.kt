package com.callbackdev.thatsthenumber.core.domain.scripts.game

import com.callbackdev.thatsthenumber.core.domain.scripts.daily.Pools
import com.callbackdev.thatsthenumber.core.domain.scripts.digits
import com.callbackdev.thatsthenumber.core.domain.scripts.numeral
import com.callbackdev.thatsthenumber.core.domain.scripts.script.NumberScript
import com.callbackdev.thatsthenumber.core.domain.scripts.setup
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.scripts.Family
import com.callbackdev.thatsthenumber.core.model.scripts.GameSetup
import com.callbackdev.thatsthenumber.core.model.scripts.GameState
import com.callbackdev.thatsthenumber.core.model.scripts.Mark.ABSENT
import com.callbackdev.thatsthenumber.core.model.scripts.Mark.ELSEWHERE
import com.callbackdev.thatsthenumber.core.model.scripts.Mark.RIGHT
import com.callbackdev.thatsthenumber.core.model.scripts.Refusal
import com.callbackdev.thatsthenumber.core.model.scripts.Script
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Assert.assertThrows
import org.junit.Test

class GameTest {
    /** Factors: 1386 = 2 · 3 · 3 · 7 · 11, six attempts. */
    private val factors = setup(Script.FACTORS, 1386)

    /** Digits: 3969 = 63² among the squares, six attempts. */
    private val squares = setup(Script.DIGITS, 3969, Family.SQUARES)

    /** Numerals: 169 = CLXIX, four attempts. */
    private val numerals = setup(Script.NUMERALS, 169)

    private fun GameState.play(vararg rows: List<Int>): GameState = rows.fold(this) { state, row ->
        when (val play = Game.play(state, row)) {
            is Play.Accepted -> play.state
            is Play.Refused -> throw AssertionError("$row refused: ${play.refusal}")
        }
    }

    private fun GameState.refusal(row: List<Int>): Refusal? = (Game.play(this, row) as? Play.Refused)?.refusal

    @Test
    fun `a game not yet played has no rows and all its attempts`() {
        val game = Game.start(factors)
        assertThat(game.setup).isEqualTo(factors)
        assertThat(game.rows).isEmpty()
        assertThat(game.status).isEqualTo(GameStatus.PLAYING)
        assertThat(game.attemptsUsed).isEqualTo(0)
        assertThat(game.attemptsLeft).isEqualTo(6)
        assertThat(Game.marks(game)).isEmpty()
        assertThat(Game.keys(game)).isEmpty()
    }

    @Test
    fun `a row is marked and costs an attempt`() {
        val play = Game.play(Game.start(factors), listOf(2, 2, 3, 5, 7)) as Play.Accepted
        assertThat(play.marks).containsExactly(RIGHT, ABSENT, RIGHT, ABSENT, ELSEWHERE).inOrder()
        assertThat(play.state.rows).containsExactly(listOf(2, 2, 3, 5, 7))
        assertThat(play.state.attemptsLeft).isEqualTo(5)
        assertThat(play.state.status).isEqualTo(GameStatus.PLAYING)
        assertThat(Game.marks(play.state)).containsExactly(play.marks)
        assertThat(Game.keys(play.state)).containsExactly(2, RIGHT, 3, RIGHT, 5, ABSENT, 7, ELSEWHERE)
    }

    @Test
    fun `playing a row leaves the game it was played on as it was`() {
        val before = Game.start(factors)
        Game.play(before, listOf(2, 2, 3, 5, 7))
        assertThat(before.rows).isEmpty()
        assertThat(before.status).isEqualTo(GameStatus.PLAYING)
    }

    @Test
    fun `won when every tile is in its right place`() {
        val game = Game.start(factors).play(listOf(2, 2, 3, 5, 7), listOf(2, 3, 3, 7, 11))
        assertThat(game.status).isEqualTo(GameStatus.WON)
        assertThat(game.attemptsUsed).isEqualTo(2)
        assertThat(Game.marks(game).last()).containsExactly(RIGHT, RIGHT, RIGHT, RIGHT, RIGHT)
    }

    @Test
    fun `won on the last attempt is won`() {
        val miss = listOf(2, 2, 3, 5, 7)
        val game = Game.start(factors).play(miss, miss, miss, miss, miss, listOf(2, 3, 3, 7, 11))
        assertThat(game.status).isEqualTo(GameStatus.WON)
        assertThat(game.attemptsLeft).isEqualTo(0)
    }

    @Test
    fun `lost when the six attempts end, in Factors and in Digits`() {
        val miss = listOf(2, 2, 3, 5, 7)
        val five = Game.start(factors).play(miss, miss, miss, miss, miss)
        assertThat(five.status).isEqualTo(GameStatus.PLAYING)
        assertThat(five.play(miss).status).isEqualTo(GameStatus.LOST)

        val square = digits("3025")
        val digitsFive = Game.start(squares).play(square, square, square, square, square)
        assertThat(digitsFive.status).isEqualTo(GameStatus.PLAYING)
        assertThat(digitsFive.play(square).status).isEqualTo(GameStatus.LOST)
    }

    @Test
    fun `Numerals is lost when its four attempts end`() {
        val miss = numeral("XXXIX")
        val three = Game.start(numerals).play(miss, miss, miss)
        assertThat(three.status).isEqualTo(GameStatus.PLAYING)
        assertThat(three.attemptsLeft).isEqualTo(1)
        assertThat(three.play(miss).status).isEqualTo(GameStatus.LOST)
    }

    @Test
    fun `a finished game takes nothing more, won or lost`() {
        val won = Game.start(factors).play(listOf(2, 3, 3, 7, 11))
        assertThat(won.refusal(listOf(2, 2, 3, 5, 7))).isEqualTo(Refusal.Finished)
        val miss = numeral("XXXIX")
        val lost = Game.start(numerals).play(miss, miss, miss, miss)
        assertThat(lost.refusal(numeral("CLXIX"))).isEqualTo(Refusal.Finished)
        // Not even a row that would not be asked anything: it is the game that is over.
        assertThat(lost.refusal(numeral("CL"))).isEqualTo(Refusal.Finished)
    }

    @Test
    fun `a row that is not full is refused, and costs nothing`() {
        val game = Game.start(factors)
        assertThat(game.refusal(emptyList())).isEqualTo(Refusal.Incomplete)
        assertThat(game.refusal(listOf(2, 3, 3, 7))).isEqualTo(Refusal.Incomplete)
        assertThat(Game.start(squares).refusal(digits("396"))).isEqualTo(Refusal.Incomplete)
        assertThat(Game.start(numerals).refusal(numeral("CLXI"))).isEqualTo(Refusal.Incomplete)
        assertThat(game.attemptsLeft).isEqualTo(6)
    }

    @Test
    fun `a row outside the family is refused with its neighbours, and costs nothing`() {
        val game = Game.start(squares).play(digits("3025"))
        assertThat(game.refusal(digits("3000"))).isEqualTo(Refusal.NotInFamily(2916, 3025))
        assertThat(game.refusal(digits("0961"))).isEqualTo(Refusal.LeadingZero)
        assertThat(game.attemptsLeft).isEqualTo(5)
        assertThat(game.rows).containsExactly(digits("3025"))
    }

    @Test
    fun `a numeral badly written is refused with how it is written, and costs nothing`() {
        val game = Game.start(numerals)
        assertThat(game.refusal(numeral("XXXXX"))).isEqualTo(Refusal.NotStandard(numeral("L")))
        assertThat(game.refusal(numeral("MMMMM"))).isEqualTo(Refusal.OutOfRange)
        assertThat(game.attemptsLeft).isEqualTo(4)
    }

    @Test
    fun `Factors - the same number typed in two orders is one row`() {
        val one = Game.start(factors).play(listOf(7, 2, 5, 3, 2))
        val other = Game.start(factors).play(listOf(2, 2, 3, 5, 7))
        assertThat(one).isEqualTo(other)
        assertThat(one.rows.single()).containsExactly(2, 2, 3, 5, 7).inOrder()
        // And the hidden number typed out of order is found.
        assertThat(Game.start(factors).play(listOf(11, 7, 3, 3, 2)).status).isEqualTo(GameStatus.WON)
    }

    @Test
    fun `Factors refuses nothing - any five primes are a row`() {
        val game = Game.start(factors)
        assertThat(game.refusal(listOf(23, 23, 23, 23, 23))).isNull()
        assertThat(game.refusal(listOf(2, 2, 2, 2, 2))).isNull()
    }

    @Test
    fun `a row that could not have been typed is an error, not a refusal`() {
        val game = Game.start(factors)
        // A tile that is not a key, and more tiles than the row has places.
        assertThrows(IllegalArgumentException::class.java) { Game.play(game, listOf(2, 2, 3, 4, 7)) }
        assertThrows(IllegalArgumentException::class.java) { Game.play(game, listOf(2, 2, 3, 5, 7, 11)) }
        assertThrows(IllegalArgumentException::class.java) { Game.play(Game.start(numerals), listOf(0, 1, 2, 3, 7)) }
        assertThrows(IllegalArgumentException::class.java) { Game.play(Game.start(squares), listOf(3, 9, 6, 10)) }
    }

    @Test
    fun `the keys keep their best mark over the rows, in Digits`() {
        // Hidden 3969. 3025: the 3 right. 9604: the 9 and the 6 elsewhere. 3969 itself is not played.
        val game = Game.start(squares).play(digits("3025"), digits("9604"))
        assertThat(Game.keys(game))
            .containsExactly(3, RIGHT, 0, ABSENT, 2, ABSENT, 5, ABSENT, 9, ELSEWHERE, 6, ELSEWHERE, 4, ABSENT)
        assertThat(Game.marks(game)).containsExactly(
            listOf(RIGHT, ABSENT, ABSENT, ABSENT),
            listOf(ELSEWHERE, ELSEWHERE, ABSENT, ABSENT),
        ).inOrder()
    }

    @Test
    fun `a game taken up from its rows is the same game`() {
        val played = Game.start(numerals).play(numeral("XXXIX"), numeral("CXLIX"))
        val resumed = Game.resume(numerals, played.rows)
        assertThat(resumed).isEqualTo(played)
        assertThat(Game.marks(resumed)).isEqualTo(Game.marks(played))
        assertThat(resumed.attemptsLeft).isEqualTo(2)
        // And it goes on from there.
        assertThat(resumed.play(numeral("CLXIX")).status).isEqualTo(GameStatus.WON)
    }

    @Test
    fun `a game taken up with no rows is a game not yet played, and one won or lost is over`() {
        assertThat(Game.resume(factors, emptyList())).isEqualTo(Game.start(factors))
        val won = Game.start(factors).play(listOf(2, 2, 3, 5, 7), listOf(2, 3, 3, 7, 11))
        assertThat(Game.resume(factors, won.rows).status).isEqualTo(GameStatus.WON)
        val miss = numeral("XXXIX")
        assertThat(Game.resume(numerals, listOf(miss, miss, miss, miss)).status).isEqualTo(GameStatus.LOST)
    }

    @Test
    fun `a row once played stays played - it is not asked again whether it is well written`() {
        // 3000 is no square: saved all the same, it is a row of the game and has its marks.
        val resumed = Game.resume(squares, listOf(digits("3000")))
        assertThat(resumed.attemptsUsed).isEqualTo(1)
        assertThat(Game.marks(resumed).single()).containsExactly(RIGHT, ABSENT, ABSENT, ABSENT).inOrder()
    }

    @Test
    fun `rows that cannot be a game are not taken up`() {
        val hidden = listOf(2, 3, 3, 7, 11)
        val miss = listOf(2, 2, 3, 5, 7)
        // A row after the game was won, more rows than attempts, a short row, a tile that is not a key.
        assertThrows(IllegalArgumentException::class.java) { Game.resume(factors, listOf(hidden, miss)) }
        assertThrows(IllegalArgumentException::class.java) { Game.resume(factors, List(7) { miss }) }
        assertThrows(IllegalArgumentException::class.java) { Game.resume(factors, listOf(listOf(2, 3, 3, 7))) }
        assertThrows(IllegalArgumentException::class.java) { Game.resume(factors, listOf(listOf(2, 3, 4, 7, 11))) }
    }

    @Test
    fun `a setup that does not agree with itself does not start`() {
        // Four tiles for a number of five, a number its script cannot write, a number outside its family.
        assertThrows(IllegalArgumentException::class.java) { Game.start(setup(Script.FACTORS, 1386, tiles = 4)) }
        assertThrows(IllegalArgumentException::class.java) { Game.start(setup(Script.FACTORS, 58, tiles = 2)) }
        assertThrows(IllegalArgumentException::class.java) { Game.start(setup(Script.NUMERALS, 4000, tiles = 4)) }
        assertThrows(IllegalArgumentException::class.java) { Game.start(setup(Script.DIGITS, 3000, Family.SQUARES)) }
    }

    @Test
    fun `the hidden row is the number in its script`() {
        assertThat(Game.hidden(factors)).containsExactly(2, 3, 3, 7, 11).inOrder()
        assertThat(Game.hidden(squares)).isEqualTo(digits("3969"))
        assertThat(Game.hidden(numerals)).isEqualTo(numeral("CLXIX"))
    }

    @Test
    fun `every number of every pool is found by playing its own row, and missed by playing another`() {
        val games = Pools.factors.numbers.map { setup(Script.FACTORS, it) } +
            Family.entries.flatMap { family -> Pools.digits(family).numbers.map { setup(Script.DIGITS, it, family) } } +
            Pools.numerals.numbers.map { setup(Script.NUMERALS, it) }
        assertThat(games).hasSize(803 + 1000 + 819 + 1286 + 96 + 68 + 693 + 1061 + 1653)
        for (game in games) {
            val hidden = NumberScript.of(game).spell(game.hidden)
            val won = Game.play(Game.start(game), hidden)
            assertWithMessage("$game").that((won as? Play.Accepted)?.state?.status).isEqualTo(GameStatus.WON)
            // Another number of the same pool, as long as this one: well written, and not the hidden one.
            val other = another(game).let { NumberScript.of(game).spell(it) }
            val missed = Game.play(Game.start(game), other)
            assertWithMessage("$game").that((missed as? Play.Accepted)?.state?.status).isEqualTo(GameStatus.PLAYING)
            assertWithMessage("$game").that((missed as Play.Accepted).marks.all { it == RIGHT }).isFalse()
        }
    }

    /** A number the game of [setup] could have hidden instead: its pool's next of the same count of tiles. */
    private fun another(setup: GameSetup): Long {
        val pool = when (setup.script) {
            Script.FACTORS -> Pools.factors
            Script.DIGITS -> Pools.digits(checkNotNull(setup.family))
            Script.NUMERALS -> Pools.numerals
        }.numbers
        val script = NumberScript.of(setup)
        val from = pool.indexOf(setup.hidden)
        return (1 until pool.size).map { pool[(from + it) % pool.size] }.first { script.spell(it).size == setup.tiles }
    }

    /** A free number of Factors: 1386 again, played for pleasure. */
    private val free = factors.copy(mode = GameMode.FREE, date = null, dailyNumber = null)

    @Test
    fun `a free number left is lost with attempts left, and its rows stay`() {
        val miss = listOf(2, 2, 3, 5, 7)
        val under = Game.start(free).play(miss, miss)
        val left = Game.leave(under)
        assertThat(left.status).isEqualTo(GameStatus.LOST)
        assertThat(left.rows).isEqualTo(under.rows)
        assertThat(left.attemptsLeft).isEqualTo(4)
        assertThat(left.left).isTrue()
        assertThat(left.refusal(listOf(2, 3, 3, 7, 11))).isEqualTo(Refusal.Finished)
    }

    @Test
    fun `a daily is never left`() {
        val under = Game.start(factors).play(listOf(2, 2, 3, 5, 7))
        assertThrows(IllegalArgumentException::class.java) { Game.leave(under) }
    }

    @Test
    fun `a game with no row gives way, and is not left`() {
        assertThrows(IllegalArgumentException::class.java) { Game.leave(Game.start(free)) }
    }

    @Test
    fun `a game over is not left`() {
        val won = Game.start(free).play(listOf(2, 3, 3, 7, 11))
        assertThrows(IllegalArgumentException::class.java) { Game.leave(won) }
        val miss = listOf(2, 2, 3, 5, 7)
        val lost = Game.start(free).play(miss, miss, miss, miss, miss, miss)
        assertThat(lost.left).isFalse()
        assertThrows(IllegalArgumentException::class.java) { Game.leave(lost) }
    }

    @Test
    fun `a game left is taken up as left`() {
        val rows = listOf(listOf(2, 2, 3, 5, 7), listOf(2, 3, 5, 7, 11))
        val left = Game.resume(free, rows, left = true)
        assertThat(left).isEqualTo(Game.leave(Game.start(free).play(*rows.toTypedArray())))
        assertThat(left.left).isTrue()
        assertThat(Game.resume(free, rows).status).isEqualTo(GameStatus.PLAYING)
    }

    @Test
    fun `a game said to be left that could not have been is no game`() {
        val miss = listOf(2, 2, 3, 5, 7)
        assertThrows(IllegalArgumentException::class.java) { Game.resume(factors, listOf(miss), left = true) }
        assertThrows(IllegalArgumentException::class.java) { Game.resume(free, emptyList(), left = true) }
        assertThrows(IllegalArgumentException::class.java) { Game.resume(free, List(6) { miss }, left = true) }
        assertThrows(IllegalArgumentException::class.java) {
            Game.resume(free, listOf(listOf(2, 3, 3, 7, 11)), left = true)
        }
    }
}
