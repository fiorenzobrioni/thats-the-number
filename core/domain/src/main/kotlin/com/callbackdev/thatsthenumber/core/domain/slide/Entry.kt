package com.callbackdev.thatsthenumber.core.domain.slide

import com.callbackdev.thatsthenumber.core.domain.daily.SeededRandom
import com.callbackdev.thatsthenumber.core.model.Push
import com.callbackdev.thatsthenumber.core.model.SlideBoard

/** A tile that entered: its [value] in its [cell]. */
data class Entered(val cell: Int, val value: Int)

/**
 * Where a tile enters after a push that changed the board (PLANNING.md §4.10), by mode: [drawn] in
 * the classic and Make the 256, [opposite] in a Problem; in Quotients none does.
 */
object Entry {
    /** Draws a tile takes: its cell, then its value. */
    const val DRAWS: Long = 2

    /**
     * The [n]-th tile drawn from [seed], counted from 0, on [board]: the cell is
     * `empties[nextInt(count)]` among the empty cells in reading order, then the value a 4 when
     * `nextInt(10)` is 0, else a 2. Two draws a tile whatever came before, so the n-th tile is drawn
     * n-th and the same pushes give the same game on every phone.
     *
     * @throws IllegalArgumentException on a full board: a push that changed the board leaves a cell.
     */
    fun drawn(board: SlideBoard, seed: Long, n: Int): Entered {
        require(n >= 0) { "tiles are counted from 0" }
        val empties = board.empties
        require(empties.isNotEmpty()) { "no tile enters a full board" }
        val random = SeededRandom.skipping(seed, DRAWS * n)
        val cell = empties[random.nextInt(empties.size)]
        val value = if (random.nextInt(FOUR_IN) == 0) 4 else 2
        return Entered(cell, value)
    }

    /**
     * The edge the tiles left after [push], read from the top or from the left: pushed left, the
     * right column; right, the left column; up, the bottom row; down, the top row.
     */
    fun edge(push: Push): List<Int> = Slides.lines.getValue(push).map { it.last() }

    /**
     * The cell a Problem's next tile enters after [push] made [board]: the first free cell of [edge].
     *
     * @throws IllegalArgumentException when the edge is full, which a push that changed the board
     *   never leaves: a line that changed lost a tile or closed a gap.
     */
    fun opposite(board: SlideBoard, push: Push): Int =
        edge(push).firstOrNull { board[it] == 0 } ?: throw IllegalArgumentException("$push left no free cell on $board")

    /** One tile in ten drawn is a 4. */
    private const val FOUR_IN = 10
}
