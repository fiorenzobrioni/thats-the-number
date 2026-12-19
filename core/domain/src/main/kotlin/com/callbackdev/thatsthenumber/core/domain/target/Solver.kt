package com.callbackdev.thatsthenumber.core.domain.target

import com.callbackdev.thatsthenumber.core.model.Equation
import com.callbackdev.thatsthenumber.core.model.Operation

/**
 * The search for a shortest way to a target (PLANNING.md §4.2): what gives the help, checks a
 * puzzle and shows a shortest way at the end.
 *
 * Written so that two implementations find the same way, the reference's among them
 * (`tools/reference/games.py`): the numbers in ascending order; depth by depth; at each depth, depth
 * first over the pairs of places `i < j` in order, the smaller number `numbers[i]` and the larger
 * `numbers[j]`, and for each pair the operations in the order + − × ÷, a multiplication or division
 * by 1 skipped, a subtraction of equals and an inexact division skipped; the rest and the result,
 * in ascending order, searched one depth down unless the same list was searched at the same depth
 * in this pass. The first way found is the way.
 */
object Solver {
    /**
     * A shortest way from [numbers] to [target] in [most] steps at the most, with [operations]
     * alone; an empty way when the target is among the numbers; null when none reaches it.
     */
    fun shortest(numbers: List<Int>, target: Int, most: Int, operations: List<Operation>): List<Equation>? {
        require(numbers.all { it >= 1 }) { "numbers above zero" }
        if (target in numbers) return emptyList()
        val sorted = numbers.sorted()
        val ops = Operation.entries.filter { it in operations }
        for (depth in 1..minOf(most, sorted.size - 1)) {
            search(sorted, target, depth, ops, HashSet())?.let { return it }
        }
        return null
    }

    /** Whether a way of [most] steps at the most reaches [target]. */
    fun reaches(numbers: List<Int>, target: Int, most: Int, operations: List<Operation>): Boolean =
        shortest(numbers, target, most, operations) != null

    private fun search(
        numbers: List<Int>,
        target: Int,
        depth: Int,
        operations: List<Operation>,
        seen: MutableSet<Pair<Int, List<Int>>>,
    ): List<Equation>? {
        val n = numbers.size
        for (i in 0 until n) {
            for (j in i + 1 until n) {
                val smaller = numbers[i]
                val larger = numbers[j]
                for (operation in operations) {
                    if ((operation == Operation.TIMES || operation == Operation.DIVIDED) && smaller == 1) continue
                    val made = equationOf(larger, operation, smaller) ?: continue
                    if (made.result == target) return listOf(made)
                    if (depth > 1) {
                        val after = ArrayList<Int>(n - 1)
                        for (k in 0 until n) if (k != i && k != j) after += numbers[k]
                        after += made.result
                        after.sort()
                        if (!seen.add(depth to after)) continue
                        val tail = search(after, target, depth - 1, operations, seen)
                        if (tail != null) return listOf(made) + tail
                    }
                }
            }
        }
        return null
    }
}
