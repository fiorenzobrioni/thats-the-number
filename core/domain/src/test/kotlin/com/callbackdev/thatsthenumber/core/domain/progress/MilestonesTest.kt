package com.callbackdev.thatsthenumber.core.domain.progress

import com.callbackdev.thatsthenumber.core.domain.progress.Records.ADVANCED_FOUR
import com.callbackdev.thatsthenumber.core.domain.progress.Records.ADVANCED_THREE
import com.callbackdev.thatsthenumber.core.domain.progress.Records.FIRST
import com.callbackdev.thatsthenumber.core.domain.progress.Records.daily
import com.callbackdev.thatsthenumber.core.domain.progress.Records.free
import com.callbackdev.thatsthenumber.core.model.GameKind.RIDDLE
import com.callbackdev.thatsthenumber.core.model.GameKind.TARGET
import com.callbackdev.thatsthenumber.core.model.GameRecord
import com.callbackdev.thatsthenumber.core.model.GameStatus.LOST
import com.callbackdev.thatsthenumber.core.model.GameStatus.WON
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Level.ADVANCED
import com.callbackdev.thatsthenumber.core.model.Level.BASE
import com.callbackdev.thatsthenumber.core.model.Level.INTERMEDIATE
import com.callbackdev.thatsthenumber.core.model.Milestone
import com.callbackdev.thatsthenumber.core.model.Nearness
import com.google.common.truth.Truth.assertThat
import org.junit.Test

/** The milestones (PLANNING.md §4.8, §4.12; Open 49 and 55): each reached when it should, and not before. */
class MilestonesTest {
    private fun near(games: List<GameRecord>, milestone: Milestone) =
        Milestones.nearness(games, emptyList(), emptyList()).getValue(milestone)

    @Test
    fun `nothing played is near nothing, and the list is the plan's, in its order`() {
        assertThat(Milestones.nearness(emptyList(), emptyList(), emptyList())).containsExactly(
            Milestone.SEVEN_IN_A_ROW, Nearness(0, 7),
            Milestone.BOTH_IN_A_DAY, Nearness(0, 2),
            Milestone.WHOLE_DAY, Nearness(0, 6),
            Milestone.NINETY_NUMBERS, Nearness(0, 90),
            Milestone.SHORTEST_WAY, Nearness(0, 1),
            Milestone.TILE_256, Nearness(0, 8),
            Milestone.TILE_512, Nearness(0, 9),
            Milestone.TILE_1024, Nearness(0, 10),
            Milestone.TILE_2048, Nearness(0, 11),
            Milestone.PERFECT_SHOT, Nearness(0, 1),
            Milestone.CLEAN_SWEEP, Nearness(0, 1),
            Milestone.EVERY_SHAPE, Nearness(0, 7),
            Milestone.GREAT_LATTICE, Nearness(0, 1),
            Milestone.HUNDRED_GRIDS, Nearness(0, 100),
        ).inOrder()
        assertThat(Milestones.reached(emptyList(), emptyList(), emptyList())).isEmpty()
    }

    @Test
    fun `seven in a row at the seventh day and not before, by either game, never by days caught up`() {
        val six = (0L until 6).map { daily(RIDDLE, BASE, FIRST.plusDays(it)) }
        assertThat(near(six, Milestone.SEVEN_IN_A_ROW)).isEqualTo(Nearness(6, 7))
        val seventh = six + daily(RIDDLE, ADVANCED, FIRST.plusDays(6))
        assertThat(Milestones.reached(seventh, emptyList(), emptyList())).contains(Milestone.SEVEN_IN_A_ROW)
        // Target's run is its own: six Target days beside six Riddle days are not seven.
        val apart = six + (1L until 7).map { daily(TARGET, BASE, FIRST.plusDays(it)) }
        assertThat(near(apart, Milestone.SEVEN_IN_A_ROW)).isEqualTo(Nearness(6, 7))
        // A seventh day caught up later does not count.
        val caughtUp = six + daily(RIDDLE, BASE, FIRST.plusDays(6), lateBy = 1)
        assertThat(near(caughtUp, Milestone.SEVEN_IN_A_ROW)).isEqualTo(Nearness(6, 7))
        // A free game is no day.
        assertThat(near(six + free(RIDDLE, BASE, on = FIRST.plusDays(6)), Milestone.SEVEN_IN_A_ROW))
            .isEqualTo(Nearness(6, 7))
    }

    @Test
    fun `both in a day and the whole day, by a day caught up later too, and with help`() {
        val day = FIRST.plusDays(3)
        val target = daily(TARGET, BASE, day, lateBy = 5, helps = 1)
        assertThat(near(listOf(target), Milestone.BOTH_IN_A_DAY)).isEqualTo(Nearness(1, 2))
        val both = listOf(target, daily(RIDDLE, ADVANCED, day, lateBy = 2))
        assertThat(Milestones.reached(both, emptyList(), emptyList())).contains(Milestone.BOTH_IN_A_DAY)
        assertThat(near(both, Milestone.WHOLE_DAY)).isEqualTo(Nearness(2, 6))
        // Both won on two different days are not both in a day.
        val twoDays = listOf(daily(TARGET, BASE, FIRST), daily(RIDDLE, BASE, FIRST.plusDays(1)))
        assertThat(near(twoDays, Milestone.BOTH_IN_A_DAY)).isEqualTo(Nearness(1, 2))
        // The whole day: the six of one date won, help or none, a level lost no part of it.
        val five = listOf(
            daily(TARGET, BASE, day, helps = 2),
            daily(TARGET, INTERMEDIATE, day),
            daily(TARGET, ADVANCED, day, numbers = ADVANCED_THREE.first, number = ADVANCED_THREE.second),
            daily(RIDDLE, BASE, day),
            daily(RIDDLE, INTERMEDIATE, day, lateBy = 1),
            daily(RIDDLE, ADVANCED, day, status = LOST),
        )
        assertThat(near(five, Milestone.WHOLE_DAY)).isEqualTo(Nearness(5, 6))
        val six = five.dropLast(1) + daily(RIDDLE, ADVANCED, day)
        assertThat(Milestones.reached(six, emptyList(), emptyList())).contains(Milestone.WHOLE_DAY)
        // Free games make no day.
        val free = Level.entries.flatMap { listOf(free(TARGET, it), free(RIDDLE, it)) }
        assertThat(near(free, Milestone.WHOLE_DAY)).isEqualTo(Nearness(0, 6))
    }

    @Test
    fun `ninety numbers at the ninetieth number met, missed or found, free or daily`() {
        val eightyNine = (1..89).map { free(RIDDLE, BASE, number = it, status = if (it % 3 == 0) LOST else WON) }
        assertThat(near(eightyNine, Milestone.NINETY_NUMBERS)).isEqualTo(Nearness(89, 90))
        // A number met again is no new number.
        assertThat(near(eightyNine + daily(RIDDLE, BASE, FIRST, number = 7), Milestone.NINETY_NUMBERS))
            .isEqualTo(Nearness(89, 90))
        val ninety = eightyNine + daily(RIDDLE, BASE, FIRST, number = 90)
        assertThat(Milestones.reached(ninety, emptyList(), emptyList())).contains(Milestone.NINETY_NUMBERS)
        // At the base level alone: the Riddle's numbers and the Target's targets together.
        val base = (1..60).map { free(RIDDLE, BASE, number = it) } + (61..90).map { free(TARGET, BASE, number = it) }
        assertThat(near(base, Milestone.NINETY_NUMBERS)).isEqualTo(Nearness(90, 90))
    }

    @Test
    fun `the shortest way - an advanced Target, without help, as few steps as its shortest way`() {
        val (three, threeTarget) = ADVANCED_THREE
        val (fourNumbers, fourTarget) = ADVANCED_FOUR
        val longer = daily(TARGET, ADVANCED, FIRST, number = threeTarget, numbers = three, moves = 4)
        val helped = daily(TARGET, ADVANCED, FIRST.plusDays(1), number = threeTarget, numbers = three, helps = 1)
        val intermediate = daily(TARGET, INTERMEDIATE, FIRST, number = 93, numbers = listOf(5, 5, 5, 7, 15))
        assertThat(Milestones.reached(listOf(longer, helped, intermediate), emptyList(), emptyList()))
            .doesNotContain(Milestone.SHORTEST_WAY)
        val four = daily(TARGET, ADVANCED, FIRST.plusDays(9), number = fourTarget, numbers = fourNumbers, moves = 4)
        assertThat(Milestones.reached(listOf(four), emptyList(), emptyList())).contains(Milestone.SHORTEST_WAY)
        val freeThree = free(TARGET, ADVANCED, number = threeTarget, numbers = three)
        assertThat(Milestones.reached(listOf(freeThree), emptyList(), emptyList())).contains(Milestone.SHORTEST_WAY)
    }

    @Test
    fun `a milestone reached once is never new again, and a game that changes nothing brings none`() {
        val six = (0L until 7).map { daily(RIDDLE, BASE, FIRST.plusDays(it)) }
        val first = Milestones.newlyReached(six, emptyList(), emptyList(), emptySet())
        assertThat(first).containsExactly(Milestone.SEVEN_IN_A_ROW)
        assertThat(
            Milestones.newlyReached(six + daily(RIDDLE, BASE, FIRST.plusDays(7)), emptyList(), emptyList(), first),
        ).isEmpty()
        // A milestone kept is not taken back, whatever the games say now.
        assertThat(Milestones.newlyReached(emptyList(), emptyList(), emptyList(), first)).isEmpty()
    }
}
