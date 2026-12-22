package com.callbackdev.thatsthenumber.core.domain.slide

import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Push
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.SlideState
import com.callbackdev.thatsthenumber.core.model.SlideStatus
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.time.LocalDate

/** How Slide's day stands (PLANNING.md §7.11, §7.24): the start page's card and Slide's page read the same rule. */
class SlideDayTest {
    private val date = LocalDate.of(2027, 1, 14)

    private fun start(mode: SlideMode, level: Level) = Slide.start(SlideGames.daily(mode, level, date))

    private fun SlideState.pushed(): SlideState =
        Push.entries.firstNotNullOf { (Slide.push(this, it) as? SlidePlay.Moved)?.state }

    private fun SlideState.solved(): SlideState =
        checkNotNull(setup.way).fold(this) { state, push -> (Slide.push(state, push) as SlidePlay.Moved).state }

    @Test
    fun `a game waits until its first push, and at its end is won or lost`() {
        val problem = start(SlideMode.PROBLEM, Level.BASE)
        assertThat(SlideStanding.of(null)).isEqualTo(SlideStanding.WAITING)
        assertThat(SlideStanding.of(problem)).isEqualTo(SlideStanding.WAITING)
        assertThat(SlideStanding.of(problem.pushed())).isEqualTo(SlideStanding.UNDER_WAY)
        assertThat(SlideStanding.of(problem.solved())).isEqualTo(SlideStanding.WON)
        assertThat(SlideStanding.of(Slide.seeTheWay(problem))).isEqualTo(SlideStanding.LOST)
        // Make the 256 played toward every corner in turn blocks sooner or later.
        var make = Slide.start(SlideGames.day(date))
        while (!make.status.finished) make = make.pushed()
        assertThat(SlideStanding.of(make))
            .isEqualTo(if (make.status == SlideStatus.WON) SlideStanding.WON else SlideStanding.LOST)
    }

    @Test
    fun `the day finds each of its games, and counts the puzzles over, the way seen too`() {
        val none = SlideDay(emptyList())
        assertThat(none.make).isNull()
        assertThat(none.over).isEqualTo(0)
        assertThat(SlideDay.PUZZLES).isEqualTo(7)
        val make = Slide.start(SlideGames.day(date)).pushed()
        val won = start(SlideMode.PROBLEM, Level.BASE).solved()
        val underWay = start(SlideMode.PROBLEM, Level.ADVANCED).pushed()
        val seen = Slide.seeTheWay(start(SlideMode.QUOTIENTS, Level.INTERMEDIATE))
        val day = SlideDay(listOf(make, won, underWay, seen))
        assertThat(day.make).isEqualTo(make)
        assertThat(day.puzzle(SlideMode.PROBLEM, Level.BASE)).isEqualTo(won)
        assertThat(day.puzzle(SlideMode.PROBLEM, Level.INTERMEDIATE)).isNull()
        assertThat(day.puzzle(SlideMode.QUOTIENTS, Level.INTERMEDIATE)).isEqualTo(seen)
        // Make the 256 and a Problem still under way are not over.
        assertThat(day.over).isEqualTo(2)
    }

    @Test
    fun `the nearest level to play is above first, then below, among those the day opens`() {
        val won = { level: Level -> start(SlideMode.PROBLEM, level).solved() }
        fun next(played: Level, vararg over: Level, open: List<Level> = Level.entries) =
            SlideDay(over.map(won)).nearestToPlay(SlideMode.PROBLEM, played, open)
        assertThat(next(Level.BASE, Level.BASE)).isEqualTo(Level.INTERMEDIATE)
        assertThat(next(Level.BASE, Level.BASE, Level.INTERMEDIATE)).isEqualTo(Level.ADVANCED)
        assertThat(next(Level.ADVANCED, Level.ADVANCED)).isEqualTo(Level.INTERMEDIATE)
        assertThat(next(Level.INTERMEDIATE, Level.INTERMEDIATE, Level.ADVANCED)).isEqualTo(Level.BASE)
        assertThat(next(Level.BASE, *Level.entries.toTypedArray())).isNull()
        assertThat(next(Level.BASE, Level.BASE, open = listOf(Level.BASE))).isNull()
        // The other mode's games are not this one's.
        assertThat(SlideDay(listOf(won(Level.ADVANCED))).nearestToPlay(SlideMode.QUOTIENTS, Level.BASE))
            .isEqualTo(Level.INTERMEDIATE)
    }
}
