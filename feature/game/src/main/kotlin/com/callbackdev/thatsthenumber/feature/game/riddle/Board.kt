package com.callbackdev.thatsthenumber.feature.game.riddle

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.callbackdev.thatsthenumber.core.designsystem.components.DENSE_TARGETS_TAG
import com.callbackdev.thatsthenumber.core.designsystem.page.QUIET_ALPHA
import com.callbackdev.thatsthenumber.core.designsystem.theme.PieceColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.RIM_WIDTH
import com.callbackdev.thatsthenumber.core.designsystem.theme.TILE_CORNER_PERCENT
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberMotion
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.designsystem.theme.numberRim
import com.callbackdev.thatsthenumber.core.designsystem.theme.tabular
import com.callbackdev.thatsthenumber.core.designsystem.words.numberFormat
import com.callbackdev.thatsthenumber.feature.game.GameTags
import kotlinx.coroutines.delay

/**
 * The board (PLANNING.md §7.2, §7.4): the range in rows of ten, each number a cell. A number tried
 * turns ink blue and takes its arrow; what the directions rule out steps back to the page's ground;
 * a row wholly ruled out folds away after the attempt that did it. A refused touch shakes its cell.
 *
 * The cells are as wide as ten fit across the column: about 31dp on a 360dp phone, dense targets
 * as the calendar's days are, their figures sized by the cell and never by the text size.
 *
 * @param saidAtStart the moment the line spoke for when the page was drawn: it is not shaken again.
 * @param celebrate the number found lifts.
 */
@Composable
internal fun Board(
    state: RiddleUiState,
    saidAtStart: Int?,
    celebrate: Boolean,
    reduced: Boolean,
    onNumber: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    // What was tried when the page was drawn is at rest: only an attempt made here turns.
    val triedAtStart = remember { state.attempts.map { it.number }.toSet() }
    BoxWithConstraints(modifier.fillMaxWidth().testTag(GameTags.BOARD)) {
        val cell = (maxWidth - CELL_GAP * (ROW - 1)) / ROW
        Column(Modifier.fillMaxWidth().testTag(DENSE_TARGETS_TAG)) {
            for (row in state.rows) {
                key(row.first) {
                    BoardRow(row, cell, state, triedAtStart, saidAtStart, celebrate, reduced, onNumber)
                }
            }
        }
    }
}

@Composable
private fun BoardRow(
    row: RowUi,
    cell: Dp,
    state: RiddleUiState,
    triedAtStart: Set<Int>,
    saidAtStart: Int?,
    celebrate: Boolean,
    reduced: Boolean,
    onNumber: (Int) -> Unit,
) {
    // A row folded when the page was drawn is not there; one folded here goes after the cell turns.
    val shown = remember { MutableTransitionState(!row.folded) }
    LaunchedEffect(row.folded) {
        if (row.folded && shown.targetState) {
            delay(if (reduced) 0L else FOLD_AFTER_MILLIS)
            shown.targetState = false
        }
    }
    AnimatedVisibility(
        visibleState = shown,
        exit = if (reduced) {
            fadeOut(ThatsTheNumberMotion.fade())
        } else {
            fadeOut(ThatsTheNumberMotion.spatial()) + shrinkVertically(ThatsTheNumberMotion.spatial())
        },
    ) {
        Row(
            Modifier.fillMaxWidth().padding(bottom = CELL_GAP),
            horizontalArrangement = Arrangement.spacedBy(CELL_GAP),
        ) {
            for (c in row.cells) {
                val shake = state.said?.takeIf { c.number in it.places && it.id != saidAtStart }?.id
                Cell(
                    cell = c,
                    size = cell,
                    turned = c.look == CellLook.TRIED && c.number !in triedAtStart,
                    shake = shake,
                    celebrate = celebrate && c.look == CellLook.FOUND,
                    reduced = reduced,
                    onClick = { onNumber(c.number) },
                )
            }
        }
    }
}

/** One number of the board, read by what is known of it: "50, the number is lower". */
@Composable
private fun Cell(
    cell: CellUi,
    size: Dp,
    turned: Boolean,
    shake: Int?,
    celebrate: Boolean,
    reduced: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val (ground, ink) = when (cell.look) {
        CellLook.OPEN -> colors.surfaceContainerHigh to colors.onSurface
        CellLook.TRIED -> PieceColors.Number to PieceColors.OnNumber
        CellLook.RULED_OUT -> colors.surface to colors.onSurface.copy(alpha = QUIET_ALPHA)
        CellLook.CROSSED -> colors.surfaceContainerHigh to colors.onSurfaceVariant
        CellLook.FOUND -> PieceColors.Chosen to PieceColors.OnChosen
    }
    val rim = if (cell.look == CellLook.TRIED) numberRim() else null
    val label = cellLabel(cell)

    // An attempt made here: the cell turns to its new face, and its arrow arrives after.
    // Made anew when the cell is tried here, so it starts edge-on in the very frame it turns.
    val turn = remember(turned) { Animatable(if (turned) 0f else 1f) }
    LaunchedEffect(turned) {
        if (turned) turn.animateTo(1f, ThatsTheNumberMotion.playful(reduced))
    }
    val shaking = remember { Animatable(0f) }
    val velocity = with(LocalDensity.current) { SHAKE_VELOCITY.toPx() }
    LaunchedEffect(shake) {
        if (shake != null && !reduced) {
            shaking.snapTo(0f)
            shaking.animateTo(0f, spring(dampingRatio = 0.22f, stiffness = 1400f), initialVelocity = velocity)
        }
    }
    val lift = remember { Animatable(0f) }
    LaunchedEffect(celebrate) {
        if (celebrate && !reduced) {
            lift.animateTo(1f, spring(dampingRatio = 1f, stiffness = 900f))
            lift.animateTo(0f, ThatsTheNumberMotion.playful())
        }
    }
    val density = LocalDensity.current
    val digits = numberFormat().format(cell.number)
    val share = if (cell.number >= HUNDRED) THREE_DIGITS else FIGURES
    val figure = with(density) { (size * share).toSp() }
    val shape = RoundedCornerShape(TILE_CORNER_PERCENT)
    Box(
        Modifier
            .size(size)
            .graphicsLayer {
                translationX = shaking.value
                translationY = -lift.value * CELEBRATE_LIFT.toPx()
                if (reduced) {
                    alpha = 0.4f + 0.6f * turn.value.coerceIn(0f, 1f)
                } else {
                    rotationY = (1f - turn.value) * TURN_DEGREES
                }
            }
            .testTag(GameTags.cell(cell.number))
            .clip(shape)
            .background(ground)
            .then(if (rim != null) Modifier.border(RIM_WIDTH, rim, shape) else Modifier)
            .clickable(onClick = onClick)
            .clearAndSetSemantics {
                contentDescription = label
                role = Role.Button
                onClick {
                    onClick()
                    true
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = digits,
            style = ThatsTheNumberTheme.type.tileSymbol.tabular().copy(
                fontSize = figure,
                lineHeight = figure,
                textAlign = TextAlign.Center,
                textDecoration = if (cell.look == CellLook.CROSSED) TextDecoration.LineThrough else null,
            ),
            color = ink,
            maxLines = 1,
            softWrap = false,
            // A tried number steps a little away from its arrow, toward the cell's free corner.
            modifier = if (cell.look == CellLook.TRIED) {
                Modifier.offset(x = -size * FIGURE_SHIFT, y = size * FIGURE_SHIFT)
            } else {
                Modifier
            },
        )
        cell.direction?.takeIf { cell.look == CellLook.TRIED }?.let { direction ->
            val small = with(density) { (size * ARROW).toSp() }
            Text(
                text = arrow(direction),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = small,
                    lineHeight = small,
                    fontWeight = FontWeight.Bold,
                ),
                color = ink,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = size * ARROW_INSET, end = size * ARROW_INSET)
                    .graphicsLayer { alpha = ((turn.value - 0.5f) * 2f).coerceIn(0f, 1f) },
            )
        }
    }
}

private const val ROW = 10
private val CELL_GAP = 3.dp

/** A number's figures, as a share of its cell (PLANNING.md §7.4); three digits smaller, beside the arrow. */
private const val FIGURES = 0.42f
private const val THREE_DIGITS = 0.34f
private const val HUNDRED = 100

/** The arrow in a tried cell's corner, as a share of the cell, and its distance from the edges. */
private const val ARROW = 0.26f
private const val ARROW_INSET = 0.06f

/** How far a tried number's figures step away from the arrow, as a share of the cell. */
private const val FIGURE_SHIFT = 0.05f

/** An attempt: the cell turns from edge-on. */
private const val TURN_DEGREES = 90f

/** A row wholly ruled out folds away once the cell's turn is seen. */
private const val FOLD_AFTER_MILLIS = 450L

/** A refusal: the cell's push sideways, a second's worth, before its spring brings it back. */
private val SHAKE_VELOCITY = 900.dp

/** The number found: how high its cell lifts before it settles. */
private val CELEBRATE_LIFT = 8.dp
