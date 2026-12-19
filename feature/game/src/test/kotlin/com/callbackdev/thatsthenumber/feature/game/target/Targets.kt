package com.callbackdev.thatsthenumber.feature.game.target

import com.callbackdev.thatsthenumber.core.domain.daily.Dailies
import com.callbackdev.thatsthenumber.core.domain.daily.Puzzles
import com.callbackdev.thatsthenumber.core.domain.target.Target
import com.callbackdev.thatsthenumber.core.domain.target.TargetPlay
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameSetup
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Operation
import com.callbackdev.thatsthenumber.core.model.TargetRefusal
import com.callbackdev.thatsthenumber.core.model.TargetState
import com.callbackdev.thatsthenumber.core.model.TargetStep
import java.time.LocalDate

/**
 * The games the page's tests play: the days' own, through the real engine. 14 January 2027 is
 * daily #28: Base 3, 4, 4, 8 to 13; Intermediate 6, 6, 10, 10, 25 to 176, in three steps (25 + 6,
 * × 6, − 10); Advanced 3, 3, 7, 10, 25, 75 to 336.
 */
internal object Targets {
    val DAY: LocalDate = LocalDate.of(2027, 1, 14)

    fun daily(level: Level, date: LocalDate = DAY): GameSetup =
        checkNotNull(Dailies.of(GameKind.TARGET, level, date)) { "no daily on $date" }

    fun free(level: Level, index: Long = 0): GameSetup = GameSetup(
        GameKind.TARGET,
        GameMode.FREE,
        level,
        null,
        null,
        Puzzles.of(GameKind.TARGET, level, GameMode.FREE, index),
    )

    fun start(level: Level): TargetState = Target.start(daily(level))

    /** The places of [a] and [b] on the table, two places even when the two are one number. */
    fun TargetState.places(a: Int, b: Int): Pair<Int, Int> {
        val first = table.indexOf(a)
        check(first >= 0) { "$a is not on $table" }
        val second = table.indices.first { it != first && table[it] == b }
        return first to second
    }

    /** [a] [operation] [b] played, by the numbers on the table: the result in [b]'s place. */
    fun TargetState.step(a: Int, operation: Operation, b: Int): TargetState {
        val (first, second) = places(a, b)
        return when (val play = Target.play(this, TargetStep(first, operation, second))) {
            is TargetPlay.Accepted -> play.state
            is TargetPlay.Refused -> error("$a $operation $b refused: ${play.refusal}")
        }
    }

    /** What [a] [operation] [b] is refused with. */
    fun TargetState.refusal(a: Int, operation: Operation, b: Int): TargetRefusal {
        val (first, second) = places(a, b)
        val play = Target.play(this, TargetStep(first, operation, second))
        return (play as? TargetPlay.Refused)?.refusal ?: error("$a $operation $b was played")
    }

    /** The day's Intermediate won in its three steps. */
    fun intermediateWon(): TargetState = start(Level.INTERMEDIATE)
        .step(25, Operation.PLUS, 6)
        .step(31, Operation.TIMES, 6)
        .step(186, Operation.MINUS, 10)
}
