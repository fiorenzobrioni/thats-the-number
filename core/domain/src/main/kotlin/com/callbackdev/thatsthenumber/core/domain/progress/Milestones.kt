package com.callbackdev.thatsthenumber.core.domain.progress

import com.callbackdev.thatsthenumber.core.domain.daily.CountedGame
import com.callbackdev.thatsthenumber.core.domain.daily.Streaks
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameRecord
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Milestone
import com.callbackdev.thatsthenumber.core.model.Nearness
import java.time.LocalDate

/**
 * The milestones (PLANNING.md §4.8; Open 49 and 55): a closed list, each a predicate over the
 * counted games with how near it is. Checked in the transaction that ends a game, unlocked once,
 * never taken back; recognition, never a key.
 */
object Milestones {
    /** A game's streak that is a milestone. */
    const val STREAK: Int = 7

    /** The numbers in the Notebook that are a milestone: reached at every level, the base too (Open 55). */
    const val NUMBERS: Int = 90

    /** How near each milestone is, from the counted [games], in the list's order. */
    fun nearness(games: Collection<GameRecord>): Map<Milestone, Nearness> =
        Milestone.entries.associateWith { nearness(games, it) }

    /** How near [milestone] is, from the counted [games]. */
    fun nearness(games: Collection<GameRecord>, milestone: Milestone): Nearness = when (milestone) {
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
            val most = dailiesWon(games).values.maxOfOrNull { day -> day.map { it.kind to it.level }.distinct().size }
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
    }

    /** The milestones the counted [games] reach. */
    fun reached(games: Collection<GameRecord>): Set<Milestone> = nearness(games).filterValues { it.reached }.keys

    /**
     * The milestones the counted [games] reach and [unlocked] does not hold yet: the ones to unlock
     * now. A milestone already unlocked is not asked again, so the check after a game stays light.
     */
    fun newlyReached(games: Collection<GameRecord>, unlocked: Set<Milestone>): Set<Milestone> =
        Milestone.entries.filter { it !in unlocked && nearness(games, it).reached }.toSet()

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
