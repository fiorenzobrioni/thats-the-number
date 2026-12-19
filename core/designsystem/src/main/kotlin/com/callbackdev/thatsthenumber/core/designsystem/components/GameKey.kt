package com.callbackdev.thatsthenumber.core.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.callbackdev.thatsthenumber.core.designsystem.theme.FeedbackColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.KEY_LIP
import com.callbackdev.thatsthenumber.core.designsystem.theme.RIM_WIDTH
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberMotion
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.designsystem.theme.lip
import com.callbackdev.thatsthenumber.core.designsystem.theme.reducedMotion
import com.callbackdev.thatsthenumber.core.designsystem.theme.rightRim
import com.callbackdev.thatsthenumber.core.model.scripts.Mark

/**
 * A key of the game's keyboard (PLANNING.md §7.3), in its symbol's best mark so far: the mark's
 * colour, and a small drawing of its shape in the key's corner (a square for the right place, a
 * dot for elsewhere), so the keys too say it by shape as well as colour. An absent symbol's key
 * sinks into the page, flat; every other key stands on its edge, as a tile does, and goes down
 * under the finger (PLANNING.md §7.2, §7.5).
 *
 * [KeyHeight] tall and a row's share wide: a keyboard has five symbols a row at the most, so a key
 * is a finger's 48dp each way on every phone.
 *
 * @param symbol what the key types, as its script writes it: a prime, a digit, a numeral's letter.
 * @param label what TalkBack reads: the symbol and its mark ("7, elsewhere").
 * @param enabled false while the key is quiet (a row that is full, a 0 that would start a number):
 *   it is drawn as it was, its mark still there to read, and takes no touch.
 */
@Composable
fun GameKey(
    symbol: String,
    mark: Mark?,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val reduced = reducedMotion()
    val colors = MaterialTheme.colorScheme
    val (ground, ink) = when (mark) {
        null -> colors.surfaceContainerHighest to colors.onSurface
        Mark.RIGHT -> FeedbackColors.Right to FeedbackColors.OnRight
        Mark.ELSEWHERE -> FeedbackColors.Elsewhere to FeedbackColors.OnElsewhere
        Mark.ABSENT -> colors.surfaceContainerLow to colors.onSurfaceVariant
    }
    val animatedGround by animateColorAsState(ground, ThatsTheNumberMotion.effects(reduced), label = "key")
    val animatedInk by animateColorAsState(ink, ThatsTheNumberMotion.effects(reduced), label = "keyInk")
    // On a dark page, the right place's key carries the tile's rim (PLANNING.md §7.2).
    val rim = if (mark == Mark.RIGHT) rightRim() else null
    val lip = when (mark) {
        null -> colors.surfaceContainerHighest.lip()
        Mark.RIGHT -> FeedbackColors.RightLip
        Mark.ELSEWHERE -> FeedbackColors.ElsewhereLip
        Mark.ABSENT -> null
    }
    KeySurface(label, onClick, animatedGround, modifier, enabled = enabled, rim = rim, lip = lip) {
        // Sized by the key, not by the text size: a key cannot grow without breaking its row.
        val textSize = with(LocalDensity.current) { KEY_SYMBOL.toSp() }
        Text(
            text = symbol,
            style = ThatsTheNumberTheme.type.tileSymbol.copy(
                fontSize = textSize,
                lineHeight = textSize,
                fontWeight = FontWeight.SemiBold,
            ),
            color = animatedInk,
            maxLines = 1,
            softWrap = false,
        )
        val markShape = when (mark) {
            Mark.RIGHT -> RectangleShape
            Mark.ELSEWHERE -> CircleShape
            else -> null
        }
        if (markShape != null) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 6.dp, end = 6.dp)
                    .size(MARK_SIZE)
                    .clip(markShape)
                    .drawBehind { drawRect(animatedInk) },
            )
        }
    }
}

/**
 * Enter or Delete: an icon, read by its [label]. Quiet while it would do nothing (Enter before the
 * row is full, Delete on an empty row): its icon steps back, and the key takes no touch.
 */
@Composable
fun GameActionKey(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    // On the symbols' untried ground, never the dress's primary: the Vivid dress's blue would sit
    // beside the right place's ink and read as a mark.
    val reduced = reducedMotion()
    val colors = MaterialTheme.colorScheme
    val ink by animateColorAsState(
        if (enabled) colors.onSurface else colors.onSurface.copy(alpha = QUIET_ALPHA),
        ThatsTheNumberMotion.effects(reduced),
        label = "actionInk",
    )
    KeySurface(
        label = label,
        onClick = onClick,
        ground = colors.surfaceContainerHighest,
        modifier = modifier,
        enabled = enabled,
        lip = colors.surfaceContainerHighest.lip(),
    ) {
        Icon(icon, contentDescription = null, tint = ink, modifier = Modifier.size(24.dp))
    }
}

/**
 * A key's ground and its touch. With a [lip] the key stands on an edge of that colour, its face
 * and what is on it going down by the edge's height while it is pressed: the key is felt before
 * the symbol lands. Without one it lies flat in the page, an absent symbol's. Under reduced motion
 * the face stays where it is, and the ripple alone answers.
 */
@Composable
private fun KeySurface(
    label: String,
    onClick: () -> Unit,
    ground: Color,
    modifier: Modifier,
    enabled: Boolean,
    rim: Color? = null,
    lip: Color? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val reduced = reducedMotion()
    val shape = RoundedCornerShape(KEY_CORNER)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    // The edge's height as a share of its own: gone when the key sinks for good, as its colour goes.
    val raised by animateFloatAsState(
        if (lip != null) 1f else 0f,
        ThatsTheNumberMotion.effects(reduced),
        label = "keyEdge",
    )
    val down by animateFloatAsState(
        if (pressed && !reduced) 1f else 0f,
        ThatsTheNumberMotion.spatialFast(reduced),
        label = "keyDown",
    )
    val edge by animateColorAsState(lip ?: ground, ThatsTheNumberMotion.effects(reduced), label = "keyLip")
    Box(
        modifier
            .height(KeyHeight)
            .clip(shape)
            .drawBehind {
                val height = KEY_LIP.toPx() * raised
                drawRect(edge)
                drawRoundRect(
                    color = ground,
                    topLeft = Offset(0f, height * down),
                    size = Size(size.width, size.height - height),
                    cornerRadius = CornerRadius(KEY_CORNER.toPx()),
                )
            }
            .then(if (rim != null) Modifier.border(RIM_WIDTH, rim, shape) else Modifier)
            .clickable(interactionSource = interaction, indication = ripple(), enabled = enabled, onClick = onClick)
            .clearAndSetSemantics {
                contentDescription = label
                role = Role.Button
                if (enabled) {
                    onClick {
                        onClick()
                        true
                    }
                } else {
                    disabled()
                }
            },
        contentAlignment = Alignment.Center,
        // The key's own size is its face's.
        propagateMinConstraints = true,
    ) {
        // What the key carries stands on its face: half the edge up at rest, down with it when pressed.
        Box(
            Modifier.graphicsLayer { translationY = KEY_LIP.toPx() * raised * (down - 0.5f) },
            contentAlignment = Alignment.Center,
            content = content,
        )
    }
}

/** A key's height: more than a finger's 48dp. */
val KeyHeight: Dp = 54.dp

/** The gap between two keys, across and down. */
val KeyGap: Dp = 6.dp

private val KEY_CORNER = 8.dp
private val KEY_SYMBOL = 22.dp
private val MARK_SIZE = 6.dp

/** Material's emphasis for what cannot be used now. */
private const val QUIET_ALPHA = 0.38f
