package com.callbackdev.thatsthenumber.feature.progress

import com.callbackdev.thatsthenumber.core.domain.daily.Streaks
import com.callbackdev.thatsthenumber.core.domain.lattice.of
import com.callbackdev.thatsthenumber.core.domain.progress.Milestones
import com.callbackdev.thatsthenumber.core.domain.progress.counted
import com.callbackdev.thatsthenumber.core.domain.progress.of
import com.callbackdev.thatsthenumber.core.domain.slide.of
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameRecord
import com.callbackdev.thatsthenumber.core.model.LatticeRecord
import com.callbackdev.thatsthenumber.core.model.LatticeRecords
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Milestone
import com.callbackdev.thatsthenumber.core.model.Nearness
import com.callbackdev.thatsthenumber.core.model.PuzzleRecords
import com.callbackdev.thatsthenumber.core.model.PuzzleRow
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.SlideRecord
import com.callbackdev.thatsthenumber.core.model.SlideRecords
import com.callbackdev.thatsthenumber.core.model.Statistics
import com.callbackdev.thatsthenumber.core.model.StatisticsRow
import com.callbackdev.thatsthenumber.core.model.UserSettings
import java.time.LocalDate

/** A game's streaks (PLANNING.md §4.8): the one running, and the longest there has been. */
data class StreakUi(val kind: GameKind, val current: Int, val longest: Int)

/** The games whose statistics the page shows (PLANNING.md §7.17; Open 71, 96): the day's two, Slide and the Lattice. */
enum class ProgressGame(val kind: GameKind?) {
    TARGET(GameKind.TARGET),
    RIDDLE(GameKind.RIDDLE),
    SLIDE(null),
    LATTICE(null),
}

/** The statistics shown: one of the daily's games at a level, a mode of Slide's, or the Lattice. */
sealed interface StatisticsUi {
    /** The level they are shown at; none for Slide's classic and Make the 256, and for the Lattice. */
    val level: Level?

    /** Nothing played there: the rows stand empty, and a sentence says so. */
    val empty: Boolean
}

/**
 * A row of the distribution (PLANNING.md §7.17): won in so many moves, or not found, with its count
 * of games; [latest] when the latest counted game of the game and level shown is in it, lit.
 */
data class DistributionRowUi(val row: StatisticsRow, val count: Int, val latest: Boolean) {
    /** The moves the row counts, none for the games not found. */
    val moves: Int? get() = (row as? StatisticsRow.In)?.moves
}

/** Target's or the Riddle's statistics at a level (PLANNING.md §4.8, §7.17). */
data class DailyStatisticsUi(val statistics: Statistics) : StatisticsUi {
    val kind: GameKind get() = statistics.kind

    override val level: Level get() = statistics.level

    /** The distribution's rows, from the level's fewest moves to its most, then the games not found. */
    val rows: List<DistributionRowUi>
        get() = statistics.distribution.map { (row, count) -> DistributionRowUi(row, count, row == statistics.latest) }

    /** The longest row's count, which every bar is drawn against; 0 with nothing played there. */
    val longest: Int get() = statistics.distribution.maxOf { it.second }

    override val empty: Boolean get() = statistics.played == 0

    /** The share of the numbers found at this game and level, from 0 to 1; none with nothing played. */
    val share: Double? get() = statistics.played.takeIf { it > 0 }?.let { statistics.won.toDouble() / it }

    /** Whether the level has games of both kinds, a day's and free: only then does the page count them apart. */
    val bothModes: Boolean get() = statistics.dailies > 0 && statistics.free > 0
}

/** What a row of Slide's counts (PLANNING.md §7.17), each named in words. */
sealed interface SlideRow {
    /** The classics whose highest tile is [tile]; the first row takes every tile below it, the last every one past it. */
    data class Reached(val tile: Int) : SlideRow

    /** The days a 256 was made, or missed. */
    data class Day(val made: Boolean) : SlideRow

    /** The Problems or the boards by their moves over the fewest, or their way seen. */
    data class Puzzle(val row: PuzzleRow) : SlideRow
}

data class SlideRowUi(val row: SlideRow, val count: Int, val latest: Boolean)

/**
 * A mode of Slide's, at [level] when it is played at one (PLANNING.md §4.10, §7.17; Open 71), from
 * [records].
 */
data class SlideStatisticsUi(val mode: SlideMode, override val level: Level?, val records: SlideRecords) :
    StatisticsUi {
    init {
        require((level != null) == mode.leveled) { "$mode and its level" }
    }

    /** The Problems' or the boards' records at the level shown; none for the classic and Make the 256. */
    val puzzles: PuzzleRecords?
        get() = when (mode) {
            SlideMode.PROBLEM -> records.problems[level]
            SlideMode.QUOTIENTS -> records.quotients[level]
            SlideMode.CLASSIC, SlideMode.DAY -> null
        }

    val rows: List<SlideRowUi>
        get() = when (mode) {
            SlideMode.CLASSIC -> records.classic.reached.map { (tile, count) ->
                SlideRowUi(SlideRow.Reached(tile), count, tile == records.classic.latest)
            }

            SlideMode.DAY -> listOf(true to records.day.made, false to records.day.missed).map { (made, count) ->
                SlideRowUi(SlideRow.Day(made), count, records.day.latest?.won == made)
            }

            SlideMode.PROBLEM, SlideMode.QUOTIENTS -> {
                val puzzles = checkNotNull(puzzles)
                // A Problem has one move more than its fewest and no other; a board has no limit.
                PuzzleRow.entries.filter { mode == SlideMode.QUOTIENTS || it != PuzzleRow.TWO_OR_MORE }
                    .map { SlideRowUi(SlideRow.Puzzle(it), puzzles.count(it), it == puzzles.latest) }
            }
        }

    /** The longest row's count, which every bar is drawn against; 0 with nothing played there. */
    val longest: Int get() = rows.maxOf { it.count }

    /** The counted games of the mode, at the level shown when it has one. */
    val played: Int
        get() = when (mode) {
            SlideMode.CLASSIC -> records.classic.games
            SlideMode.DAY -> records.day.played
            SlideMode.PROBLEM, SlideMode.QUOTIENTS -> checkNotNull(puzzles).played
        }

    override val empty: Boolean get() = played == 0

    /**
     * The share the page says large, from 0 to 1: the days a 256 was made; the Problems solved, or the
     * boards emptied, in the fewest moves. None for the classic, which says its best score there, and
     * with nothing played.
     */
    val share: Double?
        get() = when (mode) {
            SlideMode.CLASSIC -> null
            SlideMode.DAY -> records.day.made
            SlideMode.PROBLEM, SlideMode.QUOTIENTS -> checkNotNull(puzzles).inFewest
        }?.takeIf { played > 0 }?.let { it.toDouble() / played }
}

/** A number's row: its grids [solved] of all its [grids]; [latest] when the grid solved last is one of them, lit. */
data class LatticeRowUi(val number: Int, val solved: Int, val grids: Int, val latest: Boolean) {
    /** How much of the number is solved, from 0 to 1: its bar is drawn against its own grids. */
    val share: Float get() = solved.toFloat() / grids
}

/** The Lattice's statistics (PLANNING.md §4.11, §7.17; Open 96): its grids solved, a row a number, at no level. */
data class LatticeStatisticsUi(val records: LatticeRecords) : StatisticsUi {
    override val level: Level? get() = null

    override val empty: Boolean get() = records.solved == 0

    /** The ladder's numbers, in its order. */
    val rows: List<LatticeRowUi>
        get() = records.numbers.map { LatticeRowUi(it.number, it.solved, it.grids, it.number == records.latest) }
}

/**
 * A milestone on the page (PLANNING.md §4.8, §7.17): the day it was reached, or how near it is.
 * Only one unlocked is reached: a milestone is unlocked as the game that reaches it ends, or as a
 * classic makes its tile, and never taken back.
 */
data class MilestoneUi(val milestone: Milestone, val reachedOn: LocalDate?, val nearness: Nearness) {
    val reached: Boolean get() = reachedOn != null

    /**
     * The highest tile made, while a tile's milestone is still to reach: its nearness, counted in
     * doublings, said as the tile it stands for (Open 85). None before any tile, and for the others.
     */
    val highestTile: Int? get() = if (tile && !reached && nearness.count > 0) 1 shl nearness.count else null

    /** Whether it asks for a tile of Slide's. */
    val tile: Boolean get() = milestone in Milestones.TILES
}

/** What the player chose on the page: each null until it is. */
data class ProgressChoice(val game: ProgressGame? = null, val mode: SlideMode? = null, val level: Level? = null)

/**
 * The progress page, from the counted games, the milestones unlocked and what the page holds
 * (PLANNING.md §4.8, §7.17): drawn from this one state, so a test draws any moment of it without a
 * database. Every figure is computed every time from the games, never kept.
 *
 * @property today the phone's date: a milestone reached this year is said without its year.
 * @property streaks each daily game's streaks, Target then the Riddle; Slide and the Lattice have none (Open 69, 93).
 * @property game the game whose statistics are shown.
 * @property shown its statistics.
 * @property nothingPlayed no counted game at all: the statistics say how they gather instead.
 * @property milestones every milestone, in their order: the daily's five, Slide's six, then the Lattice's three.
 */
data class ProgressUiState(
    val today: LocalDate,
    val streaks: List<StreakUi>,
    val game: ProgressGame,
    val shown: StatisticsUi,
    val nothingPlayed: Boolean,
    val milestones: List<MilestoneUi>,
) {
    /** How many milestones are reached. */
    val reached: Int get() = milestones.count { it.reached }

    companion object {
        /**
         * The page on [today].
         *
         * @param games every counted game of the daily's (over, and not a practice), dailies and free games.
         * @param slides every counted game of Slide's.
         * @param lattices every counted grid of the Lattice's (solved, and not a practice).
         * @param milestones the milestones unlocked, each with the day it was.
         * @param choice the game, the mode of Slide's and the level chosen on the page: Target and the
         *   classic until one is; until a level is, the player's of the game or the mode shown (Open
         *   37's, the one the settings keep). Once chosen it stays as the game changes, so a level is
         *   seen in every game.
         */
        fun of(
            games: Collection<GameRecord>,
            slides: Collection<SlideRecord>,
            lattices: Collection<LatticeRecord>,
            milestones: Map<Milestone, LocalDate>,
            settings: UserSettings,
            today: LocalDate,
            choice: ProgressChoice = ProgressChoice(),
        ): ProgressUiState {
            val game = choice.game ?: ProgressGame.TARGET
            val days = games.filter { it.mode == GameMode.DAILY }.map { it.counted() }
            val near = Milestones.nearness(games, slides, lattices, milestones.keys)
            return ProgressUiState(
                today = today,
                streaks = GameKind.entries.map {
                    StreakUi(it, Streaks.current(it, days, today), Streaks.longest(it, days))
                },
                game = game,
                shown = when {
                    game.kind != null ->
                        DailyStatisticsUi(Statistics.of(games, game.kind, choice.level ?: settings.level(game.kind)))

                    game == ProgressGame.LATTICE -> LatticeStatisticsUi(LatticeRecords.of(lattices))

                    else -> {
                        val mode = choice.mode ?: SlideMode.CLASSIC
                        val level = if (mode.leveled) choice.level ?: settings.level(mode) else null
                        SlideStatisticsUi(mode, level, SlideRecords.of(slides))
                    }
                },
                nothingPlayed = games.isEmpty() && slides.isEmpty() && lattices.isEmpty(),
                milestones = Milestone.entries.map { MilestoneUi(it, milestones[it], near.getValue(it)) },
            )
        }
    }
}
