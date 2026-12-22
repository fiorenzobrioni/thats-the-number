package com.callbackdev.thatsthenumber.core.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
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
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.callbackdev.thatsthenumber.core.designsystem.icons.GameIcons
import com.callbackdev.thatsthenumber.core.designsystem.theme.KEY_LIP
import com.callbackdev.thatsthenumber.core.designsystem.theme.PieceColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.RIM_WIDTH
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberMotion
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.designsystem.theme.lip
import com.callbackdev.thatsthenumber.core.designsystem.theme.numberRim
import com.callbackdev.thatsthenumber.core.designsystem.theme.reducedMotion

/**
 * A key of the game (PLANNING.md §7.3, §7.4): one of Target's operations, or a digit of Riddle's
 * keypad. It stands on its edge, as a tile does, and goes down under the finger (PLANNING.md §7.6).
 * An operation [chosen] turns amber and stays down, pressed, until the next number is touched: said
 * by its colour, its pressed state and TalkBack's "chosen" in its [label].
 *
 * [KeyHeight] tall and a row's share wide: a finger's 48dp each way on every phone.
 *
 * @param symbol what the key shows: + − × ÷, or a digit.
 * @param label what TalkBack reads: "times", "times, chosen".
 * @param onClick null for a key drawn in a picture (Settings' how to play): at rest, it takes no
 *   touch and is no button.
 * @param enabled false while the key would do nothing (a 0 that would start a number): its symbol
 *   steps back, and the key takes no touch.
 */
@Composable
fun GameKey(
    symbol: String,
    label: String,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    chosen: Boolean = false,
    enabled: Boolean = true,
) {
    val reduced = reducedMotion()
    val colors = MaterialTheme.colorScheme
    val ground = if (chosen) PieceColors.Chosen else colors.surfaceContainerHighest
    val ink = when {
        chosen -> PieceColors.OnChosen
        enabled -> colors.onSurface
        else -> colors.onSurface.copy(alpha = QUIET_ALPHA)
    }
    val lip = if (chosen) PieceColors.ChosenEdge else colors.surfaceContainerHighest.lip()
    val animatedGround by animateColorAsState(ground, ThatsTheNumberMotion.effects(reduced), label = "key")
    val animatedInk by animateColorAsState(ink, ThatsTheNumberMotion.effects(reduced), label = "keyInk")
    KeySurface(label, onClick, animatedGround, modifier, enabled = enabled, lip = lip, held = chosen) {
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
    }
}

/**
 * Enter or Delete: an icon, read by its [label]. Quiet while it would do nothing (Enter before the
 * row is full, Delete on an empty row): its icon steps back, and the key takes no touch.
 *
 * @param onClick null for a key drawn in a picture (Settings' how to play), as [GameKey]'s.
 */
@Composable
fun GameActionKey(
    icon: ImageVector,
    label: String,
    onClick: (() -> Unit)?,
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
 * A key that sets a number on a grid (PLANNING.md §7.28): the ink blue of a number to play with, its
 * [number] over how many are still to place, [left], or a check when none is; its inks then step back,
 * though it still answers, since it takes away or moves a number as it sets one. While it writes notes
 * ([noting]) it is on the keys' neutral ground, whole in its ink: a note is no number placed.
 *
 * What is on it is sized by the key, never by the text size. On a dark page the ink blue carries its rim.
 *
 * @param label what TalkBack reads: "6, 3 to place".
 * @param height [KeyHeight], or less where the keys stand on three rows.
 */
@Composable
fun NumberKey(
    number: String,
    left: Int,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    noting: Boolean = false,
    height: Dp = KeyHeight,
) {
    val reduced = reducedMotion()
    val colors = MaterialTheme.colorScheme
    val quiet = left == 0 && !noting
    val ground by animateColorAsState(
        if (noting) colors.surfaceContainerHighest else PieceColors.Number,
        ThatsTheNumberMotion.effects(reduced),
        label = "numberKey",
    )
    val ink by animateColorAsState(
        when {
            noting -> colors.onSurface
            quiet -> PieceColors.OnNumber.copy(alpha = PLACED_ALPHA)
            else -> PieceColors.OnNumber
        },
        ThatsTheNumberMotion.effects(reduced),
        label = "numberKeyInk",
    )
    KeySurface(
        label = label,
        onClick = onClick,
        ground = ground,
        modifier = modifier,
        enabled = true,
        lip = if (noting) colors.surfaceContainerHighest.lip() else PieceColors.NumberEdge,
        height = height,
        rim = if (noting) null else numberRim(),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            KeyText(number, KEY_NUMBER, FontWeight.SemiBold, ink)
            // The face's own line is taller than the place, its figure is not; and it stands low in it, so
            // it is lifted for the foot of a low key to keep the air its head has.
            Box(
                Modifier.offset(y = -KEY_COUNT_LIFT).height(KEY_COUNT_LINE).wrapContentHeight(unbounded = true),
                contentAlignment = Alignment.Center,
            ) {
                if (left == 0) {
                    Icon(GameIcons.Check, contentDescription = null, tint = ink, modifier = Modifier.size(KEY_CHECK))
                } else {
                    KeyText(left.toString(), KEY_COUNT, FontWeight.Medium, ink)
                }
            }
        }
    }
}

/** A figure on a key: sized by the key, not by the text size, and on one line of its own height. */
@Composable
private fun KeyText(text: String, size: Dp, weight: FontWeight, ink: Color) {
    val textSize = with(LocalDensity.current) { size.toSp() }
    Text(
        text = text,
        style = ThatsTheNumberTheme.type.tileSymbol.copy(
            fontSize = textSize,
            lineHeight = textSize,
            fontWeight = weight,
        ),
        color = ink,
        maxLines = 1,
        softWrap = false,
    )
}

/**
 * A key's ground and its touch. With a [lip] the key stands on an edge of that colour, its face
 * and what is on it going down by the edge's height while it is pressed, or while it is [held]
 * down (an operation chosen): the key is felt before anything happens. Without one it lies flat in
 * the page. Under reduced motion the face stays where it is, and the ripple and the colour answer.
 * A [rim] goes round the face, the ink blue's on a dark page.
 */
@Composable
private fun KeySurface(
    label: String,
    onClick: (() -> Unit)?,
    ground: Color,
    modifier: Modifier,
    enabled: Boolean,
    lip: Color? = null,
    held: Boolean = false,
    height: Dp = KeyHeight,
    rim: Color? = null,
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
        if ((pressed || held) && !reduced) 1f else 0f,
        ThatsTheNumberMotion.spatialFast(reduced),
        label = "keyDown",
    )
    val edge by animateColorAsState(lip ?: ground, ThatsTheNumberMotion.effects(reduced), label = "keyLip")
    Box(
        modifier
            .height(height)
            .clip(shape)
            .drawBehind {
                val lift = KEY_LIP.toPx() * raised
                val corner = KEY_CORNER.toPx()
                drawRect(edge)
                drawRoundRect(
                    color = ground,
                    topLeft = Offset(0f, lift * down),
                    size = Size(size.width, size.height - lift),
                    cornerRadius = CornerRadius(corner),
                )
                rim?.let {
                    val width = RIM_WIDTH.toPx()
                    drawRoundRect(
                        color = it,
                        topLeft = Offset(width / 2f, width / 2f + lift * down),
                        size = Size(size.width - width, size.height - lift - width),
                        cornerRadius = CornerRadius(corner - width / 2f),
                        style = Stroke(width),
                    )
                }
            }
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interaction,
                        indication = ripple(),
                        enabled = enabled,
                        onClick = onClick,
                    )
                } else {
                    Modifier
                },
            )
            .clearAndSetSemantics {
                contentDescription = label
                if (onClick == null) return@clearAndSetSemantics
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

/** A key's height (PLANNING.md §7.3, §7.4): more than a finger's 48dp. */
val KeyHeight: Dp = 56.dp

/** The gap between two keys, across and down. */
val KeyGap: Dp = 6.dp

private val KEY_CORNER = 8.dp
private val KEY_SYMBOL = 24.dp

/** A number key's number, and under it how many are still to place, or the check that stands for none. */
private val KEY_NUMBER = 22.dp
private val KEY_COUNT = 12.5.dp
private val KEY_COUNT_LIFT = 1.5.dp
private val KEY_COUNT_LINE = 16.dp
private val KEY_CHECK = 14.dp

/** A number key's inks once all of its number are placed: quieter, and still read (4.5:1). */
const val PLACED_ALPHA: Float = 0.62f

/** Material's emphasis for what cannot be used now. */
private const val QUIET_ALPHA = 0.38f
