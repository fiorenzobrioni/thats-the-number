package com.callbackdev.thatsthenumber.core.domain.lattice

import com.callbackdev.thatsthenumber.core.domain.progress.Milestones
import com.callbackdev.thatsthenumber.core.model.LatticeNumberRecords
import com.callbackdev.thatsthenumber.core.model.LatticeRecord
import com.callbackdev.thatsthenumber.core.model.LatticeRecords
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Level.ADVANCED
import com.callbackdev.thatsthenumber.core.model.Level.BASE
import com.callbackdev.thatsthenumber.core.model.Level.INTERMEDIATE
import com.callbackdev.thatsthenumber.core.model.Milestone
import com.callbackdev.thatsthenumber.core.model.Nearness
import com.google.common.truth.Truth.assertThat
import org.junit.Test

/**
 * The Lattice's records and milestones (PLANNING.md §4.8, §4.11, §4.12). A practice and a grid under way
 * are in nothing because neither is a [LatticeRecord]: the data makes one of a counted grid solved alone.
 */
class LatticeRecordsTest {
    private var ids = 0L

    private fun solved(number: Int, level: Level = BASE, place: Int = 0, helps: Int = 0, at: Long = ++ids) =
        LatticeRecord(ids, number, level, place, helps, finishedAt = at)

    private fun near(games: List<LatticeRecord>, milestone: Milestone): Nearness =
        Milestones.nearness(emptyList(), emptyList(), games, milestone)

    @Test
    fun `nothing solved is a row a number, in the ladder's order, and none the latest`() {
        val records = LatticeRecords.of(emptyList())
        assertThat(records.numbers.map { it.number }).containsExactly(8, 6, 12, 18, 24, 30, 36).inOrder()
        assertThat(records.numbers.map { it.grids }).containsExactly(20, 10, 150, 150, 150, 150, 150).inOrder()
        assertThat(records.solved).isEqualTo(0)
        assertThat(records.grids).isEqualTo(780)
        assertThat(records.latest).isNull()
    }

    @Test
    fun `the grids solved, how many without help, and the number of the latest`() {
        val games = listOf(
            solved(12, helps = 2),
            solved(12, INTERMEDIATE),
            solved(36, ADVANCED, at = 900),
            solved(8, at = 40),
        )
        val records = LatticeRecords.of(games)
        assertThat(records.solved).isEqualTo(4)
        assertThat(records.withoutHelp).isEqualTo(3)
        assertThat(records.latest).isEqualTo(36)
        assertThat(records.numbers.first { it.number == 12 }).isEqualTo(LatticeNumberRecords(12, 150, 2, 1))
        assertThat(records.numbers.first { it.number == 30 }).isEqualTo(LatticeNumberRecords(30, 150, 0, 0))
    }

    @Test
    fun `the Lattice's three read its grids alone, the last of the list`() {
        assertThat(Milestones.LATTICE)
            .containsExactly(Milestone.EVERY_SHAPE, Milestone.GREAT_LATTICE, Milestone.HUNDRED_GRIDS).inOrder()
        assertThat(Milestone.entries.takeLast(3)).containsExactlyElementsIn(Milestones.LATTICE).inOrder()
    }

    @Test
    fun `every shape at the seventh number and not at six, at any level, help or none`() {
        val six = listOf(8, 6, 12, 18, 24, 30).map { solved(it, helps = it % 4) }
        assertThat(near(six + solved(8, INTERMEDIATE), Milestone.EVERY_SHAPE)).isEqualTo(Nearness(6, 7))
        val seven = six + solved(36, INTERMEDIATE, helps = 9)
        assertThat(Milestones.newlyReached(emptyList(), emptyList(), seven, emptySet()))
            .containsExactly(Milestone.EVERY_SHAPE)
        assertThat(Milestones.newlyReached(emptyList(), emptyList(), seven, setOf(Milestone.EVERY_SHAPE))).isEmpty()
    }

    @Test
    fun `the great lattice only by an advanced 36 without help`() {
        val near = listOf(
            solved(36, ADVANCED, helps = 1),
            solved(36, INTERMEDIATE),
            solved(30, ADVANCED),
        )
        assertThat(near(near, Milestone.GREAT_LATTICE)).isEqualTo(Nearness(0, 1))
        assertThat(near(near + solved(36, ADVANCED, place = 1), Milestone.GREAT_LATTICE)).isEqualTo(Nearness(1, 1))
    }

    @Test
    fun `a hundred grids at the hundredth, help or none, and no nearer after it`() {
        val grids = (0 until 50).flatMap { listOf(solved(12, place = it), solved(18, place = it, helps = 1)) }
        assertThat(near(grids.dropLast(1), Milestone.HUNDRED_GRIDS)).isEqualTo(Nearness(99, 100))
        assertThat(Milestones.reached(emptyList(), emptyList(), grids)).containsExactly(Milestone.HUNDRED_GRIDS)
        assertThat(near(grids + solved(24), Milestone.HUNDRED_GRIDS)).isEqualTo(Nearness(100, 100))
    }
}
