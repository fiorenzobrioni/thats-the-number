package com.callbackdev.thatsthenumber.core.domain.slide

import com.callbackdev.thatsthenumber.core.model.JoinRule

/**
 * Whether a Quotients board can still be emptied, judged by its tiles' values alone (PLANNING.md
 * §4.10; Open 76): any two may meet, wherever they stand. Two equal ones vanish, a divisor and its
 * multiple leave the quotient ([Slides.join]), until none is left or none can meet.
 *
 * What it refuses can never be emptied. What it allows may still be out of reach on the board, whose
 * places can keep two tiles apart for good: that is never said, since it is not sure.
 */
internal object Emptying {
    fun possible(tiles: List<Int>): Boolean = search(tiles.sorted(), HashSet())

    /** [tiles] sorted, so the same values reached two ways are searched once: [seen] holds the ones tried. */
    private fun search(tiles: List<Int>, seen: MutableSet<List<Int>>): Boolean {
        if (tiles.isEmpty()) return true
        if (tiles.size == 1 || !seen.add(tiles)) return false
        for (i in tiles.indices) {
            if (i > 0 && tiles[i] == tiles[i - 1]) continue
            for (j in i + 1 until tiles.size) {
                if (j > i + 1 && tiles[j] == tiles[j - 1]) continue
                val made = Slides.join(tiles[i], tiles[j], JoinRule.QUOTIENT) ?: continue
                val after = tiles.filterIndexedTo(ArrayList(tiles.size)) { k, _ -> k != i && k != j }
                if (made != 0) {
                    after += made
                    after.sort()
                }
                if (search(after, seen)) return true
            }
        }
        return false
    }
}
