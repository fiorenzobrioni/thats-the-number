package com.callbackdev.thatsthenumber.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

/**
 * What a Slide tile wears (PLANNING.md §7.2): its [ground], its numeral's [ink], the [edge] it
 * stands on, and whether it takes the ink blue's rim on a dark page ([rimmed]), where it would be
 * nearly as dark as the board's cells.
 */
@Immutable
data class SlideTone(val ground: Color, val ink: Color, val edge: Color, val rimmed: Boolean)

/**
 * Slide's tones (PLANNING.md §7.2; Open 72), a step each: the ink blue from its lightest, a 2's, to
 * itself, a 128's; three deeper blues, toward the night; the amber, the summit's, a 2048's and
 * beyond. The colour only helps the eye: the numeral says the number. They follow neither the dress
 * nor the theme, as every piece's colour.
 *
 * The values are `tools/measure/slide_tones.py`'s, each numeral pinned at 4.5:1 by `ContrastTest`.
 */
object SlideTones {
    val ALL: List<SlideTone> = listOf(
        light(0xFFDCE6FE, 0xFFB9C2D9),
        light(0xFFC4D5FA, 0xFFA1B2D5),
        light(0xFFABC2F5, 0xFF899FD0),
        light(0xFF91ADEE, 0xFF708BC9),
        deep(0xFF5170BE, 0xFF344F9A, rimmed = false),
        deep(0xFF38549D, 0xFF182F74),
        deep(0xFF233A7A, 0xFF0B1D5B),
        deep(0xFF172A5F, 0xFF051346),
        deep(0xFF101E47, 0xFF040C34),
        deep(0xFF08132F, 0xFF020621),
        SlideTone(PieceColors.Chosen, PieceColors.OnChosen, Color(0xFFD89200), rimmed = false),
    )

    /** The tone of [step], the lightest at 0; a step past the last wears the last, the amber. */
    fun of(step: Int): SlideTone = ALL[step.coerceIn(ALL.indices)]

    private fun light(ground: Long, edge: Long) =
        SlideTone(Color(ground), PieceColors.Number, Color(edge), rimmed = false)

    private fun deep(ground: Long, edge: Long, rimmed: Boolean = true) =
        SlideTone(Color(ground), PieceColors.OnNumber, Color(edge), rimmed)
}

/** The board Slide's tiles stand on (PLANNING.md §7.25): its [ground], and the [cell]s sunk in it. */
@Immutable
data class SlideBoardColors(val ground: Color, val cell: Color)

@Composable
@ReadOnlyComposable
fun slideBoardColors(): SlideBoardColors = MaterialTheme.colorScheme.slideBoard()

/** On a light page the keys' ground, its cells a little darker; on a dark one the cells are the deepest ground. */
internal fun ColorScheme.slideBoard(): SlideBoardColors = if (surface.luminance() < DARK_PAGE) {
    SlideBoardColors(surfaceContainerHigh, surfaceContainerLowest)
} else {
    SlideBoardColors(surfaceContainerHighest, lerp(surfaceContainerHighest, Color.Black, CELL_SHADE))
}

private const val CELL_SHADE = 0.09f
