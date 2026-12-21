package com.callbackdev.thatsthenumber.core.domain.slide

import com.callbackdev.thatsthenumber.core.model.ClassicRecords
import com.callbackdev.thatsthenumber.core.model.DayRecords
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.PuzzleRecords
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.SlideRecord
import com.callbackdev.thatsthenumber.core.model.SlideRecords

/**
 * Slide's records (PLANNING.md §4.10; Open 71) from its counted [games], computed every time and
 * never kept as counters: a practice and a game under way are never a [SlideRecord].
 */
fun SlideRecords.Companion.of(games: Collection<SlideRecord>): SlideRecords {
    val classics = games.filter { it.mode == SlideMode.CLASSIC }
    val rows = ClassicRecords.REACHED
    // A game's row is the highest it reached, or the first: "128 or less" and "2048 or more".
    val byRow = classics.groupingBy { game -> rows.lastOrNull { it <= game.top } ?: rows.first() }.eachCount()
    val reached = rows.map { it to (byRow[it] ?: 0) }
    val days = games.filter { it.mode == SlideMode.DAY }
    return SlideRecords(
        classic = ClassicRecords(
            games = classics.size,
            bestScore = classics.maxOfOrNull { it.score },
            highest = classics.maxOfOrNull { it.top },
            reached = reached,
        ),
        day = DayRecords(
            played = days.size,
            made = days.count { it.won },
            missed = days.count { !it.won },
            fewest = days.filter { it.won }.minOfOrNull { it.moves },
            latest = days.maxWithOrNull(compareBy<SlideRecord> { it.finishedAt }.thenBy { it.id }),
        ),
        problems = Level.entries.associateWith { puzzles(games, SlideMode.PROBLEM, it) },
        quotients = Level.entries.associateWith { puzzles(games, SlideMode.QUOTIENTS, it) },
    )
}

private fun puzzles(games: Collection<SlideRecord>, mode: SlideMode, level: Level): PuzzleRecords {
    val mine = games.filter { it.mode == mode && it.level == level }
    val won = mine.filter { it.won }
    fun over(game: SlideRecord): Int = game.moves - checkNotNull(game.fewest)
    return PuzzleRecords(
        played = mine.size,
        won = won.size,
        inFewest = won.count { over(it) <= 0 },
        oneMore = won.count { over(it) == 1 },
        twoOrMore = won.count { over(it) >= 2 },
        waysSeen = mine.count { it.waySeen },
        left = mine.count { it.left },
    )
}
