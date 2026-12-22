package com.callbackdev.thatsthenumber.core.domain.lattice

import com.callbackdev.thatsthenumber.core.model.Clash
import com.callbackdev.thatsthenumber.core.model.LatticeGrid
import com.callbackdev.thatsthenumber.core.model.LatticeLine.COLUMN
import com.callbackdev.thatsthenumber.core.model.LatticeLine.ROW
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Relation
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test

/**
 * What a grid is made of (PLANNING.md §4.11, §4.12's «The Lattice's borders»): the ladder, a number's
 * lines and borders, its shape, and the numbers that clash.
 */
class LatticesTest {
    /**
     * The first base grid of 12, with 3 given in cells 14 and 31:
     * ```
     *  1  4 12  3  6  2
     *  4  1  2 12  3  6
     *  6 12  3  4  2  1
     *  3  2  6  1 12  4
     * 12  6  4  2  1  3
     *  2  3  1  6  4 12
     * ```
     */
    private val grid = LatticeGrids.at(12, Level.BASE, 0)

    private fun clashes(vararg numbers: Pair<Int, Int>): List<Clash> {
        val on = Lattice.start(grid).numbers.toMutableList()
        for ((cell, number) in numbers) on[cell] = number
        return Clashes.of(grid, on)
    }

    @Test
    fun `the ladder is seven numbers and 780 grids, each at the levels it can have`() {
        assertThat(LatticeLadder.NUMBERS).containsExactly(8, 6, 12, 18, 24, 30, 36).inOrder()
        assertThat(LatticeLadder.GRIDS).isEqualTo(780)
        assertThat(LatticeLadder.levels(8)).containsExactly(Level.BASE, Level.INTERMEDIATE).inOrder()
        assertThat(LatticeLadder.levels(6)).containsExactly(Level.BASE)
        for (number in LatticeLadder.NUMBERS.drop(2)) {
            assertThat(LatticeLadder.levels(number)).containsExactlyElementsIn(Level.entries).inOrder()
            assertThat(LatticeLadder.grids(number)).isEqualTo(150)
        }
        assertThat(LatticeLadder.grids(8)).isEqualTo(20)
        assertThat(LatticeLadder.grids(8, Level.ADVANCED)).isEqualTo(0)
        assertThat(LatticeLadder.has(6, Level.BASE, 9)).isTrue()
        assertThat(LatticeLadder.has(6, Level.BASE, 10)).isFalse()
        assertThat(LatticeLadder.has(6, Level.INTERMEDIATE, 0)).isFalse()
        assertThat(LatticeLadder.has(12, Level.ADVANCED, -1)).isFalse()
        assertThat(LatticeLadder.has(16, Level.BASE, 0)).isFalse()
    }

    @Test
    fun `a number's sides and borders are the plan's`() {
        val borders = LatticeLadder.NUMBERS.associateWith { Lattices.of(it).side to Lattices.of(it).borders.size }
        assertThat(borders).containsExactly(
            8, 4 to 24, 6, 4 to 24, 12, 6 to 60, 18, 6 to 60, 24, 8 to 112, 30, 8 to 112, 36, 9 to 144,
        )
        val twelve = Lattices.of(12)
        assertThat(twelve.divisors).containsExactly(1, 2, 3, 4, 6, 12).inOrder()
        assertThat(twelve.borders.take(3))
            .containsExactly(LatticeBorder(0, 1), LatticeBorder(0, 6), LatticeBorder(1, 2)).inOrder()
        assertThat(twelve.borders.last()).isEqualTo(LatticeBorder(34, 35))
        assertThat(twelve.mates[7]).containsExactly(6, 8, 9, 10, 11, 1, 13, 19, 25, 31)
        assertThat(twelve.row(7) to twelve.column(7)).isEqualTo(1 to 1)
    }

    @Test
    fun `a border says which of the two divides, or that neither does`() {
        assertThat(Lattices.relation(2, 12)).isEqualTo(Relation.DIVIDES)
        assertThat(Lattices.relation(12, 2)).isEqualTo(Relation.DIVIDED)
        assertThat(Lattices.relation(4, 6)).isEqualTo(Relation.NEITHER)
        assertThat(Lattices.relation(6, 4)).isEqualTo(Relation.NEITHER)
        for (a in Lattices.of(8).divisors) {
            for (b in Lattices.of(8).divisors - a) assertThat(Lattices.relation(a, b)).isNotEqualTo(Relation.NEITHER)
        }
    }

    @Test
    fun `a grid holds each divisor once a row and once a column, or it is none of the number's`() {
        val frame = Lattices.of(12)
        assertThat(frame.holds(grid)).isTrue()
        // Two cells of a row exchanged: the rows still hold, two columns do not.
        val swapped = grid.solution.toMutableList().also {
            it[0] = grid.solution[1]
            it[1] = grid.solution[0]
        }
        assertThat(frame.holds(grid.copy(solution = swapped))).isFalse()
        val transposed = frame.cells.map { grid.solution[frame.column(it) * 6 + frame.row(it)] }
        assertThat(frame.holds(grid.copy(solution = transposed))).isTrue()
        assertThat(frame.holds(LatticeGrid(12, Level.BASE, 0, listOf(1, 2, 2, 1), emptySet()))).isFalse()
    }

    @Test
    fun `the keys stand in the number's shape, the reference's, each dividing those it should`() {
        for ((number, file) in LatticeReference.FILES) {
            val shape = KeyShape.of(number)
            assertWithMessage("$number").that(shape.rows.joinToString(" / ") { it.joinToString(" ") })
                .isEqualTo(file.keys)
            assertThat(shape.order.sorted()).isEqualTo(Lattices.of(number).divisors)
            for (row in shape.rows) {
                assertThat(row).hasSize(shape.columns)
                // With three primes a key divides the one below it, not always the one on its right.
                if (number != 30) row.zipWithNext().forEach { (left, right) -> assertThat(right % left).isEqualTo(0) }
            }
            shape.rows.zipWithNext().forEach { (above, below) ->
                above.zip(below).forEach { (up, down) -> assertThat(down % up).isEqualTo(0) }
            }
        }
    }

    @Test
    fun `a border with no sign clashes when one of the two divides the other, whichever comes first`() {
        // 3 and 2 stand in cells 18 and 19: no sign between them.
        assertThat(clashes(18 to 2, 19 to 4)).containsExactly(Clash.NoSign(divisor = 18, multiple = 19))
        assertThat(clashes(18 to 4, 19 to 2)).containsExactly(Clash.NoSign(divisor = 19, multiple = 18))
        assertThat(clashes(18 to 6, 19 to 4)).isEmpty()
        assertThat(clashes(18 to 4, 19 to 6)).isEmpty()
    }

    @Test
    fun `a sign clashes when it is turned the wrong way, and when neither divides the other`() {
        // 1 and 4 in cells 0 and 1: the first divides the second. 12 and 3 in cells 2 and 3: the second the first.
        assertThat(clashes(0 to 4, 1 to 2)).containsExactly(Clash.Sign(divisor = 0, multiple = 1))
        assertThat(clashes(0 to 4, 1 to 6)).containsExactly(Clash.Sign(divisor = 0, multiple = 1))
        assertThat(clashes(2 to 4, 3 to 12)).containsExactly(Clash.Sign(divisor = 3, multiple = 2))
        assertThat(clashes(0 to 2, 1 to 4)).isEmpty()
        // One above the other: 1 over 4 in cells 0 and 6.
        assertThat(clashes(0 to 12, 6 to 2)).containsExactly(Clash.Sign(divisor = 0, multiple = 6))
    }

    @Test
    fun `a number twice in a row or a column clashes, with a given one too, and two neighbours alike once`() {
        assertThat(clashes(12 to 3)).containsExactly(Clash.Twice(ROW, 3, setOf(12, 14)))
        assertThat(clashes(1 to 3)).containsExactly(Clash.Twice(COLUMN, 3, setOf(1, 31)))
        assertThat(clashes(0 to 6, 3 to 6, 5 to 6)).contains(Clash.Twice(ROW, 6, setOf(0, 3, 5)))
        // 2 beside 2: a number divides itself, so the border is not said to be wrong.
        assertThat(clashes(0 to 2, 1 to 2)).containsExactly(Clash.Twice(ROW, 2, setOf(0, 1)))
    }

    @Test
    fun `every clash is told at once, and each goes when one of its numbers does`() {
        val all = listOf(16 to 3, 1 to 3, 0 to 12, 18 to 2, 19 to 4)
        assertThat(clashes(*all.toTypedArray())).containsExactly(
            Clash.Twice(ROW, 3, setOf(14, 16)),
            Clash.Twice(COLUMN, 3, setOf(1, 31)),
            Clash.Sign(divisor = 0, multiple = 1),
            Clash.NoSign(divisor = 18, multiple = 19),
        ).inOrder()
        assertThat(clashes(*(all - (16 to 3)).toTypedArray())).hasSize(3)
        assertThat(clashes(*(all - (1 to 3)).toTypedArray())).hasSize(2)
        assertThat(clashes(*(all - (18 to 2)).toTypedArray())).doesNotContain(Clash.NoSign(18, 19))
        assertThat(clashes(*(all - (19 to 4)).toTypedArray())).doesNotContain(Clash.NoSign(18, 19))
        assertThat(Clashes.of(grid, grid.solution)).isEmpty()
    }
}
