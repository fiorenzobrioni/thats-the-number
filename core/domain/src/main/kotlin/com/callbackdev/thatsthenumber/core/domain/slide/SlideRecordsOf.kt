package com.callbackdev.thatsthenumber.core.domain.slide

import com.callbackdev.thatsthenumber.core.model.ClassicRecords
import com.callbackdev.thatsthenumber.core.model.DayRecords
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.PuzzleRecords
import com.callbackdev.thatsthenumber.core.model.PuzzleRow
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.SlideRecord
import com.callbackdev.thatsthenumber.core.model.SlideRecords

/**
 * Slide's records (PLANNING.md §4.10; Open 71) from its counted [games], computed every time and
 * never kept as counters: a practice and a game under way are never a [SlideRecord].
 */
fun SlideRecords.Companion.of(games: Collection<SlideRecord>): SlideRecords {
    val classics = games.filter { it.mode == SlideMode.CLASSIC }
    val byRow = classics.groupingBy { ClassicRecords.rowOf(it.top) }.eachCount()
    val reached = ClassicRecords.REACHED.map { it to (byRow[it] ?: 0) }
    val days = games.filter { it.mode == SlideMode.DAY }
    return SlideRecords(
        classic = ClassicRecords(
            games = classics.size,
            bestScore = classics.maxOfOrNull { it.score },
            highest = classics.maxOfOrNull { it.top },
            reached = reached,
            latest = classics.latest()?.let { ClassicRecords.rowOf(it.top) },
        ),
        day = DayRecords(
            played = days.size,
            made = days.count { it.won },
            missed = days.count { !it.won },
            fewest = days.filter { it.won }.minOfOrNull { it.moves },
            latest = days.latest(),
        ),
        problems = Level.entries.associateWith { puzzles(games, SlideMode.PROBLEM, it) },
        quotients = Level.entries.associateWith { puzzles(games, SlideMode.QUOTIENTS, it) },
    )
}

private fun puzzles(games: Collection<SlideRecord>, mode: SlideMode, level: Level): PuzzleRecords {
    val mine = games.filter { it.mode == mode && it.level == level }
    val won = mine.filter { it.won }
    val byRow = mine.groupingBy(::rowOf).eachCount()
    fun count(row: PuzzleRow?): Int = byRow[row] ?: 0
    return PuzzleRecords(
        played = mine.size,
        won = won.size,
        inFewest = count(PuzzleRow.IN_FEWEST),
        oneMore = count(PuzzleRow.ONE_MORE),
        twoOrMore = count(PuzzleRow.TWO_OR_MORE),
        waysSeen = count(PuzzleRow.WAY_SEEN),
        left = count(null),
        latest = mine.latest()?.let(::rowOf),
    )
}

/** The row a Problem or a board is counted in; null for a free one left. */
private fun rowOf(game: SlideRecord): PuzzleRow? = when {
    game.left -> null

    !game.won -> PuzzleRow.WAY_SEEN

    else -> {
        val over = game.moves - checkNotNull(game.fewest)
        if (over <= 0) {
            PuzzleRow.IN_FEWEST
        } else if (over == 1) {
            PuzzleRow.ONE_MORE
        } else {
            PuzzleRow.TWO_OR_MORE
        }
    }
}

/** The game ended last. */
private fun List<SlideRecord>.latest(): SlideRecord? =
    maxWithOrNull(compareBy<SlideRecord> { it.finishedAt }.thenBy { it.id })
