package com.callbackdev.thatsthenumber.core.domain.share

import com.callbackdev.thatsthenumber.core.domain.daily.Dailies
import com.callbackdev.thatsthenumber.core.domain.riddle.Riddle
import com.callbackdev.thatsthenumber.core.model.Direction
import com.callbackdev.thatsthenumber.core.model.GameState
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.LatticeState
import com.callbackdev.thatsthenumber.core.model.Operation
import com.callbackdev.thatsthenumber.core.model.RiddleState
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.SlideProblem
import com.callbackdev.thatsthenumber.core.model.SlideState
import com.callbackdev.thatsthenumber.core.model.SlideStatus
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
 * The words of a line of Slide's (PLANNING.md §7.26), as [ShareWords] are Target's and the Riddle's.
 *
 * @property mode what is played: "Make the 256", "Problem", "Quotients".
 * @property level the level's name; null for Make the 256, which has none.
 * @property built how a game won went, in words: "187 moves", "7, fewest 6"; a Problem's is its
 *   moves of those allowed, which needs none.
 */
data class SlideShareWords(
    val app: String,
    val game: String,
    val mode: String,
    val level: String?,
    val freePlay: String,
    val built: String,
)

/**
 * The words of a grid of the Lattice's (PLANNING.md §7.29), as [ShareWords] are Target's and the Riddle's.
 *
 * @property grid which one of its number and level: "Grid 7".
 * @property solved how it went: "Solved without help".
 */
data class LatticeShareWords(
    val app: String,
    val game: String,
    val level: String,
    val grid: String,
    val solved: String,
)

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
 * - Slide, one line: "That's The Number · Slide #4 · Make the 256 · 187 moves", missed "X" and the
 *   highest tile; "… · Problem · Advanced · 9/10 ⭐", the star for the fewest, its way seen "X/10";
 *   "… · Quotients · Advanced · 7, fewest 6", its way seen "X". Never the way.
 * - The Lattice: "That's The Number · Lattice · 36 · Advanced · Grid 7", then "Solved without help".
 *   36 is the grid's own number, not one of its solution; the grids are the same for everyone, so
 *   whoever receives it can open the same one.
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
    const val STAR: String = "\u2B50"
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

    /**
     * The text of [state], a game of Slide's over, in [words].
     *
     * @throws IllegalArgumentException for a game still under way, and for the classic, which is not
     *   shared (Open 74).
     */
    fun of(state: SlideState, words: SlideShareWords): String {
        require(state.status.finished) { "a game is shared once it is over" }
        require(state.setup.mode != SlideMode.CLASSIC) { "the classic is not shared" }
        val number = state.setup.date?.let(Dailies::number)
        val score = slideScore(state, words.built)
        return listOfNotNull(
            words.app,
            number?.let { "${words.game} #$it" } ?: words.game,
            words.mode,
            words.freePlay.takeIf { number == null },
            words.level,
            if (starred(state)) "$score $STAR" else score,
        ).joinToString(BETWEEN)
    }

    /**
     * The text of [state], a grid of the Lattice's solved, in [words].
     *
     * @throws IllegalArgumentException for a grid still under way.
     */
    fun of(state: LatticeState, words: LatticeShareWords): String {
        require(state.status.finished) { "a grid is shared once it is solved" }
        val title = listOf(words.app, words.game, state.grid.number.toString(), words.level, words.grid)
        return listOf(title.joinToString(BETWEEN), words.solved).joinToString("\n")
    }

    /** What a game of Slide's says of itself, in the text and in the picture: [built] when won, "9/10", "X · 128". */
    fun slideScore(state: SlideState, built: String): String {
        val won = state.status == SlideStatus.WON
        val puzzle = state.setup.puzzle
        return when {
            puzzle is SlideProblem -> "${if (won) state.moves else NOT_FOUND}/${puzzle.allowed}"
            won -> built
            state.setup.mode == SlideMode.DAY -> NOT_FOUND + BETWEEN + state.top
            else -> NOT_FOUND
        }
    }

    /** Whether [state] earns the star: a Problem won in its fewest. */
    fun starred(state: SlideState): Boolean =
        state.setup.mode == SlideMode.PROBLEM && state.status == SlideStatus.WON && state.moves == state.setup.fewest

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
