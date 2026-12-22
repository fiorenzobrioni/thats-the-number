package com.callbackdev.thatsthenumber.feature.lattice

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.callbackdev.thatsthenumber.core.designsystem.components.DENSE_TARGETS_TAG
import com.callbackdev.thatsthenumber.core.designsystem.theme.LatticeColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.LatticeShares
import com.callbackdev.thatsthenumber.core.designsystem.theme.PieceColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.RIM_WIDTH
import com.callbackdev.thatsthenumber.core.designsystem.theme.TILE_CORNER_PERCENT
import com.callbackdev.thatsthenumber.core.designsystem.theme.TILE_LIP
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberMotion
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.designsystem.theme.latticeColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.numberRim
import com.callbackdev.thatsthenumber.core.model.Relation
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * The board (PLANNING.md §7.2, §7.28): a square as wide as the column, up to [BOARD_MAX], its cells on
 * it and the signs between them, over the cells' edges. A touch chooses a cell ([onCell]; none while it
 * is null: a grid solved, or a question asked over it).
 *
 * What the page saw when it was drawn, [momentAtStart], is at rest; what happens after it moves: a
 * number set pops, one that clashes shakes too, a mark is drawn round, a sign respected fades, and a
 * grid solved lifts its cells one after another from the last one set. Under reduced motion each is a
 * fade or nothing.
 *
 * A cell narrower than a finger's 48dp is a dense target: a grid of eight or of nine on a phone.
 */
@Composable
internal fun Board(state: LatticeUiState, momentAtStart: Int?, reduced: Boolean, onCell: ((Int) -> Unit)?) {
    BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        val width = minOf(maxWidth, BOARD_MAX)
        val pitch = width / state.side
        val colors = latticeColors()
        val faces = rememberFaces(state, pitch)
        val moment = state.moment?.takeIf { it.id != momentAtStart }
        val set = moment?.what as? LatticeMoment.What.Set
        val shake = shake(moment.takeIf { set?.clash != null && !reduced })
        val wave = wave(moment.takeIf { set != null && state.solved && !reduced })
        val turns = remember(state.solved) { if (state.solved) turnsOf(state) else emptyList() }
        val dense = if (pitch < TOUCH) Modifier.testTag(DENSE_TARGETS_TAG) else Modifier
        Box(Modifier.testTag(LatticeTags.BOARD).semantics { isTraversalGroup = true }) {
            Box(
                dense
                    .size(width)
                    .drawBehind {
                        val margin = faces.margin.toPx()
                        val corner = (pitch.toPx() - margin * 2) * CORNER + margin
                        drawRoundRect(colors.board, cornerRadius = CornerRadius(corner))
                    },
            ) {
                for (cell in state.cells) {
                    Cell(
                        cell = cell,
                        faces = faces,
                        colors = colors,
                        fresh = moment != null,
                        justSet = set?.cell == cell.cell,
                        shake = shake.takeIf { set?.cell == cell.cell },
                        wave = wave.takeIf { state.solved },
                        turn = turns.getOrElse(cell.cell) { 0f },
                        reduced = reduced,
                        onCell = onCell,
                    )
                }
                for (border in state.borders) {
                    // A border whose two divide neither way has nothing to draw until they clash.
                    if (border.says != Relation.NEITHER || border.clashing) {
                        Sign(border, state.cells[border.first], pitch, colors, reduced)
                    }
                }
            }
        }
    }
}

/**
 * What every cell of a board is drawn with: its [pitch], a cell with its margin, and each divisor
 * written at the size of a number and of a note, once for them all.
 */
@Stable
private class Faces(
    val pitch: Dp,
    val margin: Dp,
    val numbers: Map<Int, TextLayoutResult>,
    val notes: Map<Int, TextLayoutResult>,
    /** The divisors in the keys' places, row by row. */
    val shape: List<List<Int>>,
    /** On a grid of eight or nine a note is a dot in its divisor's place: there is no room for its number. */
    val dots: Boolean,
)

@Composable
private fun rememberFaces(state: LatticeUiState, pitch: Dp): Faces {
    val measurer = rememberTextMeasurer(cacheSize = 0)
    val density = LocalDensity.current
    val style = ThatsTheNumberTheme.type.tileSymbol
    val shape = remember(state.number) { state.keys.map { row -> row.map { it.divisor } } }
    // Sized by the cell, never by the text size: a cell cannot grow without breaking its row.
    return remember(measurer, density, style, shape, pitch) {
        fun written(share: Float, weight: FontWeight?): Map<Int, TextLayoutResult> {
            val size = with(density) { (pitch * share).toSp() }
            val written = style.merge(TextStyle(fontSize = size, lineHeight = size, fontWeight = weight))
            return shape.flatten().associateWith { measurer.measure(it.toString(), written, softWrap = false) }
        }
        val dots = shape.flatten().size >= DOTS_FROM
        Faces(
            pitch = pitch,
            margin = pitch * if (dots) LatticeShares.MARGIN_NARROW else LatticeShares.MARGIN,
            numbers = written(NUMERAL, null),
            notes = if (dots) emptyMap() else written(NOTE, FontWeight.SemiBold),
            shape = shape,
            dots = dots,
        )
    }
}

/** One cell: its face, its number or its notes, its rings; the touch and what TalkBack reads. */
@Composable
private fun Cell(
    cell: LatticeCellUi,
    faces: Faces,
    colors: LatticeColors,
    fresh: Boolean,
    justSet: Boolean,
    shake: Animatable<Float, *>?,
    wave: Animatable<Float, *>?,
    turn: Float,
    reduced: Boolean,
    onCell: ((Int) -> Unit)?,
) {
    val ground by animateColorAsState(
        when {
            cell.chosen -> PieceColors.Chosen
            cell.given -> PieceColors.Number
            cell.inLine -> colors.inLine
            else -> colors.open
        },
        ThatsTheNumberMotion.effects(reduced),
        label = "cell",
    )
    val ink = when {
        cell.chosen -> if (cell.marked) colors.clashOnChosen else PieceColors.OnChosen
        cell.given -> if (cell.marked) colors.clashOnGiven else PieceColors.OnNumber
        else -> if (cell.marked) colors.clash else colors.ink
    }
    val rim = numberRim().takeIf { cell.given && !cell.chosen }
    val raised by animateFloatAsState(
        if (cell.chosen || cell.given) 1f else 0f,
        if (reduced) ThatsTheNumberMotion.fade() else ThatsTheNumberMotion.playful(),
        label = "cellEdge",
    )
    val lifted by animateFloatAsState(
        if (cell.chosen) 1f else 0f,
        if (reduced) ThatsTheNumberMotion.fade() else ThatsTheNumberMotion.playful(),
        label = "cellLift",
    )
    // A number set here pops; one an undo brings back fades in; one there when the page was drawn is at rest.
    val pops = remember(cell.number) { justSet && !reduced }
    val here = remember(cell.number) { Animatable(if (fresh && cell.number != null) 0f else 1f) }
    LaunchedEffect(here) {
        here.animateTo(1f, if (pops) ThatsTheNumberMotion.playful() else ThatsTheNumberMotion.effects(reduced))
    }
    val ring = remember(cell.marked) { Animatable(if (fresh && cell.marked) 0f else 1f) }
    LaunchedEffect(ring) { ring.animateTo(1f, ThatsTheNumberMotion.spatial(reduced)) }

    val label = cellRead(LocalResources.current, cell)
    val touch = if (onCell != null) {
        Modifier.clickable(interactionSource = null, indication = null) { onCell(cell.cell) }
    } else {
        Modifier
    }
    Spacer(
        Modifier
            .offset(faces.pitch * cell.column, faces.pitch * cell.row)
            .size(faces.pitch)
            .testTag(LatticeTags.cell(cell.cell))
            .then(touch)
            .clearAndSetSemantics {
                contentDescription = label
                // Said of the cell chosen alone: of every other the phone would say "not selected" first.
                if (cell.chosen) selected = true
                if (onCell != null) {
                    role = Role.Button
                    onClick {
                        onCell(cell.cell)
                        true
                    }
                }
            }
            .drawBehind {
                val margin = faces.margin.toPx()
                val side = size.width - margin * 2
                val lip = side * TILE_LIP
                val up = lip * lifted + lip * WAVE_LIFT * hop(wave?.value ?: 0f, turn)
                translate(margin + (shake?.value ?: 0f) * side, margin - up) {
                    val face = Size(side, side - lip * raised.coerceIn(0f, 1f))
                    face(side, face, ground, cell, raised, rim)
                    if (cell.number != null) {
                        val scale = if (pops) POP_FROM + (1f - POP_FROM) * here.value else 1f
                        val alpha = if (pops) 1f else here.value.coerceIn(0f, 1f)
                        number(faces.numbers.getValue(cell.number), face, ink, scale, alpha, cell.marked)
                    } else {
                        notes(faces, cell.notes, face, size.width, ink)
                    }
                    rings(cell, face, side, colors, ink, ring.value, reduced)
                }
            },
    )
}

/** The cell's ground, on its edge when it is a number given or the cell chosen; the ink blue's rim on a dark page. */
private fun DrawScope.face(side: Float, face: Size, ground: Color, cell: LatticeCellUi, raised: Float, rim: Color?) {
    val corner = CornerRadius(side * CORNER)
    if (raised > 0f) {
        val edge = if (cell.given && !cell.chosen) PieceColors.NumberEdge else PieceColors.ChosenEdge
        drawRoundRect(edge, size = Size(side, side), cornerRadius = corner)
    }
    drawRoundRect(ground, size = face, cornerRadius = corner)
    rim?.let {
        val width = RIM_WIDTH.toPx()
        drawPath(outline(face, width / 2f, side), it, style = Stroke(width))
    }
}

/** The number in the middle of the face; one that clashes on a stroke of its own ink. */
private fun DrawScope.number(
    text: TextLayoutResult,
    face: Size,
    ink: Color,
    scale: Float,
    alpha: Float,
    marked: Boolean,
) {
    val middle = Offset(face.width / 2f, face.height / 2f)
    scale(scale, middle) {
        drawText(text, ink, middle - Offset(text.size.width / 2f, text.size.height / 2f), alpha)
        if (marked) {
            val half = text.size.width * UNDERLINE / 2f
            val y = face.height * UNDERLINE_AT
            val width = maxOf(face.width * MARK, UNDERLINE_LEAST.toPx())
            drawLine(ink, Offset(middle.x - half, y), Offset(middle.x + half, y), width, StrokeCap.Round, alpha = alpha)
        }
    }
}

/**
 * The notes, each in its divisor's place on the keys: small numbers, or on a grid of eight and nine dots,
 * the places with none faint, so that a place is read without counting (Open 101).
 */
private fun DrawScope.notes(faces: Faces, notes: Set<Int>, face: Size, pitch: Float, ink: Color) {
    if (notes.isEmpty()) return
    val left = face.width * NOTES_SIDE
    val top = face.height * NOTES_TOP
    val wide = (face.width - left * 2) / faces.shape.first().size
    val high = (face.height - top * 2) / faces.shape.size
    faces.shape.forEachIndexed { row, divisors ->
        divisors.forEachIndexed { column, divisor ->
            val at = Offset(left + wide * (column + 0.5f), top + high * (row + 0.5f))
            val noted = divisor in notes
            when {
                faces.dots && noted -> drawCircle(ink, pitch * DOT, at)

                faces.dots -> drawCircle(ink, pitch * DOT_NONE, at, alpha = LatticeColors.NO_NOTE_ALPHA)

                noted -> {
                    val text = faces.notes.getValue(divisor)
                    drawText(text, ink, at - Offset(text.size.width / 2f, text.size.height / 2f))
                }
            }
        }
    }
}

/**
 * The ring round a cell, one at the most: dashed on a number that clashes or is wrong, drawn round as
 * it comes; dotted on a cell the help names; whole on one with the number of the cell chosen.
 */
private fun DrawScope.rings(
    cell: LatticeCellUi,
    face: Size,
    side: Float,
    colors: LatticeColors,
    ink: Color,
    drawn: Float,
    reduced: Boolean,
) {
    when {
        cell.marked -> {
            val width = maxOf(side * MARK, MARK_LEAST.toPx())
            val ring = outline(face, side * MARK_INSET + width / 2f, side)
            val shown = if (reduced) ring else ring.upTo(drawn)
            // The ring closes on a whole dash, wherever it is measured from.
            val dash = ring.length() / ((ring.length() / (side * DASH)).roundToInt() * 2)
            drawPath(
                path = shown,
                color = ink,
                alpha = if (reduced) drawn.coerceIn(0f, 1f) else 1f,
                style = Stroke(width, pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash))),
            )
        }

        cell.named -> {
            val width = RING.toPx()
            val ring = outline(face, width / 2f, side)
            val step = ring.length() / (ring.length() / (width * DOTTED)).roundToInt()
            drawPath(
                path = ring,
                color = colors.ink,
                style = Stroke(width, pathEffect = PathEffect.dashPathEffect(floatArrayOf(width, step - width))),
            )
        }

        cell.same -> {
            val width = RING.toPx()
            drawPath(outline(face, width / 2f, side), ink, style = Stroke(width))
        }
    }
}

/** The face's outline, [inset] inside it, for a stroke. */
private fun outline(face: Size, inset: Float, side: Float): Path = Path().apply {
    val corner = CornerRadius((side * CORNER - inset).coerceAtLeast(0f))
    addRoundRect(RoundRect(Rect(Offset.Zero, face).deflate(inset), corner))
}

private fun Path.length(): Float = PathMeasure().also { it.setPath(this, false) }.length

/** The path as far as [share] of its length. */
private fun Path.upTo(share: Float): Path {
    if (share >= 1f) return this
    val measure = PathMeasure().also { it.setPath(this, false) }
    return Path().also { measure.getSegment(0f, measure.length * share.coerceAtLeast(0f), it, true) }
}

/**
 * The sign between two cells, its tip toward the one that divides (PLANNING.md §4.11): in the page's
 * ink, stepping back once the two stand as it says; heavier and in the error's ink when they do not.
 * Where neither may divide the other and one does, a short dashed line stands in the sign's place.
 */
@Composable
private fun Sign(border: BorderUi, first: LatticeCellUi, pitch: Dp, colors: LatticeColors, reduced: Boolean) {
    val alpha by animateFloatAsState(
        if (border.respected) LatticeColors.RESPECTED_ALPHA else 1f,
        ThatsTheNumberMotion.spatial(reduced),
        label = "sign",
    )
    val color = if (border.clashing) colors.clash else colors.ink
    val middle = if (border.across) {
        Pair(pitch * (first.column + 1), pitch * (first.row + 0.5f))
    } else {
        Pair(pitch * (first.column + 0.5f), pitch * (first.row + 1))
    }
    // A point on the border, drawn round: it takes no room, no touch, and TalkBack reads it from the cells.
    Spacer(
        Modifier.offset(middle.first, middle.second).drawBehind {
            val unit = pitch.toPx()

            // Along the way from the first cell to the second, and across it.
            fun at(along: Float, aside: Float) = if (border.across) Offset(along, aside) else Offset(aside, along)
            if (border.says == Relation.NEITHER) {
                val dash = unit * NO_SIGN_LENGTH / 5f
                drawLine(
                    color,
                    at(0f, -dash * 2.5f),
                    at(0f, dash * 2.5f),
                    unit * NO_SIGN_WIDTH,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash)),
                )
                return@drawBehind
            }
            val tip = unit * LatticeShares.SIGN_DEPTH * if (border.says == Relation.DIVIDES) -1f else 1f
            val path = Path().apply {
                val from = at(-tip, -unit * LatticeShares.SIGN_HEIGHT)
                val point = at(tip, 0f)
                val to = at(-tip, unit * LatticeShares.SIGN_HEIGHT)
                moveTo(from.x, from.y)
                lineTo(point.x, point.y)
                lineTo(to.x, to.y)
            }
            val width = unit * if (border.clashing) SIGN_HEAVY else LatticeShares.SIGN_WIDTH
            drawPath(path, color, alpha, Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round))
        },
    )
}

/** A number that clashes shakes, in shares of its cell's side. */
@Composable
private fun shake(moment: LatticeMoment?): Animatable<Float, *> {
    val shake = remember { Animatable(0f, SHAKE_THRESHOLD) }
    LaunchedEffect(moment?.id) {
        shake.snapTo(0f)
        if (moment != null) {
            shake.animateTo(0f, spring(dampingRatio = 0.22f, stiffness = 1400f), initialVelocity = SHAKE_VELOCITY)
        }
    }
    return shake
}

/** A grid solved: from 0 to 1 as its cells hop, one after another. */
@Composable
private fun wave(moment: LatticeMoment?): Animatable<Float, *> {
    val wave = remember { Animatable(0f) }
    LaunchedEffect(moment?.id) {
        wave.snapTo(0f)
        if (moment != null) wave.animateTo(1f, tween(WAVE_MILLIS.toInt(), easing = LinearEasing))
    }
    return wave
}

/** When each cell's hop begins, from 0 to 1: the last one set first, then the others by how far they are from it. */
private fun turnsOf(state: LatticeUiState): List<Float> {
    val last = state.cells[state.game.moves.lastOrNull()?.cell ?: 0]
    val order = state.cells.sortedBy { cell ->
        val rows = cell.row - last.row
        val columns = cell.column - last.column
        rows * rows + columns * columns
    }.map { it.cell }
    val turns = FloatArray(order.size)
    order.forEachIndexed { index, cell -> turns[cell] = index / (order.size - 1f) }
    return turns.toList()
}

/** How high a cell is at [wave], from 0 to 1 and back within its share of it. */
private fun hop(wave: Float, turn: Float): Float {
    val gone = ((wave - turn * (1f - HOP)) / HOP).coerceIn(0f, 1f)
    return sin(gone * PI.toFloat())
}

/** The board's side at its widest, on an open foldable (PLANNING.md §7.28). */
internal val BOARD_MAX = 440.dp

/** How long a grid solved lifts its numbers before the end comes (PLANNING.md §7.28). */
internal const val WAVE_MILLIS = 500L

/** A finger's width. */
private val TOUCH = 48.dp

/** From how many cells a side a note is a dot. */
private const val DOTS_FROM = 8

// The drawing, as step 3's board was approved (PLANNING.md §15, 22 Dec 2026). Of the pitch, a cell with its margin:
private const val NUMERAL = 0.44f
private const val NOTE = 0.215f
private const val DOT = 0.06f
private const val DOT_NONE = 0.045f
private const val SIGN_HEAVY = 0.09f
private const val NO_SIGN_LENGTH = 0.34f
private const val NO_SIGN_WIDTH = 0.07f

// Of the cell's own side:
private const val CORNER = TILE_CORNER_PERCENT / 100f
private const val MARK = 0.045f
private const val MARK_INSET = 0.035f
private const val DASH = 0.2f
private const val NOTES_SIDE = 0.05f
private const val NOTES_TOP = 0.095f
private const val UNDERLINE_AT = 0.77f

/** The stroke under a number, to the number's own width. */
private const val UNDERLINE = 1.1f

private val MARK_LEAST = 1.6.dp
private val UNDERLINE_LEAST = 1.5.dp
private val RING = 2.dp

/** From one dot of a ring to the next, in dots. */
private const val DOTTED = 2.8f

/** A number set pops from this share of its size. */
private const val POP_FROM = 0.8f

/** A solved grid's cell hops this many edges high, in this share of the wave. */
private const val WAVE_LIFT = 1.5f
private const val HOP = 0.4f

private const val SHAKE_VELOCITY = 6f
private const val SHAKE_THRESHOLD = 0.002f
