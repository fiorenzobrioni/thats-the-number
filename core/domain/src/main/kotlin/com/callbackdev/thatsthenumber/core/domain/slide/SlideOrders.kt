package com.callbackdev.thatsthenumber.core.domain.slide

import com.callbackdev.thatsthenumber.core.domain.daily.Dailies
import com.callbackdev.thatsthenumber.core.domain.daily.SeededRandom
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.SlidePuzzle
import com.callbackdev.thatsthenumber.core.model.SlideSetup
import com.callbackdev.thatsthenumber.core.model.SlideTiles
import java.time.LocalDate

/**
 * Slide's seeds and orders (PLANNING.md §6.1): Make the 256's tiles from `(601 << 32) + day`; the
 * Problems' and Quotients' files taken in orders, as Target's base pool is, each the places of its
 * file shuffled by Fisher–Yates with `SeededRandom(base)`. A day takes its order at `day` modulo the
 * file's size, a free one at `n` modulo it. The bases are frozen with the files, no base another's.
 */
object SlideOrders {
    /** Make the 256's base. */
    const val DAY_BASE: Long = 601

    private val orders: Map<Triple<SlideMode, Boolean, Level>, Lazy<List<Int>>> =
        listOf(SlideMode.PROBLEM, SlideMode.QUOTIENTS).flatMap { mode ->
            listOf(true, false).flatMap { daily -> Level.entries.map { Triple(mode, daily, it) } }
        }.associateWith { (mode, daily, level) ->
            lazy { SeededRandom(base(mode, daily, level)).shuffled(file(mode).all(level).indices.toList()) }
        }

    /** The seed of Make the 256 on [date]. */
    fun daySeed(date: LocalDate): Long = (DAY_BASE shl 32) + day(date)

    /**
     * The base of [mode]'s order at [level], a day's when [daily], else free play's: the Problems'
     * 611 to 613 and 621 to 623, Quotients' 631 to 633 and 641 to 643.
     */
    fun base(mode: SlideMode, daily: Boolean, level: Level): Long {
        val game = when (mode) {
            SlideMode.PROBLEM -> 610L
            SlideMode.QUOTIENTS -> 630L
            else -> throw IllegalArgumentException("$mode is not taken from a file")
        }
        return game + (if (daily) 0L else 10L) + level.ordinal + 1
    }

    /** The places of [mode]'s file at [level] in its order, a day's when [daily], else free play's. */
    fun order(mode: SlideMode, daily: Boolean, level: Level): List<Int> =
        orders[Triple(mode, daily, level)]?.value ?: throw IllegalArgumentException("$mode is not taken from a file")

    /** The place in its file of [mode]'s puzzle at [level] whose day (when [daily]) or count is [index]. */
    fun place(mode: SlideMode, daily: Boolean, level: Level, index: Long): Int {
        require(index >= 0) { "a day or a count is from 0" }
        val order = order(mode, daily, level)
        return order[(index % order.size).toInt()]
    }

    private fun day(date: LocalDate): Long {
        require(Dailies.has(date)) { "$date is before the first daily" }
        return Dailies.day(date)
    }

    /** The file [mode]'s puzzles come from. */

    internal fun file(mode: SlideMode): SlideFile<*> = when (mode) {
        SlideMode.PROBLEM -> Problems
        SlideMode.QUOTIENTS -> Quotients
        else -> throw IllegalArgumentException("$mode is not taken from a file")
    }
}

/**
 * Slide's games before their first push (PLANNING.md §4.10): the classic from its own seed, Make the
 * 256 and a day's three Problems and three boards from the date, a free one from its count.
 */
object SlideGames {
    /** A classic from [seed], drawn when it begins and stored with it. */
    fun classic(seed: Long): SlideSetup =
        SlideSetup(SlideMode.CLASSIC, level = null, date = null, place = null, puzzle = SlideTiles(seed))

    /** Make the 256 on [date]: the same tiles for everyone. */
    fun day(date: LocalDate): SlideSetup = SlideSetup(
        SlideMode.DAY,
        level = null,
        date = date,
        place = null,
        puzzle = SlideTiles(SlideOrders.daySeed(date)),
    )

    /** [mode]'s puzzle at [level] on [date]: a Problem or a board, the same for everyone. */
    fun daily(mode: SlideMode, level: Level, date: LocalDate): SlideSetup {
        require(Dailies.has(date)) { "$date is before the first daily" }
        return of(mode, level, date, SlideOrders.place(mode, daily = true, level, Dailies.day(date)))
    }

    /** [mode]'s [n]-th free puzzle at [level], from 0. */
    fun free(mode: SlideMode, level: Level, n: Long): SlideSetup =
        of(mode, level, null, SlideOrders.place(mode, daily = false, level, n))

    /** [mode]'s puzzle on line [place] of [level]'s file: what a game stored with its place is taken up from. */
    fun of(mode: SlideMode, level: Level, date: LocalDate?, place: Int): SlideSetup =
        SlideSetup(mode, level, date, place, SlideOrders.file(mode).at(level, place) as SlidePuzzle)
}
