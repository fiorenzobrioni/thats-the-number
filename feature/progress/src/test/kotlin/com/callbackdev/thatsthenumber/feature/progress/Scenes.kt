package com.callbackdev.thatsthenumber.feature.progress

import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameRecord
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.LatticeRecord
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Milestone
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.SlideRecord
import com.callbackdev.thatsthenumber.core.model.SlideStatus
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

    /** A counted game of Slide's, ended on [day], each later than the one before; a free one when [left]. */
    private fun slide(
        mode: SlideMode,
        day: LocalDate,
        moves: Int,
        top: Int,
        status: SlideStatus = SlideStatus.WON,
        level: Level? = null,
        fewest: Int? = null,
        score: Int = 0,
        left: Boolean = false,
    ): SlideRecord = SlideRecord(
        id = ++ids,
        mode = mode,
        level = level,
        date = if (mode == SlideMode.CLASSIC || left) null else day,
        startedOn = day,
        status = status,
        left = left,
        moves = moves,
        fewest = fewest,
        score = score,
        top = top,
        finishedAt = day.atTime(21, 0).toInstant(ZoneOffset.UTC).toEpochMilli() + ids,
    )

    /**
     * Slide's games of the same month, the player at the intermediate level.
     *
     * The classic: eight ended, one at 128, one at 64, four at 256, two at 512, the latest a 256; the
     * best score 7156. Make the 256: twelve days, eight made, the fewest pushes 158, today's missed.
     * Problems: twelve played, ten solved, seven of them in the fewest, one way seen, one left; the
     * latest solved with one push more. Quotients: ten boards, nine emptied, five in the fewest, three
     * with one more, one with three; the latest in the fewest.
     */
    val slides: List<SlideRecord> by lazy {
        buildList {
            val classics = listOf(256 to 2380, 64 to 640, 512 to 5204, 128 to 1120, 256 to 2816, 512 to 7156)
            (classics + listOf(256 to 3012, 256 to 2544)).forEachIndexed { i, (top, score) ->
                add(slide(SlideMode.CLASSIC, january(i + 1), 200, top, SlideStatus.ENDED, score = score))
            }
            listOf(171, 163, null, 158, 180, null, 169, 166, 175, null, 160, null).forEachIndexed { i, moves ->
                val status = if (moves == null) SlideStatus.LOST else SlideStatus.WON
                add(slide(SlideMode.DAY, january(i + 3), moves ?: 140, if (moves == null) 128 else 256, status))
            }
            val at = Level.INTERMEDIATE
            listOf(6, 6, 7, 6, 6, null, 7, 6, 6, 6, 7).forEachIndexed { i, moves ->
                val status = if (moves == null) SlideStatus.LOST else SlideStatus.WON
                add(slide(SlideMode.PROBLEM, january(i + 4), moves ?: 7, 64, status, at, fewest = 6))
            }
            add(slide(SlideMode.PROBLEM, january(8), 2, 32, SlideStatus.LOST, at, fewest = 6, left = true))
            listOf(8, 9, 8, null, 11, 9, 8, 9, 8, 8).forEachIndexed { i, moves ->
                val status = if (moves == null) SlideStatus.LOST else SlideStatus.WON
                add(slide(SlideMode.QUOTIENTS, january(i + 5), moves ?: 4, 24, status, at, fewest = 8))
            }
        }
    }

    /**
     * The Lattice's grids of the same month: 31 solved, 9 of 8, 4 of 6, 12 of 12, 4 of 18, one of 24 and
     * one of 36 (an intermediate), none of 30; seven of them with a help; the latest a 12.
     */
    val lattices: List<LatticeRecord> by lazy {
        val solved = listOf(8 to 9, 6 to 4, 18 to 4, 24 to 1, 36 to 1, 12 to 12)
        solved.flatMap { (number, count) ->
            List(count) { place -> number to place }
        }.mapIndexed { i, (number, place) ->
            LatticeRecord(
                id = i + 1L,
                number = number,
                level = if (number == 36) Level.INTERMEDIATE else Level.BASE,
                place = place,
                helps = if (i % 5 == 4) {
                    2
                } else if (i == 0) {
                    1
                } else {
                    0
                },
                finishedAt = january(10).atTime(20, 0).toInstant(ZoneOffset.UTC).toEpochMilli() + i,
            )
        }
    }

    /** The milestones unlocked with Slide's games among them: its 256 and its 512 too. */
    val unlockedWithSlide: Map<Milestone, LocalDate> =
        unlocked + mapOf(Milestone.TILE_256 to january(1), Milestone.TILE_512 to january(3))

    /** The player at the intermediate level in every game. */
    val settings = UserSettings()

    /** The page on the daily's month alone, as it opens: Target, at the player's level. */
    fun page(
        game: ProgressGame? = null,
        level: Level? = null,
        settings: UserSettings = Scenes.settings,
        today: LocalDate = TODAY,
    ): ProgressUiState = ProgressUiState.of(
        month,
        emptyList(),
        emptyList(),
        unlocked,
        settings,
        today,
        ProgressChoice(game, level = level),
    )

    /** The page on the whole month, Slide's [mode] shown. */
    fun slidePage(
        mode: SlideMode? = null,
        level: Level? = null,
        settings: UserSettings = Scenes.settings,
        slides: List<SlideRecord> = Scenes.slides,
    ): ProgressUiState = ProgressUiState.of(
        month,
        slides,
        emptyList(),
        unlockedWithSlide,
        settings,
        TODAY,
        ProgressChoice(ProgressGame.SLIDE, mode, level),
    )

    /** The page on the daily's month and the Lattice's grids, the Lattice shown. */
    fun latticePage(
        lattices: List<LatticeRecord> = Scenes.lattices,
        unlocked: Map<Milestone, LocalDate> = Scenes.unlocked,
    ): ProgressUiState = ProgressUiState.of(
        month,
        emptyList(),
        lattices,
        unlocked,
        settings,
        TODAY,
        ProgressChoice(ProgressGame.LATTICE),
    )
}

/** Target's or the Riddle's statistics, where a test knows the page shows them. */
internal val ProgressUiState.daily: DailyStatisticsUi get() = shown as DailyStatisticsUi

/** Slide's, the same way. */
internal val ProgressUiState.slide: SlideStatisticsUi get() = shown as SlideStatisticsUi

/** The Lattice's, the same way. */
internal val ProgressUiState.lattice: LatticeStatisticsUi get() = shown as LatticeStatisticsUi
