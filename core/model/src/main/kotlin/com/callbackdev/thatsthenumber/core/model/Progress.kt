package com.callbackdev.thatsthenumber.core.model

import java.time.LocalDate

/**
 * A counted game (PLANNING.md §4.8; Open 47): over, and not a practice. A day's counted game,
 * caught up or not, and a free game, a free game left among them. What the statistics, the Notebook
 * and the milestones read, every time, from the games kept; never a counter that could drift.
 *
 * @property id the game's own, which breaks a tie between two games ended at once.
 * @property date a daily's date; null for a free game.
 * @property startedOn the local date the game was begun on.
 * @property number what the game ended on: Target's target, the Riddle's hidden number.
 * @property numbers Target's puzzle, for its shortest way; null for the Riddle.
 * @property moves Target's steps on the line, the Riddle's attempts.
 * @property helps how many helps a Target asked for; 0 for the Riddle.
 * @property finishedAt when it ended, in milliseconds from the epoch.
 */
data class GameRecord(
    val id: Long,
    val kind: GameKind,
    val mode: GameMode,
    val level: Level,
    val date: LocalDate?,
    val startedOn: LocalDate,
    val number: Int,
    val numbers: List<Int>?,
    val status: GameStatus,
    val left: Boolean,
    val moves: Int,
    val helps: Int,
    val finishedAt: Long,
) {
    init {
        require(status.finished) { "a counted game is over" }
        require(mode != GameMode.GUIDED) { "the guided game counts nowhere" }
        require((mode == GameMode.DAILY) == (date != null)) { "a daily has its date, a free game none" }
        require((kind == GameKind.TARGET) == (numbers != null)) { "a Target keeps its numbers, a riddle none" }
        require(!left || (mode == GameMode.FREE && status == GameStatus.LOST)) { "only a free game is left, as lost" }
        require(moves >= 0 && helps >= 0) { "moves and helps are counted from none" }
        require(kind == GameKind.TARGET || helps == 0) { "the Riddle has no help" }
    }

    val won: Boolean get() = status == GameStatus.WON

    /** The day the game met its number: a daily's date, a free game's start (PLANNING.md §4.14). */
    val day: LocalDate get() = date ?: startedOn

    /** Whether it was found, and with a help. */
    val withHelp: Boolean get() = won && helps > 0
}

/** A number's standing in the Notebook, the best it ever had (PLANNING.md §4.14). */
enum class NumberStanding {
    /** Found once at least without help. */
    FOUND,

    /** Found, only ever with a help. */
    FOUND_WITH_HELP,

    /** Never found: lost, given up, or left. */
    MISSED,
}

/**
 * A number in the Notebook (PLANNING.md §4.14), from every counted game that ended on it.
 *
 * @property found the games won without help.
 * @property foundWithHelp the Targets won with a help.
 * @property missed the games lost, given up or left.
 */
data class NotebookEntry(
    val number: Int,
    val firstMet: LocalDate,
    val lastMet: LocalDate,
    val found: Int,
    val foundWithHelp: Int,
    val missed: Int,
) {
    init {
        require(found >= 0 && foundWithHelp >= 0 && missed >= 0) { "counted from none" }
        require(timesMet >= 1) { "a number in the Notebook was met" }
        require(!lastMet.isBefore(firstMet)) { "met last no sooner than first" }
    }

    val timesMet: Int get() = found + foundWithHelp + missed

    val standing: NumberStanding
        get() = when {
            found > 0 -> NumberStanding.FOUND
            foundWithHelp > 0 -> NumberStanding.FOUND_WITH_HELP
            else -> NumberStanding.MISSED
        }
}

/**
 * The milestones (PLANNING.md §4.8; Open 49, 55, 70 and 95), in their order on the progress page: the
 * daily's five, Slide's six, then the Lattice's three.
 */
enum class Milestone {
    /** A game's streak reaches seven. */
    SEVEN_IN_A_ROW,

    /** One date's dailies won in both games. */
    BOTH_IN_A_DAY,

    /** One date's six dailies won. */
    WHOLE_DAY,

    /** Ninety numbers in the Notebook. */
    NINETY_NUMBERS,

    /** An advanced Target won without help on a shortest way. */
    SHORTEST_WAY,

    /** A 256 made in Slide's classic or Make the 256 (Open 70). */
    TILE_256,

    /** A 512, the same way. */
    TILE_512,

    /** A 1024, the same way. */
    TILE_1024,

    /** A 2048, the summit. */
    TILE_2048,

    /** An advanced Problem won in its fewest pushes. */
    PERFECT_SHOT,

    /** An advanced Quotients board emptied in its fewest pushes. */
    CLEAN_SWEEP,

    /** A grid solved for each of the Lattice's seven numbers (Open 95). */
    EVERY_SHAPE,

    /** An advanced grid of 36 solved without help. */
    GREAT_LATTICE,

    /** A hundred grids solved. */
    HUNDRED_GRIDS,
}

/** How near a milestone is: [count] of [target], [count] never past it. */
data class Nearness(val count: Int, val target: Int) {
    init {
        require(target >= 1 && count in 0..target) { "$count of $target" }
    }

    val reached: Boolean get() = count == target
}

/** A row of a game's distribution: won in so many moves, or not found. */
sealed interface StatisticsRow {
    /** Won with [moves] steps on the line (Target) or at the [moves]-th attempt (Riddle). */
    data class In(val moves: Int) : StatisticsRow

    data object NotFound : StatisticsRow
}

/**
 * A game's statistics at a level (PLANNING.md §4.8), dailies and free games together.
 *
 * @property distribution every row of the level, from its fewest moves to its most and then not
 *   found, with how many games it holds, a row with none included.
 * @property withHelp the Targets won with a help; 0 for the Riddle.
 * @property shortest the Targets won in as few steps as a shortest way of their puzzle; 0 for the Riddle.
 * @property latest the row of the latest counted game, null with none played.
 */
data class Statistics(
    val kind: GameKind,
    val level: Level,
    val played: Int,
    val won: Int,
    val dailies: Int,
    val free: Int,
    val distribution: List<Pair<StatisticsRow, Int>>,
    val withHelp: Int,
    val shortest: Int,
    val latest: StatisticsRow?,
) {
    init {
        require(won in 0..played && dailies + free == played) { "the games add up" }
        require(distribution.sumOf { it.second } == played) { "every game in one row" }
    }

    companion object
}
