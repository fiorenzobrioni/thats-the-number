package com.callbackdev.thatsthenumber.core.domain.riddle

import com.callbackdev.thatsthenumber.core.domain.daily.SeededRandom
import com.callbackdev.thatsthenumber.core.model.Clue
import com.callbackdev.thatsthenumber.core.model.RiddlePuzzle
import java.math.BigInteger
import java.util.concurrent.ConcurrentHashMap

/**
 * The Riddle's generator (PLANNING.md §4.3): from a seed, a hidden number and its clues, the same on
 * every phone and in every version until Phase 8, when it is pinned for good (§6.3).
 *
 * Draws until a draw passes. A draw takes the hidden number, then each clue in turn among the
 * options: the catalog's clues true of the number, not given yet, within their group's limit, that
 * keep fewer candidates than there are; the last clue must keep exactly one, every other at least
 * two and at most 85%. The options are sorted by how far each is from the ideal, which keeps
 * candidates^((left − 1)/left), compared exactly, the catalog's order kept among equals; the clue
 * given is one of the first three, drawn.
 *
 * So all the clues together leave the number alone, and every clue before the last leaves two at
 * least: the last attempt can always be right, whatever was played before.
 */
object RiddleGenerator {
    /** A riddle made, and how many [draws] it took. */
    data class Made(val puzzle: RiddlePuzzle, val draws: Int)

    fun make(rules: RiddleLevel, seed: Long): Made {
        val random = SeededRandom(seed)
        val everything = rules.range.toList()
        var draws = 0
        while (true) {
            draws++
            val n = rules.range.first + random.nextInt(rules.range.last - rules.range.first + 1)
            val clues = draw(n, rules, everything, random) ?: continue
            return Made(RiddlePuzzle(n, clues), draws)
        }
    }

    private class Option(val clue: Clue, val kept: List<Int>)

    private fun draw(n: Int, rules: RiddleLevel, everything: List<Int>, random: SeededRandom): List<Clue>? {
        val catalog = Clues.catalog(n, rules)
        var candidates = everything
        val given = ArrayList<Clue>()
        val groups = HashMap<Clues.Group, Int>()
        for (slot in 0 until rules.clues) {
            val last = slot == rules.clues - 1
            val left = rules.clues - slot
            val options = ArrayList<Option>()
            for (clue in catalog) {
                val group = Clues.group(clue)
                if (clue in given || (groups[group] ?: 0) >= group.most) continue
                val truth = truth(clue, rules)
                val kept = candidates.filter { truth[it - rules.range.first] }
                val fits = if (last) kept.size == 1 else kept.size >= 2 && 20 * kept.size <= 17 * candidates.size
                if (fits) options += Option(clue, kept)
            }
            if (options.isEmpty()) return null
            val count = candidates.size
            // Nearest the ideal first; the catalog's order breaks a tie (a stable sort).
            val sorted = options.sortedWith { a, b ->
                compare(farther(a.kept.size, left, count), farther(b.kept.size, left, count))
            }
            val chosen = sorted[random.nextInt(minOf(3, sorted.size))]
            given += chosen.clue
            groups.merge(Clues.group(chosen.clue), 1, Int::plus)
            candidates = chosen.kept
        }
        return given
    }

    /** Whether each number of the range holds [clue]: worked out once, since a draw asks it again and again. */
    private fun truth(clue: Clue, rules: RiddleLevel): BooleanArray = tables.getOrPut(rules.range to clue) {
        BooleanArray(rules.range.count()) {
            Clues.holds(
                clue,
                rules.range.first + it,
            )
        }
    }

    private val tables = ConcurrentHashMap<Pair<IntRange, Clue>, BooleanArray>()

    /**
     * How far a clue keeping [kept] of [candidates] with [left] clues to come is from the ideal, a
     * fraction (numerator, denominator) at least 1: kept^left against candidates^(left − 1).
     */
    private fun farther(kept: Int, left: Int, candidates: Int): Pair<BigInteger, BigInteger> {
        val a = BigInteger.valueOf(kept.toLong()).pow(left)
        val b = BigInteger.valueOf(candidates.toLong()).pow(left - 1)
        return if (a >= b) a to b else b to a
    }

    private fun compare(x: Pair<BigInteger, BigInteger>, y: Pair<BigInteger, BigInteger>): Int =
        (x.first * y.second).compareTo(y.first * x.second)
}
