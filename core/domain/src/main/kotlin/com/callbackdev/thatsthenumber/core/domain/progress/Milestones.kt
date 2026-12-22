package com.callbackdev.thatsthenumber.core.domain.progress

import com.callbackdev.thatsthenumber.core.domain.daily.CountedGame
import com.callbackdev.thatsthenumber.core.domain.daily.Streaks
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticeLadder
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameRecord
import com.callbackdev.thatsthenumber.core.model.LatticeRecord
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Milestone
import com.callbackdev.thatsthenumber.core.model.Nearness
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.SlideRecord
import java.time.LocalDate

/**
 * The milestones (PLANNING.md §4.8; Open 49, 55, 70 and 95): a closed list, each a predicate over the
 * counted games, the daily's, Slide's and the Lattice's, with how near it is. Checked in the transaction that ends
 * a game, and for a classic's tiles in the one that makes them ([tilesMade]); unlocked once, never
 * taken back; recognition, never a key.
 */
object Milestones {
    /** A game's streak that is a milestone. */
    const val STREAK: Int = 7

    /** The numbers in the Notebook that are a milestone: reached at every level, the base too (Open 55). */
    const val NUMBERS: Int = 90

    /** The grids solved that are a milestone (Open 95). */
    const val GRIDS: Int = 100

    /** The number whose advanced grid is a milestone, solved without help: the ladder's largest. */
    const val GREAT: Int = 36

    /** Slide's tiles that are a milestone, each the first time it is made (Open 70): 256 to the summit. */
    val TILES: Map<Milestone, Int> = mapOf(
        Milestone.TILE_256 to 256,
        Milestone.TILE_512 to 512,
        Milestone.TILE_1024 to 1024,
        Milestone.TILE_2048 to 2048,
    )

    /** Slide's six, which read Slide's counted games alone. */
    val SLIDE: Set<Milestone> = TILES.keys + Milestone.PERFECT_SHOT + Milestone.CLEAN_SWEEP

    /** The Lattice's three, which read its counted grids alone. */
    val LATTICE: Set<Milestone> = setOf(Milestone.EVERY_SHAPE, Milestone.GREAT_LATTICE, Milestone.HUNDRED_GRIDS)

    /**
     * How near each milestone is, from the counted [games], Slide's counted [slides] and the Lattice's
     * counted [lattices], in the list's order. A tile in [unlocked] has been made, even by a classic still under way, which is not counted
     * yet: the tiles after it are as near as it brings them.
     */
    fun nearness(
        games: Collection<GameRecord>,
        slides: Collection<SlideRecord>,
        lattices: Collection<LatticeRecord>,
        unlocked: Set<Milestone> = emptySet(),
    ): Map<Milestone, Nearness> {
        val made = doublings(unlocked.maxOfOrNull { TILES[it] ?: 0 } ?: 0)
        return Milestone.entries.associateWith { milestone ->
            val near = nearness(games, slides, lattices, milestone)
            if (milestone in TILES) near.copy(count = maxOf(near.count, minOf(made, near.target))) else near
        }
    }

    /** How near [milestone] is, from the counted [games], [slides] and [lattices]. */
    fun nearness(
        games: Collection<GameRecord>,
        slides: Collection<SlideRecord>,
        lattices: Collection<LatticeRecord>,
        milestone: Milestone,
    ): Nearness = when (milestone) {
        Milestone.SEVEN_IN_A_ROW -> {
            val days = games.filter { it.mode == GameMode.DAILY }.map { it.counted() }
            val longest = GameKind.entries.maxOf { Streaks.longest(it, days) }
            Nearness(minOf(longest, STREAK), STREAK)
        }

        Milestone.BOTH_IN_A_DAY -> {
            val most = dailiesWon(games).values.maxOfOrNull { day -> day.map { it.kind }.distinct().size }
            Nearness(most ?: 0, GameKind.entries.size)
        }

        Milestone.WHOLE_DAY -> {
            val most = dailiesWon(games).values.maxOfOrNull { day ->
                day.map { it.kind to it.level }.distinct().size
            }
            Nearness(most ?: 0, GameKind.entries.size * Level.entries.size)
        }

        Milestone.NINETY_NUMBERS -> Nearness(minOf(games.map { it.number }.distinct().size, NUMBERS), NUMBERS)

        Milestone.SHORTEST_WAY -> {
            val done = games.any {
                it.kind == GameKind.TARGET && it.level == Level.ADVANCED && it.won && it.helps == 0 &&
                    onShortestWay(it)
            }
            Nearness(if (done) 1 else 0, 1)
        }

        Milestone.TILE_256, Milestone.TILE_512, Milestone.TILE_1024, Milestone.TILE_2048 -> {
            // In doublings: 128 is 7 of the 256's 8. Never a practice, never a Problem's goal.
            val highest = slides.filter { it.mode == SlideMode.CLASSIC || it.mode == SlideMode.DAY }
                .maxOfOrNull { it.top } ?: 0
            val target = doublings(TILES.getValue(milestone))
            Nearness(minOf(doublings(highest), target), target)
        }

        Milestone.PERFECT_SHOT -> Nearness(if (inFewest(slides, SlideMode.PROBLEM)) 1 else 0, 1)

        Milestone.CLEAN_SWEEP -> Nearness(if (inFewest(slides, SlideMode.QUOTIENTS)) 1 else 0, 1)

        Milestone.EVERY_SHAPE -> {
            val shapes = LatticeLadder.NUMBERS
            Nearness(shapes.count { number -> lattices.any { it.number == number } }, shapes.size)
        }

        Milestone.GREAT_LATTICE -> {
            val done = lattices.any { it.number == GREAT && it.level == Level.ADVANCED && it.withoutHelp }
            Nearness(if (done) 1 else 0, 1)
        }

        Milestone.HUNDRED_GRIDS -> Nearness(minOf(lattices.size, GRIDS), GRIDS)
    }

    /** The milestones the counted [games], [slides] and [lattices] reach. */
    fun reached(
        games: Collection<GameRecord>,
        slides: Collection<SlideRecord>,
        lattices: Collection<LatticeRecord>,
    ): Set<Milestone> = nearness(games, slides, lattices).filterValues { it.reached }.keys

    /**
     * The milestones the counted [games], [slides] and [lattices] reach and [unlocked] does not hold
     * yet: the ones to unlock now. A milestone already unlocked is not asked again, so the check after a game
     * stays light.
     */
    fun newlyReached(
        games: Collection<GameRecord>,
        slides: Collection<SlideRecord>,
        lattices: Collection<LatticeRecord>,
        unlocked: Set<Milestone>,
    ): Set<Milestone> =
        Milestone.entries.filter { it !in unlocked && nearness(games, slides, lattices, it).reached }.toSet()

    /**
     * The milestones a game whose highest tile is [top] has made on its way, itself still under way
     * (PLANNING.md §4.10): the classic's, whose first 512 can come hundreds of pushes before its end.
     */
    fun tilesMade(top: Int): Set<Milestone> = TILES.filterValues { it <= top }.keys

    /** [tile]'s power of two: 8 for 256, 7 for 128, 0 for no tile. */
    private fun doublings(tile: Int): Int = if (tile < 2) 0 else 31 - Integer.numberOfLeadingZeros(tile)

    /** Whether an advanced [mode] was won in its fewest pushes. */
    private fun inFewest(slides: Collection<SlideRecord>, mode: SlideMode): Boolean =
        slides.any { it.mode == mode && it.level == Level.ADVANCED && it.won && it.moves == it.fewest }

    private fun dailiesWon(games: Collection<GameRecord>): Map<LocalDate, List<GameRecord>> =
        games.filter { it.mode == GameMode.DAILY && it.won }.groupBy { checkNotNull(it.date) }
}

/**
 * A counted daily as the streaks read it (PLANNING.md §4.8): the progress page's streaks and the
 * milestones' are computed from the same games, the same way.
 *
 * @throws IllegalStateException for a free game, which has no date and is never in a streak.
 */
fun GameRecord.counted(): CountedGame = CountedGame(kind, level, checkNotNull(date), startedOn, status, moves)
