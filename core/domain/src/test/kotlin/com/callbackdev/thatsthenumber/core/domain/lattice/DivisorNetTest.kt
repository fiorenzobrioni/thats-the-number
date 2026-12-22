package com.callbackdev.thatsthenumber.core.domain.lattice

import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test

/** The figure of a number's divisors (PLANNING.md §7.29), written out by hand, then checked by what it means. */
class DivisorNetTest {
    @Test
    fun `8 is a chain, each dividing all those after it`() {
        val net = DivisorNet.of(8)
        assertThat(net.columns).containsExactly(listOf(1), listOf(2), listOf(4), listOf(8)).inOrder()
        assertThat(net.lines).containsExactly(1 to 2, 2 to 4, 4 to 8)
        assertThat(net.apart).isNull()
    }

    @Test
    fun `12 is a ladder`() {
        val net = DivisorNet.of(12)
        assertThat(net.columns).containsExactly(listOf(1), listOf(2, 3), listOf(4, 6), listOf(12)).inOrder()
        assertThat(net.lines).containsExactly(1 to 2, 1 to 3, 2 to 4, 2 to 6, 3 to 6, 4 to 12, 6 to 12)
        assertThat(net.apart).isEqualTo(2 to 3)
    }

    @Test
    fun `30 is a cube, 36 a square net`() {
        val cube = DivisorNet.of(30)
        assertThat(cube.columns).containsExactly(listOf(1), listOf(2, 3, 5), listOf(6, 10, 15), listOf(30)).inOrder()
        assertThat(cube.lines).hasSize(12)
        val square = DivisorNet.of(36)
        assertThat(square.columns)
            .containsExactly(listOf(1), listOf(2, 3), listOf(4, 6, 9), listOf(12, 18), listOf(36)).inOrder()
        assertThat(square.lines).hasSize(12)
    }

    @Test
    fun `on every number of the ladder, a multiple is one reached along the lines, and no other is`() {
        for (number in LatticeLadder.NUMBERS) {
            val net = DivisorNet.of(number)
            assertThat(net.columns.flatten()).containsExactlyElementsIn(Lattices.of(number).divisors)
            fun reached(from: Int): Set<Int> =
                net.lines.filter { it.first == from }.flatMap { reached(it.second) + it.second }.toSet()
            for (first in net.columns.flatten()) {
                assertWithMessage("$first on $number").that(reached(first))
                    .containsExactlyElementsIn(net.columns.flatten().filter { it > first && it % first == 0 })
            }
            net.apart?.let { (first, second) -> assertThat(second % first).isNotEqualTo(0) }
        }
    }
}
