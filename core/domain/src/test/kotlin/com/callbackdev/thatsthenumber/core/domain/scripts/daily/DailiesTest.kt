package com.callbackdev.thatsthenumber.core.domain.scripts.daily

import com.callbackdev.thatsthenumber.core.domain.scripts.Reference
import com.callbackdev.thatsthenumber.core.domain.scripts.game.Game
import com.callbackdev.thatsthenumber.core.domain.scripts.game.Play
import com.callbackdev.thatsthenumber.core.domain.scripts.script.FactorsScript
import com.callbackdev.thatsthenumber.core.domain.scripts.script.NumberScript
import com.callbackdev.thatsthenumber.core.domain.scripts.script.Roman
import com.callbackdev.thatsthenumber.core.domain.scripts.script.contains
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.scripts.Family
import com.callbackdev.thatsthenumber.core.model.scripts.Script
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Assert.assertThrows
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class DailiesTest {
    private val first = LocalDate.of(2026, 12, 18)

    private fun hidden(script: Script, date: LocalDate): Long = checkNotNull(Dailies.of(script, date)).hidden

    @Test
    fun `the first daily is 18 December 2026, a Friday, and it is number 1`() {
        assertThat(Dailies.FIRST).isEqualTo(first)
        assertThat(first.dayOfWeek).isEqualTo(DayOfWeek.FRIDAY)
        assertThat(Dailies.has(first)).isTrue()
        assertThat(Dailies.day(first)).isEqualTo(0)
        assertThat(Dailies.number(first)).isEqualTo(1)
        assertThat(Dailies.number(first.plusDays(1))).isEqualTo(2)
        assertThat(Dailies.number(first.plusYears(1))).isEqualTo(366)
    }

    @Test
    fun `the day before the first daily has none`() {
        val before = first.minusDays(1)
        assertThat(Dailies.has(before)).isFalse()
        assertThat(Dailies.on(before)).isEmpty()
        for (script in Script.entries) assertThat(Dailies.of(script, before)).isNull()
        assertThrows(IllegalArgumentException::class.java) { Dailies.number(before) }
        assertThat(Dailies.on(LocalDate.of(2000, 1, 1))).isEmpty()
        assertThat(Dailies.on(LocalDate.MIN)).isEmpty()
    }

    @Test
    fun `the three numbers of the reference's twelve dates`() {
        for (line in Reference.DAYS) {
            val (factors, digits, numerals) = Dailies.on(line.date)
            assertWithMessage("${line.date}").that(Dailies.number(line.date)).isEqualTo(line.number)
            assertWithMessage("${line.date}, Factors").that(factors.hidden).isEqualTo(line.factors)
            assertWithMessage("${line.date}, Digits").that(digits.hidden).isEqualTo(line.digits)
            assertWithMessage("${line.date}, Digits").that(digits.family).isEqualTo(line.family)
            assertWithMessage("${line.date}, Numerals").that(numerals.hidden).isEqualTo(line.numerals)
            assertWithMessage("${line.date}, Numerals").that(Roman.text(Game.hidden(numerals))).isEqualTo(line.numeral)
        }
    }

    @Test
    fun `the plan's first three days, as its table writes them`() {
        // PLANNING.md §4.6: 20 230 = 2 · 5 · 7 · 17 · 17, 3969 a square, 717 = DCCXVII; and so on.
        val (factors, digits, numerals) = Dailies.on(first)
        assertThat(Game.hidden(factors)).containsExactly(2, 5, 7, 17, 17).inOrder()
        assertThat(digits.hidden).isEqualTo(3969)
        assertThat(digits.family).isEqualTo(Family.SQUARES)
        assertThat(Roman.text(Game.hidden(numerals))).isEqualTo("DCCXVII")

        val second = Dailies.on(first.plusDays(1))
        assertThat(Game.hidden(second[0])).containsExactly(3, 3, 11, 13, 13).inOrder()
        assertThat(second[1].hidden).isEqualTo(8021)
        assertThat(second[1].family).isEqualTo(Family.MULTIPLES_OF_13)
        assertThat(Roman.text(Game.hidden(second[2]))).isEqualTo("MMMDXIX")

        val third = Dailies.on(first.plusDays(2))
        assertThat(Game.hidden(third[0])).containsExactly(2, 7, 7, 11, 23).inOrder()
        assertThat(third[1].hidden).isEqualTo(2179)
        assertThat(third[1].family).isEqualTo(Family.PRIMES)
        assertThat(Roman.text(Game.hidden(third[2]))).isEqualTo("CLXIX")
    }

    @Test
    fun `a date gives its three games, Factors, Digits and Numerals, each a daily of that date`() {
        val date = LocalDate.of(2027, 3, 9)
        val games = Dailies.on(date)
        assertThat(games.map { it.script }).containsExactly(Script.FACTORS, Script.DIGITS, Script.NUMERALS).inOrder()
        for (game in games) {
            assertThat(game.mode).isEqualTo(GameMode.DAILY)
            assertThat(game.date).isEqualTo(date)
            assertThat(game.dailyNumber).isEqualTo(82)
            assertThat(Dailies.of(game.script, date)).isEqualTo(game)
        }
    }

    @Test
    fun `six attempts in Factors and in Digits, four in Numerals`() {
        val (factors, digits, numerals) = Dailies.on(first)
        assertThat(factors.attempts).isEqualTo(6)
        assertThat(digits.attempts).isEqualTo(6)
        assertThat(numerals.attempts).isEqualTo(4)
    }

    @Test
    fun `the same date gives the same three numbers, every time it is asked`() {
        for (offset in listOf(0L, 1L, 100L, 5000L)) {
            val date = first.plusDays(offset)
            assertThat(Dailies.on(date)).isEqualTo(Dailies.on(date))
            assertThat(Dailies.on(LocalDate.ofEpochDay(date.toEpochDay()))).isEqualTo(Dailies.on(date))
        }
    }

    @Test
    fun `the family of Digits follows the week, the easy ones first and the primes on Sunday`() {
        assertThat(DayOfWeek.entries.map(Dailies::family)).containsExactly(
            Family.MULTIPLES_OF_9,
            Family.MULTIPLES_OF_11,
            Family.MULTIPLES_OF_7,
            Family.TRIANGULAR,
            Family.SQUARES,
            Family.MULTIPLES_OF_13,
            Family.PRIMES,
        ).inOrder()
        // Over four years of dailies, a date's family is its weekday's and its number is in it.
        for (offset in 0L until 1500L) {
            val date = first.plusDays(offset)
            val digits = checkNotNull(Dailies.of(Script.DIGITS, date))
            assertWithMessage("$date").that(digits.family).isEqualTo(Dailies.family(date.dayOfWeek))
            assertWithMessage("$date").that(digits.hidden in checkNotNull(digits.family)).isTrue()
        }
    }

    @Test
    fun `each family of Digits moves on once a week`() {
        for (weekday in 0L until 7L) {
            val date = first.plusDays(weekday)
            val order = Pools.digits(Dailies.family(date.dayOfWeek)).order
            // The first week takes each family's first number, the second its second, and so on.
            for (week in 0L until 60L) {
                assertWithMessage("$date, week $week")
                    .that(hidden(Script.DIGITS, date.plusWeeks(week))).isEqualTo(order[(week % order.size).toInt()])
            }
        }
    }

    @Test
    fun `the squares, the smallest family, begin again after 68 weeks`() {
        val friday = first
        assertThat(hidden(Script.DIGITS, friday.plusWeeks(67))).isEqualTo(Pools.digits(Family.SQUARES).order.last())
        assertThat(hidden(Script.DIGITS, friday.plusWeeks(68))).isEqualTo(hidden(Script.DIGITS, friday))
        assertThat(hidden(Script.DIGITS, friday.plusWeeks(69))).isEqualTo(hidden(Script.DIGITS, friday.plusWeeks(1)))
    }

    @Test
    fun `Factors' last day and the first of its second round - day 803 is day 0's number`() {
        val order = Pools.factors.order
        assertThat(hidden(Script.FACTORS, first.plusDays(802))).isEqualTo(order.last())
        assertThat(hidden(Script.FACTORS, first.plusDays(803))).isEqualTo(hidden(Script.FACTORS, first))
        assertThat(hidden(Script.FACTORS, first.plusDays(804))).isEqualTo(hidden(Script.FACTORS, first.plusDays(1)))
        // The number goes on counting: the round begins again, the days do not.
        assertThat(Dailies.number(first.plusDays(803))).isEqualTo(804)
    }

    @Test
    fun `Numerals' last day and the first of its second round - day 1653 is day 0's number`() {
        val order = Pools.numerals.order
        assertThat(hidden(Script.NUMERALS, first.plusDays(1652))).isEqualTo(order.last())
        assertThat(hidden(Script.NUMERALS, first.plusDays(1653))).isEqualTo(hidden(Script.NUMERALS, first))
        assertThat(hidden(Script.NUMERALS, first.plusDays(1654))).isEqualTo(hidden(Script.NUMERALS, first.plusDays(1)))
    }

    @Test
    fun `a round of Factors gives every number of its pool once, and so does a round of Numerals`() {
        val factors = (0L until 803L).map { hidden(Script.FACTORS, first.plusDays(it)) }
        assertThat(factors).containsExactlyElementsIn(Pools.factors.numbers)
        assertThat(factors).isEqualTo(Pools.factors.order)
        val numerals = (0L until 1653L).map { hidden(Script.NUMERALS, first.plusDays(it)) }
        assertThat(numerals).containsExactlyElementsIn(Pools.numerals.numbers)
        assertThat(numerals).isEqualTo(Pools.numerals.order)
    }

    @Test
    fun `Factors hides five primes and a number below 100 000, on every day of its round`() {
        for (offset in 0L until 803L) {
            val game = checkNotNull(Dailies.of(Script.FACTORS, first.plusDays(offset)))
            assertThat(game.tiles).isEqualTo(5)
            assertThat(game.hidden).isLessThan(100_000)
            assertThat(FactorsScript.DAILY.spell(game.hidden)).hasSize(5)
            assertThat(game.family).isNull()
        }
    }

    @Test
    fun `Digits hides four digits, and Numerals a numeral of five, six or seven letters that is its row's length`() {
        for (offset in 0L until 1653L) {
            val date = first.plusDays(offset)
            val digits = checkNotNull(Dailies.of(Script.DIGITS, date))
            assertThat(digits.tiles).isEqualTo(4)
            assertThat(digits.hidden).isAtLeast(1000)
            assertThat(digits.hidden).isAtMost(9999)
            val numerals = checkNotNull(Dailies.of(Script.NUMERALS, date))
            assertThat(numerals.tiles).isIn(5..7)
            assertThat(numerals.tiles).isEqualTo(Roman.write(numerals.hidden).size)
            assertThat(numerals.family).isNull()
        }
    }

    @Test
    fun `every game of the first five years starts, and is found by its own row`() {
        for (offset in 0L until 1830L) {
            for (game in Dailies.on(first.plusDays(offset))) {
                val play = Game.play(Game.start(game), NumberScript.of(game).spell(game.hidden))
                assertWithMessage("$game").that((play as? Play.Accepted)?.state?.status).isEqualTo(GameStatus.WON)
            }
        }
    }

    @Test
    fun `a date far away still has its three numbers`() {
        val far = LocalDate.of(9999, 12, 31)
        assertThat(Dailies.on(far)).hasSize(3)
        assertThat(Dailies.number(far)).isEqualTo(2_912_092)
        // Beyond what a daily's number can count, a date is an error and not a wrong number.
        assertThrows(ArithmeticException::class.java) { Dailies.number(LocalDate.MAX) }
    }
}
