package com.callbackdev.thatsthenumber.core.domain.progress

import com.callbackdev.thatsthenumber.core.domain.progress.Records.ADVANCED_FOUR
import com.callbackdev.thatsthenumber.core.domain.progress.Records.ADVANCED_THREE
import com.callbackdev.thatsthenumber.core.domain.progress.Records.FIRST
import com.callbackdev.thatsthenumber.core.domain.progress.Records.daily
import com.callbackdev.thatsthenumber.core.domain.progress.Records.free
import com.callbackdev.thatsthenumber.core.model.GameKind.RIDDLE
import com.callbackdev.thatsthenumber.core.model.GameKind.TARGET
import com.callbackdev.thatsthenumber.core.model.GameStatus.LOST
import com.callbackdev.thatsthenumber.core.model.Level.ADVANCED
import com.callbackdev.thatsthenumber.core.model.Level.BASE
import com.callbackdev.thatsthenumber.core.model.Level.INTERMEDIATE
import com.callbackdev.thatsthenumber.core.model.Statistics
import com.callbackdev.thatsthenumber.core.model.StatisticsRow.In
import com.callbackdev.thatsthenumber.core.model.StatisticsRow.NotFound
import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertThrows
import org.junit.Test

/** A game's statistics at a level (PLANNING.md §4.8, §4.12): dailies and free games together. */
class StatisticsTest {
    @Test
    fun `a level with nothing played has every row, empty`() {
        val none = Statistics.of(emptyList(), TARGET, ADVANCED)
        assertThat(none.played).isEqualTo(0)
        assertThat(none.distribution.map { it.first }).containsExactly(In(3), In(4), In(5), NotFound).inOrder()
        assertThat(none.distribution.all { it.second == 0 }).isTrue()
        assertThat(none.latest).isNull()
        assertThat(Statistics.of(emptyList(), TARGET, BASE).distribution.map { it.first })
            .containsExactly(In(2), In(3), NotFound).inOrder()
        assertThat(Statistics.of(emptyList(), TARGET, INTERMEDIATE).distribution.map { it.first })
            .containsExactly(In(3), In(4), NotFound).inOrder()
        assertThat(Statistics.of(emptyList(), RIDDLE, BASE).distribution.map { it.first })
            .containsExactly(In(1), In(2), In(3), In(4), In(5), NotFound).inOrder()
    }

    @Test
    fun `dailies and free games together, caught up counted, the other kind and levels passed over`() {
        val games = listOf(
            daily(RIDDLE, BASE, FIRST, moves = 3),
            daily(RIDDLE, BASE, FIRST.plusDays(1), moves = 3, lateBy = 4),
            free(RIDDLE, BASE, moves = 1),
            free(RIDDLE, BASE, status = LOST, moves = 2, left = true),
            daily(RIDDLE, BASE, FIRST.plusDays(2), status = LOST, moves = 5),
            daily(RIDDLE, INTERMEDIATE, FIRST, moves = 2),
            daily(TARGET, BASE, FIRST),
        )
        val stats = Statistics.of(games, RIDDLE, BASE)
        assertThat(stats.played).isEqualTo(5)
        assertThat(stats.won).isEqualTo(3)
        assertThat(stats.dailies).isEqualTo(3)
        assertThat(stats.free).isEqualTo(2)
        assertThat(stats.distribution).containsExactly(
            In(1) to 1,
            In(2) to 0,
            In(3) to 2,
            In(4) to 0,
            In(5) to 0,
            NotFound to 2,
        ).inOrder()
        // The latest is the Riddle lost on the third day: its row is not found.
        assertThat(stats.latest).isEqualTo(NotFound)
        assertThat(stats.withHelp).isEqualTo(0)
        assertThat(stats.shortest).isEqualTo(0)
    }

    @Test
    fun `a Target given up and a free game left are not found, a game won with help is counted apart`() {
        val games = listOf(
            daily(TARGET, BASE, FIRST, moves = 2, helps = 1),
            daily(TARGET, BASE, FIRST.plusDays(1), moves = 3),
            daily(TARGET, BASE, FIRST.plusDays(2), status = LOST, moves = 0),
            free(TARGET, BASE, status = LOST, moves = 1, left = true),
        )
        val stats = Statistics.of(games, TARGET, BASE)
        assertThat(stats.distribution).containsExactly(In(2) to 1, In(3) to 1, NotFound to 2).inOrder()
        assertThat(stats.withHelp).isEqualTo(1)
        // At the base level two steps is always a shortest way; three never is.
        assertThat(stats.shortest).isEqualTo(1)
    }

    @Test
    fun `the shortest way at the advanced level, of three steps and of four`() {
        val (three, threeTarget) = ADVANCED_THREE
        val (four, fourTarget) = ADVANCED_FOUR
        val games = listOf(
            daily(TARGET, ADVANCED, FIRST, number = threeTarget, numbers = three, moves = 3),
            daily(TARGET, ADVANCED, FIRST.plusDays(1), number = threeTarget, numbers = three, moves = 4),
            daily(TARGET, ADVANCED, FIRST.plusDays(9), number = fourTarget, numbers = four, moves = 4, helps = 2),
            daily(TARGET, ADVANCED, FIRST.plusDays(10), number = fourTarget, numbers = four, moves = 5),
        )
        val stats = Statistics.of(games, TARGET, ADVANCED)
        // 271 in three, and 785 in four with help: the shortest ways; 271 in four and 785 in five are not.
        assertThat(stats.shortest).isEqualTo(2)
        assertThat(stats.withHelp).isEqualTo(1)
        assertThat(stats.distribution).containsExactly(In(3) to 1, In(4) to 2, In(5) to 1, NotFound to 0).inOrder()
        assertThat(stats.latest).isEqualTo(In(5))
        assertThat(onShortestWay(games[0])).isTrue()
        assertThat(onShortestWay(games[1])).isFalse()
        assertThat(onShortestWay(games[2])).isTrue()
    }

    @Test
    fun `the latest is the game ended last, the later id between two ended at once`() {
        val first = daily(RIDDLE, BASE, FIRST, moves = 2, finishedAt = 5000)
        val second = daily(RIDDLE, BASE, FIRST.plusDays(1), moves = 4, finishedAt = 5000)
        assertThat(Statistics.of(listOf(second, first), RIDDLE, BASE).latest).isEqualTo(In(4))
        val earlier = daily(RIDDLE, BASE, FIRST.plusDays(2), moves = 1, finishedAt = 1000)
        assertThat(Statistics.of(listOf(first, second, earlier), RIDDLE, BASE).latest).isEqualTo(In(4))
    }

    @Test
    fun `a game won in a count of moves its level cannot have is an error`() {
        assertThrows(IllegalArgumentException::class.java) {
            Statistics.of(listOf(daily(RIDDLE, BASE, FIRST, moves = 6)), RIDDLE, BASE)
        }
        assertThrows(IllegalArgumentException::class.java) {
            Statistics.of(listOf(daily(TARGET, BASE, FIRST, moves = 4)), TARGET, BASE)
        }
    }
}
