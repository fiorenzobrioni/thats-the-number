package com.callbackdev.thatsthenumber.feature.lattice

import com.callbackdev.thatsthenumber.core.domain.lattice.LatticeLadder
import com.callbackdev.thatsthenumber.core.model.LatticeNotes
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.feature.lattice.LatticePages.half
import com.callbackdev.thatsthenumber.feature.lattice.LatticePages.opened
import com.callbackdev.thatsthenumber.feature.lattice.LatticePages.solved
import com.callbackdev.thatsthenumber.feature.lattice.LatticePages.underWay
import com.callbackdev.thatsthenumber.feature.lattice.LatticePages.whole
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test

/** The Lattice's page read from the ladder (PLANNING.md §7.27): where it opens, its grids, its one button. */
class LatticePageUiStateTest {
    private fun LatticePageUiState.standing(place: Int) = grids[place].standing

    @Test
    fun `with nothing played it opens on 8 at Base, its first grid to play`() {
        val page = LatticePageUiState.of(emptyList())
        assertThat(page.number).isEqualTo(8)
        assertThat(page.level).isEqualTo(Level.BASE)
        assertThat(page.divisors).containsExactly(1, 2, 4, 8).inOrder()
        assertThat(page.grids.map { it.standing }.toSet()).containsExactly(GridStanding.TO_PLAY)
        assertThat(page.solved).isEqualTo(0)
        assertThat(page.door).isEqualTo(GridDoor(0, takeUp = false))
        assertThat(page.ladder.map { it.number }).isEqualTo(LatticeLadder.NUMBERS)
        assertThat(page.ladder.map { it.side }).containsExactly(4, 4, 6, 6, 8, 8, 9).inOrder()
        assertThat(page.ladder.none { it.whole }).isTrue()
        assertThat(page.notes).isEqualTo(LatticeNotes.HAND)
    }

    @Test
    fun `it opens on the grid last played, and takes up the last under way`() {
        val page = LatticePageUiState.of(half(), notes = LatticeNotes.APP)
        assertThat(page.number).isEqualTo(12)
        assertThat(page.level).isEqualTo(Level.INTERMEDIATE)
        assertThat(page.grids).hasSize(50)
        assertThat(page.standing(0)).isEqualTo(GridStanding.SOLVED)
        assertThat(page.standing(3)).isEqualTo(GridStanding.SOLVED_WITH_HELP)
        assertThat(page.standing(6)).isEqualTo(GridStanding.UNDER_WAY)
        assertWithMessage("opened with no move it is still to play")
            .that(page.standing(20)).isEqualTo(GridStanding.TO_PLAY)
        assertThat(page.solved).isEqualTo(12)
        assertThat(page.door).isEqualTo(GridDoor(6, takeUp = true))
        assertThat(page.ladder.filter { it.whole }.map { it.number }).containsExactly(8)
        assertThat(page.ladder.single { it.chosen }.number).isEqualTo(12)
        assertThat(page.notes).isEqualTo(LatticeNotes.APP)
    }

    @Test
    fun `with none under way there, the first not solved is played, holes before the rest`() {
        val ladder = listOf(
            solved(12, Level.BASE, 0),
            solved(12, Level.BASE, 2),
            underWay(12, Level.INTERMEDIATE, 5, at = 10),
        )
        val page = LatticePageUiState.of(ladder)
        assertThat(page.level).isEqualTo(Level.BASE)
        assertThat(page.door).isEqualTo(GridDoor(1, takeUp = false))
    }

    @Test
    fun `every grid solved leaves no button, and the number whole only once its levels all are`() {
        val base = whole(12).filter { it.level == Level.BASE }
        val page = LatticePageUiState.of(base)
        assertThat(page.door).isNull()
        assertThat(page.solved).isEqualTo(page.grids.size)
        assertThat(page.ladder.none { it.whole }).isTrue()
        assertThat(LatticePageUiState.of(whole(12)).ladder.single { it.whole }.number).isEqualTo(12)
    }

    @Test
    fun `a choice holds until a grid is played after it`() {
        val ladder = half()
        val choice = LadderChoice(36, Level.ADVANCED, after = 4_000)
        assertThat(LatticePageUiState.of(ladder, choice).number).isEqualTo(36)
        val played = LatticePageUiState.of(ladder + underWay(24, Level.BASE, 0, at = 5_000), choice)
        assertThat(played.number).isEqualTo(24)
        assertThat(played.level).isEqualTo(Level.BASE)
        assertWithMessage("one opened and not played moves nothing")
            .that(LatticePageUiState.of(ladder + opened(24, Level.BASE, 0), choice).number).isEqualTo(36)
    }
}
