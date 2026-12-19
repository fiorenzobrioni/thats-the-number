package com.callbackdev.thatsthenumber.feature.game

import androidx.compose.runtime.Immutable
import com.callbackdev.thatsthenumber.core.domain.facts.primeFactors
import com.callbackdev.thatsthenumber.core.domain.scripts.daily.Pools
import com.callbackdev.thatsthenumber.core.domain.scripts.game.Game
import com.callbackdev.thatsthenumber.core.domain.scripts.level.Levels
import com.callbackdev.thatsthenumber.core.domain.scripts.script.DigitsScript
import com.callbackdev.thatsthenumber.core.domain.scripts.script.FactorsScript
import com.callbackdev.thatsthenumber.core.domain.scripts.script.Membership
import com.callbackdev.thatsthenumber.core.domain.scripts.script.NumberScript
import com.callbackdev.thatsthenumber.core.domain.scripts.script.Roman
import com.callbackdev.thatsthenumber.core.domain.scripts.script.membership
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.scripts.Family
import com.callbackdev.thatsthenumber.core.model.scripts.GameSetup
import com.callbackdev.thatsthenumber.core.model.scripts.GameState
import com.callbackdev.thatsthenumber.core.model.scripts.Mark
import com.callbackdev.thatsthenumber.core.model.scripts.Refusal
import com.callbackdev.thatsthenumber.core.model.scripts.Script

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

/** What the page says is hidden (PLANNING.md §7.3, §7.14), one sentence a script. */
sealed interface HiddenUi {
    /**
     * Factors: the count of primes is the [level]'s, and the number is [below] a bound where the
     * level has one (the base level's numbers are every product of four primes, and say none).
     */
    data class Factors(val level: Level, val below: Long?) : HiddenUi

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

    /**
     * Hard: [symbol] was found right at [position] (from 0, in the row as it is arranged) and must
     * stay there (PLANNING.md §4.4). [script] says what a tile is called: a factor, a digit, a letter.
     */
    data class MustBeAt(val script: Script, val position: Int, val symbol: String) : RefusalUi

    /** Hard: [symbol] was found [times] times in one row, and a row must hold it as often. */
    data class MustHold(val script: Script, val symbol: String, val times: Int) : RefusalUi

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

            is Refusal.MustBeAt ->
                MustBeAt(setup.script, refusal.position, GameUiState.symbolOf(setup.script, refusal.tile))

            is Refusal.MustHold -> MustHold(
                setup.script,
                GameUiState.symbolOf(setup.script, refusal.tile),
                refusal.times,
            )

            Refusal.Incomplete, Refusal.LeadingZero, Refusal.Finished -> null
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
 * What the end card offers next (PLANNING.md §7.14): a day's game over, counted or practice, is
 * played again as practice; a free game over gives way to another number.
 */
enum class NextUi {
    PRACTICE,
    ANOTHER,
}

/**
 * The game page, all of it, from one game (PLANNING.md §7.3, §7.14): drawn from this alone, so a
 * test draws any moment of a game without a database.
 *
 * @property dailyNumber a daily's number (#12), null for a free game.
 * @property level the level a free game is played at; a daily's is always the intermediate one, and
 *   its line says its number instead.
 * @property practice whether this daily is a practice replay, not the day's counted game.
 * @property hard whether the game is played in Hard (PLANNING.md §4.4).
 * @property asking whether the page asks if this free number is to be left (PLANNING.md §4.14), in
 *   the keyboard's place.
 * @property left whether the game was left: lost with attempts still to play.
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
    val level: Level,
    val practice: Boolean,
    val hard: Boolean,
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
    val asking: Boolean = false,
    val left: Boolean = false,
    val next: NextUi? = null,
) {
    val finished: Boolean get() = status.finished

    val attemptsUsed: Int get() = rows.size

    /** Whether this is a free game: its line says its level, and it can be left. */
    val free: Boolean get() = dailyNumber == null

    companion object {
        /**
         * The page of [game], with the keys [typed] so far in the order they were pressed; [practice]
         * when it is a daily's practice replay, [asking] when the page asks whether to leave it
         * (only a free game under way with a row is ever asked).
         */
        fun of(
            game: GameState,
            typed: List<Int>,
            refusal: RefusalUi?,
            refusalId: Int = 0,
            practice: Boolean = false,
            asking: Boolean = false,
        ): GameUiState {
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
                level = setup.level,
                practice = practice,
                hard = setup.hard,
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
                    Script.FACTORS -> HiddenUi.Factors(setup.level, factorsBelow(setup.level))
                    Script.DIGITS -> HiddenUi.Digits(checkNotNull(setup.family) { "a game of Digits has its family" })
                    Script.NUMERALS -> HiddenUi.Numerals(setup.tiles)
                },
                // In Hard a row of Factors can be refused too (PLANNING.md §7.14).
                refuses = setup.script != Script.FACTORS || setup.hard,
                showsValue = setup.script != Script.DIGITS,
                widestValue = widestValue(script, setup.tiles),
                end = if (playing) null else endOf(setup.hidden),
                asking = asking && playing && setup.mode == GameMode.FREE && game.rows.isNotEmpty(),
                left = game.left,
                next = when {
                    playing -> null
                    setup.mode == GameMode.DAILY -> NextUi.PRACTICE
                    else -> NextUi.ANOTHER
                },
            )
        }

        /**
         * The largest number a row can read as, for the values' column: below the bound, where the
         * level has one (99,999 at Factors' advanced level, Open 19); otherwise every place taken by
         * the script's largest key: 23 five times, or seven M.
         */
        internal fun widestValue(script: NumberScript, tiles: Int): Long =
            (script as? FactorsScript)?.rowsBelow?.let { it - 1 } ?: script.value(List(tiles) { script.keys.last() })

        /** The bound a level of Factors says its number is below: none at the base level. */
        private fun factorsBelow(level: Level): Long? = when (level) {
            Level.BASE -> null
            Level.INTERMEDIATE -> Pools.FACTORS_BELOW
            Level.ADVANCED -> Levels.FACTORS_ADVANCED_BELOW
        }

        /** A tile as its script writes it: the prime, the digit, the numeral's letter. */
        fun symbolOf(script: Script, tile: Int): String = when (script) {
            Script.FACTORS, Script.DIGITS -> tile.toString()
            Script.NUMERALS -> Roman.letter(tile).toString()
        }

        /**
         * The keyboard's rows of symbols (PLANNING.md §7.3, §7.14): as few rows as five keys a row
         * allow, shared out as evenly as they go, the longer first. Factors: 2 3 5 7 11 alone at the
         * base level; 2 3 5 7 11, then 13 17 19 23 at the daily's; three rows of five at the
         * advanced level. Digits: 1 2 3 4 5, then 6 7 8 9 0, the zero last as on a phone's dial.
         * Numerals: I V X L, then C D M.
         */
        fun keyboardOf(script: NumberScript): List<List<Int>> {
            val keys = when (script.script) {
                Script.DIGITS -> script.keys.filter { it != 0 } + 0
                Script.FACTORS, Script.NUMERALS -> script.keys
            }
            val rows = (keys.size + KEYS_A_ROW - 1) / KEYS_A_ROW
            val across = (keys.size + rows - 1) / rows
            return keys.chunked(across)
        }

        /** Five keys across a 320dp phone are 51dp wide: every key keeps a finger's 48dp. */
        private const val KEYS_A_ROW = 5

        private fun endOf(number: Long) = EndUi(
            number = number,
            factors = primeFactors(number),
            digits = DigitsScript.spell(number),
            numeral = number.takeIf { it in Roman.MIN..Roman.MAX }?.let { Roman.text(Roman.write(it)) },
        )
    }
}
