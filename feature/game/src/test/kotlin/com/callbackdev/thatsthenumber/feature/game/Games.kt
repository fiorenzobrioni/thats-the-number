package com.callbackdev.thatsthenumber.feature.game

import com.callbackdev.thatsthenumber.core.domain.scripts.daily.Dailies
import com.callbackdev.thatsthenumber.core.domain.scripts.game.Game
import com.callbackdev.thatsthenumber.core.domain.scripts.game.Play
import com.callbackdev.thatsthenumber.core.domain.scripts.level.Levels
import com.callbackdev.thatsthenumber.core.domain.scripts.script.NumberScript
import com.callbackdev.thatsthenumber.core.domain.scripts.script.Roman
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.scripts.Family
import com.callbackdev.thatsthenumber.core.model.scripts.GameSetup
import com.callbackdev.thatsthenumber.core.model.scripts.GameState
import com.callbackdev.thatsthenumber.core.model.scripts.Script
import java.time.LocalDate

/**
 * The games the page's tests draw: the first dailies, the reference's (`tools/reference/daily.py`).
 * On 18 December 2026, daily 1, Factors hides 20 230 = 2 · 5 · 7 · 17 · 17, Digits 3969, a square,
 * and Numerals 717 = DCCXVII.
 */
internal object Games {
    val FIRST: LocalDate = LocalDate.of(2026, 12, 18)

    /** The daily of [script] on [date], not yet played. */
    fun daily(script: Script, date: LocalDate = FIRST): GameState =
        Game.start(checkNotNull(Dailies.of(script, date)) { "no daily on $date" })

    /** The first daily of Digits whose family is [family]. */
    fun digitsOf(family: Family): GameState {
        val date = generateSequence(FIRST) { it.plusDays(1) }.first { Dailies.family(it.dayOfWeek) == family }
        return daily(Script.DIGITS, date)
    }

    /** The game after [rows], each accepted. */
    fun GameState.played(vararg rows: List<Int>): GameState = rows.fold(this) { state, row ->
        val play = Game.play(state, row)
        check(play is Play.Accepted) { "$row was refused: $play" }
        play.state
    }

    /** The page of [game] with the keys [typed]; with [refused] the row is on it, and why it was refused. */
    fun page(game: GameState, typed: List<Int> = emptyList(), refused: List<Int>? = null): GameUiState {
        if (refused == null) return GameUiState.of(game, typed, null)
        val play = Game.play(game, refused)
        check(play is Play.Refused) { "$refused was accepted" }
        val row = NumberScript.of(game.setup).arrange(refused)
        return GameUiState.of(game, refused, RefusalUi.of(play.refusal, row, game.setup))
    }

    /** A row of Digits: "3025". */
    fun digits(text: String): List<Int> = text.map { it - '0' }

    /** A row of Numerals: "DCCXVII". */
    fun numeral(text: String): List<Int> = text.map { Roman.LETTERS.indexOf(it).also { tile -> check(tile >= 0) } }

    /** A row of Factors: [number]'s primes, ascending. */
    fun factorsOf(number: Long): List<Int> = Levels.of(Script.FACTORS, Level.ADVANCED).numberScript.spell(number)

    /**
     * A free game of [script] at [level] hiding [hidden], not yet played: its tiles and attempts the
     * level's, in Digits of [family].
     */
    fun free(
        script: Script,
        level: Level,
        hidden: Long,
        tiles: Int,
        family: Family? = null,
        hard: Boolean = false,
    ): GameState = Game.start(
        GameSetup(
            script = script,
            mode = GameMode.FREE,
            date = null,
            dailyNumber = null,
            hidden = hidden,
            tiles = tiles,
            attempts = Levels.of(script, level).attempts,
            family = family,
            level = level,
            hard = hard,
        ),
    )

    /** A daily of [script] on [date] played in Hard. */
    fun hardDaily(script: Script, date: LocalDate = FIRST): GameState {
        val setup = checkNotNull(Dailies.of(script, date)) { "no daily on $date" }
        return Game.start(setup.copy(hard = true))
    }
}
