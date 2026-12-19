package com.callbackdev.thatsthenumber.core.domain.scripts.level

import com.callbackdev.thatsthenumber.core.domain.scripts.daily.Dailies
import com.callbackdev.thatsthenumber.core.domain.scripts.daily.Pool
import com.callbackdev.thatsthenumber.core.domain.scripts.daily.Pools
import com.callbackdev.thatsthenumber.core.domain.scripts.script.DigitsScript
import com.callbackdev.thatsthenumber.core.domain.scripts.script.FactorsScript
import com.callbackdev.thatsthenumber.core.domain.scripts.script.NumberScript
import com.callbackdev.thatsthenumber.core.domain.scripts.script.NumeralsScript
import com.callbackdev.thatsthenumber.core.domain.scripts.script.members
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.scripts.Family
import com.callbackdev.thatsthenumber.core.model.scripts.Script

/**
 * One pool a level draws its free numbers from (PLANNING.md §6.6): in Digits one a family, in the
 * other two scripts the level's only one. Its [pool]'s seed is its free order's, never a daily's.
 */
data class FreePool(val family: Family?, val pool: Pool)

/**
 * What a script is at a level (PLANNING.md §4.13): the keys, how many tiles a number has, the
 * attempts, the pools free play draws from, and in Factors' advanced level the bound every row
 * stays below (Open 19).
 *
 * @property tiles the lengths a hidden number can have: one in Factors and Digits, a range of
 *   numerals' lengths in Numerals.
 * @property pools in Digits the level's families in the week's order (PLANNING.md §6.2), taken in
 *   turn by free play; one pool in the other two scripts.
 * @property rowsBelow the number every row must stay below, or null when a row may be any choice of
 *   keys. Only Factors' advanced level has one: its six primes to 47 would otherwise reach
 *   10 779 215 329, and the value beside the row could not be read.
 */
class ScriptLevel internal constructor(
    val script: Script,
    val level: Level,
    val keys: List<Int>,
    val tiles: IntRange,
    val attempts: Int,
    pools: () -> List<FreePool>,
    val rowsBelow: Long? = null,
) {
    /** Computed when first asked for: a game played needs its keys, not every number of its level. */
    val pools: List<FreePool> by lazy(pools)

    /** The level's families in Digits, in the order free play takes them; empty in the other two scripts. */
    val families: List<Family> get() = pools.mapNotNull { it.family }

    /** The script as this level plays it: its keys, and the bound its rows stay below. */
    val numberScript: NumberScript = when (script) {
        Script.FACTORS ->
            if (keys == FactorsScript.DAILY_KEYS &&
                rowsBelow == null
            ) {
                FactorsScript.DAILY
            } else {
                FactorsScript(keys, rowsBelow)
            }

        Script.DIGITS -> DigitsScript

        Script.NUMERALS -> NumeralsScript
    }
}

/**
 * The three levels of each script (VISION §9, PLANNING.md §4.13, §6.6; Open 17 to 19, the owner's).
 * The daily is the intermediate level, always, and every rule of Phase 1 is that level's: its keys,
 * its attempts, its pools (with free orders of their own).
 *
 * The seeds are written out pool by pool, as the daily's are: a seed belongs to its order, never to
 * a place in a list, and none is a daily's, so free play never walks a daily's order.
 */
object Levels {
    /** Factors' advanced level: every row, as every number it hides, stays below this (Open 19). */
    const val FACTORS_ADVANCED_BELOW: Long = 100_000

    /** Numerals' base level gives an attempt more: four letters say less than five (Open 18). */
    const val NUMERALS_BASE_ATTEMPTS: Int = 5

    /** Factors' advanced level gives two more: six primes among fifteen ask up to seven (Open 18). */
    const val FACTORS_ADVANCED_ATTEMPTS: Int = 8

    private val levels: Map<Pair<Script, Level>, ScriptLevel> =
        Script.entries.flatMap { script -> Level.entries.map { level -> script to level } }
            .associateWith { (script, level) -> make(script, level) }

    /** What [script] is at [level]. */
    fun of(script: Script, level: Level): ScriptLevel = levels.getValue(script to level)

    /** The daily's: the intermediate level. */
    fun daily(script: Script): ScriptLevel = of(script, Level.INTERMEDIATE)

    private fun make(script: Script, level: Level): ScriptLevel = when (script) {
        Script.FACTORS -> factors(level)
        Script.DIGITS -> digits(level)
        Script.NUMERALS -> numerals(level)
    }

    private fun factors(level: Level): ScriptLevel = when (level) {
        Level.BASE -> {
            val keys = listOf(2, 3, 5, 7, 11)
            ScriptLevel(Script.FACTORS, level, keys, 4..4, Dailies.ATTEMPTS, {
                listOf(FreePool(null, Pool(111, Pools.products(keys, 4))))
            })
        }

        Level.INTERMEDIATE -> ScriptLevel(
            Script.FACTORS,
            level,
            FactorsScript.DAILY_KEYS,
            Pools.FACTORS_TILES..Pools.FACTORS_TILES,
            Dailies.ATTEMPTS,
            { listOf(FreePool(null, Pool(112, Pools.factors.numbers))) },
        )

        Level.ADVANCED -> {
            val keys = listOf(2, 3, 5, 7, 11, 13, 17, 19, 23, 29, 31, 37, 41, 43, 47)
            ScriptLevel(
                Script.FACTORS,
                level,
                keys,
                6..6,
                FACTORS_ADVANCED_ATTEMPTS,
                { listOf(FreePool(null, Pool(113, Pools.products(keys, 6, FACTORS_ADVANCED_BELOW)))) },
                rowsBelow = FACTORS_ADVANCED_BELOW,
            )
        }
    }

    private fun digits(level: Level): ScriptLevel {
        val tiles = if (level == Level.BASE) 3 else Pools.DIGITS_TILES
        val pools: () -> List<FreePool> = {
            freeSeeds(level).map { (family, seed) -> FreePool(family, Pool(seed, family.members(tiles))) }
        }
        return ScriptLevel(Script.DIGITS, level, DigitsScript.keys, tiles..tiles, Dailies.ATTEMPTS, pools)
    }

    /**
     * Each level's families of Digits with their free orders' seeds, in the week's order. The base
     * level keeps the multiples, whose refusals teach a division; the advanced level the three
     * families whose members cannot be told from their digits (Open 17).
     */
    private fun freeSeeds(level: Level): List<Pair<Family, Long>> = when (level) {
        Level.BASE -> listOf(
            Family.MULTIPLES_OF_9 to 211L,
            Family.MULTIPLES_OF_11 to 212L,
            Family.MULTIPLES_OF_7 to 213L,
            Family.MULTIPLES_OF_13 to 214L,
        )

        Level.INTERMEDIATE -> listOf(
            Family.MULTIPLES_OF_9 to 221L,
            Family.MULTIPLES_OF_11 to 222L,
            Family.MULTIPLES_OF_7 to 223L,
            Family.TRIANGULAR to 224L,
            Family.SQUARES to 225L,
            Family.MULTIPLES_OF_13 to 226L,
            Family.PRIMES to 227L,
        )

        Level.ADVANCED -> listOf(
            Family.MULTIPLES_OF_7 to 231L,
            Family.MULTIPLES_OF_13 to 232L,
            Family.PRIMES to 233L,
        )
    }

    private fun numerals(level: Level): ScriptLevel {
        val (letters, attempts, seed) = when (level) {
            Level.BASE -> Triple(4..4, NUMERALS_BASE_ATTEMPTS, 311L)
            Level.INTERMEDIATE -> Triple(Pools.NUMERALS_TILES, Dailies.NUMERALS_ATTEMPTS, 312L)
            Level.ADVANCED -> Triple(8..9, Dailies.NUMERALS_ATTEMPTS, 313L)
        }
        return ScriptLevel(Script.NUMERALS, level, NumeralsScript.keys, letters, attempts, {
            listOf(FreePool(null, Pool(seed, Pools.numerals(letters))))
        })
    }
}
