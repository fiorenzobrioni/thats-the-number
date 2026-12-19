package com.callbackdev.thatsthenumber.core.model

import java.time.LocalDate

/**
 * What kind of game it is (PLANNING.md §4.3). The archive's games and the practice replays are
 * dailies: they are played by the daily's rules, and whether one counts is the data's to say. A game
 * is saved with its mode's name: a name is never changed.
 */
enum class GameMode {
    /** A date's number: one a day for each script, the same for everyone (PLANNING.md §4.6). */
    DAILY,

    /** A number drawn from a level's pool, as many as the player likes (PLANNING.md §4.14). */
    FREE,
}

/**
 * How much a script asks (VISION §9, PLANNING.md §4.13): its keys, its pools and its attempts. The
 * daily is always [INTERMEDIATE]; free play is played at the level the player chooses.
 *
 * In the order they are offered, the gentlest first. A level is saved as a number of its own, never
 * as its place here or its name.
 */
enum class Level {
    BASE,
    INTERMEDIATE,
    ADVANCED,
}

/**
 * Everything a game is decided by before its first row (PLANNING.md §4.3).
 *
 * A tile is an `Int`: the prime itself in Factors, the digit in Digits, the letter's place among
 * I V X L C D M (0 to 6) in Numerals. A number is a `Long`: a row of Factors can be worth more than
 * an `Int` holds.
 *
 * @property date the local date of a daily, and [dailyNumber] the number it is shown with (#n, 1 on
 *   the first daily's date). A game keeps the date it was begun for, whatever the clock says later.
 * @property hidden the number to find.
 * @property tiles how many tiles a row has: the count of [hidden]'s tiles in its script.
 * @property attempts how many rows can be played.
 * @property family what [hidden] and every row must be, in Digits; null in the other two scripts.
 * @property level the level the game is played at: a daily's is always the intermediate one.
 * @property hard whether the game is played in Hard (PLANNING.md §4.4): every clue found must be
 *   used in the rows that follow. Chosen before the first row, and kept to the end.
 */
data class GameSetup(
    val script: Script,
    val mode: GameMode,
    val date: LocalDate?,
    val dailyNumber: Int?,
    val hidden: Long,
    val tiles: Int,
    val attempts: Int,
    val family: Family? = null,
    val level: Level = Level.INTERMEDIATE,
    val hard: Boolean = false,
) {
    init {
        require(hidden >= 1) { "a hidden number is a positive one" }
        require(tiles >= 1) { "a row needs a tile" }
        require(attempts >= 1) { "a game needs an attempt" }
        require((family != null) == (script == Script.DIGITS)) { "Digits has a family, and Digits alone" }
        require((date == null) == (dailyNumber == null)) { "a daily's date and its number go together" }
        require(dailyNumber == null || dailyNumber >= 1) { "the first daily is number 1" }
        require(mode != GameMode.DAILY || date != null) { "a daily has its date" }
        require(mode != GameMode.FREE || date == null) { "a free number belongs to no day" }
        require(mode != GameMode.DAILY || level == Level.INTERMEDIATE) { "the daily is the intermediate level" }
    }
}

/** Where a game stands (PLANNING.md §4.3). A finished game takes nothing more. */
enum class GameStatus {
    PLAYING,
    WON,
    LOST,
    ;

    val finished: Boolean get() = this != PLAYING
}

/**
 * A game at one moment (PLANNING.md §4.3), immutable: its [setup], the [rows] played in order, and
 * the [status] that follows from them. The marks are not here: they follow from the hidden number
 * and the rows, and are computed when they are drawn.
 *
 * Only the engine makes one that is true (it plays the rows, and says whether the game is won): this
 * class keeps the shape alone, a row as long as the setup says and no more rows than attempts.
 */
data class GameState(
    val setup: GameSetup,
    val rows: List<List<Int>> = emptyList(),
    val status: GameStatus = GameStatus.PLAYING,
) {
    init {
        require(rows.size <= setup.attempts) { "more rows than attempts" }
        require(rows.all { it.size == setup.tiles }) { "a row played is a full row" }
    }

    /** The attempts spent: what a result says ("Found in 3 attempts"). */
    val attemptsUsed: Int get() = rows.size

    val attemptsLeft: Int get() = setup.attempts - rows.size

    /**
     * Whether the game was left (PLANNING.md §4.3, §4.14): lost with attempts still to play, which no
     * row can make. Only a free number is ever left.
     */
    val left: Boolean get() = status == GameStatus.LOST && attemptsLeft > 0
}

/**
 * Why a row was not played (PLANNING.md §4.1, §4.3, §4.4). A refused row costs nothing.
 *
 * [NotInFamily], [NotStandard], [OutOfRange], [MustBeAt] and [MustHold] are said to the player, each
 * with its sentence. The
 * other three are the engine's own answers and are never written on the page: Enter does nothing
 * until the row is full, the 0 key is quiet while the row is empty, and a finished game has no
 * keyboard.
 */
sealed interface Refusal {
    /** The row is not full yet. */
    data object Incomplete : Refusal

    /** Digits: the row starts with 0, so it is not a number of its length. */
    data object LeadingZero : Refusal

    /**
     * Digits: the row is not in the game's family. [below] and [above] are the family's nearest
     * members with the row's count of digits; either is missing at an end of the family (below 1024
     * there is no four-digit square).
     */
    data class NotInFamily(val below: Long?, val above: Long?) : Refusal

    /**
     * Numerals: the row can be read, and is not how its number is written. [written] is the
     * standard numeral of what was read, as tiles ("IIII is written IV").
     */
    data class NotStandard(val written: List<Int>) : Refusal

    /** Numerals: the row reads as a number above 3999, which has no standard numeral (MMMM). */
    data object OutOfRange : Refusal

    /**
     * Hard: a tile marked right in an earlier row is not kept in its place. [position] counts from
     * 0, left to right, in the row as it is arranged (in Factors, ascending); [tile] is what must
     * stand there.
     */
    data class MustBeAt(val position: Int, val tile: Int) : Refusal

    /**
     * Hard: a symbol found in an earlier row, right or elsewhere, is not held [times] times, the
     * most one row had it so marked.
     */
    data class MustHold(val tile: Int, val times: Int) : Refusal

    /** The game is over: it takes nothing more. */
    data object Finished : Refusal
}
