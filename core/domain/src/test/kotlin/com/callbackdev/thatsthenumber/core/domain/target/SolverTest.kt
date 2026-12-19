package com.callbackdev.thatsthenumber.core.domain.target

import com.callbackdev.thatsthenumber.core.domain.Reference
import com.callbackdev.thatsthenumber.core.domain.write
import com.callbackdev.thatsthenumber.core.model.Equation
import com.callbackdev.thatsthenumber.core.model.Operation
import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertThrows
import org.junit.Test

class SolverTest {
    private val all = Operation.entries.toList()

    @Test
    fun `the help's ways are the reference's, and none where the reference has none`() {
        for ((numbers, target, way) in Reference.HELPS) {
            val found = Solver.shortest(numbers, target, numbers.size - 1, all)
            assertThat(found?.let(::write)).isEqualTo(way)
        }
    }

    @Test
    fun `a target already on the table is a way of no steps`() {
        assertThat(Solver.shortest(listOf(3, 7, 12), 7, 2, all)).isEmpty()
    }

    @Test
    fun `the shortest way is found before a longer one`() {
        // 6 x 4 = 24 in one step, though 3 + 1 = 4 and then 6 x 4 is longer.
        assertThat(Solver.shortest(listOf(3, 4, 6, 1), 24, 3, all)).hasSize(1)
        // 2 + 3 + 4 = 9 needs two steps: none of one.
        assertThat(Solver.shortest(listOf(2, 3, 4), 9, 1, all)).isNull()
        assertThat(Solver.shortest(listOf(2, 3, 4), 9, 2, all)?.let(::write)).isEqualTo("3 + 2 = 5; 5 + 4 = 9")
    }

    @Test
    fun `a way is written the larger number first, and never past the most steps asked`() {
        val way = checkNotNull(Solver.shortest(listOf(2, 9), 7, 1, all))
        assertThat(way).containsExactly(Equation(9, Operation.MINUS, 2, 7))
        assertThat(Solver.shortest(listOf(1, 2, 3, 4), 100, 3, all)).isNull()
        assertThat(Solver.shortest(listOf(1, 2, 3, 4), 24, 0, all)).isNull()
    }

    @Test
    fun `the level's operations alone - no division at the base level`() {
        assertThat(Solver.shortest(listOf(8, 2), 4, 1, all)?.let(::write)).isEqualTo("8 / 2 = 4")
        assertThat(Solver.shortest(listOf(8, 2), 4, 1, TargetLevel.BASE.operations)).isNull()
    }

    @Test
    fun `a multiplication or a division by 1, a zero and an inexact division are never steps of a way`() {
        assertThat(Solver.shortest(listOf(1, 5), 5, 1, all)).isEmpty()
        assertThat(Solver.shortest(listOf(1, 7), 8, 1, all)?.let(::write)).isEqualTo("7 + 1 = 8")
        assertThat(Solver.shortest(listOf(5, 5), 1, 1, all)?.let(::write)).isEqualTo("5 / 5 = 1")
        assertThat(Solver.shortest(listOf(7, 2), 3, 1, all)).isNull() // 7 / 2 is not whole
        assertThat(Solver.shortest(listOf(3, 3), 6, 1, all)?.let(::write)).isEqualTo("3 + 3 = 6")
    }

    @Test
    fun `a number below 1 is not a number of the game`() {
        assertThrows(IllegalArgumentException::class.java) { Solver.shortest(listOf(0, 4), 4, 1, all) }
    }
}
