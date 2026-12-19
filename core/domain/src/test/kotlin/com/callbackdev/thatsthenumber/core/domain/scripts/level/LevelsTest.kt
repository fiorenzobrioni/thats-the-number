package com.callbackdev.thatsthenumber.core.domain.scripts.level

import com.callbackdev.thatsthenumber.core.domain.scripts.daily.Dailies
import com.callbackdev.thatsthenumber.core.domain.scripts.daily.Pools
import com.callbackdev.thatsthenumber.core.domain.scripts.digits
import com.callbackdev.thatsthenumber.core.domain.scripts.game.Game
import com.callbackdev.thatsthenumber.core.domain.scripts.game.Play
import com.callbackdev.thatsthenumber.core.domain.scripts.numeral
import com.callbackdev.thatsthenumber.core.domain.scripts.script.DigitsScript
import com.callbackdev.thatsthenumber.core.domain.scripts.script.FactorsScript
import com.callbackdev.thatsthenumber.core.domain.scripts.script.Neighbours
import com.callbackdev.thatsthenumber.core.domain.scripts.script.NumberScript
import com.callbackdev.thatsthenumber.core.domain.scripts.script.NumeralsScript
import com.callbackdev.thatsthenumber.core.domain.scripts.script.contains
import com.callbackdev.thatsthenumber.core.domain.scripts.script.nearest
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.scripts.Family
import com.callbackdev.thatsthenumber.core.model.scripts.GameSetup
import com.callbackdev.thatsthenumber.core.model.scripts.Refusal
import com.callbackdev.thatsthenumber.core.model.scripts.Script
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Assert.assertThrows
import org.junit.Test

/** The levels of PLANNING.md §4.13, and their edge cases of §4.12. */
class LevelsTest {
    private val advanced = Levels.of(Script.FACTORS, Level.ADVANCED)

    /** A free game of [script] at [level] hiding [hidden], whatever its place in an order. */
    private fun free(script: Script, level: Level, hidden: Long, family: Family? = null): GameSetup {
        val rules = Levels.of(script, level)
        return GameSetup(
            script = script,
            mode = GameMode.FREE,
            date = null,
            dailyNumber = null,
            hidden = hidden,
            tiles = rules.numberScript.spell(hidden).size,
            attempts = rules.attempts,
            family = family,
            level = level,
        )
    }

    @Test
    fun `the keys of Factors at each level`() {
        assertThat(Levels.of(Script.FACTORS, Level.BASE).keys).containsExactly(2, 3, 5, 7, 11).inOrder()
        assertThat(Levels.of(Script.FACTORS, Level.INTERMEDIATE).keys).isEqualTo(FactorsScript.DAILY_KEYS)
        assertThat(advanced.keys)
            .containsExactly(2, 3, 5, 7, 11, 13, 17, 19, 23, 29, 31, 37, 41, 43, 47).inOrder()
        assertThat(Levels.of(Script.FACTORS, Level.BASE).numberScript.keys).containsExactly(2, 3, 5, 7, 11).inOrder()
        assertThat(advanced.numberScript.keys).hasSize(15)
    }

    @Test
    fun `Digits and Numerals keep their keys at every level`() {
        for (level in Level.entries) {
            assertThat(Levels.of(Script.DIGITS, level).numberScript).isSameInstanceAs(DigitsScript)
            assertThat(Levels.of(Script.NUMERALS, level).numberScript).isSameInstanceAs(NumeralsScript)
        }
    }

    @Test
    fun `the tiles and the attempts of every level`() {
        fun line(script: Script, level: Level) = Levels.of(script, level).let { it.tiles to it.attempts }
        assertThat(line(Script.FACTORS, Level.BASE)).isEqualTo(4..4 to 6)
        assertThat(line(Script.FACTORS, Level.INTERMEDIATE)).isEqualTo(5..5 to 6)
        assertThat(line(Script.FACTORS, Level.ADVANCED)).isEqualTo(6..6 to 8)
        assertThat(line(Script.DIGITS, Level.BASE)).isEqualTo(3..3 to 6)
        assertThat(line(Script.DIGITS, Level.INTERMEDIATE)).isEqualTo(4..4 to 6)
        assertThat(line(Script.DIGITS, Level.ADVANCED)).isEqualTo(4..4 to 6)
        assertThat(line(Script.NUMERALS, Level.BASE)).isEqualTo(4..4 to 5)
        assertThat(line(Script.NUMERALS, Level.INTERMEDIATE)).isEqualTo(5..7 to 4)
        assertThat(line(Script.NUMERALS, Level.ADVANCED)).isEqualTo(8..9 to 4)
    }

    @Test
    fun `the daily is the intermediate level, its rules Phase 1's`() {
        for (script in Script.entries) {
            assertThat(Levels.daily(script)).isSameInstanceAs(Levels.of(script, Level.INTERMEDIATE))
            assertThat(NumberScript.daily(script)).isSameInstanceAs(Levels.daily(script).numberScript)
        }
        assertThat(NumberScript.daily(Script.FACTORS)).isSameInstanceAs(FactorsScript.DAILY)
        for (setup in Dailies.on(Dailies.FIRST)) {
            assertThat(NumberScript.of(setup)).isSameInstanceAs(NumberScript.daily(setup.script))
            assertThat(setup.attempts).isEqualTo(Levels.daily(setup.script).attempts)
        }
        // The intermediate level's pools are the daily's, each in a free order of its own.
        val factors = Levels.daily(Script.FACTORS).pools.single().pool
        assertThat(factors.numbers).isEqualTo(Pools.factors.numbers)
        assertThat(factors.order).isNotEqualTo(Pools.factors.order)
        assertThat(Levels.daily(Script.NUMERALS).pools.single().pool.numbers).isEqualTo(Pools.numerals.numbers)
        for ((family, pool) in Levels.daily(Script.DIGITS).pools) {
            assertThat(pool.numbers).isEqualTo(Pools.digits(checkNotNull(family)).numbers)
        }
    }

    @Test
    fun `the families of each level of Digits, in the week's order`() {
        assertThat(Levels.of(Script.DIGITS, Level.BASE).families).containsExactly(
            Family.MULTIPLES_OF_9,
            Family.MULTIPLES_OF_11,
            Family.MULTIPLES_OF_7,
            Family.MULTIPLES_OF_13,
        ).inOrder()
        assertThat(
            Levels.of(Script.DIGITS, Level.INTERMEDIATE).families,
        ).containsExactlyElementsIn(Family.entries).inOrder()
        assertThat(Levels.of(Script.DIGITS, Level.ADVANCED).families)
            .containsExactly(Family.MULTIPLES_OF_7, Family.MULTIPLES_OF_13, Family.PRIMES).inOrder()
        for (level in Level.entries) {
            assertThat(Levels.of(Script.FACTORS, level).families).isEmpty()
            assertThat(Levels.of(Script.NUMERALS, level).families).isEmpty()
        }
    }

    @Test
    fun `every number of every level's pool is found by its own row`() {
        for (script in Script.entries) {
            for (level in Level.entries) {
                val rules = Levels.of(script, level)
                for ((family, pool) in rules.pools) {
                    for (hidden in pool.numbers) {
                        val setup = free(script, level, hidden, family)
                        val name = "$script, $level, $hidden"
                        assertWithMessage(name).that(setup.tiles).isIn(rules.tiles)
                        if (family != null) assertWithMessage(name).that(hidden in family).isTrue()
                        val play = Game.play(Game.start(setup), rules.numberScript.spell(hidden))
                        assertWithMessage(name).that((play as Play.Accepted).state.status).isEqualTo(GameStatus.WON)
                    }
                }
            }
        }
    }

    @Test
    fun `the three-digit families at their ends`() {
        val thirteen = Game.start(free(Script.DIGITS, Level.BASE, 754, Family.MULTIPLES_OF_13))
        // 104 is the first multiple of 13 with three digits: nothing below it.
        assertThat(Game.play(thirteen, digits("100"))).isEqualTo(Play.Refused(Refusal.NotInFamily(null, 104)))
        assertThat(Game.play(thirteen, digits("103"))).isEqualTo(Play.Refused(Refusal.NotInFamily(null, 104)))
        assertThat(Game.play(thirteen, digits("105"))).isEqualTo(Play.Refused(Refusal.NotInFamily(104, 117)))

        val nine = Game.start(free(Script.DIGITS, Level.BASE, 729, Family.MULTIPLES_OF_9))
        assertThat(Game.play(nine, digits("998"))).isEqualTo(Play.Refused(Refusal.NotInFamily(990, 999)))
        assertThat(Game.play(nine, digits("999"))).isInstanceOf(Play.Accepted::class.java)
        // 999 is the last multiple of 9 with three digits: nothing above it, and 104 the first of 13.
        assertThat(Family.MULTIPLES_OF_9.nearest(999, 3)).isEqualTo(Neighbours(990, null))
        assertThat(Family.MULTIPLES_OF_13.nearest(104, 3)).isEqualTo(Neighbours(null, 117))

        val seven = Game.start(free(Script.DIGITS, Level.BASE, 833, Family.MULTIPLES_OF_7))
        assertThat(Game.play(seven, digits("300"))).isEqualTo(Play.Refused(Refusal.NotInFamily(294, 301)))
        assertThat(Game.play(seven, digits("050"))).isEqualTo(Play.Refused(Refusal.LeadingZero))
    }

    @Test
    fun `a numeral of four letters and one of nine`() {
        val four = free(Script.NUMERALS, Level.BASE, 8)
        assertThat(four.tiles).isEqualTo(4)
        assertThat(four.attempts).isEqualTo(5)
        val game = Game.start(four)
        // A numeral of another length is not well written in four places.
        assertThat(Game.play(game, numeral("IIII"))).isEqualTo(Play.Refused(Refusal.NotStandard(numeral("IV"))))
        assertThat((Game.play(game, numeral("VIII")) as Play.Accepted).state.status).isEqualTo(GameStatus.WON)

        val nine = free(Script.NUMERALS, Level.ADVANCED, 3999)
        assertThat(nine.tiles).isEqualTo(9)
        assertThat(nine.attempts).isEqualTo(4)
        val won = Game.play(Game.start(nine), numeral("MMMCMXCIX")) as Play.Accepted
        assertThat(won.state.status).isEqualTo(GameStatus.WON)

        assertThat(Levels.of(Script.NUMERALS, Level.BASE).pools.single().pool.numbers.let { it.first() to it.last() })
            .isEqualTo(8L to 3500L)
        assertThat(
            Levels.of(Script.NUMERALS, Level.ADVANCED).pools.single().pool.numbers.let {
                it.first() to it.last()
            },
        )
            .isEqualTo(88L to 3999L)
    }

    @Test
    fun `47 to the sixth is a Long, and beyond the advanced level's bound`() {
        val script = advanced.numberScript
        val top = List(6) { 47 }
        assertThat(script.value(top)).isEqualTo(10_779_215_329L)
        assertThat(FactorsScript(advanced.keys).value(top)).isEqualTo(10_779_215_329L)
        val setup = free(Script.FACTORS, Level.ADVANCED, 1224)
        assertThat(script.allows(top, setup)).isFalse()
        // Without the bound, the same primes are a row like any other.
        assertThat(FactorsScript(advanced.keys).allows(top, setup)).isTrue()
    }

    @Test
    fun `every hidden number of the advanced level is below 100 000, and so is every row`() {
        assertThat(advanced.rowsBelow).isEqualTo(100_000L)
        assertThat(advanced.pools.single().pool.numbers.last()).isLessThan(100_000L)
        for (level in listOf(Level.BASE, Level.INTERMEDIATE)) {
            assertThat(Levels.of(Script.FACTORS, level).rowsBelow).isNull()
        }
        // The daily's rows are any five primes: 23⁵ is typed whole.
        val daily = Game.start(checkNotNull(Dailies.of(Script.FACTORS, Dailies.FIRST)))
        val typed = (1..5).fold(emptyList<Int>()) { keys, _ ->
            NumberScript.daily(Script.FACTORS).type(keys, 23, daily.setup)
        }
        assertThat(typed).isEqualTo(List(5) { 23 })
        assertThat(Game.play(daily, typed)).isInstanceOf(Play.Accepted::class.java)
    }

    @Test
    fun `the key that would carry a row past 100 000 is quiet, at the first tile`() {
        val setup = free(Script.FACTORS, Level.ADVANCED, 1224)
        val script = advanced.numberScript
        val typed = listOf(47, 47, 47)
        // 2 would be the row's first tile, and 2 · 47³ · 2 · 2 is already 830 584.
        assertThat(script.type(typed, 2, setup)).isEqualTo(typed)
        assertThat(script.type(typed, 47, setup)).isEqualTo(typed)
        // Two 47 leave room: 2 · 2 · 2 · 2 · 47 · 47 is 35 344.
        assertThat(script.type(listOf(47, 47), 2, setup)).isEqualTo(listOf(47, 47, 2))
        assertThat(script.arrange(listOf(47, 47, 2))).containsExactly(2, 47, 47).inOrder()
    }

    @Test
    fun `the key that would carry a row past 100 000 is quiet, at the fifth`() {
        val setup = free(Script.FACTORS, Level.ADVANCED, 1224)
        val script = advanced.numberScript
        val four = listOf(7, 11, 13, 17)
        // 17 017 · 3 · 2 is 102 102: no sixth prime could bring it back below 100 000.
        assertThat(script.type(four, 3, setup)).isEqualTo(four)
        // 17 017 · 2 · 2 is 68 068, and the sixth may still be a 2.
        val five = script.type(four, 2, setup)
        assertThat(five).isEqualTo(four + 2)
        assertThat(script.type(five, 2, setup)).isEqualTo(five + 2)
        assertThat(script.type(five, 3, setup)).isEqualTo(five)
        assertThat(script.value(script.arrange(five + 2))).isEqualTo(68_068L)
    }

    @Test
    fun `a row past the bound could not have been typed, and is not played`() {
        val game = Game.start(free(Script.FACTORS, Level.ADVANCED, 1224))
        assertThrows(IllegalArgumentException::class.java) { Game.play(game, listOf(2, 3, 7, 11, 13, 17)) }
        assertThat(Game.play(game, listOf(2, 2, 7, 11, 13, 17))).isInstanceOf(Play.Accepted::class.java)
        // A key of a higher level is no key of a lower one.
        val base = Game.start(free(Script.FACTORS, Level.BASE, 875))
        assertThrows(IllegalArgumentException::class.java) { Game.play(base, listOf(2, 3, 5, 13)) }
    }

    @Test
    fun `a hidden number that is not a row of its level is no game`() {
        // 13 is not a key of the base level.
        assertThrows(IllegalArgumentException::class.java) {
            Game.start(free(Script.FACTORS, Level.INTERMEDIATE, 13 * 16).copy(level = Level.BASE, tiles = 5))
        }
    }
}
