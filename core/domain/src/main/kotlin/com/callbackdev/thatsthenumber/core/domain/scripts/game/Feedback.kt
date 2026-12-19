package com.callbackdev.thatsthenumber.core.domain.scripts.game

import com.callbackdev.thatsthenumber.core.model.scripts.Mark

/**
 * The marks (PLANNING.md §4.2): one algorithm for the three scripts, in two passes, repeats counted
 * and never guessed. First every tile equal to the hidden one in its place is right; then, left to
 * right, every other tile is elsewhere while the hidden row still holds an unmatched tile of its
 * kind, and absent otherwise.
 *
 * So against 2 · 3 · 3 · 7 · 11 the row 2 · 2 · 3 · 5 · 7 is right, absent, right, absent,
 * elsewhere: the second 2 has no 2 left to answer it.
 */
object Feedback {
    /** The mark of every tile of [row] against the [hidden] row. */
    fun marks(row: List<Int>, hidden: List<Int>): List<Mark> {
        require(row.size == hidden.size) { "a row is as long as the hidden one" }
        val marks = Array(row.size) { Mark.ABSENT }
        val unmatched = HashMap<Int, Int>()
        for (i in row.indices) {
            if (row[i] == hidden[i]) {
                marks[i] = Mark.RIGHT
            } else {
                unmatched.merge(hidden[i], 1, Int::plus)
            }
        }
        for (i in row.indices) {
            if (marks[i] == Mark.RIGHT) continue
            val left = unmatched[row[i]] ?: 0
            if (left > 0) {
                marks[i] = Mark.ELSEWHERE
                unmatched[row[i]] = left - 1
            }
        }
        return marks.asList()
    }

    /**
     * Each symbol's best mark over the [rows] played, as its key shows it: right over elsewhere
     * over absent. A key never played is not in the map.
     */
    fun keys(rows: List<List<Int>>, hidden: List<Int>): Map<Int, Mark> {
        val best = HashMap<Int, Mark>()
        for (row in rows) {
            val marks = marks(row, hidden)
            for (i in row.indices) {
                val current = best[row[i]]
                if (current == null || marks[i] > current) best[row[i]] = marks[i]
            }
        }
        return best
    }
}
