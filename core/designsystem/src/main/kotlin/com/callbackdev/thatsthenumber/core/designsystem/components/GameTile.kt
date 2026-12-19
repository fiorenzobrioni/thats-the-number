package com.callbackdev.thatsthenumber.core.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.callbackdev.thatsthenumber.core.designsystem.theme.PieceColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.RIM_WIDTH
import com.callbackdev.thatsthenumber.core.designsystem.theme.TILE_CORNER_PERCENT
import com.callbackdev.thatsthenumber.core.designsystem.theme.TILE_LIP
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberMotion
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.designsystem.theme.numberRim
import com.callbackdev.thatsthenumber.core.designsystem.theme.reducedMotion
import com.callbackdev.thatsthenumber.core.designsystem.theme.tabular
import kotlinx.coroutines.launch

/** What a tile is (PLANNING.md §7.2), said by its colour and again by its lift and its label. */
enum class TileLook {
    /** A number to play with: the ink blue on its edge. */
    NUMBER,

    /** A number chosen: the amber, lifted by its edge's height. */
    CHOSEN,

    /** The number found: the amber, at rest. */
    FOUND,
}

/**
 * A number to play with (PLANNING.md §7.2, §7.6): a square tile with a soft corner, a share of its
 * side, standing on an edge at its foot, 7% of its side, of its ground's deeper colour. A number
 * chosen turns amber and lifts by its edge's height, on the game's spring; touched, the tile goes
 * down on its edge under the finger, as a key does. On a dark page the ink blue carries its rim.
 *
 * The numeral is half the tile's side high, whatever its digits, so 100 stands as tall as 7; a
 * number too wide for that (a product of four digits and more) steps down until it fits. It is
 * sized by the tile, never by the text size: a tile cannot grow without breaking its row.
 *
 * Under reduced motion the tile changes in place: no lift moves, no press travels.
 *
 * @param label what TalkBack reads ("7, chosen"), with [onClick]: the tile is then a button. A tile
 *   without [onClick] draws only, and its page says it.
 * @param celebrate the number found, on this page: the tile lifts and settles once, as the target's
 *   panel does beside it.
 */
@Composable
fun GameTile(
    number: String,
    look: TileLook,
    modifier: Modifier = Modifier,
    size: Dp = TileSize,
    label: String? = null,
    onClick: (() -> Unit)? = null,
    celebrate: Boolean = false,
) {
    val reduced = reducedMotion()
    val (ground, ink, edge) = when (look) {
        TileLook.NUMBER -> Triple(PieceColors.Number, PieceColors.OnNumber, PieceColors.NumberEdge)
        TileLook.CHOSEN, TileLook.FOUND -> Triple(PieceColors.Chosen, PieceColors.OnChosen, PieceColors.ChosenEdge)
    }
    val face by animateColorAsState(ground, ThatsTheNumberMotion.effects(reduced), label = "tileFace")
    val under by animateColorAsState(edge, ThatsTheNumberMotion.effects(reduced), label = "tileEdge")
    val numeral by animateColorAsState(ink, ThatsTheNumberMotion.effects(reduced), label = "tileInk")
    val rim = if (look == TileLook.NUMBER) numberRim() else null
    val lift by animateFloatAsState(
        targetValue = if (look == TileLook.CHOSEN) 1f else 0f,
        animationSpec = if (reduced) snap() else ThatsTheNumberMotion.playful(),
        label = "tileLift",
    )
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val down by animateFloatAsState(
        targetValue = if (pressed && !reduced) 1f else 0f,
        animationSpec = ThatsTheNumberMotion.spatialFast(reduced),
        label = "tileDown",
    )
    val joy = remember { Animatable(0f) }
    LaunchedEffect(celebrate) {
        if (celebrate && !reduced) {
            launch {
                joy.animateTo(1f, spring(dampingRatio = 1f, stiffness = 900f))
                joy.animateTo(0f, ThatsTheNumberMotion.playful())
            }
        }
    }
    val touch = if (onClick != null) {
        Modifier
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .clearAndSetSemantics {
                label?.let { contentDescription = it }
                role = Role.Button
                onClick {
                    onClick()
                    true
                }
            }
    } else {
        Modifier.clearAndSetSemantics {}
    }
    Box(
        modifier
            .size(size)
            .graphicsLayer {
                translationY = -(lift * size.toPx() * TILE_LIP) - joy.value * CELEBRATE_LIFT.toPx()
            }
            .then(touch)
            .drawBehind {
                val lip = this.size.height * TILE_LIP
                val corner = CornerRadius(this.size.minDimension * TILE_CORNER_PERCENT / 100f)
                drawRoundRect(under, cornerRadius = corner)
                // Pressed, the face goes down by the edge's height and covers it.
                drawRoundRect(
                    color = face,
                    topLeft = Offset(0f, lip * down),
                    size = Size(this.size.width, this.size.height - lip),
                    cornerRadius = corner,
                )
                rim?.let {
                    val width = RIM_WIDTH.toPx()
                    drawRoundRect(
                        color = it,
                        topLeft = Offset(width / 2f, width / 2f + lip * down),
                        size = Size(this.size.width - width, this.size.height - lip - width),
                        cornerRadius = CornerRadius((corner.x - width / 2f).coerceAtLeast(0f)),
                        style = Stroke(width),
                    )
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        val full = with(LocalDensity.current) { (size * NUMERAL_TO_TILE).toSp() }
        Text(
            text = number,
            style = ThatsTheNumberTheme.type.tileSymbol.tabular().copy(lineHeight = full, textAlign = TextAlign.Center),
            color = numeral,
            maxLines = 1,
            softWrap = false,
            autoSize = TextAutoSize.StepBased(minFontSize = NUMERAL_MIN, maxFontSize = full, stepSize = 0.5.sp),
            // In the middle of the face, above the edge, and down with it when pressed.
            modifier = Modifier
                .padding(horizontal = size * NUMERAL_SIDE)
                .graphicsLayer { translationY = size.toPx() * TILE_LIP * (down - 0.5f) },
        )
    }
}

/** Target's tile: 64dp each way, 56dp on a phone narrower than 360dp (PLANNING.md §7.3). */
val TileSize: Dp = 64.dp

/** A numeral's height as a share of its tile's side, whatever its digits (PLANNING.md §7.2). */
private const val NUMERAL_TO_TILE = 0.5f

/** What a numeral leaves free on each side of its tile, as a share of the side. */
private const val NUMERAL_SIDE = 0.07f

/** The smallest a numeral steps down to: 75,000,000 on a 56dp tile still reads. */
private val NUMERAL_MIN = 8.sp

/** The number found: how high its tile lifts before it settles. */
private val CELEBRATE_LIFT = 10.dp
