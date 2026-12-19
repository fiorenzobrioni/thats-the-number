package com.callbackdev.thatsthenumber.feature.home

import com.callbackdev.thatsthenumber.core.domain.scripts.daily.DayPlace
import com.callbackdev.thatsthenumber.core.domain.scripts.daily.DayResult
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.UserSettings
import com.callbackdev.thatsthenumber.core.model.scripts.Script
import com.callbackdev.thatsthenumber.feature.home.Scenes.FIRST
import com.callbackdev.thatsthenumber.feature.home.Scenes.TODAY
import com.callbackdev.thatsthenumber.feature.home.Scenes.found
import com.callbackdev.thatsthenumber.feature.home.Scenes.missed
import com.callbackdev.thatsthenumber.feature.home.Scenes.opened
import com.callbackdev.thatsthenumber.feature.home.Scenes.state
import com.callbackdev.thatsthenumber.feature.home.Scenes.underWay
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

/** The start page's state, from what is kept (PLANNING.md §7.12, §7.13): no database, no page. */
class HomeUiStateTest {
    private fun HomeUiState.row(script: Script) = checkNotNull(today).rows.single { it.script == script }

    @Test
    fun `today's rows are the day's numbers, as they stand`() {
        val page = state()
        val today = checkNotNull(page.today)
        assertThat(today.number).isEqualTo(33)
        assertThat(today.rows.map { it.result })
            .containsExactly(DayResult.FOUND, DayResult.UNDER_WAY, DayResult.NOT_PLAYED).inOrder()
        assertThat(page.row(Script.FACTORS).used).isEqualTo(3)
        assertThat(page.row(Script.DIGITS).used).isEqualTo(2)
        assertThat(today.rows.all { it.today }).isTrue()
        // The tiles of each number: five primes, four digits, a numeral of its own length.
        assertThat(page.row(Script.FACTORS).setup.tiles).isEqualTo(5)
        assertThat(page.row(Script.DIGITS).setup.tiles).isEqualTo(4)
        assertThat(page.row(Script.NUMERALS).setup.tiles).isIn(5..7)
    }

    @Test
    fun `the card's button takes up the first under way, else plays the first to play`() {
        assertThat(state().today?.next?.script).isEqualTo(Script.DIGITS)
        val none = state(counted = emptyList())
        assertThat(none.today?.next?.script).isEqualTo(Script.FACTORS)
        assertThat(none.today?.next?.action).isEqualTo(DayAction.PLAY)
        // Numerals under way after Digits to play: the one under way comes first.
        val numerals = state(counted = listOf(underWay(Script.NUMERALS, TODAY, 1)))
        assertThat(numerals.today?.next?.script).isEqualTo(Script.NUMERALS)
        // Opened, not tried: still to play.
        val openedOnly = state(counted = listOf(opened(Script.FACTORS, TODAY)))
        assertThat(openedOnly.row(Script.FACTORS).result).isEqualTo(DayResult.NOT_PLAYED)
        // The three over: nothing left to do today.
        val over = state(
            counted = listOf(
                found(Script.FACTORS, TODAY, 2),
                missed(Script.DIGITS, TODAY),
                found(Script.NUMERALS, TODAY, 4),
            ),
        )
        assertThat(over.today?.next).isNull()
    }

    @Test
    fun `Hard is said on today's card while a number of today is not yet begun`() {
        val hard = UserSettings(hard = true)
        assertThat(state(settings = hard).today?.hard).isTrue()
        assertThat(state(counted = listOf(opened(Script.FACTORS, TODAY)), settings = hard).today?.hard).isTrue()
        val begun =
            listOf(
                found(Script.FACTORS, TODAY, 2),
                underWay(Script.DIGITS, TODAY, 1),
                missed(Script.NUMERALS, TODAY, 4),
            )
        assertThat(state(counted = begun, settings = hard).today?.hard).isFalse()
        assertThat(state(counted = begun, settings = hard).free.hard).isTrue()
        assertThat(state().today?.hard).isFalse()
    }

    @Test
    fun `the streaks run to today or yesterday, and the foot says to keep them going`() {
        val page = state()
        // Factors: the 12th to today; Digits: the 15th to yesterday, today under way; Numerals: none.
        assertThat(page.streaks).containsExactly(8, 4, 0).inOrder()
        assertThat(page.streakRunning).isTrue()
        assertThat(page.keepGoing).isTrue()
        val none = state(counted = emptyList())
        assertThat(none.streakRunning).isFalse()
        assertThat(none.keepGoing).isFalse()
        // Every running streak's number of today found: nothing more to keep going today.
        val kept =
            state(counted = listOf(found(Script.FACTORS, TODAY.minusDays(1), 2), found(Script.FACTORS, TODAY, 3)))
        assertThat(kept.streaks).containsExactly(2, 0, 0).inOrder()
        assertThat(kept.keepGoing).isFalse()
    }

    @Test
    fun `a month with every result`() {
        val month = state().month
        assertThat(month.month).isEqualTo(YearMonth.of(2027, 1))
        assertThat(month.next).isNull()
        assertThat(month.previous).isEqualTo(YearMonth.of(2026, 12))
        val days = month.days.associateBy { it.date.dayOfMonth }
        assertThat(days.getValue(5).scripts.map { it.result })
            .containsExactly(DayResult.FOUND, DayResult.MISSED, DayResult.MISSED).inOrder()
        assertThat(days.getValue(7).caughtUp).isTrue()
        assertThat(days.getValue(9).scripts.last().result).isEqualTo(DayResult.UNDER_WAY)
        assertThat(days.getValue(10).scripts.map { it.result }.distinct()).containsExactly(DayResult.NOT_PLAYED)
        assertThat(days.getValue(19).place).isEqualTo(DayPlace.TODAY)
        assertThat(days.getValue(20).place).isEqualTo(DayPlace.AHEAD)
        assertThat(month.caughtUp).isEqualTo(2)
        // December: the days before the first daily take no touch.
        val december = state(month = YearMonth.of(2026, 12)).month
        assertThat(december.days.first { it.playable }.date).isEqualTo(FIRST)
    }

    @Test
    fun `a day opened is a playable day of the month shown`() {
        val day = LocalDate.of(2027, 1, 7)
        val opened = checkNotNull(state(opened = day).opened)
        assertThat(opened.number).isEqualTo(21)
        assertThat(opened.rows.map { it.result })
            .containsExactly(DayResult.FOUND, DayResult.MISSED, DayResult.NOT_PLAYED).inOrder()
        assertThat(opened.rows.map { it.caughtUp }).containsExactly(true, true, false).inOrder()
        assertThat(opened.rows.map { it.action })
            .containsExactly(DayAction.SEE, DayAction.SEE, DayAction.PLAY).inOrder()
        assertThat(opened.rows.none { it.today }).isTrue()
        // Today opened is today's rows.
        assertThat(state(opened = TODAY).opened?.rows?.all { it.today }).isTrue()
        // Ahead, before the first, or in another month: nothing opens.
        assertThat(state(opened = TODAY.plusDays(1)).opened).isNull()
        assertThat(state(month = YearMonth.of(2026, 12), opened = FIRST.minusDays(1)).opened).isNull()
        assertThat(state(month = YearMonth.of(2026, 12), opened = day).opened).isNull()
    }

    @Test
    fun `a date before the first daily has no card`() {
        val page = state(date = FIRST.minusDays(3), counted = emptyList())
        assertThat(page.today).isNull()
        assertThat(page.streaks).containsExactly(0, 0, 0)
        assertThat(page.month.month).isEqualTo(YearMonth.of(2026, 12))
    }

    @Test
    fun `free play shows its game under way with a row, and that script first`() {
        val underWay = Scenes.free(
            Script.NUMERALS,
            Level.BASE,
            listOf(0, 1, 2, 3).map {
                "IVXL"[it]
            }.map { "IVXLCDM".indexOf(it) },
        )
        val tried = state(free = mapOf(Script.NUMERALS to underWay))
        assertThat(tried.free.underWay).containsExactly(Script.NUMERALS, FreeUnderWayUi(Level.BASE, 1, 5))
        assertThat(tried.free.first).isEqualTo(Script.NUMERALS)
        // Begun and never tried: not under way, and the latest script is shown first.
        val untried =
            state(
                free = mapOf(Script.FACTORS to Scenes.free(Script.FACTORS, Level.ADVANCED)),
                latestFree = Script.DIGITS,
            )
        assertThat(untried.free.underWay).isEmpty()
        assertThat(untried.free.first).isEqualTo(Script.DIGITS)
        assertThat(state().free.first).isEqualTo(Script.FACTORS)
        // The levels are the settings'.
        val levels = UserSettings(levels = mapOf(Script.DIGITS to Level.ADVANCED))
        assertThat(state(settings = levels).free.level(Script.DIGITS)).isEqualTo(Level.ADVANCED)
        assertThat(state(settings = levels).free.level(Script.FACTORS)).isEqualTo(Level.INTERMEDIATE)
    }
}
