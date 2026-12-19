package com.callbackdev.thatsthenumber.core.domain.scripts.script

import com.callbackdev.thatsthenumber.core.domain.scripts.level.Levels
import com.callbackdev.thatsthenumber.core.model.scripts.GameSetup
import com.callbackdev.thatsthenumber.core.model.scripts.Refusal
import com.callbackdev.thatsthenumber.core.model.scripts.Script

/**
 * How a number is written as a row of tiles (PLANNING.md §4.1). Factors, Digits and Numerals are
 * three of these under one game and one page: a script is data, and a fourth would be one more
 * implementation.
 *
 * A tile is an `Int` (the prime, the digit, the letter's place among I V X L C D M); a row is its
 * tiles left to right; a number is a `Long`.
 */
interface NumberScript {
    val script: Script

    /** The symbols a row is typed with, in ascending order. How they sit on a keyboard is the page's. */
    val keys: List<Int>

    /**
     * The row [number] is written as: what a game hides, tile by tile.
     *
     * @throws IllegalArgumentException when this script cannot write the number.
     */
    fun spell(number: Long): List<Int>

    /**
     * The number a [row] reads as, full or still being typed: what stands beside it on the page.
     * Any row of this script's keys has one, well written or not.
     */
    fun value(row: List<Int>): Long

    /** Why a [row] cannot be played in the game of [setup], or null when it is well written. */
    fun check(row: List<Int>, setup: GameSetup): Refusal?

    /**
     * The row the keys [typed] so far make, in the order the page draws them. As typed, in every
     * script but the one that keeps its row in order.
     */
    fun arrange(typed: List<Int>): List<Int> = typed

    /**
     * The keys typed once [key] is pressed after [typed]: one more, or the same when the key is
     * quiet (the row is full). The page keeps the keys in the order they were typed, so that Delete
     * takes away the one typed last, and draws [arrange] of them.
     */
    fun type(typed: List<Int>, key: Int, setup: GameSetup): List<Int> {
        require(key in keys) { "$key is not a key of $script" }
        return if (typed.size < setup.tiles) typed + key else typed
    }

    /**
     * Whether a [row], full or being typed, could have been typed at all in the game of [setup]:
     * always, but where a level bounds its rows (Factors' advanced level, PLANNING.md §4.13). A
     * row that could not is no refusal: the keyboard never lets it be played.
     */
    fun allows(row: List<Int>, setup: GameSetup): Boolean = true

    companion object {
        /** The script the game of [setup] is written in, at its level (PLANNING.md §4.13). */
        fun of(setup: GameSetup): NumberScript = Levels.of(setup.script, setup.level).numberScript

        /** A script as the daily plays it (PLANNING.md §4.1): its intermediate level. */
        fun daily(script: Script): NumberScript = Levels.daily(script).numberScript
    }
}
