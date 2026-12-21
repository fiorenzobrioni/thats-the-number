package com.callbackdev.thatsthenumber.feature.slide

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.callbackdev.thatsthenumber.core.designsystem.components.SLIDE_CORNER
import com.callbackdev.thatsthenumber.core.designsystem.components.SlideTile
import com.callbackdev.thatsthenumber.core.designsystem.theme.PieceColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.SlideTones
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberMotion
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.designsystem.theme.slideBoardColors
import com.callbackdev.thatsthenumber.core.model.Push
import com.callbackdev.thatsthenumber.core.model.SlideBoard
import kotlinx.coroutines.delay
import kotlin.math.abs

/**
 * The board (PLANNING.md §7.25): a square as wide as the column, up to [BOARD_MAX], its sixteen cells
 * sunk in it and the tiles on them, pushed by a swipe on it ([onPush]; none while it is null: a game
 * over, or a question asked over it).
 *
 * What the page saw when it was drawn, [momentAtStart], is at rest; what happens after it moves: a
 * push slides every tile to its place, two that meet become one as they do, the one that enters comes
 * after them, and a push that moves nothing nudges the board toward its wall and back. Under reduced
 * motion the tiles are in their new places at once, the new ones fading in.
 *
 * TalkBack reads the sixteen cells, in reading order; the tiles over them only draw.
 */
@Composable
internal fun Board(state: SlideUiState, momentAtStart: Int?, reduced: Boolean, onPush: ((Push) -> Unit)?) {
    BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        val side = minOf(maxWidth, BOARD_MAX)
        val gap = side * GAP
        val cell = (side - gap * (SlideBoard.SIDE + 1)) / SlideBoard.SIDE
        val colors = slideBoardColors()
        val nudge = nudge(state.moment, momentAtStart, reduced)
        Box(
            Modifier
                .size(side)
                .testTag(SlideTags.BOARD)
                .swipes(onPush)
                .semantics { isTraversalGroup = true }
                .graphicsLayer {
                    translationX = nudge.value.x * size.width
                    translationY = nudge.value.y * size.height
                }
                .drawBehind {
                    drawRoundRect(colors.ground, cornerRadius = CornerRadius(BOARD_CORNER.toPx()))
                    val step = (gap + cell).toPx()
                    val corner = CornerRadius(cell.toPx() * SLIDE_CORNER)
                    for (index in 0 until SlideBoard.CELLS) {
                        val at = Offset(SlideBoard.column(index) * step, SlideBoard.row(index) * step)
                        drawRoundRect(
                            colors.cell,
                            topLeft = at + Offset(gap.toPx(), gap.toPx()),
                            size = Size(cell.toPx(), cell.toPx()),
                            cornerRadius = corner,
                        )
                    }
                },
        ) {
            Cells(state.cells, cell, gap)
            Tiles(state, momentAtStart, cell, gap, reduced)
            Entries(state, momentAtStart, cell, gap, reduced)
        }
    }
}

/** The cells as TalkBack reads them, each a stop of its own; nothing is drawn. */
@Composable
private fun Cells(cells: List<CellUi>, cell: Dp, gap: Dp) {
    val resources = LocalResources.current
    for (each in cells) {
        val read = cellRead(resources, each)
        Box(
            Modifier
                .offset(
                    x = placeOf(SlideBoard.column(each.cell), cell, gap),
                    y = placeOf(SlideBoard.row(each.cell), cell, gap),
                )
                .size(cell)
                .testTag(SlideTags.cell(each.cell))
                .clearAndSetSemantics { contentDescription = read },
        )
    }
}

/**
 * The tiles, each followed by what it is: its `key` is its identity, taken from this one call whether
 * it stands or is leaving, so a tile that slides is moved and never drawn anew. The ones leaving lie
 * under the ones they make.
 */
@Composable
private fun Tiles(state: SlideUiState, momentAtStart: Int?, cell: Dp, gap: Dp, reduced: Boolean) {
    // The board has been drawn once: a tile that comes after that arrives, the others are at rest.
    var drawn by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { drawn = true }
    val moment = state.moment?.id
    // The tiles a push took away are seen by a page that saw it, at that push alone: never by one drawn
    // after it, nor by a push after it that moves nothing.
    val seen = !reduced && moment != momentAtStart && state.moment?.what is SlideMoment.Moved
    val leaving = if (seen) state.leaving else emptyList()
    val leavingIds = leaving.map { it.id }.toSet()
    for (tile in leaving + state.tiles) {
        key(tile.id) {
            val arrival = remember {
                when {
                    !drawn -> Arrival.NONE
                    tile.id in state.made -> Arrival.MADE
                    tile.id == state.entered -> Arrival.ENTERED
                    else -> Arrival.BACK
                }
            }
            MovingTile(
                tile = tile,
                arrival = arrival,
                leaving = tile.id in leavingIds,
                vanishing = state.leavesNothing(tile),
                moment = moment,
                cell = cell,
                gap = gap,
                reduced = reduced,
            )
        }
    }
}

/** How a tile came to the board, on the page that saw it come. */
private enum class Arrival {
    /** There when the page was drawn. */
    NONE,

    /** Made by a join: it pops as the two meet. */
    MADE,

    /** The tile that enters: it grows once the others have slid. */
    ENTERED,

    /** Back from a push taken back: it fades in where it was. */
    BACK,
}

@Composable
private fun MovingTile(
    tile: TileUi,
    arrival: Arrival,
    leaving: Boolean,
    vanishing: Boolean,
    moment: Int?,
    cell: Dp,
    gap: Dp,
    reduced: Boolean,
) {
    val target = Offset(SlideBoard.column(tile.cell).toFloat(), SlideBoard.row(tile.cell).toFloat())
    val place = remember { Animatable(target, Offset.VectorConverter, PLACE_THRESHOLD) }
    LaunchedEffect(target, reduced) {
        if (reduced) place.snapTo(target) else place.animateTo(target, ThatsTheNumberMotion.slide())
    }

    // 0 not come yet, 1 there: a tile made pops from a little under its size, one that enters grows
    // from nothing, one back fades.
    val here = remember { Animatable(if (arrival == Arrival.NONE) 1f else 0f) }
    val bornAt = remember { moment }
    LaunchedEffect(moment) {
        if (here.value == 1f) return@LaunchedEffect
        when {
            // The next push is quicker than this arrival: the tile is there, and slides with the others.
            moment != bornAt -> here.snapTo(1f)

            reduced || arrival == Arrival.BACK -> here.animateTo(1f, ThatsTheNumberMotion.effects(reduced))

            else -> {
                delay(ThatsTheNumberMotion.SLIDE_MILLIS)
                here.animateTo(1f, ThatsTheNumberMotion.playful())
            }
        }
    }

    // A tile that leaves is seen until it meets the other; then the one they make covers it, and a
    // pair that vanishes fades where it met.
    val left = remember { Animatable(1f) }
    LaunchedEffect(leaving) {
        if (!leaving) return@LaunchedEffect
        delay(ThatsTheNumberMotion.SLIDE_MILLIS)
        if (vanishing) left.animateTo(0f, ThatsTheNumberMotion.spatialFast()) else left.snapTo(0f)
    }

    val step = with(LocalDensity.current) { (cell + gap).toPx() }
    val margin = with(LocalDensity.current) { gap.toPx() }
    SlideTile(
        value = tile.value,
        tone = SlideTones.of(tile.tone),
        size = cell,
        modifier = Modifier
            .graphicsLayer {
                val at = if (reduced) target else place.value
                translationX = margin + at.x * step
                translationY = margin + at.y * step
                val grown = here.value
                val scale = when {
                    reduced -> 1f
                    arrival == Arrival.MADE -> if (grown == 0f) 1f else POP_FROM + (1f - POP_FROM) * grown
                    arrival == Arrival.ENTERED -> grown.coerceAtLeast(0f)
                    else -> 1f
                }
                scaleX = scale
                scaleY = scale
                val shown = when {
                    reduced || arrival == Arrival.BACK -> grown

                    arrival == Arrival.NONE -> 1f

                    // There as soon as it begins to come: it is its size that arrives.
                    else -> if (grown == 0f) 0f else 1f
                }
                alpha = (shown * left.value).coerceIn(0f, 1f)
            }
            .testTag(SlideTags.tile(tile.id)),
    )
}

/** Whether [tile], leaving, vanishes with its pair: nothing was made where they met. */
private fun SlideUiState.leavesNothing(tile: TileUi): Boolean {
    val joins = (moment?.what as? SlideMoment.Moved)?.joins ?: return false
    return joins.any { it.cell == tile.cell && it.vanished && it.first == tile.value }
}

/**
 * Where a Problem's next tile would enter (PLANNING.md §4.10, §7.25; Open 78): a small amber label at
 * the top of each cell, the arrows of the pushes that bring it there and its value, on an empty cell
 * or on one with a tile, whose numeral it never covers; an empty one a dashed outline too. They come
 * once the tiles have slid. TalkBack hears them from the cells.
 */
@Composable
private fun Entries(state: SlideUiState, momentAtStart: Int?, cell: Dp, gap: Dp, reduced: Boolean) {
    val fresh = state.moment?.id != momentAtStart
    // Anew only when the board changed: a nudge leaves them where they are.
    val shown = key(state.game.pushes) { remember { Animatable(if (fresh) 0f else 1f) } }
    LaunchedEffect(shown) {
        if (shown.value == 1f) return@LaunchedEffect
        if (!reduced) delay(ThatsTheNumberMotion.SLIDE_MILLIS)
        shown.animateTo(1f, ThatsTheNumberMotion.effects(reduced))
    }
    val outline = MaterialTheme.colorScheme.onSurface
    for (entry in state.entries) {
        Box(
            Modifier
                .offset(
                    x = placeOf(SlideBoard.column(entry.cell), cell, gap),
                    y = placeOf(SlideBoard.row(entry.cell), cell, gap),
                )
                .size(cell)
                .graphicsLayer { alpha = shown.value.coerceIn(0f, 1f) }
                .drawBehind { if (entry.empty) dashedCell(outline) },
            contentAlignment = Alignment.TopCenter,
        ) {
            EntryLabel(entry, cell, Modifier.testTag(SlideTags.entry(entry.cell)))
        }
    }
}

/** The label: "← ↓ 2" on a pill of the summit's amber, sized by the cell and never by the text size. */
@Composable
private fun EntryLabel(entry: EntryUi, cell: Dp, modifier: Modifier) {
    val height = cell * LABEL_HEIGHT
    Row(
        modifier
            // A little over the cell's top edge, out of the numeral's way.
            .offset(y = -cell * LABEL_OVER)
            .height(height)
            .background(PieceColors.Chosen, CircleShape)
            .padding(horizontal = height * 0.34f)
            .clearAndSetSemantics {},
        horizontalArrangement = Arrangement.spacedBy(height * 0.15f),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (push in entry.pushes) {
            Box(Modifier.size(height * 0.62f).drawBehind { arrow(push, PieceColors.OnChosen) })
        }
        val numeral = with(LocalDensity.current) { (height * 0.82f).toSp() }
        Text(
            text = entry.value.toString(),
            style = ThatsTheNumberTheme.type.tileSymbol.copy(fontSize = numeral, lineHeight = numeral),
            color = PieceColors.OnChosen,
            maxLines = 1,
            softWrap = false,
            // The face's own line is taller than the pill, its figure is not.
            modifier = Modifier.wrapContentHeight(unbounded = true),
        )
    }
}

/** A push's arrow over the whole of its square, in rounded strokes. */
private fun DrawScope.arrow(push: Push, color: Color) {
    val stroke = size.width * 0.2f
    val near = stroke / 2f
    val far = size.width - near
    val middle = size.width / 2f
    val head = size.width * 0.34f

    // Drawn to the left, and turned.
    fun turned(x: Float, y: Float) = when (push) {
        Push.LEFT -> Offset(x, y)
        Push.RIGHT -> Offset(size.width - x, y)
        Push.UP -> Offset(y, x)
        Push.DOWN -> Offset(y, size.width - x)
    }
    val tip = turned(near, middle)
    for (end in listOf(turned(far, middle), turned(near + head, middle - head), turned(near + head, middle + head))) {
        drawLine(color, tip, end, stroke, StrokeCap.Round)
    }
}

/** An empty cell's outline, dashed, inside it. */
private fun DrawScope.dashedCell(color: Color) {
    val width = OUTLINE.toPx()
    val dash = size.width * 0.09f
    drawRoundRect(
        color = color,
        topLeft = Offset(width / 2f, width / 2f),
        size = Size(size.width - width, size.height - width),
        cornerRadius = CornerRadius(size.width * SLIDE_CORNER - width / 2f),
        style = Stroke(width, pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash))),
    )
}

/** The nudge of a push that moves nothing: toward its wall by [NUDGE] of the board's side, and back. */
@Composable
private fun nudge(moment: SlideMoment?, momentAtStart: Int?, reduced: Boolean): Animatable<Offset, *> {
    val nudge = remember { Animatable(Offset.Zero, Offset.VectorConverter, NUDGE_THRESHOLD) }
    LaunchedEffect(moment?.id) {
        val push = when (val what = moment?.what) {
            is SlideMoment.Still -> what.push
            is SlideMoment.Refused -> what.push
            else -> null
        }
        if (push == null || moment?.id == momentAtStart || reduced) {
            nudge.snapTo(Offset.Zero)
        } else {
            nudge.animateTo(wall(push) * NUDGE, ThatsTheNumberMotion.slide())
            nudge.animateTo(Offset.Zero, ThatsTheNumberMotion.playful())
        }
    }
    return nudge
}

/** Which way a push's wall lies. */
private fun wall(push: Push): Offset = when (push) {
    Push.LEFT -> Offset(-1f, 0f)
    Push.UP -> Offset(0f, -1f)
    Push.RIGHT -> Offset(1f, 0f)
    Push.DOWN -> Offset(0f, 1f)
}

/**
 * A swipe pushes as soon as the finger has gone [SWIPE] from where it touched, along the axis it went
 * further on, once a touch. The board keeps every drag that begins on it, so a page that scrolls does
 * so outside it.
 */
@Composable
private fun Modifier.swipes(onPush: ((Push) -> Unit)?): Modifier {
    val asked by rememberUpdatedState(onPush)
    return pointerInput(Unit) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            var gone = Offset.Zero
            var pushed = false
            while (true) {
                val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                gone += change.positionChange()
                change.consume()
                if (!pushed && maxOf(abs(gone.x), abs(gone.y)) >= SWIPE.toPx()) {
                    pushed = true
                    asked?.invoke(pushOf(gone))
                }
                if (!change.pressed) break
            }
        }
    }
}

private fun pushOf(gone: Offset): Push = when {
    abs(gone.x) >= abs(gone.y) -> if (gone.x < 0) Push.LEFT else Push.RIGHT
    gone.y < 0 -> Push.UP
    else -> Push.DOWN
}

private fun placeOf(index: Int, cell: Dp, gap: Dp): Dp = gap + (cell + gap) * index

/** The board's side at its widest, on an open foldable (PLANNING.md §7.25). */
internal val BOARD_MAX = 440.dp

/** What lies between two cells, and around them, as a share of the board's side. */
private const val GAP = 0.026f

private val BOARD_CORNER = 18.dp
private val OUTLINE = 1.5.dp

/** How far a finger goes for a push. */
internal val SWIPE = 24.dp

/** How far a push that moves nothing nudges the board, as a share of its side. */
private const val NUDGE = 0.02f

/** A tile made pops from this share of its size. */
private const val POP_FROM = 0.8f

/** The label of a tile to enter, as a share of its cell's side. */
private const val LABEL_HEIGHT = 0.265f

/** How far over its cell's top edge the label stands, as a share of the same side. */
private const val LABEL_OVER = 0.055f

/** A tile has arrived when it is this near, in cells; the board, in shares of its side. */
private val PLACE_THRESHOLD = Offset(0.002f, 0.002f)
private val NUDGE_THRESHOLD = Offset(0.0005f, 0.0005f)
