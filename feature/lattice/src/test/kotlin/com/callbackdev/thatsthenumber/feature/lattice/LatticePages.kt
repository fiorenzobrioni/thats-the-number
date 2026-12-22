package com.callbackdev.thatsthenumber.feature.lattice

import com.callbackdev.thatsthenumber.core.domain.lattice.LatticeLadder
import com.callbackdev.thatsthenumber.core.model.LatticeStanding
import com.callbackdev.thatsthenumber.core.model.LatticeStatus
import com.callbackdev.thatsthenumber.core.model.Level

/** The ladder's moments, for the page's tests. */
internal object LatticePages {
    private var ids = 0L

    fun solved(number: Int, level: Level, place: Int, helps: Int = 0, at: Long = 1_000L + place): LatticeStanding =
        LatticeStanding(++ids, number, level, place, helps, LatticeStatus.SOLVED, at)

    fun underWay(number: Int, level: Level, place: Int, at: Long = 2_000L + place): LatticeStanding =
        LatticeStanding(++ids, number, level, place, 0, LatticeStatus.PLAYING, at)

    /** Opened, and no move on it. */
    fun opened(number: Int, level: Level, place: Int): LatticeStanding =
        LatticeStanding(++ids, number, level, place, 0, LatticeStatus.PLAYING, null)

    /** Every grid of [number], solved. */
    fun whole(number: Int): List<LatticeStanding> = LatticeLadder.levels(number).flatMap { level ->
        List(LatticeLadder.grids(number, level)) { solved(number, level, it) }
    }

    /**
     * The ladder half climbed, as the approved picture has it: 8 whole; of 12 at Intermediate twelve
     * solved, two of them with help, the seventh and the fifteenth under way, the seventh the last played.
     */
    fun half(): List<LatticeStanding> = whole(8) +
        (0..12).filter { it != 6 }.map {
            solved(12, Level.INTERMEDIATE, it, helps = if (it == 3 || it == 9) 1 else 0)
        } +
        underWay(12, Level.INTERMEDIATE, 14, at = 3_000) +
        underWay(12, Level.INTERMEDIATE, 6, at = 4_000) +
        opened(12, Level.INTERMEDIATE, 20)
}
