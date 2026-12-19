package com.callbackdev.thatsthenumber.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The pieces' colours (PLANNING.md §7.2): the game's own, the first plan's marks kept as the
 * colours of what is played with. They follow neither the dress nor the wallpaper nor the theme,
 * so a number looks the same on every phone. Ink against amber is the pair that stays furthest
 * apart under all three colour blindnesses and in grey (`tools/measure/mark_colours.py`, in the
 * history); what a piece is, is said again by its lift, its pressed state and its label (VISION §6).
 *
 * Each ink is pinned at 4.5:1 on its ground by `ContrastTest`.
 */
object PieceColors {
    /** A number to play with, a number tried on Riddle's board: a deep ink blue. */
    val Number = Color(0xFF233A7A)
    val OnNumber = Color(0xFFFFFFFF)

    /**
     * The ink blue's rim on a dark page: there it is nearly as dark as the page, so it carries a
     * light edge of its own hue, 3:1 from every dark ground (`ContrastTest`). On a light page the
     * ink blue stands out by itself, and takes none.
     */
    val NumberRim = Color(0xFF9DB0EA)

    /** A number or an operation chosen, and the number found: the family's amber. */
    val Chosen = Color(0xFFFDB528)
    val OnChosen = Color(0xFF2B1B00)

    /**
     * The edge under a piece's face: its own colour, deeper, so the piece reads as one set down.
     * Never under a numeral: the inks stay on the faces.
     */
    val NumberEdge = Color(0xFF16264F)
    val ChosenEdge = Color(0xFFC98500)
}

/** The ink blue's rim where the page is dark ([PieceColors.NumberRim]), else none. */
@Composable
@ReadOnlyComposable
fun numberRim(): Color? = PieceColors.NumberRim.takeIf { MaterialTheme.colorScheme.surface.luminance() < DARK_PAGE }

/** A page darker than this is a dark page: the dark dresses' grounds, and the wallpaper's. */
internal const val DARK_PAGE = 0.2f

/** The rim's width on a tile or a key. */
val RIM_WIDTH: Dp = 1.5.dp

/**
 * A tile's thickness, as a share of its side (PLANNING.md §7.2): the edge under its face, about
 * 4dp on Target's 64dp tile, and the same drawing on a smaller one. A number chosen lifts by it.
 */
const val TILE_LIP = 0.07f

/** A key's thickness: the edge it stands on, and how far it travels under a finger. */
val KEY_LIP: Dp = 3.dp

/**
 * The edge under a raised piece on a neutral ground (a key, an action): the ground's own colour,
 * deeper. More so on a dark ground, where a little less light is not seen, and no further: there
 * the edge must stay apart from the page under it as well as from the face above it.
 */
fun Color.lip(): Color = lerp(this, Color.Black, if (luminance() < DARK_PAGE) DARK_LIP_SHADE else LIGHT_LIP_SHADE)

private const val LIGHT_LIP_SHADE = 0.16f
private const val DARK_LIP_SHADE = 0.3f
