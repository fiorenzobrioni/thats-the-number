package com.callbackdev.thatsthenumber.core.domain.progress

import com.callbackdev.thatsthenumber.core.domain.riddle.RiddleLevel
import com.callbackdev.thatsthenumber.core.domain.target.Solver
import com.callbackdev.thatsthenumber.core.domain.target.TargetLevel
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameRecord
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Statistics
import com.callbackdev.thatsthenumber.core.model.StatisticsRow

/**
 * A game's statistics at a level (PLANNING.md §4.8; Open 47): its counted [games], dailies and
 * free games together (games of another kind or level are passed over), computed every time.
 *
 * The distribution has a row for every count of moves the level allows, from its fewest to its
 * most, and one for the games not found: Target's steps on the line when the target came (base 2
 * and 3, intermediate 3 and 4, advanced 3 to 5), the Riddle's attempt that found the number (1 to
 * the level's attempts). A Target given up, a free game left and a Riddle's attempts spent are not
 * found.
 *
 * @throws IllegalArgumentException for a game won in a count of moves its level cannot have.
 */
fun Statistics.Companion.of(games: Collection<GameRecord>, kind: GameKind, level: Level): Statistics {
    val mine = games.filter { it.kind == kind && it.level == level }
    val moves = when (kind) {
        GameKind.TARGET -> TargetLevel.of(level).let { it.fewest until it.count }
        GameKind.RIDDLE -> 1..RiddleLevel.of(level).attempts
    }
    val won = mine.filter { it.won }
    won.forEach { require(it.moves in moves) { "a $kind won in ${it.moves} moves at $level" } }
    val rows = moves.map { m -> StatisticsRow.In(m) to won.count { it.moves == m } } +
        (StatisticsRow.NotFound to mine.size - won.size)
    val latest = mine.maxWithOrNull(compareBy<GameRecord> { it.finishedAt }.thenBy { it.id })
    return Statistics(
        kind = kind,
        level = level,
        played = mine.size,
        won = won.size,
        dailies = mine.count { it.mode == GameMode.DAILY },
        free = mine.count { it.mode == GameMode.FREE },
        distribution = rows,
        withHelp = won.count { it.withHelp },
        shortest = if (kind == GameKind.TARGET) won.count(::onShortestWay) else 0,
        latest = latest?.let { if (it.won) StatisticsRow.In(it.moves) else StatisticsRow.NotFound },
    )
}

/**
 * Whether a Target was won in as few steps as a shortest way of its puzzle (PLANNING.md §4.8), help
 * or none: no way of fewer steps reaches its target. A game not won, or not a Target, is not.
 */
fun onShortestWay(game: GameRecord): Boolean {
    if (game.kind != GameKind.TARGET || !game.won) return false
    val numbers = checkNotNull(game.numbers) { "a Target keeps its numbers" }
    return !Solver.reaches(numbers, game.number, game.moves - 1, TargetLevel.of(game.level).operations)
}
