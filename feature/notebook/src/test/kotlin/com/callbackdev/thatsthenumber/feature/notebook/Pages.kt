package com.callbackdev.thatsthenumber.feature.notebook

import com.callbackdev.thatsthenumber.core.domain.notebook.Notebook
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameRecord
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.NumberStanding
import java.time.LocalDate

/**
 * The Notebook's moments, for the tests that draw it and those that read its state: counted games
 * made by hand, each ending on the number it is asked to, in the order they are listed.
 */
internal object Pages {
    /** How a game ended, as the notebook reads it. */
    enum class Ended { FOUND, WITH_HELP, MISSED }

    /**
     * A counted game ended on [number] on [day]: the Riddle found or missed, a Target found with a
     * help; [id] orders the games, the later the higher.
     */
    fun record(number: Int, day: LocalDate, ended: Ended, id: Long): GameRecord {
        val target = ended == Ended.WITH_HELP
        return GameRecord(
            id = id,
            kind = if (target) GameKind.TARGET else GameKind.RIDDLE,
            mode = GameMode.DAILY,
            level = Level.INTERMEDIATE,
            date = day,
            startedOn = day,
            number = number,
            numbers = if (target) listOf(1, 2, 3, 4, 10) else null,
            status = if (ended == Ended.MISSED) GameStatus.LOST else GameStatus.WON,
            left = false,
            moves = 3,
            helps = if (target) 1 else 0,
            finishedAt = id * 1_000,
        )
    }

    /** A Notebook of [games]: each a number, the day it ended on and how; the last listed is met last. */
    fun notebook(vararg games: Triple<Int, LocalDate, Ended>): Notebook =
        Notebook.of(games.mapIndexed { i, (n, day, ended) -> record(n, day, ended, i + 1L) })

    private fun december(day: Int): LocalDate = LocalDate.of(2026, 12, day)

    private fun january(day: Int): LocalDate = LocalDate.of(2027, 1, day)

    /**
     * A month of games (18 December to 14 January): fourteen numbers, ten in the first hundred with
     * every standing, 12 met three times (found twice, missed once), 144 and 840 further on; the
     * number met last is 12, so the page opens on the first hundred with 12 opened. 28 is found
     * only with a help, 17 and 64 missed.
     */
    val month: Notebook = notebook(
        Triple(12, december(18), Ended.FOUND),
        Triple(17, december(18), Ended.MISSED),
        Triple(28, december(19), Ended.WITH_HELP),
        Triple(36, december(20), Ended.FOUND),
        Triple(144, december(21), Ended.FOUND),
        Triple(64, december(22), Ended.MISSED),
        Triple(97, december(23), Ended.FOUND),
        Triple(840, december(24), Ended.FOUND),
        Triple(12, december(25), Ended.MISSED),
        Triple(5, december(27), Ended.FOUND),
        Triple(45, december(28), Ended.WITH_HELP),
        Triple(81, december(30), Ended.FOUND),
        Triple(150, january(2), Ended.MISSED),
        Triple(212, january(3), Ended.FOUND),
        Triple(89, january(4), Ended.FOUND),
        Triple(12, january(4), Ended.FOUND),
    )

    /** The standings [month] gives the first hundred. */
    val firstHundred: Map<Int, NumberStanding> = mapOf(
        5 to NumberStanding.FOUND,
        12 to NumberStanding.FOUND,
        17 to NumberStanding.MISSED,
        28 to NumberStanding.FOUND_WITH_HELP,
        36 to NumberStanding.FOUND,
        45 to NumberStanding.FOUND_WITH_HELP,
        64 to NumberStanding.MISSED,
        81 to NumberStanding.FOUND,
        89 to NumberStanding.FOUND,
        97 to NumberStanding.FOUND,
    )
}
