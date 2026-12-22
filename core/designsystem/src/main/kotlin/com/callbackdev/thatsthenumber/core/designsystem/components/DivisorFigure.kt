package com.callbackdev.thatsthenumber.core.designsystem.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp

/**
 * The figure of a number's divisors (PLANNING.md §7.29): each a small tile, in [columns] from 1 to the
 * number itself, each column in the middle of the figure's height, and a line between the two of each
 * of [lines], under the tiles: 8 a chain, 12 a ladder, 30 a cube, 36 a square net. As wide as it is
 * given, up to its columns' widest step, so that five of them stand on a narrow phone.
 *
 * To TalkBack it is one sentence, [said]: the lines are seen, and the page's words say what they mean.
 */
@Composable
fun DivisorFigure(columns: List<List<Int>>, lines: List<Pair<Int, Int>>, said: String, modifier: Modifier = Modifier) {
    BoxWithConstraints(
        modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = said },
        contentAlignment = Alignment.Center,
    ) {
        val steps = (columns.size - 1).coerceAtLeast(1)
        val across = minOf((maxWidth - TILE) / steps, ACROSS_MAX)
        val height = TILE + DOWN * (columns.maxOf { it.size } - 1)
        // Where each divisor's tile begins, from the figure's upper corner.
        val places = columns.flatMapIndexed { column, divisors ->
            val top = (height - TILE - DOWN * (divisors.size - 1)) / 2
            divisors.mapIndexed { row, divisor -> divisor to (across * column to top + DOWN * row) }
        }.toMap()
        val ink = MaterialTheme.colorScheme.outline
        Box(
            Modifier.size(TILE + across * (columns.size - 1), height).drawBehind {
                fun middle(divisor: Int): Offset {
                    val (x, y) = places.getValue(divisor)
                    return Offset((x + TILE / 2).toPx(), (y + TILE / 2).toPx())
                }
                for ((first, second) in lines) {
                    drawLine(ink, middle(first), middle(second), LINE.toPx(), StrokeCap.Round)
                }
            },
        ) {
            for ((divisor, place) in places) {
                val (x, y) = place
                GameTile(divisor.toString(), TileLook.NUMBER, Modifier.offset(x, y), size = TILE)
            }
        }
    }
}

// The drawing's measures, as step 3's board was approved (PLANNING.md §15, 22 Dec 2026).
private val TILE = 40.dp
private val DOWN = 56.dp
private val ACROSS_MAX = 84.dp
private val LINE = 2.dp
