package com.callbackdev.thatsthenumber.feature.progress

import com.callbackdev.thatsthenumber.core.domain.daily.Streaks
import com.callbackdev.thatsthenumber.core.domain.progress.Milestones
import com.callbackdev.thatsthenumber.core.domain.progress.counted
import com.callbackdev.thatsthenumber.core.domain.progress.of
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameRecord
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Milestone
import com.callbackdev.thatsthenumber.core.model.Nearness
import com.callbackdev.thatsthenumber.core.model.Statistics
import com.callbackdev.thatsthenumber.core.model.StatisticsRow
import com.callbackdev.thatsthenumber.core.model.UserSettings
import java.time.LocalDate

/** A game's streaks (PLANNING.md §4.8): the one running, and the longest there has been. */
data class StreakUi(val kind: GameKind, val current: Int, val longest: Int)

/**
 * A row of the distribution (PLANNING.md §7.17): won in so many moves, or not found, with its count
 * of games; [latest] when the latest counted game of the game and level shown is in it, lit.
 */
data class DistributionRowUi(val row: StatisticsRow, val count: Int, val latest: Boolean) {
    /** The moves the row counts, none for the games not found. */
    val moves: Int? get() = (row as? StatisticsRow.In)?.moves
}

/**
 * A milestone on the page (PLANNING.md §4.8, §7.17): the day it was reached, or how near it is.
 * Only one unlocked is reached: a milestone is unlocked as the game that reaches it ends, and never
 * taken back.
 */
data class MilestoneUi(val milestone: Milestone, val reachedOn: LocalDate?, val nearness: Nearness) {
    val reached: Boolean get() = reachedOn != null
}

/**
 * The progress page, from the counted games, the milestones unlocked and what the page holds
 * (PLANNING.md §4.8, §7.17): drawn from this one state, so a test draws any moment of it without a
 * database. Every figure is computed every time from the games, never kept.
 *
 * @property today the phone's date: a milestone reached this year is said without its year.
 * @property streaks each game's streaks, Target then the Riddle.
 * @property kind the game whose statistics are shown.
 * @property level the level they are shown at.
 * @property nothingPlayed no counted game at all: the statistics say how they gather instead.
 * @property milestones every milestone, in their order.
 */
data class ProgressUiState(
    val today: LocalDate,
    val streaks: List<StreakUi>,
    val kind: GameKind,
    val level: Level,
    val statistics: Statistics,
    val nothingPlayed: Boolean,
    val milestones: List<MilestoneUi>,
) {
    /** The distribution's rows, from the level's fewest moves to its most, then the games not found. */
    val rows: List<DistributionRowUi>
        get() = statistics.distribution.map { (row, count) -> DistributionRowUi(row, count, row == statistics.latest) }

    /** The longest row's count, which every bar is drawn against; 0 with nothing played at the level. */
    val longest: Int get() = statistics.distribution.maxOf { it.second }

    /** Nothing played at this game and level: its rows empty, and the sentence that says so. */
    val levelEmpty: Boolean get() = statistics.played == 0

    /** The share of the numbers found at this game and level, from 0 to 1; none with nothing played. */
    val share: Double? get() = statistics.played.takeIf { it > 0 }?.let { statistics.won.toDouble() / it }

    /** Whether the level has games of both kinds, a day's and free: only then does the page count them apart. */
    val bothModes: Boolean get() = statistics.dailies > 0 && statistics.free > 0

    /** How many milestones are reached. */
    val reached: Int get() = milestones.count { it.reached }

    companion object {
        /**
         * The page on [today].
         *
         * @param games every counted game (over, and not a practice), dailies and free games.
         * @param milestones the milestones unlocked, each with the day it was.
         * @param kind the game chosen on the page; Target until one is.
         * @param level the level chosen on the page; until one is, the player's level of the game
         *   shown (Open 37's, the one the settings keep). Once chosen it stays as the game changes,
         *   so a level is seen in both games.
         */
        fun of(
            games: Collection<GameRecord>,
            milestones: Map<Milestone, LocalDate>,
            settings: UserSettings,
            today: LocalDate,
            kind: GameKind? = null,
            level: Level? = null,
        ): ProgressUiState {
            val shown = kind ?: GameKind.TARGET
            val at = level ?: settings.level(shown)
            val days = games.filter { it.mode == GameMode.DAILY }.map { it.counted() }
            val near = Milestones.nearness(games, emptyList())
            return ProgressUiState(
                today = today,
                streaks = GameKind.entries.map {
                    StreakUi(it, Streaks.current(it, days, today), Streaks.longest(it, days))
                },
                kind = shown,
                level = at,
                statistics = Statistics.of(games, shown, at),
                nothingPlayed = games.isEmpty(),
                // Slide's six join the page with Slide's statistics (PLANNING.md §7.17).
                milestones = Milestone.entries.filter { it !in Milestones.SLIDE }
                    .map { MilestoneUi(it, milestones[it], near.getValue(it)) },
            )
        }
    }
}
