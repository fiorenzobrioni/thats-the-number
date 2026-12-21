package com.callbackdev.thatsthenumber.core.designsystem.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import com.callbackdev.thatsthenumber.core.designsystem.theme.RIM_WIDTH
import com.callbackdev.thatsthenumber.core.designsystem.theme.SlideTone
import com.callbackdev.thatsthenumber.core.designsystem.theme.TILE_LIP
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.designsystem.theme.numberRim
import com.callbackdev.thatsthenumber.core.designsystem.theme.tabular

/**
 * One of Slide's tiles (PLANNING.md §7.2, §7.25): a square standing on its edge as Target's does,
 * its corner tighter, since sixteen lie side by side. Its numeral has no thousands separator and is
 * sized by the tile and by its digits, never by the text size: a board cannot grow without leaving
 * the page.
 *
 * It draws only: it is pushed by the board's swipe and by the keys, and the board's cells say it to
 * TalkBack.
 */
@Composable
fun SlideTile(value: Int, tone: SlideTone, size: Dp, modifier: Modifier = Modifier) {
    val rim = numberRim().takeIf { tone.rimmed }
    Box(
        modifier
            .size(size)
            .clearAndSetSemantics {}
            .drawBehind {
                val lip = this.size.height * TILE_LIP
                val corner = CornerRadius(this.size.minDimension * SLIDE_CORNER)
                val face = Size(this.size.width, this.size.height - lip)
                drawRoundRect(tone.edge, cornerRadius = corner)
                drawRoundRect(tone.ground, size = face, cornerRadius = corner)
                rim?.let {
                    val width = RIM_WIDTH.toPx()
                    drawRoundRect(
                        color = it,
                        topLeft = Offset(width / 2f, width / 2f),
                        size = Size(face.width - width, face.height - width),
                        cornerRadius = CornerRadius((corner.x - width / 2f).coerceAtLeast(0f)),
                        style = Stroke(width),
                    )
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        val text = value.toString()
        val numeral = with(LocalDensity.current) { (size * numeralShare(text.length)).toSp() }
        Text(
            text = text,
            style = ThatsTheNumberTheme.type.tileSymbol.tabular().copy(fontSize = numeral, lineHeight = numeral),
            color = tone.ink,
            maxLines = 1,
            softWrap = false,
            // In the middle of the face, above the edge.
            modifier = Modifier.graphicsLayer { translationY = -size.toPx() * TILE_LIP / 2f },
        )
    }
}

/** A Slide tile's and its cell's corner, as a share of its side (PLANNING.md §7.25). */
const val SLIDE_CORNER: Float = 0.15f

/**
 * A numeral's height as a share of its tile's side: half for one or two digits, and less as they
 * grow, so the longest a board can hold (131072) stays inside it.
 */
private fun numeralShare(digits: Int): Float = when (digits) {
    1, 2 -> 0.5f
    3 -> 0.42f
    4 -> 0.33f
    5 -> 0.27f
    else -> 0.225f
}
