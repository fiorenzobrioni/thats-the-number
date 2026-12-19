package com.callbackdev.thatsthenumber.core.domain.level

import com.callbackdev.thatsthenumber.core.domain.Reference
import com.callbackdev.thatsthenumber.core.domain.target.Target
import com.callbackdev.thatsthenumber.core.domain.target.TargetPool
import com.callbackdev.thatsthenumber.core.domain.write
import com.callbackdev.thatsthenumber.core.domain.writeClues
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.RiddlePuzzle
import com.callbackdev.thatsthenumber.core.model.TargetPuzzle
import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertThrows
import org.junit.Test

class FreePlayTest {
    @Test
    fun `the first three free Targets of each level are the reference's`() {
        for ((level, cases) in Reference.FREE_TARGETS) {
            cases.forEachIndexed { n, expected ->
                val setup = FreePlay.setup(GameKind.TARGET, level, n)
                assertThat(setup.mode).isEqualTo(GameMode.FREE)
                assertThat(setup.date).isNull()
                assertThat(setup.dailyNumber).isNull()
                val puzzle = setup.puzzle as TargetPuzzle
                assertThat(puzzle.numbers to puzzle.target).isEqualTo(expected.numbers to expected.target)
                assertThat(Target.shortestWay(setup)?.let(::write)).isEqualTo(expected.way)
            }
        }
    }

    @Test
    fun `the first three free riddles of each level are the reference's`() {
        for ((level, cases) in Reference.FREE_RIDDLES) {
            cases.forEachIndexed { n, expected ->
                val puzzle = FreePlay.setup(GameKind.RIDDLE, level, n).puzzle as RiddlePuzzle
                assertThat(puzzle.number).isEqualTo(expected.number)
                assertThat(writeClues(puzzle.clues)).isEqualTo(expected.clues)
            }
        }
    }

    @Test
    fun `the base level's free order goes round - game 6334 is game 0's puzzle`() {
        val first = FreePlay.setup(GameKind.TARGET, Level.BASE, 0).puzzle
        assertThat(FreePlay.setup(GameKind.TARGET, Level.BASE, TargetPool.puzzles.size).puzzle).isEqualTo(first)
        assertThat(FreePlay.setup(GameKind.TARGET, Level.BASE, 1).puzzle).isNotEqualTo(first)
    }

    @Test
    fun `a free game is counted from 0, and the same n is the same game at every call`() {
        assertThrows(IllegalArgumentException::class.java) { FreePlay.setup(GameKind.RIDDLE, Level.BASE, -1) }
        assertThat(
            FreePlay.setup(GameKind.RIDDLE, Level.ADVANCED, 7),
        ).isEqualTo(FreePlay.setup(GameKind.RIDDLE, Level.ADVANCED, 7))
    }
}
