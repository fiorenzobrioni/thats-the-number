package com.callbackdev.thatsthenumber.core.domain.share

import com.callbackdev.thatsthenumber.core.domain.riddle.Riddle
import com.callbackdev.thatsthenumber.core.model.Direction
import com.callbackdev.thatsthenumber.core.model.GameState
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Operation
import com.callbackdev.thatsthenumber.core.model.RiddleState
import com.callbackdev.thatsthenumber.core.model.TargetState

/**
 * The words a shared line is made of, in the player's language, the page's to give (PLANNING.md
 * §4.16): the domain puts them together and never writes a sentence of its own.
 *
 * @property app the app's name, the same in every language.
 * @property game the game's name: "Target", "Bersaglio".
 * @property level the level's name.
 * @property freePlay what a free game is called in place of its daily's number.
 * @property built how a Target won went: "Built in 3 steps, with 1 help".
 */
data class ShareWords(val app: String, val game: String, val level: String, val freePlay: String, val built: String)

/**
 * A result shared as text (PLANNING.md §4.16; Open 50), without the number: never a numeral of the
 * puzzle, only how the game went. Offered for a counted game, a day's or a free one; never a
 * practice's, which is the page's to leave out.
 *
 * - Target: "That's The Number · Target #12 · Intermediate", then how it was built, then the
 *   operations played in the line's order (➕ ✖️ ➖ ➗). Given up or left: the first line ends "· X",
 *   and nothing follows.
 * - Riddle: "That's The Number · Riddle #12 · Base · 3/5", then an arrow for each attempt missed (⬆️
 *   the number was higher, ⬇️ lower) and 🟦 for the one that found it. Lost: "X/5", and the arrows.
 */
object ShareText {
    const val PLUS: String = "\u2795"
    const val MINUS: String = "\u2796"
    const val TIMES: String = "\u2716\uFE0F"
    const val DIVIDED: String = "\u2797"
    const val HIGHER: String = "\u2B06\uFE0F"
    const val LOWER: String = "\u2B07\uFE0F"
    const val FOUND: String = "\uD83D\uDFE6"
    const val NOT_FOUND: String = "X"
    private const val BETWEEN = " · "

    /**
     * The text of [state], a game over, in [words].
     *
     * @throws IllegalArgumentException for a game still under way.
     */
    fun of(state: GameState, words: ShareWords): String {
        require(state.status.finished) { "a game is shared once it is over" }
        val setup = state.setup
        val title = buildList {
            add(words.app)
            add(setup.dailyNumber?.let { "${words.game} #$it" } ?: words.game)
            if (setup.dailyNumber == null) add(words.freePlay)
            add(words.level)
        }
        return when (state) {
            is TargetState -> target(state, title, words)
            is RiddleState -> riddle(state, title)
        }
    }

    private fun target(state: TargetState, title: List<String>, words: ShareWords): String {
        if (state.status != GameStatus.WON) return (title + NOT_FOUND).joinToString(BETWEEN)
        val row = state.equations.joinToString(" ") { sign(it.operation) }
        return listOf(title.joinToString(BETWEEN), words.built, row).joinToString("\n")
    }

    private fun riddle(state: RiddleState, title: List<String>): String {
        val won = state.status == GameStatus.WON
        val score = "${if (won) state.attempts.size else NOT_FOUND}/${Riddle.rules(state.setup).attempts}"
        val row = state.attempts.joinToString(" ") { x ->
            when (Riddle.direction(state.puzzle, x)) {
                Direction.HIGHER -> HIGHER
                Direction.LOWER -> LOWER
                null -> FOUND
            }
        }
        return listOf((title + score).joinToString(BETWEEN), row).joinToString("\n")
    }

    private fun sign(operation: Operation): String = when (operation) {
        Operation.PLUS -> PLUS
        Operation.MINUS -> MINUS
        Operation.TIMES -> TIMES
        Operation.DIVIDED -> DIVIDED
    }
}
