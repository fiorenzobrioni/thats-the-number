package com.callbackdev.thatsthenumber.core.domain.scripts.game

import com.callbackdev.thatsthenumber.core.model.scripts.Mark
import com.callbackdev.thatsthenumber.core.model.scripts.Refusal

/**
 * The Hard option's rule (VISION §8, PLANNING.md §4.4): the clues found must be used. After a row is
 * played, a tile marked right stays in its place in every later row, and a symbol marked right or
 * elsewhere is held again, as many times as one row had it so marked. An absent tile may be played
 * again: Hard asks to use what was found, not to avoid what was not.
 *
 * The hidden number always keeps every requirement (a tile marked right is its own tile in its
 * place, and a row's marks never count a symbol more often than the hidden number holds it), so no
 * game in Hard is ever left without a row to play (Open 11).
 */
object Hard {
    /**
     * Why a well-written [row] breaks the rule after the [rows] already played against [hidden], or
     * null when it keeps it. The first requirement missed is said: the places left to right first
     * ([Refusal.MustBeAt]), then the symbols in their keys' order ([Refusal.MustHold]), which is
     * ascending in every script. A symbol's need is the most one row gave it, never a sum over rows.
     *
     * The rows are as they are arranged: in Factors a place is asked of the ascending row.
     */
    fun check(row: List<Int>, rows: List<List<Int>>, hidden: List<Int>): Refusal? {
        require(row.size == hidden.size) { "a row is as long as the hidden one" }
        val fixed = arrayOfNulls<Int>(hidden.size)
        val need = sortedMapOf<Int, Int>()
        for (played in rows) {
            val marks = Feedback.marks(played, hidden)
            val found = HashMap<Int, Int>()
            for (i in played.indices) {
                if (marks[i] == Mark.RIGHT) fixed[i] = played[i]
                if (marks[i].found) found.merge(played[i], 1, Int::plus)
            }
            for ((tile, times) in found) need.merge(tile, times, ::maxOf)
        }
        for (i in row.indices) {
            val tile = fixed[i] ?: continue
            if (row[i] != tile) return Refusal.MustBeAt(i, tile)
        }
        val held = row.groupingBy { it }.eachCount()
        for ((tile, times) in need) {
            if ((held[tile] ?: 0) < times) return Refusal.MustHold(tile, times)
        }
        return null
    }
}
