package com.callbackdev.thatsthenumber.core.model

/**
 * What a border says of the two cells it stands between, the one on its left or above it first
 * (PLANNING.md §4.11). Every border speaks: a sign where one of the two divides the other, no sign
 * where neither does.
 */
enum class Relation {
    /** The first divides the second: 2 < 12. */
    DIVIDES,

    /** The second divides the first: 12 > 2. */
    DIVIDED,

    /** Neither divides the other, 4 and 6: the border with no sign. */
    NEITHER,
}

/**
 * A grid of the Lattice (PLANNING.md §4.11): a line of its number's frozen file (§6.5), or the one a
 * game was begun on. Its signs follow from its solution and are never kept.
 *
 * @property place where it stands among its number's and level's grids, from 0: "Grid 7" is place 6.
 * @property solution a divisor of [number] a cell, row by row from the top left. Each row and each
 *   column holds every divisor once, which the engine asks of it, not this class.
 * @property given the cells whose number the player starts with.
 */
data class LatticeGrid(
    val number: Int,
    val level: Level,
    val place: Int,
    val solution: List<Int>,
    val given: Set<Int>,
) {
    init {
        require(number >= 2) { "a lattice belongs to a number above 1" }
        require(place >= 0) { "grids are counted from 0" }
        require(solution.isNotEmpty() && solution.all { it >= 1 && number % it == 0 }) {
            "every cell holds a divisor of $number"
        }
        require(given.all { it in solution.indices }) { "a given cell is on the grid" }
    }

    /** How many cells it has. */
    val cells: Int get() = solution.size
}

/** Who writes the notes in the cells (PLANNING.md §4.11, §5; Open 88). */
enum class LatticeNotes {
    /** The player: a cell holds what was written in it. */
    HAND,

    /** The app: a cell holds what the numbers and the borders leave it, less what the player struck. */
    APP,
}

/** A move of the Lattice (PLANNING.md §4.11), in a [cell] counted from 0, row by row. */
sealed interface LatticeMove {
    val cell: Int

    /** [divisor] set in the cell, in the place of the number there; the same number again clears it. */
    data class Put(override val cell: Int, val divisor: Int) : LatticeMove

    /** The cell's number taken away; with no number, its notes and its strikes. */
    data class Clear(override val cell: Int) : LatticeMove

    /** A note by hand written, or taken away if it is there. */
    data class Note(override val cell: Int, val divisor: Int) : LatticeMove

    /** One of the app's notes crossed out, or brought back if it is. */
    data class Strike(override val cell: Int, val divisor: Int) : LatticeMove
}

/** Why a touch is no move (PLANNING.md §4.11, §7.28): nothing is played and nothing is kept. */
enum class LatticeRefusal {
    /** The cell's number is given. */
    GIVEN,

    /** A note, or a strike, in a cell that holds a number. */
    HOLDS_A_NUMBER,

    /** Nothing in the cell to clear. */
    NOTHING_TO_CLEAR,

    /** The app has no such note to cross out or bring back. */
    NO_SUCH_NOTE,

    /** The grid is solved. */
    SOLVED,
}

/** Where a grid stands (PLANNING.md §4.11). It is never lost: it is under way until it is solved. */
enum class LatticeStatus {
    PLAYING,
    SOLVED,
    ;

    val finished: Boolean get() = this != PLAYING
}

/** A row or a column. */
enum class LatticeLine {
    ROW,
    COLUMN,
}

/**
 * Two numbers, or more, that cannot stand together (PLANNING.md §4.11; Open 90), seen at once, the
 * given ones among them.
 */
sealed interface Clash {
    /** The cells that hold them. */
    val cells: Set<Int>

    /** [divisor] more than once in a row or a column. */
    data class Twice(val line: LatticeLine, val divisor: Int, override val cells: Set<Int>) : Clash

    /** The sign says that the number in [divisor] divides the one in [multiple], and it does not. */
    data class Sign(val divisor: Int, val multiple: Int) : Clash {
        override val cells: Set<Int> get() = setOf(divisor, multiple)
    }

    /** The border has no sign, and the number in [divisor] divides the one in [multiple]. */
    data class NoSign(val divisor: Int, val multiple: Int) : Clash {
        override val cells: Set<Int> get() = setOf(divisor, multiple)
    }
}

/** Why a number stands where it does (PLANNING.md §4.11), one reason a step of the reasoning. */
sealed interface LatticeReason {
    /** What tells the number itself: step 1. */
    sealed interface Telling : LatticeReason

    /** What had to be seen first: steps 2 and 3. */
    sealed interface Leading : LatticeReason

    /** No other divisor fits the cell. */
    data object OnlyHereFits : Telling

    /** No other cell of its row, or of its column, fits the divisor. */
    data class OnlyPlace(val line: LatticeLine) : Telling

    /** The borders between open cells, followed from one to the next. */
    data object Borders : Leading

    /** Two or three open [cells] of a [line] that share as many divisors. */
    data class Group(val line: LatticeLine, val cells: Set<Int>) : Leading
}

/** What the help shows (PLANNING.md §4.11; Open 90). */
sealed interface LatticeHint {
    /**
     * The next number to be told: [divisor] in [cell], [told] by itself once [after] is seen, the
     * hardest step that led there; null when the numbers and the borders beside them are enough.
     */
    data class Next(
        val cell: Int,
        val divisor: Int,
        val told: LatticeReason.Telling,
        val after: LatticeReason.Leading?,
    ) : LatticeHint

    /** The [cells] whose number is not the solution's, shown before anything else is told. */
    data class Wrong(val cells: Set<Int>) : LatticeHint {
        init {
            require(cells.isNotEmpty()) { "a wrong number is somewhere" }
        }
    }
}

/**
 * A grid being filled, at one moment (PLANNING.md §4.11), immutable. Only the engine makes one that
 * is true; the class keeps the shape alone.
 *
 * @property numbers what each cell holds, the given numbers among them; 0 for an open cell.
 * @property notes the notes by hand of each cell, and [strikes] the app's notes the player crossed
 *   out: kept apart, so that changing who writes them loses neither.
 * @property moves the moves as they stand: an undo shortens them. Each changed the grid.
 * @property helps how many times the help told something new, or a check found a wrong number.
 * @property hint what the help or a check has shown since the last move, already counted; null for
 *   nothing. The page's to keep, never saved with the game.
 */
data class LatticeState(
    val grid: LatticeGrid,
    val numbers: List<Int>,
    val notes: List<Set<Int>>,
    val strikes: List<Set<Int>>,
    val moves: List<LatticeMove> = emptyList(),
    val helps: Int = 0,
    val status: LatticeStatus = LatticeStatus.PLAYING,
    val hint: LatticeHint? = null,
) {
    init {
        require(numbers.size == grid.cells && notes.size == grid.cells && strikes.size == grid.cells) {
            "a number, the notes and the strikes of each of ${grid.cells} cells"
        }
        require(helps >= 0) { "helps are counted from none" }
    }

    /** How many cells are still to fill. */
    val toFill: Int get() = numbers.count { it == 0 }

    /** How many times [divisor] is still to place, never below none: a clash can hold one too many. */
    fun toPlace(divisor: Int): Int = maxOf(0, grid.solution.count { it == divisor } - numbers.count { it == divisor })
}

/**
 * How a grid of the ladder stands once it is opened (PLANNING.md §5, §7.27), its counted game, never a
 * practice: what the Lattice's page and the start page's card read. A grid never opened has none.
 *
 * @property playedAt the last move's instant, in milliseconds from the epoch; null while no move
 *   stands on it: opened and not played, or taken back whole, it still waits.
 */
data class LatticeStanding(
    val id: Long,
    val number: Int,
    val level: Level,
    val place: Int,
    val helps: Int,
    val status: LatticeStatus,
    val playedAt: Long?,
) {
    init {
        require(place >= 0 && helps >= 0) { "counted from none" }
        require(!status.finished || playedAt != null) { "a grid is solved by a move" }
    }

    val solved: Boolean get() = status == LatticeStatus.SOLVED

    /** Played and not solved yet: to take up. */
    val underWay: Boolean get() = !solved && playedAt != null
}

/**
 * A counted grid (PLANNING.md §4.11): solved, and not a practice. What the Lattice's records and its
 * milestones read, every time, from the games kept.
 *
 * @property finishedAt when it was solved, in milliseconds from the epoch.
 */
data class LatticeRecord(
    val id: Long,
    val number: Int,
    val level: Level,
    val place: Int,
    val helps: Int,
    val finishedAt: Long,
) {
    init {
        require(place >= 0 && helps >= 0) { "counted from none" }
    }

    val withoutHelp: Boolean get() = helps == 0
}

/**
 * The Lattice's records (PLANNING.md §4.11; Open 96), from its counted grids, computed every time.
 *
 * @property numbers a row a number of the ladder, in its order, every number present.
 * @property latest the number of the grid solved last; null with none.
 */
data class LatticeRecords(val numbers: List<LatticeNumberRecords>, val latest: Int?) {
    init {
        require((latest == null) == (solved == 0)) { "the latest is one of the grids solved" }
    }

    /** The grids solved, of the ladder's [grids]. */
    val solved: Int get() = numbers.sumOf { it.solved }

    val withoutHelp: Int get() = numbers.sumOf { it.withoutHelp }

    val grids: Int get() = numbers.sumOf { it.grids }

    companion object
}

/** A number's records: of its [grids], the ones [solved], and of these how many [withoutHelp]. */
data class LatticeNumberRecords(val number: Int, val grids: Int, val solved: Int, val withoutHelp: Int) {
    init {
        require(solved in 0..grids && withoutHelp in 0..solved) { "the grids add up" }
    }
}
