package com.callbackdev.thatsthenumber.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import com.callbackdev.thatsthenumber.core.designsystem.theme.PieceColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.RIM_WIDTH
import com.callbackdev.thatsthenumber.core.designsystem.theme.TILE_CORNER_PERCENT
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.designsystem.theme.numberRim
import com.callbackdev.thatsthenumber.core.designsystem.theme.tabular
import com.callbackdev.thatsthenumber.core.designsystem.words.numberFormat
import com.callbackdev.thatsthenumber.core.model.NumberStanding

/**
 * A number as the notebook keeps it (PLANNING.md §7.16), in its [standing], as the Riddle's board
 * draws a cell: **found**, the ink blue with its white numeral, the number piece (§7.2), rimmed on a
 * dark page; **found with help**, the same with a small white dot in its corner; **missed**, sunk
 * into the page as the calendar's missed mark, the numeral in the page's ink; **not met yet**
 * (null), the numeral alone in the quiet ink. Its figures are sized by the cell, never by the text
 * size.
 *
 * Drawn and silent: the page that places it says what it is (`standingSaid`) and what a touch does.
 * Without [numeral] it is the key's small sample, and a number not met is an outline in the quiet
 * ink there, since its numeral is all it has.
 */
@Composable
fun StandingCell(
    number: Int,
    standing: NumberStanding?,
    size: Dp,
    modifier: Modifier = Modifier,
    numeral: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(TILE_CORNER_PERCENT)
    val quiet = colors.onSurface.copy(alpha = QUIET)
    val rim = numberRim()
    val ground = when (standing) {
        NumberStanding.FOUND, NumberStanding.FOUND_WITH_HELP ->
            Modifier
                .background(PieceColors.Number, shape)
                .then(if (rim != null) Modifier.border(RIM_WIDTH, rim, shape) else Modifier)

        NumberStanding.MISSED ->
            Modifier
                .graphicsLayer {
                    scaleX = SUNK
                    scaleY = SUNK
                }
                .background(colors.surfaceContainerHighest, shape)

        null -> if (numeral) Modifier else Modifier.border(RIM_WIDTH, quiet, shape)
    }
    val ink = when (standing) {
        NumberStanding.FOUND, NumberStanding.FOUND_WITH_HELP -> PieceColors.OnNumber
        NumberStanding.MISSED -> colors.onSurface
        null -> quiet
    }
    Box(
        modifier
            .size(size)
            .clearAndSetSemantics {}
            .then(ground),
        contentAlignment = Alignment.Center,
    ) {
        if (numeral) {
            val figure = with(LocalDensity.current) { (size * figureShare(number)).toSp() }
            Text(
                text = numberFormat().format(number),
                style = ThatsTheNumberTheme.type.tileSymbol.tabular().copy(
                    fontSize = figure,
                    lineHeight = figure,
                    textAlign = TextAlign.Center,
                ),
                color = ink,
                maxLines = 1,
                softWrap = false,
            )
        }
        if (standing == NumberStanding.FOUND_WITH_HELP) {
            val dot = if (numeral) HELP_DOT else KEY_DOT
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(size * DOT_INSET)
                    .size(size * dot)
                    .background(PieceColors.OnNumber, CircleShape),
            )
        }
    }
}

/** A numeral's height as a share of its cell, by its digits: the Riddle's board's, and four digits smaller. */
private fun figureShare(number: Int): Float = when {
    number < 100 -> 0.42f
    number < 1000 -> 0.34f
    else -> 0.27f
}

/** What is not met yet: the page's ink, quiet, as the board's ruled-out numbers. */
private const val QUIET = 0.38f

/** A missed number sinks: a little smaller, on the quietest ground, without an outline. */
private const val SUNK = 0.96f

/** The dot of a number found with help, as shares of its cell: small beside a numeral, larger on the key. */
private const val HELP_DOT = 0.14f
private const val KEY_DOT = 0.3f
private const val DOT_INSET = 0.1f
