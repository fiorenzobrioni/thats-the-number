package com.callbackdev.thatsthenumber.core.model

import java.time.LocalDate

/**
 * A push (PLANNING.md §4.10): every tile goes as far as it can toward one wall. Its own type, not the
 * Riddle's [Direction], which says where a hidden number lies. In the order a search tries them, and
 * saved as a letter of its own, never its place here or its name.
 */
enum class Push {
    LEFT,
    UP,
    RIGHT,
    DOWN,
}

/** What two tiles that meet become (PLANNING.md §4.10). */
enum class JoinRule {
    /** Equal tiles make their sum: the classic, Make the 256, the Problems. */
    SUM,

    /**
     * Equal tiles vanish; a tile that divides the other leaves the quotient, the larger over the
     * smaller; else they stay apart. A pair that vanishes leaves room: Quotients.
     */
    QUOTIENT,
}

/** Slide's four games (PLANNING.md §4.10), in the order its page shows them. */
enum class SlideMode(val rule: JoinRule) {
    /** The endless one: no level, no undo, ended when no push changes the board. */
    CLASSIC(JoinRule.SUM),

    /** Make the 256, the day's: the same tiles for everyone, won the moment a 256 is made. */
    DAY(JoinRule.SUM),

    /** A tile to make in a count of pushes, the fewest and one more: three a day and free ones. */
    PROBLEM(JoinRule.SUM),

    /** A board to empty: three a day and free ones. */
    QUOTIENTS(JoinRule.QUOTIENT),
    ;

    /** Whether it is played at a level: a Problem and a board are, the classic and Make the 256 have none. */
    val leveled: Boolean get() = this == PROBLEM || this == QUOTIENTS
}

/**
 * Where a Slide game stands (PLANNING.md §4.10). The classic is never won or lost: it is [ENDED],
 * when no push changes the board or when a new one is asked for.
 */
enum class SlideStatus {
    PLAYING,
    WON,
    LOST,
    ENDED,
    ;

    val finished: Boolean get() = this != PLAYING
}

/**
 * Sixteen cells (PLANNING.md §4.10), row by row from the top left: 0 for an empty cell, else a tile,
 * a whole number of 1 or more. Cell `i` stands on row `i / 4` and column `i % 4`, from 0.
 */
data class SlideBoard(val cells: List<Int>) {
    init {
        require(cells.size == CELLS) { "a board has $CELLS cells, not ${cells.size}" }
        require(cells.all { it >= 0 }) { "a cell holds a tile of 1 or more, or nothing: $cells" }
    }

    operator fun get(cell: Int): Int = cells[cell]

    /** The empty cells, in reading order. */
    val empties: List<Int> get() = cells.indices.filter { cells[it] == 0 }

    /** How many tiles stand on it. */
    val tiles: Int get() = cells.count { it != 0 }

    /** Its highest tile; 0 on an empty board. */
    val top: Int get() = cells.max()

    val isEmpty: Boolean get() = cells.all { it == 0 }

    /** The board with [value] in [cell]. */
    fun with(cell: Int, value: Int): SlideBoard = SlideBoard(cells.toMutableList().also { it[cell] = value })

    override fun toString(): String = cells.chunked(SIDE).joinToString(" / ") { it.joinToString(" ") }

    companion object {
        /** A side's cells: the board is four by four (PLANNING.md §4.10, measured). */
        const val SIDE: Int = 4

        const val CELLS: Int = SIDE * SIDE

        val EMPTY: SlideBoard = SlideBoard(List(CELLS) { 0 })

        fun row(cell: Int): Int = cell / SIDE

        fun column(cell: Int): Int = cell % SIDE
    }
}

/** What a Slide game is played on (PLANNING.md §4.10): drawn tiles, a Problem, or a board to empty. */
sealed interface SlidePuzzle

/**
 * The classic's and Make the 256's: every tile drawn from one seed, two draws a tile, so the same
 * pushes give the same game on every phone.
 */
data class SlideTiles(val seed: Long) : SlidePuzzle

/**
 * A Problem (PLANNING.md §4.10, §6.5), a line of its level's frozen file.
 *
 * @property queue the tiles to come, one a push allowed: [fewest] + 1, each a 2 or a 4.
 * @property goal the tile to make: the highest a search makes in exactly [fewest] pushes and never
 *   in fewer, above every tile of the start.
 * @property way one way of [fewest] pushes that makes it.
 */
data class SlideProblem(
    val board: SlideBoard,
    val queue: List<Int>,
    val goal: Int,
    val fewest: Int,
    val way: List<Push>,
) : SlidePuzzle {
    init {
        require(fewest >= 1 && way.size == fewest) { "a way of $fewest pushes, not $way" }
        require(queue.size == allowed && queue.all { it == 2 || it == 4 }) { "$allowed tiles to come, 2 or 4: $queue" }
        require(goal > board.top) { "the goal $goal stands above every tile of the start" }
    }

    /** The pushes the player has: the fewest and one more. */
    val allowed: Int get() = fewest + 1
}

/**
 * A Quotients board (PLANNING.md §4.10, §6.5), a line of its level's frozen file: its tiles, the
 * fewest pushes that empty it, and one way that does.
 */
data class QuotientsBoard(val board: SlideBoard, val fewest: Int, val way: List<Push>) : SlidePuzzle {
    init {
        require(!board.isEmpty) { "a board to empty holds tiles" }
        require(fewest >= 1 && way.size == fewest) { "a way of $fewest pushes, not $way" }
    }
}

/**
 * Everything a Slide game is decided by before its first push (PLANNING.md §4.10).
 *
 * @property level a Problem's or a board's; null for the classic and Make the 256, which have none.
 * @property date Make the 256's and a day's Problem or board; null for the classic and a free one.
 * @property place a Problem's or a board's line in its level's file; null for drawn tiles.
 */
data class SlideSetup(
    val mode: SlideMode,
    val level: Level?,
    val date: LocalDate?,
    val place: Int?,
    val puzzle: SlidePuzzle,
) {
    init {
        when (mode) {
            SlideMode.CLASSIC, SlideMode.DAY -> {
                require(puzzle is SlideTiles && level == null && place == null) {
                    "$mode's tiles are drawn, at no level"
                }
                require((mode == SlideMode.DAY) == (date != null)) { "Make the 256 has its date, the classic none" }
            }

            SlideMode.PROBLEM -> require(puzzle is SlideProblem) { "a Problem is played on a Problem" }

            SlideMode.QUOTIENTS -> require(puzzle is QuotientsBoard) { "Quotients is played on a board" }
        }
        if (mode.leveled) {
            require(level != null && place != null && place >= 0) { "a $mode has its level and its place" }
        }
    }

    /** A Problem or a board of no day, the n-th of its level (PLANNING.md §4.10). */
    val free: Boolean get() = date == null && mode != SlideMode.CLASSIC

    /** The fewest pushes of a Problem or a board; null for drawn tiles. */
    val fewest: Int?
        get() = when (puzzle) {
            is SlideProblem -> puzzle.fewest
            is QuotientsBoard -> puzzle.fewest
            is SlideTiles -> null
        }

    /** A Problem's or a board's way; null for drawn tiles. */
    val way: List<Push>?
        get() = when (puzzle) {
            is SlideProblem -> puzzle.way
            is QuotientsBoard -> puzzle.way
            is SlideTiles -> null
        }
}

/**
 * A Slide game at one moment (PLANNING.md §4.10), immutable. Only the engine makes one that is
 * true; the class keeps the shape alone.
 *
 * @property pushes the line as it stands: an undo shortens it. Every push in it changed the board.
 * @property score the sum of the tiles made by joins.
 * @property top the highest tile the game has stood on.
 * @property left a free Problem or board ended as lost by the player while it was under way, the
 *   one fact its pushes cannot say ([SlideStatus.LOST] without it is a way seen).
 */
data class SlideState(
    val setup: SlideSetup,
    val board: SlideBoard,
    val pushes: List<Push> = emptyList(),
    val score: Int = 0,
    val top: Int = board.top,
    val status: SlideStatus = SlideStatus.PLAYING,
    val left: Boolean = false,
) {
    val moves: Int get() = pushes.size

    /** A Problem's or a board's way, asked to be seen: the game lost by it. */
    val waySeen: Boolean get() = status == SlideStatus.LOST && !left && setup.way != null

    /** A Problem's next tile, while one is to come; null else. */
    val next: Int?
        get() = (setup.puzzle as? SlideProblem)?.queue?.getOrNull(pushes.size)
}

/**
 * A counted Slide game (PLANNING.md §4.8, §4.10): over, and not a practice. What Slide's records and
 * its milestones read, every time, from the games kept.
 *
 * @property moves the pushes on the line at its end.
 * @property fewest a Problem's or a board's; null for the classic and Make the 256.
 * @property finishedAt when it ended, in milliseconds from the epoch.
 */
data class SlideRecord(
    val id: Long,
    val mode: SlideMode,
    val level: Level?,
    val date: LocalDate?,
    val startedOn: LocalDate,
    val status: SlideStatus,
    val left: Boolean,
    val moves: Int,
    val fewest: Int?,
    val score: Int,
    val top: Int,
    val finishedAt: Long,
) {
    init {
        require(status.finished) { "a counted game is over" }
        require((status == SlideStatus.ENDED) == (mode == SlideMode.CLASSIC)) {
            "only the classic ends, and it only ends"
        }
        require((level != null) == mode.leveled) { "$mode and its level" }
        require((fewest == null) == (level == null)) { "a Problem and a board have their fewest" }
        require(mode != SlideMode.DAY || date != null) { "Make the 256 has its date" }
        require(mode != SlideMode.CLASSIC || date == null) { "the classic belongs to no day" }
        require(!left || (date == null && level != null && status == SlideStatus.LOST)) {
            "only a free one is left, as lost"
        }
        require(moves >= 0 && score >= 0 && top >= 0) { "counted from none" }
    }

    val won: Boolean get() = status == SlideStatus.WON

    /** A Problem's or a board's way seen: lost, and not left. */
    val waySeen: Boolean get() = status == SlideStatus.LOST && !left && level != null
}

/**
 * Slide's records (PLANNING.md §4.10; Open 71), from its counted games, computed every time.
 *
 * @property problems and [quotients] at each level, every level present.
 */
data class SlideRecords(
    val classic: ClassicRecords,
    val day: DayRecords,
    val problems: Map<Level, PuzzleRecords>,
    val quotients: Map<Level, PuzzleRecords>,
) {
    companion object
}

/**
 * The classic's records.
 *
 * @property bestScore and [highest] over its games; null with none.
 * @property reached the games by their highest tile, a row each, every row present: 128 or less, 256,
 *   512, 1024, 2048 or more ([REACHED]'s keys).
 * @property latest the latest game's row, one of [REACHED]'s keys; null with none.
 */
data class ClassicRecords(
    val games: Int,
    val bestScore: Int?,
    val highest: Int?,
    val reached: List<Pair<Int, Int>>,
    val latest: Int?,
) {
    init {
        require(reached.map { it.first } == REACHED && reached.sumOf { it.second } == games) { "every game in one row" }
        require((latest == null) == (games == 0) && (latest == null || latest in REACHED)) { "the latest is in a row" }
    }

    companion object {
        /** The rows of [reached]: the first takes every tile up to it, the last every tile from it. */
        val REACHED: List<Int> = listOf(128, 256, 512, 1024, 2048)

        /** The row of a game whose highest tile is [top]: the highest it reached, or the first. */
        fun rowOf(top: Int): Int = REACHED.lastOrNull { it <= top } ?: REACHED.first()
    }
}

/**
 * Make the 256's records: the days [played], [made] and [missed], the [fewest] pushes it was made in
 * (null when never), and the [latest] counted game.
 */
data class DayRecords(val played: Int, val made: Int, val missed: Int, val fewest: Int?, val latest: SlideRecord?) {
    init {
        require(made + missed == played) { "a day is made or missed" }
    }
}

/** How a Problem or a board ended, as its records count it: by its pushes over the fewest, or its way seen. */
enum class PuzzleRow { IN_FEWEST, ONE_MORE, TWO_OR_MORE, WAY_SEEN }

/**
 * A level's records of the Problems or of Quotients: the games [played] and [won]; won [inFewest],
 * in [oneMore], in [twoOrMore] (Quotients alone, which has no limit); the [waysSeen]; the free ones
 * [left], in no row of their own (Open 75).
 *
 * @property latest the latest game's row; null with none, and when the latest was left.
 */
data class PuzzleRecords(
    val played: Int,
    val won: Int,
    val inFewest: Int,
    val oneMore: Int,
    val twoOrMore: Int,
    val waysSeen: Int,
    val left: Int,
    val latest: PuzzleRow?,
) {
    init {
        require(inFewest + oneMore + twoOrMore == won && won + waysSeen + left == played) { "the games add up" }
        require(latest == null || count(latest) > 0) { "the latest is in its row" }
    }

    /** The games in [row]. */
    fun count(row: PuzzleRow): Int = when (row) {
        PuzzleRow.IN_FEWEST -> inFewest
        PuzzleRow.ONE_MORE -> oneMore
        PuzzleRow.TWO_OR_MORE -> twoOrMore
        PuzzleRow.WAY_SEEN -> waysSeen
    }
}
