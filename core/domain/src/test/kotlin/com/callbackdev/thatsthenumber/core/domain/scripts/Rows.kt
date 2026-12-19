package com.callbackdev.thatsthenumber.core.domain.scripts

import com.callbackdev.thatsthenumber.core.domain.scripts.script.NumberScript
import com.callbackdev.thatsthenumber.core.domain.scripts.script.Roman
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.scripts.Family
import com.callbackdev.thatsthenumber.core.model.scripts.GameSetup
import com.callbackdev.thatsthenumber.core.model.scripts.Script
import java.time.LocalDate

/** A row of Numerals from its letters, as a test reads best: `numeral("MCDXV")`. */
fun numeral(letters: String): List<Int> = letters.map { letter ->
    Roman.LETTERS.indexOf(letter).also { require(it >= 0) { "$letter is not a numeral's letter" } }
}

/** A row of Digits from its number, leading zeros kept: `digits("0123")`. */
fun digits(number: String): List<Int> = number.map { it - '0' }

/** A date every test's game can be of, when the date is not what is tested: the first daily's. */
val A_DAY: LocalDate = LocalDate.of(2026, 12, 18)

/**
 * A daily's setup with any hidden number, the tiles and the attempts as the daily has them: the
 * games the tests play are not only the ones a date gives.
 */
fun setup(
    script: Script,
    hidden: Long,
    family: Family? = null,
    attempts: Int = if (script == Script.NUMERALS) 4 else 6,
    tiles: Int = NumberScript.daily(script).spell(hidden).size,
): GameSetup = GameSetup(
    script = script,
    mode = GameMode.DAILY,
    date = A_DAY,
    dailyNumber = 1,
    hidden = hidden,
    tiles = tiles,
    attempts = attempts,
    family = family,
)
