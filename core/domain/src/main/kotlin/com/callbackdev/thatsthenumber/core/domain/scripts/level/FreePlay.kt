package com.callbackdev.thatsthenumber.core.domain.scripts.level

import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.scripts.GameSetup
import com.callbackdev.thatsthenumber.core.model.scripts.Script

/**
 * Free play (PLANNING.md §4.14; Open 20, the owner's): as many numbers as the player likes, drawn
 * from a level's pool in its own frozen order, so that the same numbers come on every phone and in
 * every version, and none comes again before the level has given every one of its numbers.
 *
 * Which game is the n-th is the data's to count (every free game of the script at the level it
 * holds, begun or ended, left ones included); what the n-th hides is decided here alone.
 */
object FreePlay {
    /**
     * The [n]-th free game of [script] at [level], counted from 0, played in Hard or not.
     *
     * Factors and Numerals take their level's free order at [n], round and round. Digits takes the
     * level's families in turn, in the week's order: the family at [n] modulo their count, and that
     * family's free order at [n] divided by their count. So every family comes as often as another,
     * and each moves on once all of them have had their turn.
     */
    fun setup(script: Script, level: Level, n: Int, hard: Boolean = false): GameSetup {
        require(n >= 0) { "a free game is counted from 0" }
        val rules = Levels.of(script, level)
        val pools = rules.pools
        val (family, pool) = pools[n % pools.size]
        val hidden = pool.at((n / pools.size).toLong())
        return GameSetup(
            script = script,
            mode = GameMode.FREE,
            date = null,
            dailyNumber = null,
            hidden = hidden,
            tiles = rules.numberScript.spell(hidden).size,
            attempts = rules.attempts,
            family = family,
            level = level,
            hard = hard,
        )
    }
}
