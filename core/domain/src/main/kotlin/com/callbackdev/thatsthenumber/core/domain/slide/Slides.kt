package com.callbackdev.thatsthenumber.core.domain.slide

import com.callbackdev.thatsthenumber.core.model.JoinRule
import com.callbackdev.thatsthenumber.core.model.Push
import com.callbackdev.thatsthenumber.core.model.SlideBoard

/** Where a tile of the board before a push went: [from] its cell, [to] the cell it stopped, joined or vanished in. */
data class Slid(val from: Int, val to: Int)

/**
 * Two tiles that met in a push, in [cell]: [first] the one nearer the wall, [second] the one that
 * came to it, and what they [made], 0 when they vanished.
 */
data class Join(val cell: Int, val first: Int, val second: Int, val made: Int) {
    val vanished: Boolean get() = made == 0
}

/**
 * What a push did (PLANNING.md §4.10): the [board] after it, before any tile enters; where every
 * tile went, in the reading order of the board before; the joins, line by line from the wall; the
 * sum of the tiles [made]; and whether the board [changed]. A push that changes nothing is no move.
 */
data class Pushed(
    val board: SlideBoard,
    val slid: List<Slid>,
    val joins: List<Join>,
    val made: Int,
    val changed: Boolean,
)

/**
 * The push (PLANNING.md §4.10), under either rule. Every tile goes as far as it can toward the wall,
 * line by line, the cell nearest the wall first. Two tiles that meet are joined by the rule; a tile
 * joins once a push, and a tile made by a join never joins again in the same push. Under
 * [JoinRule.QUOTIENT] a pair that vanishes leaves room, so the tile behind it meets the one before
 * the pair in the same push.
 */
object Slides {
    /**
     * Each push's four lines, each its four cells from the wall: pushed left, a row from its left
     * cell; up, a column from its top; right, a row from its right cell; down, a column from its foot.
     */
    val lines: Map<Push, List<List<Int>>> = Push.entries.associateWith { push ->
        (0 until SlideBoard.SIDE).map { line ->
            (0 until SlideBoard.SIDE).map { k ->
                val far = SlideBoard.SIDE - 1 - k
                when (push) {
                    Push.LEFT -> line * SlideBoard.SIDE + k
                    Push.RIGHT -> line * SlideBoard.SIDE + far
                    Push.UP -> k * SlideBoard.SIDE + line
                    Push.DOWN -> far * SlideBoard.SIDE + line
                }
            }
        }
    }

    /**
     * [board] pushed toward [push]'s wall under [rule].
     *
     * @throws ArithmeticException for a sum past an `Int`, which a board of sixteen never reaches.
     */
    fun push(board: SlideBoard, push: Push, rule: JoinRule): Pushed {
        val out = IntArray(SlideBoard.CELLS)
        val to = IntArray(SlideBoard.CELLS) { -1 }
        val joins = ArrayList<Join>()
        var made = 0
        for (cells in lines.getValue(push)) {
            // The tiles settled from the wall: their values, and whether each was made in this push.
            val stack = ArrayList<Int>(SlideBoard.SIDE)
            val joined = ArrayList<Boolean>(SlideBoard.SIDE)
            for (cell in cells) {
                val value = board[cell]
                if (value == 0) continue
                val last = stack.lastIndex
                val result = if (last >= 0 && !joined[last]) join(stack[last], value, rule) else null
                when {
                    result == null -> {
                        stack += value
                        joined += false
                        to[cell] = cells[stack.lastIndex]
                    }

                    result == 0 -> {
                        to[cell] = cells[last]
                        joins += Join(cells[last], stack[last], value, 0)
                        stack.removeAt(last)
                        joined.removeAt(last)
                    }

                    else -> {
                        to[cell] = cells[last]
                        joins += Join(cells[last], stack[last], value, result)
                        stack[last] = result
                        joined[last] = true
                        made = Math.addExact(made, result)
                    }
                }
            }
            stack.forEachIndexed { k, value -> out[cells[k]] = value }
        }
        val slid = board.cells.indices.filter { board[it] != 0 }.map { Slid(it, to[it]) }
        val changed = joins.isNotEmpty() || slid.any { it.from != it.to }
        return Pushed(SlideBoard(out.toList()), slid, joins, made, changed)
    }

    /** Whether any push changes [board] under [rule]. */
    fun anyMove(board: SlideBoard, rule: JoinRule): Boolean = Push.entries.any { push(board, it, rule).changed }

    /**
     * What [first], settled nearer the wall, and [second], coming to it, become: a tile, 0 when they
     * vanish, null when they stay apart.
     */
    fun join(first: Int, second: Int, rule: JoinRule): Int? = when (rule) {
        JoinRule.SUM -> if (first == second) Math.addExact(first, second) else null

        JoinRule.QUOTIENT -> when {
            first == second -> 0
            first % second == 0 -> first / second
            second % first == 0 -> second / first
            else -> null
        }
    }
}
