package com.callbackdev.thatsthenumber.core.domain.card

import com.callbackdev.thatsthenumber.core.domain.daily.CountedGame
import com.callbackdev.thatsthenumber.core.domain.daily.Dailies
import com.callbackdev.thatsthenumber.core.domain.daily.DayGame
import com.callbackdev.thatsthenumber.core.domain.daily.DayResult
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameKind.RIDDLE
import com.callbackdev.thatsthenumber.core.model.GameKind.TARGET
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.RiddlePuzzle
import com.callbackdev.thatsthenumber.core.model.RiddleState
import com.callbackdev.thatsthenumber.core.model.TargetState
import com.callbackdev.thatsthenumber.core.model.UserSettings
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.time.LocalDate

/** The home-screen card's day (PLANNING.md §4.18, §4.12): the start page's rows, read by one rule. */
class TodayCardsTest {
    private val today = LocalDate.of(2026, 12, 20) // #3
    private val settings = UserSettings()

    private fun target(level: Level, date: LocalDate, status: GameStatus, helps: Int = 0) = TargetState(
        setup = requireNotNull(Dailies.of(TARGET, level, date)),
        status = status,
        helps = helps,
    )

    private fun riddleUnderWay(level: Level, date: LocalDate): RiddleState {
        val setup = requireNotNull(Dailies.of(RIDDLE, level, date))
        val number = (setup.puzzle as RiddlePuzzle).number
        return RiddleState(setup, attempts = listOf(if (number == 50) 51 else 50))
    }

    private fun counted(
        kind: GameKind,
        level: Level,
        date: LocalDate,
        status: GameStatus,
        startedOn: LocalDate = date,
    ) = CountedGame(kind, level, date, startedOn, status, moves = 2)

    @Test
    fun `before the first daily there is no card's day`() {
        assertThat(TodayCards.of(Dailies.FIRST.minusDays(1), settings, emptyList(), emptyList())).isNull()
    }

    @Test
    fun `nothing played - both to play, no streak, the day's number`() {
        val card = requireNotNull(TodayCards.of(today, settings, emptyList(), emptyList()))
        assertThat(card.number).isEqualTo(3)
        assertThat(card.rows.map { it.kind }).containsExactly(TARGET, RIDDLE).inOrder()
        assertThat(card.rows.map { it.result }).containsExactly(DayResult.NOT_PLAYED, DayResult.NOT_PLAYED)
        assertThat(card.rows.map { it.level }).containsExactly(Level.INTERMEDIATE, Level.INTERMEDIATE)
        assertThat(card.streak(TARGET)).isEqualTo(0)
        assertThat(card.streak(RIDDLE)).isEqualTo(0)
    }

    @Test
    fun `under way at the player's level, won at another - the row says under way, the streak counts the day`() {
        val todays = listOf(
            DayGame(riddleUnderWay(Level.INTERMEDIATE, today), today),
            DayGame(target(Level.BASE, today, GameStatus.WON), today),
            DayGame(target(Level.INTERMEDIATE, today, GameStatus.WON, helps = 1), today),
        )
        val counted = listOf(
            counted(RIDDLE, Level.INTERMEDIATE, today, GameStatus.PLAYING),
            counted(RIDDLE, Level.BASE, today, GameStatus.WON),
            counted(TARGET, Level.INTERMEDIATE, today, GameStatus.WON),
        )
        val card = requireNotNull(TodayCards.of(today, settings, todays, counted))
        val (target, riddle) = card.rows
        assertThat(target.result).isEqualTo(DayResult.WON)
        assertThat(target.helped).isTrue()
        assertThat(riddle.result).isEqualTo(DayResult.UNDER_WAY)
        assertThat(riddle.moves).isEqualTo(1)
        assertThat(riddle.attempts).isEqualTo(5)
        assertThat(card.streak(RIDDLE)).isEqualTo(1)
        assertThat(card.streak(TARGET)).isEqualTo(1)
    }

    @Test
    fun `the player's level changed - the row reads the new level's game`() {
        val todays = listOf(DayGame(target(Level.ADVANCED, today, GameStatus.LOST), today))
        val intermediate = requireNotNull(TodayCards.of(today, settings, todays, emptyList()))
        assertThat(intermediate.rows.first().result).isEqualTo(DayResult.NOT_PLAYED)
        val advanced = settings.copy(levels = mapOf(TARGET to Level.ADVANCED, RIDDLE to Level.BASE))
        val card = requireNotNull(TodayCards.of(today, advanced, todays, emptyList()))
        assertThat(card.rows.first().level).isEqualTo(Level.ADVANCED)
        assertThat(card.rows.first().result).isEqualTo(DayResult.LOST)
        assertThat(card.rows.last().level).isEqualTo(Level.BASE)
    }

    @Test
    fun `midnight with a game under way - the new day to play, the game on its own date`() {
        val yesterday = today.minusDays(1)
        val todays = listOf(DayGame(riddleUnderWay(Level.INTERMEDIATE, yesterday), yesterday))
        val counted = listOf(counted(TARGET, Level.INTERMEDIATE, yesterday, GameStatus.WON))
        val card = requireNotNull(TodayCards.of(today, settings, todays, counted))
        assertThat(card.number).isEqualTo(3)
        assertThat(card.rows.map { it.result }).containsExactly(DayResult.NOT_PLAYED, DayResult.NOT_PLAYED)
        assertThat(card.streak(TARGET)).isEqualTo(1) // yesterday's run stands while today is to play
    }

    @Test
    fun `a day caught up from the calendar changes no row of today, and no streak`() {
        val yesterday = today.minusDays(1)
        val todays = listOf(DayGame(target(Level.INTERMEDIATE, yesterday, GameStatus.WON), today))
        val counted = listOf(counted(TARGET, Level.INTERMEDIATE, yesterday, GameStatus.WON, startedOn = today))
        val card = requireNotNull(TodayCards.of(today, settings, todays, counted))
        assertThat(card.rows.first().result).isEqualTo(DayResult.NOT_PLAYED)
        assertThat(card.streak(TARGET)).isEqualTo(0)
    }
}
