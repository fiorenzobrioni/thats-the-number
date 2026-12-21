package com.callbackdev.thatsthenumber.feature.game.target

import com.callbackdev.thatsthenumber.core.data.SavedGame
import com.callbackdev.thatsthenumber.core.designsystem.page.WhatNext
import com.callbackdev.thatsthenumber.core.domain.target.Target
import com.callbackdev.thatsthenumber.core.model.Equation
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Operation
import com.callbackdev.thatsthenumber.core.model.TargetState
import com.callbackdev.thatsthenumber.feature.game.Said
import com.callbackdev.thatsthenumber.feature.game.nearestToPlay
import com.callbackdev.thatsthenumber.feature.game.target.Targets.DAY
import com.callbackdev.thatsthenumber.feature.game.target.Targets.daily
import com.callbackdev.thatsthenumber.feature.game.target.Targets.free
import com.callbackdev.thatsthenumber.feature.game.target.Targets.intermediateWon
import com.callbackdev.thatsthenumber.feature.game.target.Targets.refusal
import com.callbackdev.thatsthenumber.feature.game.target.Targets.start
import com.callbackdev.thatsthenumber.feature.game.target.Targets.step
import com.google.common.truth.Truth.assertThat
import org.junit.Test

/** Target's page as one state (PLANNING.md §7.3, §7.5), at the three levels, from the days' own games. */
class TargetUiStateTest {
    @Test
    fun `the day's three games, as the page opens them`() {
        val base = TargetUiState.of(start(Level.BASE))
        assertThat(base.target).isEqualTo(13)
        assertThat(base.tiles.map { it.value }).containsExactly(3, 4, 4, 8).inOrder()
        assertThat(base.tiles.map { it.key }).containsExactly("n0", "n1", "n2", "n3").inOrder()
        assertThat(base.operations).containsExactly(Operation.PLUS, Operation.MINUS, Operation.TIMES).inOrder()
        assertThat(base.line).isNull()
        assertThat(base.hasSteps).isFalse()
        assertThat(base.daily).isTrue()
        assertThat(base.end).isNull()

        val intermediate = TargetUiState.of(start(Level.INTERMEDIATE))
        assertThat(intermediate.target).isEqualTo(176)
        assertThat(intermediate.tiles.map { it.value }).containsExactly(6, 6, 10, 10, 25).inOrder()
        assertThat(intermediate.operations).containsExactlyElementsIn(Operation.entries).inOrder()

        val advanced = TargetUiState.of(start(Level.ADVANCED))
        assertThat(advanced.target).isEqualTo(336)
        assertThat(advanced.tiles.map { it.value }).containsExactly(3, 3, 7, 10, 25, 75).inOrder()
        assertThat(advanced.tiles.map { it.key }.toSet()).hasSize(6)
    }

    @Test
    fun `a result keeps the step that made it as its key, in the second number's place`() {
        // 25 + 6: 25 is the fifth number, the first 6 the first; the 31 stands where the 6 was.
        val one = start(Level.INTERMEDIATE).step(25, Operation.PLUS, 6)
        val page = TargetUiState.of(one)
        assertThat(page.tiles.map { it.value }).containsExactly(31, 6, 10, 10).inOrder()
        assertThat(page.tiles.map { it.key }).containsExactly("s0", "n1", "n2", "n3").inOrder()

        // 31 × 6: the 6 is touched second, so the 186 stands in its place and takes the next key.
        val two = TargetUiState.of(one.step(31, Operation.TIMES, 6))
        assertThat(two.tiles.map { it.value }).containsExactly(186, 10, 10).inOrder()
        assertThat(two.tiles.map { it.key }).containsExactly("s1", "n2", "n3").inOrder()
        assertThat(two.equations).containsExactly(
            Equation(25, Operation.PLUS, 6, 31),
            Equation(31, Operation.TIMES, 6, 186),
        ).inOrder()
    }

    @Test
    fun `a number touched second keeps its own key when the first stands after it`() {
        val state = start(Level.BASE).step(8, Operation.MINUS, 3)
        val page = TargetUiState.of(state)
        // 8 is the fourth number, 3 the first: the 5 stands where the 3 stood.
        assertThat(page.tiles.map { it.value }).containsExactly(5, 4, 4).inOrder()
        assertThat(page.tiles.map { it.key }).containsExactly("s0", "n1", "n2").inOrder()
    }

    @Test
    fun `the number chosen and the operation held`() {
        val page = TargetUiState.of(start(Level.BASE), chosen = 3, operation = Operation.TIMES)
        assertThat(page.tiles.map { it.chosen }).containsExactly(false, false, false, true).inOrder()
        assertThat(page.operation).isEqualTo(Operation.TIMES)

        // A place off the table chooses nothing, and an operation without a number is not held.
        val off = TargetUiState.of(start(Level.BASE), chosen = 7, operation = Operation.TIMES)
        assertThat(off.chosen).isNull()
        assertThat(off.operation).isNull()
        assertThat(off.tiles.none { it.chosen }).isTrue()
    }

    @Test
    fun `a refusal says why`() {
        val game = start(Level.INTERMEDIATE)
        assertThat(TargetLine.of(game.refusal(6, Operation.MINUS, 6))).isEqualTo(TargetLine.MakesZero)
        assertThat(TargetLine.of(game.refusal(25, Operation.DIVIDED, 6))).isEqualTo(TargetLine.NotWhole(25, 6))
        val page = TargetUiState.of(game, said = Said(TargetLine.NotWhole(25, 6), id = 1, places = listOf(4, 0)))
        assertThat(page.line).isEqualTo(TargetLine.NotWhole(25, 6))
    }

    @Test
    fun `one number left is said while the table has one, and gives way to a moment`() {
        // 3 + 4 + 4 + 8 = 19, not the 13.
        val one = start(Level.BASE).step(3, Operation.PLUS, 4).step(7, Operation.PLUS, 4).step(11, Operation.PLUS, 8)
        assertThat(one.status).isEqualTo(GameStatus.PLAYING)
        assertThat(TargetUiState.of(one).line).isEqualTo(TargetLine.OneLeft)
        val help = TargetUiState.of(one, said = Said(TargetLine.Unreachable, id = 2))
        assertThat(help.line).isEqualTo(TargetLine.Unreachable)
    }

    @Test
    fun `a game won the shortest way shows no other way`() {
        val page = TargetUiState.of(intermediateWon())
        assertThat(page.status).isEqualTo(GameStatus.WON)
        assertThat(page.foundKey).isEqualTo("s2")
        assertThat(page.tiles.single { it.found }.value).isEqualTo(176)
        val end = checkNotNull(page.end)
        assertThat(end.won).isTrue()
        assertThat(end.steps).isEqualTo(3)
        assertThat(end.helps).isEqualTo(0)
        assertThat(end.way).isNull()
        // 176 = 2 × 2 × 2 × 2 × 11.
        assertThat(end.factors).containsExactly(2L, 2L, 2L, 2L, 11L).inOrder()
    }

    @Test
    fun `a game won a longer way shows a shortest one`() {
        // 4 + 4 = 8, 8 + 8 = 16, 16 − 3 = 13: three steps, where fewer do.
        val won = start(Level.BASE).step(4, Operation.PLUS, 4).step(8, Operation.PLUS, 8).step(16, Operation.MINUS, 3)
        assertThat(won.status).isEqualTo(GameStatus.WON)
        val shortest = checkNotNull(Target.shortestWay(won.setup))
        val end = checkNotNull(TargetUiState.of(won).end)
        assertThat(shortest.size).isLessThan(3)
        assertThat(end.way).isEqualTo(shortest)
        // 13 is a prime: no line of factors.
        assertThat(end.factors).isEmpty()
    }

    @Test
    fun `a game given up shows a way, and says nothing more`() {
        val playing = start(Level.ADVANCED).step(75, Operation.PLUS, 25)
        val lost = Target.giveUp(playing)
        val page = TargetUiState.of(lost, chosen = 0, said = Said(TargetLine.MakesZero, id = 3), asking = true)
        assertThat(page.chosen).isNull()
        assertThat(page.said).isNull()
        assertThat(page.asking).isFalse()
        val end = checkNotNull(page.end)
        assertThat(end.won).isFalse()
        assertThat(end.left).isFalse()
        assertThat(end.way).isEqualTo(Target.shortestWay(lost.setup))
        assertThat(end.target).isEqualTo(336)
    }

    @Test
    fun `what comes next, for a daily and for a free game`() {
        val daily = checkNotNull(TargetUiState.of(intermediateWon(), dayToPlay = Level.ADVANCED).end)
        assertThat(daily.next).isEqualTo(WhatNext(practice = true, level = Level.ADVANCED, another = false))

        val freeGame = Target.giveUp(TargetState(free(Level.BASE)))
        val free = checkNotNull(TargetUiState.of(freeGame, dayToPlay = Level.ADVANCED).end)
        assertThat(free.next).isEqualTo(WhatNext(practice = false, level = null, another = true))
    }

    @Test
    fun `the day's nearest level still to play is above first, then below`() {
        fun over(vararg levels: Level) = levels.map { level ->
            SavedGame(level.ordinal.toLong(), Target.giveUp(start(level)), DAY)
        }
        fun playing(level: Level) = SavedGame(9, start(level), DAY)

        assertThat(nearestToPlay(GameKind.TARGET, Level.BASE, over(Level.BASE))).isEqualTo(Level.INTERMEDIATE)
        assertThat(
            nearestToPlay(GameKind.TARGET, Level.BASE, over(Level.BASE, Level.INTERMEDIATE)),
        ).isEqualTo(Level.ADVANCED)
        assertThat(
            nearestToPlay(GameKind.TARGET, Level.INTERMEDIATE, over(Level.INTERMEDIATE, Level.ADVANCED)),
        ).isEqualTo(Level.BASE)
        assertThat(nearestToPlay(GameKind.TARGET, Level.ADVANCED, over(Level.ADVANCED))).isEqualTo(Level.INTERMEDIATE)
        // A game begun and not over is still to play.
        assertThat(nearestToPlay(GameKind.TARGET, Level.ADVANCED, over(Level.ADVANCED) + playing(Level.INTERMEDIATE)))
            .isEqualTo(Level.INTERMEDIATE)
        assertThat(nearestToPlay(GameKind.TARGET, Level.BASE, over(*Level.entries.toTypedArray()))).isNull()
    }

    @Test
    fun `a daily's setup is the day's`() {
        assertThat(daily(Level.BASE).dailyNumber).isEqualTo(28)
    }
}
