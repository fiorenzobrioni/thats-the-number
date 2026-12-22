package com.callbackdev.thatsthenumber.feature.lattice

import androidx.compose.runtime.Immutable
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticeLadder
import com.callbackdev.thatsthenumber.core.domain.lattice.Lattices
import com.callbackdev.thatsthenumber.core.model.LatticeNotes
import com.callbackdev.thatsthenumber.core.model.LatticeStanding
import com.callbackdev.thatsthenumber.core.model.Level

/** How a grid stands in its number's rows (PLANNING.md §7.27). */
enum class GridStanding { TO_PLAY, UNDER_WAY, SOLVED, SOLVED_WITH_HELP }

/** A number of the ladder: its grids are [side] by [side], and [whole] once every one is solved. */
@Immutable
data class RungUi(val number: Int, val side: Int, val chosen: Boolean, val whole: Boolean)

/** A grid of the number and level chosen, at its [place] from 0. */
@Immutable
data class GridUi(val place: Int, val standing: GridStanding)

/** The page's one button: the grid at [place], to [takeUp], or to play. */
@Immutable
data class GridDoor(val place: Int, val takeUp: Boolean)

/**
 * A number and a level chosen on the page. [after] is the instant of the last move there was when they
 * were: a grid played since moves the page to itself.
 */
data class LadderChoice(val number: Int, val level: Level, val after: Long)

/**
 * The Lattice's page (PLANNING.md §7.27), whole and immutable, made by [of] from what is kept: the
 * ladder, the number chosen with its levels and its grids, the one button, who writes the notes.
 *
 * @property door null once every grid here is solved.
 * @property lastPlayed the instant of the last move on any grid; 0 with none.
 */
@Immutable
data class LatticePageUiState(
    val ladder: List<RungUi>,
    val number: Int,
    val divisors: List<Int>,
    val levels: List<Level>,
    val level: Level,
    val grids: List<GridUi>,
    val solved: Int,
    val door: GridDoor?,
    val notes: LatticeNotes,
    val lastPlayed: Long,
) {
    companion object {
        /**
         * @param standings every grid opened, solved or not, never a practice.
         * @param choice what the player chose here; without one, or once a grid is played after it, the
         *   page is on the number and level of the grid last played, or on the ladder's first.
         */
        fun of(
            standings: List<LatticeStanding>,
            choice: LadderChoice? = null,
            notes: LatticeNotes = LatticeNotes.HAND,
        ): LatticePageUiState {
            val latest = standings.filter { it.playedAt != null }.maxWithOrNull(compareBy({ it.playedAt }, { it.id }))
            val lastPlayed = latest?.playedAt ?: 0L
            val chosen = choice?.takeIf { it.after >= lastPlayed }
            val number = chosen?.number ?: latest?.number ?: LatticeLadder.NUMBERS.first()
            val level = chosen?.level ?: latest?.level ?: LatticeLadder.levels(number).first()
            val solved = standings.filter { it.solved }.groupingBy { it.number }.eachCount()
            val here = standings.filter { it.number == number && it.level == level }.associateBy { it.place }
            val grids = List(LatticeLadder.grids(number, level)) { GridUi(it, standingOf(here[it])) }
            return LatticePageUiState(
                ladder = LatticeLadder.NUMBERS.map {
                    RungUi(
                        number = it,
                        side = Lattices.of(it).side,
                        chosen = it == number,
                        whole = solved[it] == LatticeLadder.grids(it),
                    )
                },
                number = number,
                divisors = Lattices.of(number).divisors,
                levels = LatticeLadder.levels(number),
                level = level,
                grids = grids,
                solved = here.values.count { it.solved },
                door = doorOf(here.values, grids),
                notes = notes,
                lastPlayed = lastPlayed,
            )
        }

        private fun standingOf(standing: LatticeStanding?): GridStanding = when {
            standing == null -> GridStanding.TO_PLAY
            standing.solved -> if (standing.helps == 0) GridStanding.SOLVED else GridStanding.SOLVED_WITH_HELP
            standing.underWay -> GridStanding.UNDER_WAY
            else -> GridStanding.TO_PLAY
        }

        /** The grid under way last played, else the first not solved. */
        private fun doorOf(here: Collection<LatticeStanding>, grids: List<GridUi>): GridDoor? {
            val underWay = here.filter { it.underWay }.maxWithOrNull(compareBy({ it.playedAt }, { it.id }))
            if (underWay != null) return GridDoor(underWay.place, takeUp = true)
            return grids.firstOrNull { it.standing == GridStanding.TO_PLAY }?.let { GridDoor(it.place, takeUp = false) }
        }
    }
}
