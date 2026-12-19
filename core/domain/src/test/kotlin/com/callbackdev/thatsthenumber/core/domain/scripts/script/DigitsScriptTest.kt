package com.callbackdev.thatsthenumber.core.domain.scripts.script

import com.callbackdev.thatsthenumber.core.domain.scripts.daily.Pools
import com.callbackdev.thatsthenumber.core.domain.scripts.digits
import com.callbackdev.thatsthenumber.core.domain.scripts.game.Game
import com.callbackdev.thatsthenumber.core.domain.scripts.game.Play
import com.callbackdev.thatsthenumber.core.domain.scripts.setup
import com.callbackdev.thatsthenumber.core.model.scripts.Family
import com.callbackdev.thatsthenumber.core.model.scripts.Refusal
import com.callbackdev.thatsthenumber.core.model.scripts.Script
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Assert.assertThrows
import org.junit.Test

class DigitsScriptTest {
    /** A game of four digits in the squares: 3969 = 63², the first daily's. */
    private val squares = setup(Script.DIGITS, 3969, Family.SQUARES)

    private fun typed(vararg keys: Int): List<Int> =
        keys.fold(emptyList()) { typed, key -> DigitsScript.type(typed, key, squares) }

    @Test
    fun `the keys are the ten digits`() {
        assertThat(DigitsScript.script).isEqualTo(Script.DIGITS)
        assertThat(DigitsScript.keys).containsExactly(0, 1, 2, 3, 4, 5, 6, 7, 8, 9).inOrder()
        assertThat(NumberScript.daily(Script.DIGITS)).isSameInstanceAs(DigitsScript)
    }

    @Test
    fun `a number is spelled as its decimal digits, the digits of 1001 too`() {
        assertThat(DigitsScript.spell(1001)).containsExactly(1, 0, 0, 1).inOrder()
        assertThat(DigitsScript.spell(3969)).containsExactly(3, 9, 6, 9).inOrder()
        assertThat(DigitsScript.spell(84)).containsExactly(8, 4).inOrder()
        assertThat(DigitsScript.spell(7)).containsExactly(7)
        assertThat(DigitsScript.spell(0)).containsExactly(0)
        assertThrows(IllegalArgumentException::class.java) { DigitsScript.spell(-1) }
    }

    @Test
    fun `a row's value is the number its digits read as, while it is typed too`() {
        assertThat(DigitsScript.value(digits("3969"))).isEqualTo(3969)
        assertThat(DigitsScript.value(digits("1001"))).isEqualTo(1001)
        assertThat(DigitsScript.value(digits("39"))).isEqualTo(39)
        assertThat(DigitsScript.value(digits("0123"))).isEqualTo(123)
        assertThat(DigitsScript.value(emptyList())).isEqualTo(0)
        assertThrows(ArithmeticException::class.java) { DigitsScript.value(List(20) { 9 }) }
    }

    @Test
    fun `the 0 key is quiet while the row is empty, and types after the first digit`() {
        assertThat(typed(0)).isEmpty()
        assertThat(typed(0, 0, 0)).isEmpty()
        assertThat(typed(1, 0, 0, 1)).isEqualTo(digits("1001"))
        assertThat(typed(0, 3, 0, 2, 5)).isEqualTo(digits("3025"))
    }

    @Test
    fun `a key is quiet once the row is full, and the row is as it was typed`() {
        assertThat(typed(3, 9, 6, 9, 1)).isEqualTo(digits("3969"))
        assertThat(DigitsScript.arrange(typed(9, 6, 3))).isEqualTo(digits("963"))
        assertThrows(IllegalArgumentException::class.java) { DigitsScript.type(emptyList(), 10, squares) }
    }

    @Test
    fun `Enter does nothing until the row is full`() {
        for (row in listOf("", "3", "39", "396")) {
            assertThat(DigitsScript.check(digits(row), squares)).isEqualTo(Refusal.Incomplete)
        }
        assertThat(DigitsScript.check(digits("3969"), squares)).isNull()
    }

    @Test
    fun `a leading zero is refused - the row is not a number of its length`() {
        // 0961 is 31², a square of three digits written on four tiles.
        assertThat(DigitsScript.check(digits("0961"), squares)).isEqualTo(Refusal.LeadingZero)
        assertThat(DigitsScript.check(digits("0000"), squares)).isEqualTo(Refusal.LeadingZero)
        // And it is said before the row is asked whether it is in the family.
        assertThat(DigitsScript.check(digits("0123"), squares)).isEqualTo(Refusal.LeadingZero)
    }

    @Test
    fun `a number of the wrong length is not played - shorter is not a full row, longer cannot be typed`() {
        // 961 = 31² and 10 000 = 100² are squares, of three digits and of five.
        assertThat(DigitsScript.check(digits("961"), squares)).isEqualTo(Refusal.Incomplete)
        assertThat(Game.play(Game.start(squares), digits("961"))).isEqualTo(Play.Refused(Refusal.Incomplete))
        assertThat(typed(1, 0, 0, 0, 0)).isEqualTo(digits("1000"))
        assertThrows(IllegalArgumentException::class.java) { Game.play(Game.start(squares), digits("10000")) }
    }

    @Test
    fun `a row outside the family is refused with the nearest members below and above`() {
        assertThat(DigitsScript.check(digits("3000"), squares)).isEqualTo(Refusal.NotInFamily(2916, 3025))
        val elevens = setup(Script.DIGITS, 5434, Family.MULTIPLES_OF_11)
        assertThat(DigitsScript.check(digits("3000"), elevens)).isEqualTo(Refusal.NotInFamily(2992, 3003))
        val primes = setup(Script.DIGITS, 2179, Family.PRIMES)
        assertThat(DigitsScript.check(digits("2181"), primes)).isEqualTo(Refusal.NotInFamily(2179, 2203))
    }

    @Test
    fun `a refusal at the two ends of a family has one neighbour only`() {
        assertThat(DigitsScript.check(digits("1000"), squares)).isEqualTo(Refusal.NotInFamily(null, 1024))
        assertThat(DigitsScript.check(digits("9999"), squares)).isEqualTo(Refusal.NotInFamily(9801, null))
        val triangular = setup(Script.DIGITS, 5460, Family.TRIANGULAR)
        assertThat(DigitsScript.check(digits("1034"), triangular)).isEqualTo(Refusal.NotInFamily(null, 1035))
        assertThat(DigitsScript.check(digits("9871"), triangular)).isEqualTo(Refusal.NotInFamily(9870, null))
    }

    @Test
    fun `every member of every family is accepted, and its two neighbours refused`() {
        for (family in Family.entries) {
            val pool = Pools.digits(family).numbers
            val members = pool.toSet()
            val game = setup(Script.DIGITS, pool.first(), family)
            for (member in pool) {
                assertWithMessage("$member in $family")
                    .that(DigitsScript.check(DigitsScript.spell(member), game)).isNull()
                // The numbers on its two sides, when they still have four digits and are not members
                // themselves (no two members of these families stand side by side, but 2 and 3).
                for (neighbour in listOf(member - 1, member + 1).filter { it in 1000..9999 }) {
                    assertWithMessage("$neighbour beside $member in $family").that(neighbour in members).isFalse()
                    val refusal = DigitsScript.check(DigitsScript.spell(neighbour), game)
                    val expected =
                        if (neighbour < member) {
                            Refusal.NotInFamily(pool.lastOrNull { it < neighbour }, member)
                        } else {
                            Refusal.NotInFamily(member, pool.firstOrNull { it > neighbour })
                        }
                    assertWithMessage("$neighbour beside $member in $family").that(refusal).isEqualTo(expected)
                }
            }
        }
    }

    @Test
    fun `every four-digit number is either in the family or refused with its two neighbours`() {
        for (family in Family.entries) {
            val pool = Pools.digits(family).numbers
            val members = pool.toSet()
            val game = setup(Script.DIGITS, pool.first(), family)
            for (number in 1000L..9999L) {
                val refusal = DigitsScript.check(DigitsScript.spell(number), game)
                if (number in members) {
                    assertWithMessage("$number in $family").that(refusal).isNull()
                } else {
                    val expected = Refusal.NotInFamily(
                        pool.lastOrNull {
                            it < number
                        },
                        pool.firstOrNull { it > number },
                    )
                    assertWithMessage("$number in $family").that(refusal).isEqualTo(expected)
                }
            }
        }
    }

    @Test
    fun `a game of Digits without its family is not a game`() {
        assertThrows(IllegalArgumentException::class.java) { setup(Script.DIGITS, 3969, family = null) }
    }
}
