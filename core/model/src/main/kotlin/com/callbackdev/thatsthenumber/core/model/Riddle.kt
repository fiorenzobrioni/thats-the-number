package com.callbackdev.thatsthenumber.core.model

/** Where the hidden number is from an attempt missed (PLANNING.md §4.3). */
enum class Direction {
    /** The hidden number is above the attempt. */
    HIGHER,

    /** The hidden number is below the attempt. */
    LOWER,
}

/**
 * A clue of the Riddle (PLANNING.md §4.3's catalog): something true of the hidden number. What it
 * is true of, its tier and its group are the domain's (`Clues`); it is stored by its id, which the
 * domain writes and reads back, and its sentence is the page's.
 */
sealed interface Clue {
    data object Even : Clue

    data object Odd : Clue

    /** [k] divides the number. */
    data class MultipleOf(val k: Int) : Clue

    /** [k] does not divide the number. */
    data class NotMultipleOf(val k: Int) : Clue

    /** The number has [count] digits. */
    data class DigitCount(val count: Int) : Clue

    /** The number has two digits at least, and its last is [digit]. */
    data class LastDigit(val digit: Int) : Clue

    /** The number has two digits at least, and its tens digit is [digit]. */
    data class TensDigit(val digit: Int) : Clue

    /** The number has three digits at least, and its hundreds digit is [digit]. */
    data class HundredsDigit(val digit: Int) : Clue

    /** The number has two digits at least, and they add up to [sum]. */
    data class DigitSum(val sum: Int) : Clue

    /** The number is below [bound]. */
    data class Below(val bound: Int) : Clue

    /** The number is above [bound]. */
    data class Above(val bound: Int) : Clue

    data object Prime : Clue

    data object NotPrime : Clue

    /** A square above 1. */
    data object Square : Clue

    /** A cube above 1. */
    data object Cube : Clue

    /** The number has [count] divisors, 1 and itself among them. */
    data class DivisorCount(val count: Int) : Clue

    /** 1 + 2 + … + k for some k. */
    data object Triangular : Clue

    /** Two digits at least, the same read both ways. */
    data object Palindrome : Clue

    /** Two digits at least, all different. */
    data object DistinctDigits : Clue

    /** Two digits at least, one of them repeated. */
    data object RepeatedDigit : Clue
}

/**
 * A riddle (PLANNING.md §4.3): the hidden [number] and its [clues], in the order they are given.
 * All the clues together leave the number alone in its range.
 */
data class RiddlePuzzle(val number: Int, val clues: List<Clue>) : Puzzle {
    init {
        require(number >= 1) { "a hidden number is above zero" }
        require(clues.isNotEmpty()) { "a riddle has its clues" }
    }
}

/**
 * A game of the Riddle at one moment (PLANNING.md §4.3, §4.4).
 *
 * @property attempts the numbers tried, in order; each but a winning last one was missed.
 */
data class RiddleState(
    override val setup: GameSetup,
    val attempts: List<Int> = emptyList(),
    override val status: GameStatus = GameStatus.PLAYING,
    override val left: Boolean = false,
) : GameState {
    init {
        require(setup.kind == GameKind.RIDDLE) { "a game of the Riddle" }
        require(attempts.toSet().size == attempts.size) { "a number is tried once" }
        require(!left || status == GameStatus.LOST) { "a game left is lost" }
    }

    val puzzle: RiddlePuzzle get() = setup.puzzle as RiddlePuzzle

    override val moves: Int get() = attempts.size
}

/** Why an attempt was not played (PLANNING.md §4.3). A refused attempt costs nothing. */
sealed interface RiddleRefusal {
    /** Outside the level's range: below 100 at the advanced level, say. */
    data object OutOfRange : RiddleRefusal

    /** Tried already: "You tried 40 already." */
    data object Tried : RiddleRefusal

    /**
     * Ruled out by the directions: the hidden number is [direction] of [bound], an attempt missed
     * ("You know it is above 37.").
     */
    data class RuledOut(val bound: Int, val direction: Direction) : RiddleRefusal

    /** The game is over: it takes nothing more. */
    data object Finished : RiddleRefusal
}
