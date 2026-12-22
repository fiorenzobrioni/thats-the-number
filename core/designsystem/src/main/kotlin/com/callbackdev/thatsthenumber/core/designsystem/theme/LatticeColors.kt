package com.callbackdev.thatsthenumber.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/**
 * The Lattice's grid (PLANNING.md §7.2): the [board] its cells stand on, an [open] cell, one [inLine]
 * with the cell chosen, the page's [ink] of the player's numbers, the notes and the signs, and the
 * error's ink of a number that clashes, by the ground it stands on. A number given and the cell chosen
 * are the pieces' ([PieceColors]), whatever the page.
 *
 * `ContrastTest` pins every numeral at 4.5:1 on its ground, the signs at 3:1 on the board.
 */
@Immutable
data class LatticeColors(
    val board: Color,
    val open: Color,
    val inLine: Color,
    val ink: Color,
    /** On an open cell, in line or not. */
    val clash: Color,
) {
    /** On a number given: the error's ink of a dark page, since the ink blue is dark on every page. */
    val clashOnGiven: Color get() = CLASH_ON_GIVEN

    /** On the cell chosen: a deep red, since the amber is light on every page. */
    val clashOnChosen: Color get() = CLASH_ON_CHOSEN

    companion object {
        private val CLASH_ON_GIVEN = Color(0xFFFFB4AB)
        private val CLASH_ON_CHOSEN = Color(0xFF8C1D18)

        /** A sign whose two numbers stand as it says steps back to this. */
        const val RESPECTED_ALPHA: Float = 0.35f

        /** The place of a divisor that is no note, among the dots of a cell that has some. */
        const val NO_NOTE_ALPHA: Float = 0.16f
    }
}

@Composable
@ReadOnlyComposable
fun latticeColors(): LatticeColors = MaterialTheme.colorScheme.lattice()

/** On the board Slide's tiles stand on; the cells the page's lightest ground, or a dark page's deepest. */
internal fun ColorScheme.lattice(): LatticeColors {
    val board = slideBoard().ground
    return LatticeColors(
        board = board,
        open = surfaceContainerLowest,
        inLine = lerp(surfaceContainerLowest, board, IN_LINE),
        ink = onSurface,
        clash = error,
    )
}

/**
 * How the Lattice's grid is drawn wherever it is drawn (PLANNING.md §7.2): its page, the picture shared,
 * how to play. Each a share of a cell with its margin.
 */
object LatticeShares {
    /** What a cell leaves free on each side of it, and on the narrower cells of a grid of eight or nine. */
    const val MARGIN: Float = 0.08f
    const val MARGIN_NARROW: Float = 0.10f

    /** A sign from its middle to its ends, and from its middle to its tip; its stroke. */
    const val SIGN_HEIGHT: Float = 0.11f
    const val SIGN_DEPTH: Float = 0.06f
    const val SIGN_WIDTH: Float = 0.055f
}

/** How far the chosen cell's row and column go from their cells' ground to the board's. */
private const val IN_LINE = 0.55f
