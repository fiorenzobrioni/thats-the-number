package com.callbackdev.thatsthenumber.core.domain.daily

import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.Level

/**
 * The seeds (PLANNING.md §6.1): a game at a level has one base for its dailies and one for its free
 * games, arbitrary and frozen with the generators, no base another's. A puzzle's seed is its base
 * times 2³² plus the day (a daily) or plus `n` (the n-th free game). Target's base level uses its
 * two bases as its orders' seeds instead (§6.2).
 */
object Seeds {
    /** The base of [kind] at [level] in [mode]: 401 to 403 and 411 to 413 for Target, 501 to 513 for the Riddle. */
    fun base(kind: GameKind, mode: GameMode, level: Level): Long {
        val game = when (kind) {
            GameKind.TARGET -> 400L
            GameKind.RIDDLE -> 500L
        }
        val free = when (mode) {
            GameMode.DAILY -> 0L

            GameMode.FREE -> 10L

            // One fixed puzzle (PLANNING.md §4.17), drawn by nothing.
            GameMode.GUIDED -> throw IllegalArgumentException("the guided game has no seed")
        }
        return game + free + level.ordinal + 1
    }

    /** The seed of the puzzle of [kind] at [level] in [mode] whose day or count is [index]. */
    fun puzzle(kind: GameKind, mode: GameMode, level: Level, index: Long): Long {
        require(index >= 0) { "a day or a count is from 0" }
        return (base(kind, mode, level) shl 32) + index
    }
}
