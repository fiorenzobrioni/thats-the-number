package com.callbackdev.thatsthenumber.core.domain.daily

import com.callbackdev.thatsthenumber.core.domain.riddle.RiddleGenerator
import com.callbackdev.thatsthenumber.core.domain.riddle.RiddleLevel
import com.callbackdev.thatsthenumber.core.domain.target.TargetGenerator
import com.callbackdev.thatsthenumber.core.domain.target.TargetLevel
import com.callbackdev.thatsthenumber.core.domain.target.TargetPool
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameSetup
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Puzzle
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * The puzzle of a kind at a level, for a day or a free game (PLANNING.md §4.5, §4.6, §6): Target's
 * base level from its frozen pool's order, everything else from its generator with its seed.
 */
object Puzzles {
    /** The puzzle of [kind] at [level] in [mode] whose day (a daily) or count (a free game) is [index]. */
    fun of(kind: GameKind, level: Level, mode: GameMode, index: Long): Puzzle {
        val seed = Seeds.puzzle(kind, mode, level, index)
        return when (kind) {
            GameKind.TARGET ->
                if (level == Level.BASE) {
                    TargetPool.at(mode, index)
                } else {
                    TargetGenerator.make(TargetLevel.of(level), seed).puzzle
                }

            GameKind.RIDDLE -> RiddleGenerator.make(RiddleLevel.of(level), seed).puzzle
        }
    }
}

/**
 * The daily (VISION §8, PLANNING.md §4.5): six puzzles a day, each game at each level, the same for
 * everyone, from the date alone. No server, no file.
 *
 * Everything here is a pure function of a local date. Which date is today is the calendar's to say
 * ([DailyCalendar]); a game keeps the date it was begun for.
 */
object Dailies {
    /** The first daily (Open 36, the first plan's, kept): #1. No date before it can be played. */
    val FIRST: LocalDate = LocalDate.of(2026, 12, 18)

    /** Whether [date] has a daily: the first daily's date and every one after it. */
    fun has(date: LocalDate): Boolean = !date.isBefore(FIRST)

    /** How many days [date] is after the first daily: 0 on its date, negative before it. */
    fun day(date: LocalDate): Long = ChronoUnit.DAYS.between(FIRST, date)

    /**
     * The number the daily of [date] is shown with, #n: 1 on the first daily's date.
     *
     * @throws IllegalArgumentException for a date before the first daily, which has none.
     */
    fun number(date: LocalDate): Int {
        require(has(date)) { "$date is before the first daily" }
        return Math.toIntExact(day(date) + 1)
    }

    /** The daily of [kind] at [level] on [date], or null before the first daily. */
    fun of(kind: GameKind, level: Level, date: LocalDate): GameSetup? {
        if (!has(date)) return null
        return GameSetup(
            kind = kind,
            mode = GameMode.DAILY,
            level = level,
            date = date,
            dailyNumber = number(date),
            puzzle = Puzzles.of(kind, level, GameMode.DAILY, day(date)),
        )
    }

    /** The six dailies of [date], Target's three levels then the Riddle's; none before the first daily. */
    fun on(date: LocalDate): List<GameSetup> =
        GameKind.entries.flatMap { kind -> Level.entries.mapNotNull { level -> of(kind, level, date) } }
}
