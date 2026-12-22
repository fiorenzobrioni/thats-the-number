package com.callbackdev.thatsthenumber.core.domain.target

import com.callbackdev.thatsthenumber.core.domain.Reference
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.google.common.truth.Truth.assertThat
import org.junit.Test

/**
 * Target's base pool and its two orders (PLANNING.md §4.2, §6.2).
 * From 1.0.0 what is pinned here is fixed for good (PLANNING.md §6.3): see `ContractTest`.
 */
class TargetPoolTest {
    private val pool = TargetPool.puzzles

    @Test
    fun `the base pool is the reference's - its size, its ends and its checksum`() {
        assertThat(pool).hasSize(Reference.POOL_SIZE)
        assertThat(pool.first().numbers to pool.first().target).isEqualTo(Reference.POOL_FIRST)
        assertThat(pool.last().numbers to pool.last().target).isEqualTo(Reference.POOL_LAST)
        val checksum = pool.withIndex().sumOf { (i, puzzle) ->
            val (a, b, c, d) = puzzle.numbers
            (i + 1L) * (((((a * 10L + b) * 10 + c) * 10 + d) * 100) + puzzle.target)
        }
        assertThat(checksum).isEqualTo(Reference.POOL_CHECKSUM)
    }

    @Test
    fun `every base puzzle's shortest way takes exactly two steps, with the base level's operations`() {
        val rules = TargetLevel.BASE
        for (puzzle in pool) {
            assertThat(puzzle.numbers).hasSize(4)
            assertThat(puzzle.numbers).isInOrder()
            assertThat(puzzle.numbers.all { it in 1..9 }).isTrue()
            assertThat(puzzle.target).isIn(rules.targets)
            assertThat(puzzle.target).isNotIn(puzzle.numbers)
            assertThat(Solver.reaches(puzzle.numbers, puzzle.target, 1, rules.operations)).isFalse()
            assertThat(Solver.shortest(puzzle.numbers, puzzle.target, 2, rules.operations)).hasSize(2)
        }
    }

    @Test
    fun `the orders are the reference's, each place once`() {
        assertThat(TargetPool.dailyOrder.take(5)).isEqualTo(Reference.DAILY_ORDER_FIRST)
        assertThat(TargetPool.freeOrder.take(5)).isEqualTo(Reference.FREE_ORDER_FIRST)
        assertThat(
            TargetPool.dailyOrder.withIndex().sumOf { (i, v) ->
                (i + 1L) * v
            },
        ).isEqualTo(Reference.DAILY_ORDER_CHECKSUM)
        assertThat(
            TargetPool.freeOrder.withIndex().sumOf { (i, v) ->
                (i + 1L) * v
            },
        ).isEqualTo(Reference.FREE_ORDER_CHECKSUM)
        assertThat(TargetPool.dailyOrder.sorted()).isEqualTo(pool.indices.toList())
        assertThat(TargetPool.freeOrder.sorted()).isEqualTo(pool.indices.toList())
    }

    @Test
    fun `the order's last day, and the first of its second round, which is the first day's puzzle`() {
        val size = Reference.POOL_SIZE.toLong()
        assertThat(TargetPool.at(GameMode.DAILY, size - 1)).isEqualTo(pool[TargetPool.dailyOrder.last()])
        assertThat(TargetPool.at(GameMode.DAILY, size)).isEqualTo(TargetPool.at(GameMode.DAILY, 0))
        assertThat(TargetPool.at(GameMode.FREE, size + 2)).isEqualTo(TargetPool.at(GameMode.FREE, 2))
    }

    @Test
    fun `seventeen years of days before a base puzzle comes back`() {
        assertThat(Reference.POOL_SIZE / 365).isEqualTo(17)
    }
}
