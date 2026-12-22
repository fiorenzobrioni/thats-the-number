package com.callbackdev.thatsthenumber.core.domain.lattice

import com.callbackdev.thatsthenumber.core.model.LatticeNumberRecords
import com.callbackdev.thatsthenumber.core.model.LatticeRecord
import com.callbackdev.thatsthenumber.core.model.LatticeRecords

/**
 * The Lattice's records (PLANNING.md §4.11; Open 96) from its counted [games], computed every time and
 * never kept as counters: a practice and a grid under way are never a [LatticeRecord].
 */
fun LatticeRecords.Companion.of(games: Collection<LatticeRecord>): LatticeRecords = LatticeRecords(
    numbers = LatticeLadder.NUMBERS.map { number ->
        val mine = games.filter { it.number == number }
        LatticeNumberRecords(
            number = number,
            grids = LatticeLadder.grids(number),
            solved = mine.size,
            withoutHelp = mine.count { it.withoutHelp },
        )
    },
    latest = games.maxWithOrNull(compareBy<LatticeRecord> { it.finishedAt }.thenBy { it.id })?.number,
)
