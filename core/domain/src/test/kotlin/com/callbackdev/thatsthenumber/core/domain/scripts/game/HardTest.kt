package com.callbackdev.thatsthenumber.core.domain.scripts.game

import com.callbackdev.thatsthenumber.core.domain.scripts.digits
import com.callbackdev.thatsthenumber.core.domain.scripts.level.Levels
import com.callbackdev.thatsthenumber.core.domain.scripts.numeral
import com.callbackdev.thatsthenumber.core.domain.scripts.setup
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.scripts.Family
import com.callbackdev.thatsthenumber.core.model.scripts.GameState
import com.callbackdev.thatsthenumber.core.model.scripts.Refusal
import com.callbackdev.thatsthenumber.core.model.scripts.Script
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test

/** The Hard option (PLANNING.md §4.4), and its edge cases of §4.12. */
class HardTest {
    /** Factors in Hard: 1386 = 2 · 3 · 3 · 7 · 11. */
    private val factors = setup(Script.FACTORS, 1386).copy(hard = true)

    /** Digits in Hard: 3969 = 63², among the squares. */
    private val squares = setup(Script.DIGITS, 3969, Family.SQUARES).copy(hard = true)

    /** Numerals in Hard: 169 = CLXIX. */
    private val numerals = setup(Script.NUMERALS, 169).copy(hard = true)

    private fun GameState.play(vararg rows: List<Int>): GameState = rows.fold(this) { state, row ->
        when (val play = Game.play(state, row)) {
            is Play.Accepted -> play.state
            is Play.Refused -> throw AssertionError("$row refused: ${play.refusal}")
        }
    }

    private fun GameState.refusal(row: List<Int>): Refusal? = (Game.play(this, row) as? Play.Refused)?.refusal

    @Test
    fun `the first row is free`() {
        assertThat(Game.start(factors).refusal(listOf(5, 13, 17, 19, 23))).isNull()
    }

    @Test
    fun `a tile marked right stays in its place`() {
        // 2 · 2 · 3 · 5 · 7 against 2 · 3 · 3 · 7 · 11: right, absent, right, absent, elsewhere.
        val game = Game.start(factors).play(listOf(2, 2, 3, 5, 7))
        assertThat(game.refusal(listOf(3, 3, 3, 7, 7))).isEqualTo(Refusal.MustBeAt(0, 2))
        assertThat(game.refusal(listOf(2, 2, 2, 7, 7))).isEqualTo(Refusal.MustBeAt(2, 3))
        assertThat(game.refusal(listOf(2, 3, 3, 7, 11))).isNull()
    }

    @Test
    fun `a place is said before a symbol, and the places left to right`() {
        val game = Game.start(factors).play(listOf(2, 2, 3, 5, 7))
        // Both places missed, and the 7 missing too: the first place is said.
        assertThat(game.refusal(listOf(5, 5, 5, 5, 5))).isEqualTo(Refusal.MustBeAt(0, 2))
        // The first place kept: the second right place is said before the 7.
        assertThat(game.refusal(listOf(2, 5, 5, 5, 5))).isEqualTo(Refusal.MustBeAt(2, 3))
    }

    @Test
    fun `the symbols are said in their keys' order`() {
        // 7 · 7 · 11 · 11 · 13 against 2 · 3 · 3 · 7 · 11: elsewhere, absent, elsewhere, absent, absent.
        val game = Game.start(factors).play(listOf(7, 7, 11, 11, 13))
        assertThat(game.refusal(listOf(2, 2, 2, 2, 2))).isEqualTo(Refusal.MustHold(7, 1))
        assertThat(game.refusal(listOf(2, 2, 2, 2, 7))).isEqualTo(Refusal.MustHold(11, 1))
        assertThat(game.refusal(listOf(2, 2, 2, 7, 11))).isNull()

        val roman = Game.start(numerals).play(numeral("MDCXV"))
        // C and X are each elsewhere: the C (place 4) comes after the X (place 2) among the keys.
        assertThat(roman.refusal(numeral("CCLII"))).isEqualTo(Refusal.MustHold(2, 1))
        assertThat(roman.refusal(numeral("XXXII"))).isEqualTo(Refusal.MustHold(4, 1))
        assertThat(roman.refusal(numeral("CXXII"))).isNull()
    }

    @Test
    fun `two 3 marked in one row need two 3`() {
        // 3 · 3 · 5 · 5 · 5 against 2 · 3 · 3 · 7 · 11: elsewhere, right, absent, absent, absent.
        val game = Game.start(factors).play(listOf(3, 3, 5, 5, 5))
        assertThat(game.refusal(listOf(2, 3, 5, 7, 11))).isEqualTo(Refusal.MustHold(3, 2))
        assertThat(game.refusal(listOf(2, 3, 3, 7, 11))).isNull()
    }

    @Test
    fun `a 3 marked once in two rows needs one`() {
        // 3 · 5 · 5 · 5 · 5: the 3 elsewhere; then 2 · 2 · 2 · 2 · 3: the 2 right, the 3 elsewhere again.
        val game = Game.start(factors).play(listOf(3, 5, 5, 5, 5), listOf(2, 2, 2, 2, 3))
        assertThat(game.refusal(listOf(2, 3, 5, 5, 5))).isNull()
        assertThat(game.refusal(listOf(2, 5, 5, 5, 5))).isEqualTo(Refusal.MustHold(3, 1))
    }

    @Test
    fun `an absent tile may be played again`() {
        // 5 · 13 · 17 · 19 · 23: every tile absent.
        val game = Game.start(factors).play(listOf(5, 13, 17, 19, 23))
        assertThat(game.refusal(listOf(5, 13, 17, 19, 23))).isNull()
    }

    @Test
    fun `in Factors a place is asked of the ascending row`() {
        // 2 · 3 · 7 · 7 · 7 against 2 · 3 · 3 · 7 · 11: right, right, absent, right, absent.
        val game = Game.start(factors).play(listOf(7, 2, 7, 3, 7))
        // Typed 7, 7, 2, 2, 3 the row reads 2 · 2 · 3 · 7 · 7: its second place is 2, not 3.
        assertThat(game.refusal(listOf(7, 7, 2, 2, 3))).isEqualTo(Refusal.MustBeAt(1, 3))
        // "The fourth factor must be 7" is met by primes whose fourth in order is 7, typed in any order.
        assertThat(game.refusal(listOf(7, 3, 2, 5, 7))).isNull()
        // A 7 held is not enough: 2 · 3 · 7 · 11 · 13 has an 11 fourth.
        assertThat(game.refusal(listOf(13, 11, 7, 3, 2))).isEqualTo(Refusal.MustBeAt(3, 7))
    }

    @Test
    fun `a script's own refusal comes before Hard's`() {
        val game = Game.start(squares).play(digits("3025"))
        // 1234 is no square: that is said, whatever Hard would add.
        assertThat(game.refusal(digits("1234"))).isInstanceOf(Refusal.NotInFamily::class.java)
        // 1089 is a square, and leaves the 3 found in the first place: Hard says so.
        assertThat(game.refusal(digits("1089"))).isEqualTo(Refusal.MustBeAt(0, 3))
        assertThat(game.refusal(digits("3136"))).isNull()

        val roman = Game.start(numerals).play(numeral("MDCXV"))
        assertThat(roman.refusal(numeral("IIIII"))).isInstanceOf(Refusal.NotStandard::class.java)
    }

    @Test
    fun `a refused row costs nothing`() {
        val game = Game.start(factors).play(listOf(2, 2, 3, 5, 7))
        assertThat(game.refusal(listOf(3, 3, 3, 7, 7))).isNotNull()
        assertThat(game.attemptsLeft).isEqualTo(5)
    }

    @Test
    fun `without Hard the same row is played`() {
        val plain = Game.start(factors.copy(hard = false)).play(listOf(2, 2, 3, 5, 7))
        assertThat(plain.refusal(listOf(3, 3, 3, 7, 7))).isNull()
    }

    @Test
    fun `the rule is the game's - a game begun in Hard keeps it, one set without it is played without it`() {
        // What the data writes into a game opened untried (PLANNING.md §4.4): the setup decides.
        val untriedHardOff = Game.start(factors.copy(hard = false))
        assertThat(untriedHardOff.play(listOf(2, 2, 3, 5, 7)).refusal(listOf(3, 3, 3, 7, 7))).isNull()
        val begunInHard = Game.resume(factors, listOf(listOf(2, 2, 3, 5, 7)))
        assertThat(begunInHard.refusal(listOf(3, 3, 3, 7, 7))).isEqualTo(Refusal.MustBeAt(0, 2))
    }

    @Test
    fun `a game taken up does not ask its rows again`() {
        // Rows that broke the rule, saved as played: they stay played.
        val rows = listOf(listOf(2, 2, 3, 5, 7), listOf(5, 5, 5, 5, 5), listOf(2, 3, 3, 7, 11))
        val game = Game.resume(factors, rows)
        assertThat(game.rows).hasSize(3)
        assertThat(game.status).isEqualTo(GameStatus.WON)
    }

    @Test
    fun `the hidden number passes after any first row, over every pool of every level`() {
        for (script in Script.entries) {
            for (level in Level.entries) {
                val rules = Levels.of(script, level)
                for ((family, pool) in rules.pools) {
                    val rows = pool.numbers.map(rules.numberScript::spell).groupBy { it.size }.values
                    for (sameLength in rows) {
                        for (hidden in sameLength) {
                            for (first in sameLength) {
                                val refusal = Hard.check(hidden, listOf(first), hidden)
                                if (refusal != null) {
                                    assertWithMessage(
                                        "$script, $level, $family: $hidden after $first",
                                    ).that(refusal).isNull()
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
