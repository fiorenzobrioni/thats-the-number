package com.callbackdev.thatsthenumber.feature.game.target

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.callbackdev.thatsthenumber.core.designsystem.components.GameTile
import com.callbackdev.thatsthenumber.core.designsystem.components.TileLook
import com.callbackdev.thatsthenumber.core.designsystem.components.TileSize
import com.callbackdev.thatsthenumber.core.designsystem.theme.TILE_LIP
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberMotion
import com.callbackdev.thatsthenumber.core.designsystem.words.numberFormat
import com.callbackdev.thatsthenumber.core.model.TargetPuzzle
import com.callbackdev.thatsthenumber.feature.game.GameTags
import com.callbackdev.thatsthenumber.feature.game.R
import kotlin.math.roundToInt

/**
 * The numbers in play (PLANNING.md §7.3, §7.6): the table's tiles in their order, in rows of at
 * most four and as even as they go (five are three and two, six three and three), centred, 64dp
 * each way and 56dp where four do not fit, 12dp apart. The table keeps the room of the puzzle's
 * rows, so nothing under it moves as it empties.
 *
 * A tile is followed by what it is, its key, not by where it stands: each slides from its old place
 * to its new one as the table changes. A step made here brings the two numbers together into the
 * second's place, where the result pops; a step refused shakes the two numbers touched. What the
 * page saw when it was drawn is at rest. Under reduced motion every movement is a fade, or nothing.
 *
 * @param saidAtStart the moment the line spoke for when the page was drawn: it is not shaken again.
 * @param celebrate the number found, on this page: its tile lifts with the target's panel.
 */
@Composable
internal fun Table(
    state: TargetUiState,
    saidAtStart: Int?,
    celebrate: Boolean,
    reduced: Boolean,
    onNumber: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val count = state.tiles.size
    val rows = rowsOf(state.setupCount)
    BoxWithConstraints(modifier.fillMaxWidth().testTag(GameTags.TABLE).semantics { isTraversalGroup = true }) {
        val tile = tileSizeFor(maxWidth)
        val lift = tile * TILE_LIP
        val density = LocalDensity.current
        val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
        val width = constraints.maxWidth
        val height = with(density) { (lift + tile * rows + TileGap * (rows - 1)).roundToPx() }
        fun place(index: Int, of: Int): Offset = with(density) {
            placeOf(index, of, width, height - lift.roundToPx(), tile.roundToPx(), TileGap.roundToPx(), rtl)
                .let { Offset(it.x, it.y + lift.toPx()) }
        }

        // What the page saw when it was drawn, and the table as it was last drawn: a step made here
        // is the change from one to the other.
        val seen = remember { Seen(state.tiles.map { it.key }.toSet(), state.tiles, state.equations.size) }
        val keys = state.tiles.map { it.key }
        val ghosts = remember(keys) {
            val made = ghostsOf(seen.table, seen.steps, state)
            seen.table = state.tiles
            seen.steps = state.equations.size
            made
        }

        Box(Modifier.fillMaxWidth().height(with(density) { height.toDp() })) {
            for (ghost in ghosts) {
                key("ghost", ghost.key, ghost.serial) {
                    Ghost(ghost, from = place(ghost.from, ghost.of), to = place(ghost.to, count), tile, reduced)
                }
            }
            state.tiles.forEachIndexed { index, number ->
                key(number.key) {
                    NumberTile(
                        state = state,
                        number = number,
                        index = index,
                        at = place(index, count),
                        size = tile,
                        arriving = number.key !in seen.atStart,
                        saidAtStart = saidAtStart,
                        celebrate = celebrate && number.found,
                        reduced = reduced,
                        onNumber = onNumber,
                    )
                }
            }
        }
    }
}

/** One number on the table: it slides to its place, pops in when it arrives, shakes when refused. */
@Composable
private fun NumberTile(
    state: TargetUiState,
    number: TileUi,
    index: Int,
    at: Offset,
    size: Dp,
    arriving: Boolean,
    saidAtStart: Int?,
    celebrate: Boolean,
    reduced: Boolean,
    onNumber: (Int) -> Unit,
) {
    val position = remember { Animatable(at, Offset.VectorConverter) }
    LaunchedEffect(at) {
        if (reduced) position.snapTo(at) else position.animateTo(at, ThatsTheNumberMotion.spatial())
    }
    // A number that comes after the page was drawn arrives: a result pops, a number undone too.
    val arrival = remember { Animatable(if (arriving) 0f else 1f) }
    LaunchedEffect(Unit) {
        arrival.animateTo(1f, if (reduced) ThatsTheNumberMotion.fade() else ThatsTheNumberMotion.playful())
    }
    val shake = remember { Animatable(0f) }
    val velocity = with(LocalDensity.current) { SHAKE_VELOCITY.toPx() }
    val said = state.said
    LaunchedEffect(said?.id) {
        if (said != null && said.id != saidAtStart && index in said.places && !reduced) {
            shake.snapTo(0f)
            shake.animateTo(0f, spring(dampingRatio = 0.22f, stiffness = 1400f), initialVelocity = velocity)
        }
    }
    val value = numberFormat().format(number.value)
    val label = if (number.chosen) stringResource(R.string.tile_chosen, value) else value
    GameTile(
        number = value,
        look = when {
            number.found -> TileLook.FOUND
            number.chosen -> TileLook.CHOSEN
            else -> TileLook.NUMBER
        },
        size = size,
        label = label,
        onClick = if (state.finished || state.asking) null else ({ onNumber(index) }),
        celebrate = celebrate,
        modifier = Modifier
            .offset { IntOffset(position.value.x.roundToInt(), position.value.y.roundToInt()) }
            .testTag(GameTags.tile(number.key))
            .graphicsLayer {
                translationX = shake.value
                val shown = arrival.value
                if (reduced) {
                    alpha = shown.coerceIn(0f, 1f)
                } else {
                    val scale = ARRIVE_FROM + (1f - ARRIVE_FROM) * shown
                    scaleX = scale
                    scaleY = scale
                    alpha = (shown * 2f).coerceIn(0f, 1f)
                }
            },
    )
}

/** A number a step took: it moves to the result's place and melts into it. */
@Composable
private fun Ghost(ghost: GhostTile, from: Offset, to: Offset, size: Dp, reduced: Boolean) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, if (reduced) ThatsTheNumberMotion.fade() else ThatsTheNumberMotion.spatialFast())
    }
    GameTile(
        number = numberFormat().format(ghost.value),
        look = if (ghost.chosen) TileLook.CHOSEN else TileLook.NUMBER,
        size = size,
        modifier = Modifier
            .offset {
                val p = if (reduced) 0f else progress.value
                IntOffset((from.x + (to.x - from.x) * p).roundToInt(), (from.y + (to.y - from.y) * p).roundToInt())
            }
            .graphicsLayer {
                val p = progress.value.coerceIn(0f, 1f)
                alpha = 1f - p
                if (!reduced) {
                    scaleX = 1f - MELT * p
                    scaleY = 1f - MELT * p
                }
            },
    )
}

/** What the table holds between two drawings: kept by the composition, never by the state. */
private class Seen(val atStart: Set<String>, var table: List<TileUi>, var steps: Int)

/** A number a step took, drawn while it leaves: from its old place towards the result's. */
private data class GhostTile(
    val key: String,
    val value: Int,
    val chosen: Boolean,
    val from: Int,
    val of: Int,
    val to: Int,
    val serial: Int,
)

/**
 * The two numbers the last step took, when the table changed by one step from [before]: each from
 * where it stood to the place of the result it made. Anything else (an undo, a start again) leaves
 * no number to follow.
 */
private fun ghostsOf(before: List<TileUi>, stepsBefore: Int, now: TargetUiState): List<GhostTile> {
    if (now.equations.size != stepsBefore + 1) return emptyList()
    val made = now.tiles.indexOfFirst { it.key == "s$stepsBefore" }
    if (made < 0) return emptyList()
    val kept = now.tiles.map { it.key }.toSet()
    return before.withIndex()
        .filter { (_, tile) -> tile.key !in kept }
        .map { (index, tile) -> GhostTile(tile.key, tile.value, tile.chosen, index, before.size, made, stepsBefore) }
}

/** How many numbers the puzzle began with: the table keeps their rows' room. */
private val TargetUiState.setupCount: Int
    get() = (setup.puzzle as? TargetPuzzle)?.numbers?.size ?: tiles.size

/** The rows [count] numbers stand in: at most four a row, as even as they go. */
internal fun rowsOf(count: Int): Int = (count + MOST_IN_A_ROW - 1) / MOST_IN_A_ROW

/** How many numbers a row of the table holds, for [count] in all: 5 is 3 and 2, 6 is 3 and 3. */
internal fun perRow(count: Int): Int {
    val rows = rowsOf(count).coerceAtLeast(1)
    return (count + rows - 1) / rows
}

/** A tile's side: 64dp, or 56dp where four of them and their gaps do not fit across (PLANNING.md §7.3). */
internal fun tileSizeFor(width: Dp): Dp =
    if (TileSize * MOST_IN_A_ROW + TileGap * (MOST_IN_A_ROW - 1) <= width) TileSize else NARROW_TILE

/**
 * Where the [index]-th of [count] numbers stands, in pixels, in a table [width] across and [height]
 * down: its row's numbers centred across, the rows centred down.
 */
internal fun placeOf(index: Int, count: Int, width: Int, height: Int, tile: Int, gap: Int, rtl: Boolean): Offset {
    val per = perRow(count)
    val rows = rowsOf(count).coerceAtLeast(1)
    val row = index / per
    val column = index % per
    val inRow = minOf(per, count - row * per)
    val across = inRow * tile + (inRow - 1) * gap
    val down = rows * tile + (rows - 1) * gap
    val left = (width - across) / 2 + column * (tile + gap)
    val x = if (rtl) width - left - tile else left
    val y = (height - down) / 2 + row * (tile + gap)
    return Offset(x.toFloat(), y.toFloat())
}

private const val MOST_IN_A_ROW = 4
private val TileGap = 12.dp
private val NARROW_TILE = 56.dp

/** A step refused: how fast the numbers leave their place, before the spring brings them back. */
private val SHAKE_VELOCITY = 900.dp

/** A number arriving pops from this share of its size. */
private const val ARRIVE_FROM = 0.6f

/** A number taken by a step shrinks by this share as it melts into the result. */
private const val MELT = 0.15f
