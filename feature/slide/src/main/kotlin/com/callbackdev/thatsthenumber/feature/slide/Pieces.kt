package com.callbackdev.thatsthenumber.feature.slide

import com.callbackdev.thatsthenumber.core.domain.slide.Slide
import com.callbackdev.thatsthenumber.core.domain.slide.SlidePlay
import com.callbackdev.thatsthenumber.core.domain.slide.Slides
import com.callbackdev.thatsthenumber.core.model.Push
import com.callbackdev.thatsthenumber.core.model.SlideBoard
import com.callbackdev.thatsthenumber.core.model.SlideSetup

/** A tile followed by what it is ([id]), wherever its pushes take it: in [cell], of [value]. */
data class Piece(val id: Int, val cell: Int, val value: Int)

/**
 * The board's tiles as things that last (PLANNING.md §7.25): the engine's board says what stands in
 * each cell, this says which tile it is, so that a tile slides and is never drawn anew in its new
 * place. A tile keeps its [Piece.id] until it joins; the tile a join makes and the one that enters
 * are new ones, numbered in the order they come, so the same pushes always number the same tiles.
 *
 * @property standing the tiles on the board, in the order they came.
 * @property leaving the tiles the last push took away, where they met: two joined into one, or a
 *   pair that vanished.
 * @property made the tiles the last push made, and [entered] the one that came after it.
 */
data class Pieces(
    val standing: List<Piece>,
    val leaving: List<Piece> = emptyList(),
    val made: Set<Int> = emptySet(),
    val entered: Int? = null,
    private val next: Int = standing.size,
) {
    /** The tiles after [play], a push from the board these stand on. */
    fun after(play: SlidePlay.Moved): Pieces {
        val to = play.pushed.slid.associate { it.from to it.to }
        // From the wall, as the engine meets them: of three equal tiles the two nearest it meet first.
        val order = Slides.lines.getValue(play.state.pushes.last()).flatten()
        val slid = standing.sortedBy { order.indexOf(it.cell) }.map { it.copy(cell = to.getValue(it.cell)) }
        // A cell may see a pair vanish and another tile come after it, so a tile leaves by the value
        // the join names, not by standing in its cell alone.
        val gone = LinkedHashSet<Piece>()
        for (join in play.pushed.joins) {
            for (value in listOf(join.first, join.second)) {
                gone += slid.first { it.cell == join.cell && it.value == value && it !in gone }
            }
        }
        var id = next
        val made = play.pushed.joins.filterNot { it.vanished }.map { Piece(id++, it.cell, it.made) }
        val entered = play.entered?.let { Piece(id++, it.cell, it.value) }
        val after = (slid - gone + made + listOfNotNull(entered)).sortedBy { it.id }
        check(after.size == play.state.board.tiles && after.all { play.state.board[it.cell] == it.value }) {
            "the tiles are the board's: $after on ${play.state.board}"
        }
        return Pieces(
            standing = after,
            leaving = gone.toList(),
            made = made.map { it.id }.toSet(),
            entered = entered?.id,
            next = id,
        )
    }

    /** The same tiles with nothing just done: a push taken back leaves no trace of the one before it. */
    fun atRest(): Pieces = copy(leaving = emptyList(), made = emptySet(), entered = null)

    companion object {
        /** The tiles of a [board] as it stands, taken up or begun. */
        fun of(board: SlideBoard): Pieces = Pieces(
            board.cells.indices.filter {
                board[it] != 0
            }.mapIndexed { id, cell -> Piece(id, cell, board[cell]) },
        )

        /**
         * The tiles of [setup] after [pushes], numbered from its start: what a push taken back needs,
         * where a tile that was there before it is the same one, back in its place.
         */
        fun replayed(setup: SlideSetup, pushes: List<Push>): Pieces {
            var state = Slide.start(setup)
            var pieces = of(state.board)
            for (push in pushes) {
                val play = Slide.push(state, push)
                check(play is SlidePlay.Moved) { "$push is no push of this game" }
                state = play.state
                pieces = pieces.after(play)
            }
            return pieces.atRest()
        }
    }
}
