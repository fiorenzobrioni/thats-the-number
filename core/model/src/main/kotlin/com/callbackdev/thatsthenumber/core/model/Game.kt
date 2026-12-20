package com.callbackdev.thatsthenumber.core.model

import java.time.LocalDate

/**
 * A game of the day (PLANNING.md §4.1): [TARGET], a number built from a few others with the four
 * operations; [RIDDLE], a number found with a clue and a direction at every attempt.
 *
 * In the order the start page shows them. A game is saved with its kind's own name, never its
 * place here or its name in the code.
 */
enum class GameKind {
    TARGET,
    RIDDLE,
}

/**
 * Where a game's puzzle comes from (PLANNING.md §4.1). The archive's games and the practice
 * replays are dailies: they are played by the daily's rules, and whether one counts is the data's
 * to say.
 */
enum class GameMode {
    /** A date's puzzle: six a day, each game at each level, the same for everyone (PLANNING.md §4.5). */
    DAILY,

    /** The n-th free game of a kind at a level, as many as the player likes (PLANNING.md §4.6). */
    FREE,

    /**
     * The guided first game (PLANNING.md §4.17): one fixed Target at the base level, each rule said
     * as the game meets it. It belongs to no day and counts nowhere.
     */
    GUIDED,
}

/**
 * How much a game asks (VISION §9, PLANNING.md §4.2, §4.3). A day has a puzzle at each level, and
 * the player's level, one a game, opens the day's game and free play (Open 37).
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
 * Where a game stands (PLANNING.md §4.1). A finished game takes nothing more. A game is lost when
 * Target is given up, when the Riddle's attempts are spent, and when a free game is left.
 */
enum class GameStatus {
    PLAYING,
    WON,
    LOST,
    ;

    val finished: Boolean get() = this != PLAYING
}

/** What a game is played on (PLANNING.md §4.2, §4.3): Target's numbers and target, or a riddle. */
sealed interface Puzzle

/**
 * Everything a game is decided by before its first move (PLANNING.md §4.4).
 *
 * @property date the local date of a daily, and [dailyNumber] the number it is shown with (#n, 1 on
 *   the first daily's date). A game keeps the date it was begun for, whatever the clock says later.
 * @property puzzle what is played: a [TargetPuzzle] for [GameKind.TARGET], a [RiddlePuzzle] for
 *   [GameKind.RIDDLE]. It is stored with its game, so a game already begun keeps it.
 */
data class GameSetup(
    val kind: GameKind,
    val mode: GameMode,
    val level: Level,
    val date: LocalDate?,
    val dailyNumber: Int?,
    val puzzle: Puzzle,
) {
    init {
        require((kind == GameKind.TARGET) == (puzzle is TargetPuzzle)) { "a $kind is not played on $puzzle" }
        require((date == null) == (dailyNumber == null)) { "a daily's date and its number go together" }
        require(dailyNumber == null || dailyNumber >= 1) { "the first daily is number 1" }
        require(mode != GameMode.DAILY || date != null) { "a daily has its date" }
        require(mode != GameMode.FREE || date == null) { "a free game belongs to no day" }
        require(mode != GameMode.GUIDED || (date == null && kind == GameKind.TARGET && level == Level.BASE)) {
            "the guided game is a Target at the base level, of no day"
        }
    }
}

/**
 * A game at one moment (PLANNING.md §4.4), immutable: what every game has, whatever its kind. Only
 * the engine makes one that is true; the classes keep the shape alone.
 */
sealed interface GameState {
    val setup: GameSetup
    val status: GameStatus

    /**
     * Whether the game was left (PLANNING.md §4.4, §4.6): a free game ended as lost by the player
     * while it was under way. It is the one fact its moves cannot say, so it is stored on its own.
     */
    val left: Boolean

    /** How many moves were played: Target's steps on the line, the Riddle's attempts. */
    val moves: Int
}
