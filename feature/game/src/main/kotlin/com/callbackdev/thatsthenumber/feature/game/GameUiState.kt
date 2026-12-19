package com.callbackdev.thatsthenumber.feature.game

import androidx.compose.runtime.Immutable
import com.callbackdev.thatsthenumber.core.domain.daily.Pools
import com.callbackdev.thatsthenumber.core.domain.facts.primeFactors
import com.callbackdev.thatsthenumber.core.domain.game.Game
import com.callbackdev.thatsthenumber.core.domain.script.DigitsScript
import com.callbackdev.thatsthenumber.core.domain.script.Membership
import com.callbackdev.thatsthenumber.core.domain.script.NumberScript
import com.callbackdev.thatsthenumber.core.domain.script.Roman
import com.callbackdev.thatsthenumber.core.domain.script.membership
import com.callbackdev.thatsthenumber.core.model.Family
import com.callbackdev.thatsthenumber.core.model.GameSetup
import com.callbackdev.thatsthenumber.core.model.GameState
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Mark
import com.callbackdev.thatsthenumber.core.model.Refusal
import com.callbackdev.thatsthenumber.core.model.Script

/** A row played, as the grid draws it: its symbols, their marks, and the number it reads as. */
@Immutable
data class RowUi(val symbols: List<String>, val marks: List<Mark>, val value: Long)

/**
 * The row being typed, as its script arranges it (Factors keeps it ascending), and the number it
 * reads as so far; none while it is empty.
 */
@Immutable
data class TypingUi(val symbols: List<String>, val value: Long?)

/**
 * A key of the keyboard: the tile it types, how it is written, its symbol's best mark so far, and
 * whether it is quiet now (the row is full, or it is a 0 that would start a number).
 */
@Immutable
data class KeyUi(val tile: Int, val symbol: String, val mark: Mark?, val quiet: Boolean)

/** What the page says is hidden (PLANNING.md §7.3), one sentence a script. */
sealed interface HiddenUi {
    /** Factors: the count of primes is the row's, and the number is [below] a bound. */
    data class Factors(val below: Long) : HiddenUi

    /** Digits: the day's family. */
    data class Digits(val family: Family) : HiddenUi

    /** Numerals: how many letters the numeral has. */
    data class Numerals(val letters: Int) : HiddenUi
}

/** A member of a family and why it belongs, as a refusal writes it: 3025 = 55². */
@Immutable
data class MemberUi(val number: Long, val membership: Membership)

/** Why a row was refused, with what its sentence names (PLANNING.md §4.1, §7.8). */
sealed interface RefusalUi {
    /** Digits: [number] is outside the [family]; its nearest members, one of them at the least. */
    data class NotInFamily(val family: Family, val number: Long, val below: MemberUi?, val above: MemberUi?) :
        RefusalUi

    /** Numerals: [typed] reads as a number whose numeral is [written]. */
    data class NotStandard(val typed: String, val written: String) : RefusalUi

    /** Numerals: the row reads above the largest numeral there is, [numeral], which is [number]. */
    data class OutOfRange(val numeral: String, val number: Long) : RefusalUi

    companion object {
        /**
         * What the page says of the engine's [refusal] of [row] (as it was arranged) in the game of
         * [setup]; null for the refusals that are never written: a row that is not full or starts
         * with 0, which the keyboard never lets be played, and a game that is over.
         */
        fun of(refusal: Refusal, row: List<Int>, setup: GameSetup): RefusalUi? = when (refusal) {
            is Refusal.NotInFamily -> {
                val family = checkNotNull(setup.family) { "a refusal of Digits without its family" }
                fun member(number: Long) = MemberUi(number, checkNotNull(family.membership(number)))
                NotInFamily(family, DigitsScript.value(row), refusal.below?.let(::member), refusal.above?.let(::member))
            }

            is Refusal.NotStandard -> NotStandard(Roman.text(row), Roman.text(refusal.written))

            Refusal.OutOfRange -> OutOfRange(Roman.text(Roman.write(Roman.MAX)), Roman.MAX)

            Refusal.Incomplete, Refusal.LeadingZero, Refusal.Finished -> null

            // Nothing begins a game in Hard until the page says its refusals (PLANNING.md §7.14, §11,
            // Phase 2, step 4).
            is Refusal.MustBeAt, is Refusal.MustHold -> null
        }
    }
}

/**
 * The number once the game is over, in its three scripts (PLANNING.md §7.4): its prime factors, its
 * digits, and its numeral's letters when it has one (a number below 4000).
 */
@Immutable
data class EndUi(val number: Long, val factors: List<Long>, val digits: List<Int>, val numeral: String?)

/**
 * The game page, all of it, from one game (PLANNING.md §7.3): drawn from this alone, so a test
 * draws any moment of a game without a database.
 *
 * @property refusalId which refusal this is, counted by the page: the same row refused twice shakes
 *   twice, and a page drawn again with its refusal still on it does not shake at all.
 * @property refuses whether a row of this game can be refused with a reason: not in Factors, where
 *   every row of five primes is a number (PLANNING.md §4.1).
 * @property showsValue whether a row carries its value at its end: not in Digits, where the row is
 *   the value and nothing is repeated.
 * @property widestValue the largest number a row of this game can read as, for the width of the
 *   values' column: the tiles never move as a row is typed.
 * @property end the number in its three scripts, once the game is over and it can be said.
 */
@Immutable
data class GameUiState(
    val script: Script,
    val dailyNumber: Int?,
    val tiles: Int,
    val attempts: Int,
    val rows: List<RowUi>,
    val typing: TypingUi,
    val keyboard: List<List<KeyUi>>,
    val canEnter: Boolean,
    val canDelete: Boolean,
    val status: GameStatus,
    val refusal: RefusalUi?,
    val refusalId: Int,
    val hidden: HiddenUi,
    val refuses: Boolean,
    val showsValue: Boolean,
    val widestValue: Long,
    val end: EndUi?,
) {
    val finished: Boolean get() = status.finished

    val attemptsUsed: Int get() = rows.size

    companion object {
        /** The page of [game], with the keys [typed] so far in the order they were pressed. */
        fun of(game: GameState, typed: List<Int>, refusal: RefusalUi?, refusalId: Int = 0): GameUiState {
            val setup = game.setup
            val script = NumberScript.of(setup)
            val marks = Game.marks(game)
            val keyMarks = Game.keys(game)
            val playing = !game.status.finished
            val arranged = script.arrange(typed)
            fun symbol(tile: Int) = symbolOf(setup.script, tile)
            return GameUiState(
                script = setup.script,
                dailyNumber = setup.dailyNumber,
                tiles = setup.tiles,
                attempts = setup.attempts,
                rows = game.rows.mapIndexed { i, row -> RowUi(row.map(::symbol), marks[i], script.value(row)) },
                typing = TypingUi(arranged.map(::symbol), script.value(arranged).takeIf { arranged.isNotEmpty() }),
                keyboard = keyboardOf(script).map { row ->
                    row.map { tile ->
                        KeyUi(
                            tile,
                            symbol(tile),
                            keyMarks[tile],
                            quiet =
                            !playing || script.type(typed, tile, setup) == typed,
                        )
                    }
                },
                canEnter = playing && typed.size == setup.tiles,
                canDelete = playing && typed.isNotEmpty(),
                status = game.status,
                refusal = refusal.takeIf { playing },
                refusalId = refusalId,
                hidden = when (setup.script) {
                    Script.FACTORS -> HiddenUi.Factors(Pools.FACTORS_BELOW)
                    Script.DIGITS -> HiddenUi.Digits(checkNotNull(setup.family) { "a game of Digits has its family" })
                    Script.NUMERALS -> HiddenUi.Numerals(setup.tiles)
                },
                refuses = setup.script != Script.FACTORS,
                showsValue = setup.script != Script.DIGITS,
                // Every place taken by the script's largest key: 23 five times, or seven M.
                widestValue = script.value(List(setup.tiles) { script.keys.last() }),
                end = if (playing) null else endOf(setup.hidden),
            )
        }

        /** A tile as its script writes it: the prime, the digit, the numeral's letter. */
        fun symbolOf(script: Script, tile: Int): String = when (script) {
            Script.FACTORS, Script.DIGITS -> tile.toString()
            Script.NUMERALS -> Roman.letter(tile).toString()
        }

        /**
         * The keyboard's two rows of symbols (PLANNING.md §7.3). Factors: 2 3 5 7 11, then the rest.
         * Digits: 1 2 3 4 5, then 6 7 8 9 0, the zero last as on a phone's dial. Numerals: I V X L,
         * then C D M.
         */
        fun keyboardOf(script: NumberScript): List<List<Int>> {
            val keys = when (script.script) {
                Script.DIGITS -> script.keys.filter { it != 0 } + 0
                Script.FACTORS, Script.NUMERALS -> script.keys
            }
            val first = (keys.size + 1) / 2
            return listOf(keys.take(first), keys.drop(first))
        }

        private fun endOf(number: Long) = EndUi(
            number = number,
            factors = primeFactors(number),
            digits = DigitsScript.spell(number),
            numeral = number.takeIf { it in Roman.MIN..Roman.MAX }?.let { Roman.text(Roman.write(it)) },
        )
    }
}
