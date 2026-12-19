package com.callbackdev.thatsthenumber.feature.home

import com.callbackdev.thatsthenumber.core.domain.scripts.daily.CountedGame
import com.callbackdev.thatsthenumber.core.domain.scripts.daily.Dailies
import com.callbackdev.thatsthenumber.core.domain.scripts.game.Game
import com.callbackdev.thatsthenumber.core.domain.scripts.level.FreePlay
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.UserSettings
import com.callbackdev.thatsthenumber.core.model.scripts.GameState
import com.callbackdev.thatsthenumber.core.model.scripts.Script
import java.time.LocalDate
import java.time.YearMonth

/** The start page's moments, for the tests that draw it and those that read its state. */
internal object Scenes {
    val FIRST: LocalDate = Dailies.FIRST

    /** A day well into the archive: 19 January 2027, #33, a month behind it. */
    val TODAY: LocalDate = LocalDate.of(2027, 1, 19)

    fun found(script: Script, date: LocalDate, used: Int, on: LocalDate = date) =
        CountedGame(script, date, on, GameStatus.WON, used)

    fun missed(script: Script, date: LocalDate, used: Int = 6, on: LocalDate = date) =
        CountedGame(script, date, on, GameStatus.LOST, used)

    fun underWay(script: Script, date: LocalDate, used: Int, on: LocalDate = date) =
        CountedGame(script, date, on, GameStatus.PLAYING, used)

    fun opened(script: Script, date: LocalDate) = CountedGame(script, date, date, GameStatus.PLAYING, 0)

    /**
     * A month with every result (January 2027 to the 19th): a run of found days in each script, a
     * miss, a day under way, days caught up later, found and missed, and days never played.
     */
    val january: List<CountedGame> = buildList {
        for (day in 1..18) {
            val date = LocalDate.of(2027, 1, day)
            when {
                day <= 4 -> Script.entries.forEach { add(found(it, date, 2 + day % 4)) }

                day == 5 -> {
                    add(found(Script.FACTORS, date, 3))
                    add(missed(Script.DIGITS, date))
                    add(missed(Script.NUMERALS, date, 4))
                }

                day == 7 -> {
                    add(found(Script.FACTORS, date, 4, on = date.plusDays(2)))
                    add(missed(Script.DIGITS, date, on = date.plusDays(3)))
                }

                day == 9 -> add(underWay(Script.NUMERALS, date, 2))

                day in 12..18 -> {
                    add(found(Script.FACTORS, date, 1 + day % 5))
                    if (day >= 15) add(found(Script.DIGITS, date, 2 + day % 3))
                    if (day == 14) add(missed(Script.NUMERALS, date, 4))
                }
            }
        }
        // Today: Factors found, Digits under way, Numerals to play.
        add(found(Script.FACTORS, TODAY, 3))
        add(underWay(Script.DIGITS, TODAY, 2))
    }

    /** A free game of [script] at [level] with [rows] played. */
    fun free(script: Script, level: Level, vararg rows: List<Int>): GameState =
        Game.resume(FreePlay.setup(script, level, 0), rows.toList())

    fun state(
        date: LocalDate = TODAY,
        counted: List<CountedGame> = january,
        settings: UserSettings = UserSettings(),
        free: Map<Script, GameState> = emptyMap(),
        latestFree: Script? = null,
        month: YearMonth? = null,
        opened: LocalDate? = null,
    ) = HomeUiState.of(date, counted, settings, free, latestFree, month, opened)
}
