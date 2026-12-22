package com.callbackdev.thatsthenumber.core.designsystem.share

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.createBitmap
import com.callbackdev.thatsthenumber.core.designsystem.R
import com.callbackdev.thatsthenumber.core.designsystem.components.SLIDE_CORNER
import com.callbackdev.thatsthenumber.core.designsystem.theme.AccentColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.PieceColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.SlideTones
import com.callbackdev.thatsthenumber.core.designsystem.theme.dressScheme
import com.callbackdev.thatsthenumber.core.designsystem.theme.lattice
import com.callbackdev.thatsthenumber.core.designsystem.theme.slideBoard
import com.callbackdev.thatsthenumber.core.model.AppPalette
import com.callbackdev.thatsthenumber.core.model.Direction
import com.callbackdev.thatsthenumber.core.model.Operation
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** The game's shape in the picture (PLANNING.md §4.16, §7.19, §7.26): its own pieces, never a numeral of them. */
@Immutable
sealed interface PictureShape {
    /** Target's operations in the line's order; none for a Target not won, which has no shape. */
    data class Steps(val operations: List<Operation>) : PictureShape

    /**
     * The Riddle's attempts, each the direction it was told, null for the one that found the number,
     * of [total]: those not played are drawn as empty frames.
     */
    data class Attempts(val played: List<Direction?>, val total: Int) : PictureShape

    /** Slide's board, its cells in reading order: each a tile's tone, a step of `SlideTones`, or null for none. */
    data class Board(val tones: List<Int?>) : PictureShape

    /**
     * A grid of the Lattice as it begins (PLANNING.md §7.29), [side] cells wide: the cells whose number
     * was [given], blank like the others, and its [signs]. What the puzzle shows, never a number of it.
     */
    data class Lattice(val side: Int, val given: Set<Int>, val signs: List<LatticeSign>) : PictureShape

    /** Whether the result under the shape is a sentence, not a score: "Solved without help". */
    val told: Boolean get() = this is Lattice
}

/**
 * A sign of the Lattice: between the cell [first] and the one on its right ([across]) or below it, its
 * tip toward the one that divides, [first] when [divides].
 */
data class LatticeSign(val first: Int, val across: Boolean, val divides: Boolean)

/**
 * What the shared picture says (PLANNING.md §4.16, §7.19): the words already in the player's
 * language, and the game's shape, never a numeral of its puzzle.
 *
 * @property line the game's line: "Target · #28 · Intermediate", "Riddle · Free play · Base".
 * @property date a daily's date in the locale's long pattern; null for a free game, which has no day.
 * @property score "3 steps", "3/5", "X", "Solved without help".
 * @property extras "with one help", "fewest 4", or null.
 * @property starred a star after the score: a Problem of Slide's won in its fewest.
 */
@Immutable
data class PictureSpec(
    val line: String,
    val date: String?,
    val shape: PictureShape,
    val score: String,
    val extras: String? = null,
    val starred: Boolean = false,
) {
    /** Every word of the game's the picture writes, for the tests to read: never a numeral of the puzzle. */
    val texts: List<String> get() = listOfNotNull(line, date, score, extras)
}

/** A day as the picture writes it, whole, in the locale's own order: "Thursday, 14 January 2027". */
@Composable
fun longDate(day: LocalDate): String {
    val locale = LocalConfiguration.current.locales[0]
    return remember(day, locale) {
        DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, "EEEEdMMMMy"), locale)
            .format(day)
            .replaceFirstChar { it.titlecase(locale) }
    }
}

/**
 * The shared picture (PLANNING.md §7.19), 1080 × 1350, the portrait every chat shows whole: drawn on
 * the Paper dress's light ground whatever the player wears, so it looks the same wherever it lands
 * (the twin's). The name in its tracked capitals over a short rule in the pavone (§7.13: the app's
 * own moment); the game's line; the date. Target's steps as blank tiles joined by their operations'
 * keys, the last result the amber tile; the riddle's attempts as cells with their arrows, the number
 * found amber, the attempts left empty frames; Slide's board as blank tiles in their tones, its cells
 * empty where none stands; a grid of the Lattice as it begins, its signs and its cells blank. Then the
 * score, large. A tile is as large as the
 * picture's width and height both allow, 112 px at the most, the margin kept on every side.
 */
object ResultPicture {
    const val WIDTH = 1080
    const val HEIGHT = 1350

    private const val MARGIN = 96f
    private const val MAX_TILE = 112f
    private const val GAP_SHARE = 0.18f
    private const val CORNER_SHARE = 0.22f
    private const val EDGE_SHARE = 0.07f
    private const val RULE_WIDTH = 72f
    private const val RULE_HEIGHT = 8f
    private const val PER_ROW = 5

    /** Slide's board: its side, where the words leave it that much, and the gap between its cells, the page's. */
    private const val BOARD = 600f
    private const val BOARD_ACROSS = 4
    private const val BOARD_GAP_SHARE = 0.026f

    /** The Lattice's grid, as Slide's board; its shares are the game page's (PLANNING.md §7.2). */
    private const val LATTICE = 740f
    private const val LATTICE_MARGIN = 0.08f
    private const val LATTICE_MARGIN_NARROW = 0.10f
    private const val LATTICE_NARROW_FROM = 8
    private const val SIGN_HEIGHT = 0.11f
    private const val SIGN_DEPTH = 0.06f
    private const val SIGN_WIDTH = 0.055f

    /** A result that is a sentence is written smaller than a score. */
    private const val SCORE = 96f
    private const val TOLD = 56f

    private const val STAR = 76f
    private const val STAR_POINTS = 5
    private const val STAR_INNER = 0.42f

    private val paper = dressScheme(AppPalette.PAPER, dark = false)

    fun draw(context: Context, spec: PictureSpec): Bitmap {
        val bitmap = createBitmap(WIDTH, HEIGHT)
        val canvas = Canvas(bitmap)
        canvas.drawColor(paper.surface.toArgb())
        val face = runCatching { ResourcesCompat.getFont(context, R.font.google_sans_variable) }.getOrNull()
            ?: Typeface.SANS_SERIF

        val name = text(face, weight = 700, size = 50f, color = paper.onSurface, tracking = 0.12f)
        val line = text(face, weight = 500, size = 34f, color = paper.onSurfaceVariant, tracking = 0.04f)
        val date = text(face, weight = 400, size = 38f, color = paper.onSurface)
        val score = text(
            face,
            weight = 700,
            size = if (spec.shape.told) TOLD else SCORE,
            color = paper.onSurface,
            tracking = -0.02f,
        ).apply {
            fontFeatureSettings = "tnum"
        }
        val extras = text(face, weight = 500, size = 34f, color = paper.onSurfaceVariant)
        val sign = text(face, weight = 700, size = 1f, color = paper.onSurface)

        // The app's name, the same in every language, in the capitals the player's locale gives it.
        val appName = context.getString(R.string.share_app_name)
            .uppercase(context.resources.configuration.locales[0])
        val header = height(name) + 28f + RULE_HEIGHT + 40f + height(line) +
            (if (spec.date != null) 12f + height(date) else 0f)
        val footer = height(score) + if (spec.extras != null) 8f + height(extras) else 0f
        val room = HEIGHT - 2 * MARGIN - header - footer - 2 * SPACE

        val shape = when (spec.shape) {
            is PictureShape.Steps -> Pieces.of(spec.shape.operations.size, PER_ROW, room).height
            is PictureShape.Attempts -> attemptsOf(spec.shape, room).height
            is PictureShape.Board -> minOf(BOARD, room)
            is PictureShape.Lattice -> minOf(LATTICE, room)
        }
        var y = (HEIGHT - (header + SPACE + shape + SPACE + footer)) / 2f

        y = centred(canvas, appName, name, y)
        y += 28f
        val accent = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AccentColors.Pavone.toArgb() }
        canvas.drawRoundRect(
            RectF((WIDTH - RULE_WIDTH) / 2f, y, (WIDTH + RULE_WIDTH) / 2f, y + RULE_HEIGHT),
            RULE_HEIGHT / 2,
            RULE_HEIGHT / 2,
            accent,
        )
        y += RULE_HEIGHT + 40f
        y = centred(canvas, spec.line, line, y)
        spec.date?.let { y = centred(canvas, it, date, y + 12f) }
        y += SPACE

        when (spec.shape) {
            is PictureShape.Steps -> steps(canvas, spec.shape, y, room, sign)
            is PictureShape.Attempts -> attempts(canvas, spec.shape, y, room, sign)
            is PictureShape.Board -> board(canvas, spec.shape, (WIDTH - shape) / 2f, y, shape)
            is PictureShape.Lattice -> lattice(canvas, spec.shape, (WIDTH - shape) / 2f, y, shape)
        }
        y += shape + SPACE
        val star = if (spec.starred) score.measureText(" ") + STAR else 0f
        if (spec.starred) {
            val right = (WIDTH + score.measureText(spec.score) + star) / 2f
            star(canvas, right - STAR / 2f, y + height(score) / 2f, STAR / 2f)
        }
        y = centred(canvas, spec.score, score, y, WIDTH / 2f - star / 2f)
        spec.extras?.let { centred(canvas, it, extras, y + 8f) }
        return bitmap
    }

    /** Rows of square pieces, [across] each: the side of one, as large as [room] and the margins allow, and the gap. */
    private data class Pieces(val rows: Int, val across: Int, val side: Float) {
        val gap: Float get() = side * GAP_SHARE
        val left: Float get() = (WIDTH - (across * side + (across - 1) * gap)) / 2f
        val height: Float get() = if (rows == 0) 0f else rows * side + (rows - 1) * gap

        fun x(column: Int): Float = left + column * (side + gap)

        companion object {
            fun of(rows: Int, across: Int, room: Float): Pieces = Pieces(
                rows,
                across,
                minOf(
                    MAX_TILE,
                    (WIDTH - 2 * MARGIN) / (across + (across - 1) * GAP_SHARE),
                    if (rows == 0) MAX_TILE else room / (rows + (rows - 1) * GAP_SHARE),
                ),
            )
        }
    }

    /** Target's steps, a row each: tile, key, tile, =, tile, the last result the amber one. */
    private fun steps(canvas: Canvas, shape: PictureShape.Steps, y: Float, room: Float, sign: Paint) {
        val pieces = Pieces.of(shape.operations.size, PER_ROW, room)
        val side = pieces.side
        sign.textSize = side * 0.5f
        shape.operations.forEachIndexed { index, operation ->
            val top = y + index * (side + pieces.gap)
            piece(canvas, pieces.x(0), top, side, PieceColors.Number, PieceColors.NumberEdge)
            key(canvas, pieces.x(1), top, side, symbolOf(operation), sign)
            piece(canvas, pieces.x(2), top, side, PieceColors.Number, PieceColors.NumberEdge)
            glyph(canvas, "=", pieces.x(3), top, side, sign, paper.onSurface)
            if (index == shape.operations.lastIndex) {
                piece(canvas, pieces.x(4), top, side, PieceColors.Chosen, PieceColors.ChosenEdge)
            } else {
                piece(canvas, pieces.x(4), top, side, PieceColors.Number, PieceColors.NumberEdge)
            }
        }
    }

    private fun attemptsOf(shape: PictureShape.Attempts, room: Float): Pieces =
        Pieces.of((shape.total + PER_ROW - 1) / PER_ROW, minOf(shape.total, PER_ROW), room)

    /** The Riddle's attempts: those missed with their arrow, the one that found the number amber, the rest frames. */
    private fun attempts(canvas: Canvas, shape: PictureShape.Attempts, y: Float, room: Float, sign: Paint) {
        val pieces = attemptsOf(shape, room)
        val side = pieces.side
        for (index in 0 until shape.total) {
            val x = pieces.x(index % PER_ROW)
            val top = y + (index / PER_ROW) * (side + pieces.gap)
            val played = shape.played.getOrNull(index)
            when {
                index >= shape.played.size -> frame(canvas, x, top, side)

                played == null -> piece(canvas, x, top, side, PieceColors.Chosen, PieceColors.ChosenEdge)

                else -> {
                    piece(canvas, x, top, side, PieceColors.Number, PieceColors.NumberEdge)
                    val arrow = if (played == Direction.HIGHER) "↑" else "↓"
                    sign.textSize = side * 0.34f
                    glyph(canvas, arrow, x + side * 0.5f, top, side * 0.5f, sign, PieceColors.OnNumber)
                }
            }
        }
    }

    /** Slide's board, [side] wide: the game's ground and cells, a blank tile in its tone where one stands. */
    private fun board(canvas: Canvas, shape: PictureShape.Board, x: Float, y: Float, side: Float) {
        val colors = paper.slideBoard()
        val gap = side * BOARD_GAP_SHARE
        val cell = (side - (BOARD_ACROSS + 1) * gap) / BOARD_ACROSS
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.color = colors.ground.toArgb()
        val round = cell * SLIDE_CORNER + gap
        canvas.drawRoundRect(RectF(x, y, x + side, y + side), round, round, paint)
        shape.tones.forEachIndexed { index, step ->
            val left = x + gap + (index % BOARD_ACROSS) * (cell + gap)
            val top = y + gap + (index / BOARD_ACROSS) * (cell + gap)
            if (step == null) {
                paint.color = colors.cell.toArgb()
                val corner = cell * SLIDE_CORNER
                canvas.drawRoundRect(RectF(left, top, left + cell, top + cell), corner, corner, paint)
            } else {
                val tone = SlideTones.of(step)
                piece(canvas, left, top, cell, tone.ground, tone.edge, SLIDE_CORNER)
            }
        }
    }

    /** The Lattice's grid, [side] wide: its cells blank, the ones given ink blue, its signs between them. */
    private fun lattice(canvas: Canvas, shape: PictureShape.Lattice, x: Float, y: Float, side: Float) {
        val colors = paper.lattice()
        val pitch = side / shape.side
        val margin = pitch * if (shape.side >= LATTICE_NARROW_FROM) LATTICE_MARGIN_NARROW else LATTICE_MARGIN
        val cell = pitch - margin * 2
        val corner = cell * CORNER_SHARE
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.color = colors.board.toArgb()
        canvas.drawRoundRect(RectF(x, y, x + side, y + side), corner + margin, corner + margin, paint)
        paint.color = colors.open.toArgb()
        for (index in 0 until shape.side * shape.side) {
            val left = x + index % shape.side * pitch + margin
            val top = y + index / shape.side * pitch + margin
            if (index in shape.given) {
                piece(canvas, left, top, cell, PieceColors.Number, PieceColors.NumberEdge)
            } else {
                canvas.drawRoundRect(RectF(left, top, left + cell, top + cell), corner, corner, paint)
            }
        }
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = pitch * SIGN_WIDTH
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            color = colors.ink.toArgb()
        }
        for (sign in shape.signs) {
            val column = sign.first % shape.side + if (sign.across) 1f else 0.5f
            val row = sign.first / shape.side + if (sign.across) 0.5f else 1f
            val tip = pitch * SIGN_DEPTH * if (sign.divides) -1f else 1f
            val half = pitch * SIGN_HEIGHT
            val path = Path()
            listOf(-tip to -half, tip to 0f, -tip to half).forEachIndexed { index, (along, aside) ->
                val px = x + column * pitch + if (sign.across) along else aside
                val py = y + row * pitch + if (sign.across) aside else along
                if (index == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            canvas.drawPath(path, stroke)
        }
    }

    /** A star of five points, drawn rather than written: no typeface here has one. */
    private fun star(canvas: Canvas, x: Float, y: Float, radius: Float) {
        val path = Path()
        repeat(STAR_POINTS * 2) { point ->
            val reach = if (point % 2 == 0) radius else radius * STAR_INNER
            val angle = PI * point / STAR_POINTS - PI / 2
            val across = x + reach * cos(angle).toFloat()
            val down = y + reach * sin(angle).toFloat()
            if (point == 0) path.moveTo(across, down) else path.lineTo(across, down)
        }
        path.close()
        canvas.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = paper.onSurface.toArgb() })
    }

    private fun symbolOf(operation: Operation): String = when (operation) {
        Operation.PLUS -> "+"
        Operation.MINUS -> "−"
        Operation.TIMES -> "×"
        Operation.DIVIDED -> "÷"
    }

    /** A tile: its face standing on its edge, a share of its side, as the game draws it (§7.2). */
    private fun piece(
        canvas: Canvas,
        x: Float,
        y: Float,
        side: Float,
        face: Color,
        edge: Color,
        cornerShare: Float = CORNER_SHARE,
    ) {
        val corner = side * cornerShare
        val lip = side * EDGE_SHARE
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.color = edge.toArgb()
        canvas.drawRoundRect(RectF(x, y + lip, x + side, y + side), corner, corner, paint)
        paint.color = face.toArgb()
        canvas.drawRoundRect(RectF(x, y, x + side, y + side - lip), corner, corner, paint)
    }

    /** An operation's key: the keys' neutral ground on its edge, its sign in the page's ink. */
    private fun key(canvas: Canvas, x: Float, y: Float, side: Float, symbol: String, sign: Paint) {
        piece(canvas, x, y, side, paper.surfaceContainerHighest, paper.outlineVariant)
        glyph(canvas, symbol, x, y, side, sign, paper.onSurface)
    }

    /** An attempt not played: an empty frame. */
    private fun frame(canvas: Canvas, x: Float, y: Float, side: Float) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 4f
            color = paper.outline.toArgb()
        }
        val corner = side * CORNER_SHARE
        canvas.drawRoundRect(RectF(x + 2f, y + 2f, x + side - 2f, y + side - 2f), corner, corner, paint)
    }

    /** A sign centred in a square of [side] at ([x], [y]). */
    private fun glyph(canvas: Canvas, text: String, x: Float, y: Float, side: Float, paint: Paint, color: Color) {
        val drawn = Paint(paint).apply {
            this.color = color.toArgb()
            textAlign = Paint.Align.CENTER
        }
        val metrics = drawn.fontMetrics
        canvas.drawText(text, x + side / 2f, y + side / 2f - (metrics.ascent + metrics.descent) / 2f, drawn)
    }

    private fun text(face: Typeface, weight: Int, size: Float, color: Color, tracking: Float = 0f) =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(face, weight, false)
            textSize = size
            this.color = color.toArgb()
            letterSpacing = tracking
            textAlign = Paint.Align.CENTER
        }

    private fun height(paint: Paint): Float = paint.fontMetrics.let { it.descent - it.ascent }

    /** A line centred on [x], the picture's middle, from [top]; answers where the next one starts. */
    private fun centred(canvas: Canvas, text: String, paint: Paint, top: Float, x: Float = WIDTH / 2f): Float {
        val metrics = paint.fontMetrics
        canvas.drawText(text, x, top - metrics.ascent, paint)
        return top + metrics.descent - metrics.ascent
    }

    /** The room between the header, the shape and the score. */
    private const val SPACE = 64f
}
