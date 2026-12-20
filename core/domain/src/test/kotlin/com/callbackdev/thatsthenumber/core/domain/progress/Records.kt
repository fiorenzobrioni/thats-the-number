package com.callbackdev.thatsthenumber.core.domain.progress

import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameRecord
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Level
import java.time.LocalDate

/**
 * Counted games for the progress tests, made by hand: the puzzles are the reference's where a test
 * needs one (#1's Targets: base 3, 6, 7, 7 → 55; intermediate 5, 5, 5, 7, 15 → 93; advanced 1, 5,
 * 6, 10, 50, 100 → 271, three steps; #10's advanced 3, 8, 10, 10, 75, 100 → 785, four).
 */
internal object Records {
    val FIRST: LocalDate = LocalDate.of(2026, 12, 18)
    val ADVANCED_THREE: Pair<List<Int>, Int> = listOf(1, 5, 6, 10, 50, 100) to 271
    val ADVANCED_FOUR: Pair<List<Int>, Int> = listOf(3, 8, 10, 10, 75, 100) to 785

    private var ids = 0L

    /** A day's counted game of [date], begun [lateBy] days after it. */
    fun daily(
        kind: GameKind,
        level: Level,
        date: LocalDate,
        status: GameStatus = GameStatus.WON,
        number: Int = if (kind == GameKind.TARGET) 55 else 50,
        moves: Int = if (kind == GameKind.TARGET) firstMoves(level) else 3,
        helps: Int = 0,
        lateBy: Long = 0,
        numbers: List<Int>? = if (kind == GameKind.TARGET) listOf(3, 6, 7, 7) else null,
        finishedAt: Long = ids * 1000,
    ) = GameRecord(
        id = ++ids,
        kind = kind,
        mode = GameMode.DAILY,
        level = level,
        date = date,
        startedOn = date.plusDays(lateBy),
        number = number,
        numbers = numbers,
        status = status,
        left = false,
        moves = moves,
        helps = helps,
        finishedAt = finishedAt,
    )

    /** A free game begun on [on]. */
    fun free(
        kind: GameKind,
        level: Level,
        on: LocalDate = FIRST,
        status: GameStatus = GameStatus.WON,
        number: Int = if (kind == GameKind.TARGET) 55 else 50,
        moves: Int = if (kind == GameKind.TARGET) firstMoves(level) else 3,
        helps: Int = 0,
        left: Boolean = false,
        numbers: List<Int>? = if (kind == GameKind.TARGET) listOf(3, 6, 7, 7) else null,
        finishedAt: Long = ids * 1000,
    ) = GameRecord(
        id = ++ids,
        kind = kind,
        mode = GameMode.FREE,
        level = level,
        date = null,
        startedOn = on,
        number = number,
        numbers = numbers,
        status = status,
        left = left,
        moves = moves,
        helps = helps,
        finishedAt = finishedAt,
    )

    private fun firstMoves(level: Level): Int = if (level == Level.BASE) 2 else 3
}
