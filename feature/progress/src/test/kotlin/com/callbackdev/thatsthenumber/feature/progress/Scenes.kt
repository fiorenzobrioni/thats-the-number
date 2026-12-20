package com.callbackdev.thatsthenumber.feature.progress

import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameRecord
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Milestone
import com.callbackdev.thatsthenumber.core.model.UserSettings
import java.time.LocalDate
import java.time.ZoneOffset

/**
 * The progress page's moments, for the tests that draw it and those that read its state: counted
 * games made by hand, at the intermediate level, on the reference's #1 intermediate Target (5, 5, 5,
 * 7, 15 → 93, three steps at the fewest).
 */
internal object Scenes {
    val TODAY: LocalDate = LocalDate.of(2027, 1, 14)
    private val TARGET_NUMBERS = listOf(5, 5, 5, 7, 15)
    private const val TARGET = 93

    private fun december(day: Int): LocalDate = LocalDate.of(2026, 12, day)

    private fun january(day: Int): LocalDate = LocalDate.of(2027, 1, day)

    private var ids = 0L

    /** A counted game ended on [day]; a free game when [free], a daily of [day] else. */
    fun game(
        kind: GameKind,
        day: LocalDate,
        moves: Int,
        won: Boolean = true,
        helps: Int = 0,
        free: Boolean = false,
        left: Boolean = false,
        level: Level = Level.INTERMEDIATE,
        number: Int = TARGET,
    ): GameRecord = GameRecord(
        id = ++ids,
        kind = kind,
        mode = if (free) GameMode.FREE else GameMode.DAILY,
        level = level,
        date = if (free) null else day,
        startedOn = day,
        number = number,
        numbers = if (kind == GameKind.TARGET) TARGET_NUMBERS else null,
        status = if (won) GameStatus.WON else GameStatus.LOST,
        left = left,
        moves = moves,
        helps = helps,
        // Each later than the one before, on its day: the latest is the last listed.
        finishedAt = day.atTime(20, 0).toInstant(ZoneOffset.UTC).toEpochMilli() + ids,
    )

    /**
     * A month of games (18 December to 14 January), the player at the intermediate level in both.
     *
     * Target: every day from 18 to 30 December won (13 days), then 1 to 4 January won, the 5th lost,
     * the 6th to the 14th won (9 days running); three free games, two won and one left. 30 played,
     * 28 found (93%), 27 of the day and 3 free; four in 4 steps (20 and 27 December, 8 January, the
     * free game of 3 January), 24 in 3; two found with help (22 December, 12 January).
     *
     * Riddle: 20 to 25 December won (6 days), 9 January lost, 10 to 14 January won (5 days): 12
     * played, 11 found; by the attempt, 1: 1, 2: 5, 3: 3, 4: 2, 5: 0, not found 1. The latest game
     * of each is today's: Target's in 3 steps, the Riddle's at the fourth attempt.
     */
    val month: List<GameRecord> by lazy {
        buildList {
            (18..30).forEach { d ->
                add(
                    game(
                        GameKind.TARGET,
                        december(d),
                        moves = if (d == 20 || d == 27) 4 else 3,
                        helps = if (d == 22) 1 else 0,
                    ),
                )
            }
            val riddle = mapOf(20 to 2, 21 to 3, 22 to 2, 23 to 4, 24 to 1, 25 to 2)
            riddle.forEach { (d, m) -> add(game(GameKind.RIDDLE, december(d), moves = m, number = 10 + d)) }
            (1..4).forEach { d -> add(game(GameKind.TARGET, january(d), moves = 3)) }
            add(game(GameKind.TARGET, january(3), moves = 4, free = true))
            add(game(GameKind.TARGET, january(5), moves = 2, won = false))
            (6..14).forEach { d ->
                if (d == 7) add(game(GameKind.TARGET, january(7), moves = 3, free = true))
                if (d == 9) add(game(GameKind.RIDDLE, january(9), moves = 5, won = false, number = 70))
                if (d == 13) add(game(GameKind.TARGET, january(13), moves = 1, won = false, free = true, left = true))
                add(
                    game(
                        GameKind.TARGET,
                        january(d),
                        moves = if (d == 8) 4 else 3,
                        helps = if (d == 12) 1 else 0,
                    ),
                )
                val attempt = mapOf(10 to 2, 11 to 3, 12 to 3, 13 to 2, 14 to 4)[d]
                if (attempt != null) add(game(GameKind.RIDDLE, january(d), moves = attempt, number = 70 + d))
            }
        }
    }

    /** The milestones the month unlocked: seven in a row on 24 December, both in a day on the 20th. */
    val unlocked: Map<Milestone, LocalDate> = mapOf(
        Milestone.SEVEN_IN_A_ROW to december(24),
        Milestone.BOTH_IN_A_DAY to december(20),
    )

    /** The player at the intermediate level in both games. */
    val settings = UserSettings()

    /** The page on the month, as it opens: Target, at the player's level. */
    fun page(kind: GameKind? = null, level: Level? = null, settings: UserSettings = Scenes.settings): ProgressUiState =
        ProgressUiState.of(month, unlocked, settings, TODAY, kind, level)
}
