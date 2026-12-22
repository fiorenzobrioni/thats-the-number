package com.callbackdev.thatsthenumber.core.domain.lattice

import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Level.ADVANCED
import com.callbackdev.thatsthenumber.core.model.Level.BASE
import com.callbackdev.thatsthenumber.core.model.Level.INTERMEDIATE
import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertThrows
import org.junit.Test

/** The grid that comes after one solved (PLANNING.md §7.29), along the ladder. */
class LatticeLadderTest {
    private fun rung(number: Int, level: Level): Set<LatticeSpot> =
        List(LatticeLadder.grids(number, level)) { LatticeSpot(number, level, it) }.toSet()

    private fun number(number: Int): Set<LatticeSpot> = LatticeLadder.levels(number).flatMap {
        rung(number, it)
    }.toSet()

    private val whole = LatticeLadder.NUMBERS.flatMap(::number).toSet()

    @Test
    fun `the first not solved after it, then from the start`() {
        val from = LatticeSpot(12, INTERMEDIATE, 6)
        assertThat(LatticeLadder.next(from, setOf(from))).isEqualTo(LatticeSpot(12, INTERMEDIATE, 7))
        val on = setOf(from, LatticeSpot(12, INTERMEDIATE, 7), LatticeSpot(12, INTERMEDIATE, 8))
        assertThat(LatticeLadder.next(from, on)).isEqualTo(LatticeSpot(12, INTERMEDIATE, 9))
        val last = LatticeSpot(12, INTERMEDIATE, 49)
        assertThat(LatticeLadder.next(last, setOf(last, LatticeSpot(12, INTERMEDIATE, 0))))
            .isEqualTo(LatticeSpot(12, INTERMEDIATE, 1))
    }

    @Test
    fun `then the number's next level, then the ladder's next number at the level played, or its highest`() {
        assertThat(LatticeLadder.next(LatticeSpot(8, BASE, 3), rung(8, BASE)))
            .isEqualTo(LatticeSpot(8, INTERMEDIATE, 0))
        assertThat(LatticeLadder.next(LatticeSpot(8, INTERMEDIATE, 3), number(8))).isEqualTo(LatticeSpot(6, BASE, 0))
        assertThat(LatticeLadder.next(LatticeSpot(12, ADVANCED, 3), number(12)))
            .isEqualTo(LatticeSpot(18, ADVANCED, 0))
        assertThat(LatticeLadder.next(LatticeSpot(12, ADVANCED, 3), number(12) + rung(18, ADVANCED)))
            .isEqualTo(LatticeSpot(18, BASE, 0))
    }

    @Test
    fun `past the ladder's end it goes round, and only a ladder whole has none`() {
        val from = LatticeSpot(36, ADVANCED, 49)
        assertThat(LatticeLadder.next(from, number(36))).isEqualTo(LatticeSpot(8, INTERMEDIATE, 0))
        val behind = LatticeSpot(36, BASE, 17)
        assertThat(LatticeLadder.next(from, whole - behind)).isEqualTo(behind)
        assertThat(LatticeLadder.next(from, whole)).isNull()
        assertThrows(IllegalArgumentException::class.java) {
            LatticeLadder.next(LatticeSpot(6, ADVANCED, 0), emptySet())
        }
    }

    @Test
    fun `every grid is reached, one after another, from the first`() {
        var at = LatticeSpot(8, BASE, 0)
        val solved = mutableSetOf(at)
        while (true) {
            at = LatticeLadder.next(at, solved) ?: break
            assertThat(solved.add(at)).isTrue()
        }
        assertThat(solved).hasSize(LatticeLadder.GRIDS)
    }

    @Test
    fun `another number keeps the level where it has it, else its highest`() {
        assertThat(LatticeLadder.nearest(36, INTERMEDIATE)).isEqualTo(INTERMEDIATE)
        assertThat(LatticeLadder.nearest(8, ADVANCED)).isEqualTo(INTERMEDIATE)
        assertThat(LatticeLadder.nearest(6, ADVANCED)).isEqualTo(BASE)
    }
}
