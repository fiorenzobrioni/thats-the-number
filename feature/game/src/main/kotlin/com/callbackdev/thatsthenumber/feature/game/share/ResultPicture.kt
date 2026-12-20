package com.callbackdev.thatsthenumber.feature.game.share

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.createBitmap
import com.callbackdev.thatsthenumber.core.designsystem.theme.AccentColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.PieceColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.dressScheme
import com.callbackdev.thatsthenumber.core.model.AppPalette
import com.callbackdev.thatsthenumber.core.model.Direction
import com.callbackdev.thatsthenumber.core.model.Operation
import com.callbackdev.thatsthenumber.core.designsystem.R as DesignR

/**
 * What the shared picture says (PLANNING.md §4.16, §7.19): the words already in the player's
 * language, and the game's shape, never a numeral of its puzzle.
 *
 * @property name the app's name, in the capitals the caller drew for its locale.
 * @property line the game's line: "Target · #28 · Intermediate", "Riddle · Free play · Base".
 * @property date a daily's date in the locale's long pattern; null for a free game, which has no day.
 * @property steps Target's operations in the line's order; empty for a Target not won, null for a riddle.
 * @property attempts the riddle's attempts, each the direction it was told, null for the one that
 *   found the number; null for Target.
 * @property attemptsTotal the riddle's level's attempts: those not played are drawn as empty frames.
 * @property score "3 steps", "3/5", "X".
 * @property extras "with one help", or null.
 */
data class PictureSpec(
    val name: String,
    val line: String,
    val date: String?,
    val steps: List<Operation>?,
    val attempts: List<Direction?>?,
    val attemptsTotal: Int,
    val score: String,
    val extras: String?,
) {
    /** Every word the picture writes, for the tests to read: never a numeral of the puzzle. */
    val texts: List<String> get() = listOfNotNull(name, line, date, score, extras)
}

/**
 * The shared picture (PLANNING.md §7.19), 1080 × 1350, the portrait every chat shows whole: drawn on
 * the Paper dress's light ground whatever the player wears, so it looks the same wherever it lands
 * (the twin's). The name in its tracked capitals over a short rule in the pavone (§7.13: the app's
 * own moment); the game's line; the date. Target's steps as blank tiles joined by their operations'
 * keys, the last result the amber tile; the riddle's attempts as cells with their arrows, the number
 * found amber, the attempts left empty frames. Then the score, large. A tile is as large as the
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

    private val paper = dressScheme(AppPalette.PAPER, dark = false)

    fun draw(context: Context, spec: PictureSpec): Bitmap {
        val bitmap = createBitmap(WIDTH, HEIGHT)
        val canvas = Canvas(bitmap)
        canvas.drawColor(paper.surface.toArgb())
        val face = runCatching { ResourcesCompat.getFont(context, DesignR.font.google_sans_variable) }.getOrNull()
            ?: Typeface.SANS_SERIF

        val name = text(face, weight = 700, size = 50f, color = paper.onSurface, tracking = 0.12f)
        val line = text(face, weight = 500, size = 34f, color = paper.onSurfaceVariant, tracking = 0.04f)
        val date = text(face, weight = 400, size = 38f, color = paper.onSurface)
        val score = text(face, weight = 700, size = 96f, color = paper.onSurface, tracking = -0.02f).apply {
            fontFeatureSettings = "tnum"
        }
        val extras = text(face, weight = 500, size = 34f, color = paper.onSurfaceVariant)
        val sign = text(face, weight = 700, size = 1f, color = paper.onSurface)

        val header = height(name) + 28f + RULE_HEIGHT + 40f + height(line) +
            (if (spec.date != null) 12f + height(date) else 0f)
        val footer = height(score) + if (spec.extras != null) 8f + height(extras) else 0f
        val room = HEIGHT - 2 * MARGIN - header - footer - 2 * SPACE

        // The shape: rows of five pieces at the most (a Target's step is five: tile, key, tile, =, tile).
        val rows: Int
        val across: Int
        when {
            spec.steps != null -> {
                rows = spec.steps.size
                across = PER_ROW
            }

            else -> {
                rows = (spec.attemptsTotal + PER_ROW - 1) / PER_ROW
                across = minOf(spec.attemptsTotal, PER_ROW)
            }
        }
        val tile = if (rows == 0) {
            0f
        } else {
            minOf(
                MAX_TILE,
                (WIDTH - 2 * MARGIN) / (across + (across - 1) * GAP_SHARE),
                room / (rows + (rows - 1) * GAP_SHARE),
            )
        }
        val gap = tile * GAP_SHARE
        val shape = if (rows == 0) 0f else rows * tile + (rows - 1) * gap
        var y = (HEIGHT - (header + SPACE + shape + SPACE + footer)) / 2f

        y = centred(canvas, spec.name, name, y)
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

        val left = (WIDTH - (across * tile + (across - 1) * gap)) / 2f
        sign.textSize = tile * 0.5f
        spec.steps?.forEachIndexed { index, operation ->
            val top = y + index * (tile + gap)
            val last = index == spec.steps.lastIndex
            piece(canvas, left, top, tile, PieceColors.Number, PieceColors.NumberEdge)
            key(canvas, left + (tile + gap), top, tile, symbolOf(operation), sign)
            piece(canvas, left + 2 * (tile + gap), top, tile, PieceColors.Number, PieceColors.NumberEdge)
            glyph(canvas, "=", left + 3 * (tile + gap), top, tile, sign, paper.onSurface)
            val (face2, edge2) = if (last) {
                PieceColors.Chosen to PieceColors.ChosenEdge
            } else {
                PieceColors.Number to
                    PieceColors.NumberEdge
            }
            piece(canvas, left + 4 * (tile + gap), top, tile, face2, edge2)
        }
        spec.attempts?.let { attempts ->
            for (index in 0 until spec.attemptsTotal) {
                val x = left + (index % PER_ROW) * (tile + gap)
                val top = y + (index / PER_ROW) * (tile + gap)
                val played = attempts.getOrNull(index)
                when {
                    index >= attempts.size -> frame(canvas, x, top, tile)

                    played == null -> piece(canvas, x, top, tile, PieceColors.Chosen, PieceColors.ChosenEdge)

                    else -> {
                        piece(canvas, x, top, tile, PieceColors.Number, PieceColors.NumberEdge)
                        val arrow = if (played == Direction.HIGHER) "↑" else "↓"
                        glyph(
                            canvas,
                            arrow,
                            x + tile * 0.5f,
                            top,
                            tile * 0.5f,
                            sign,
                            PieceColors.OnNumber,
                            size =
                            tile * 0.34f,
                        )
                    }
                }
            }
        }
        y += shape + SPACE
        y = centred(canvas, spec.score, score, y)
        spec.extras?.let { centred(canvas, it, extras, y + 8f) }
        return bitmap
    }

    private fun symbolOf(operation: Operation): String = when (operation) {
        Operation.PLUS -> "+"
        Operation.MINUS -> "−"
        Operation.TIMES -> "×"
        Operation.DIVIDED -> "÷"
    }

    /** A tile: its face standing on its edge, a share of its side, as the game draws it (§7.2). */
    private fun piece(canvas: Canvas, x: Float, y: Float, side: Float, face: Color, edge: Color) {
        val corner = side * CORNER_SHARE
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
    private fun glyph(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        side: Float,
        paint: Paint,
        color: Color,
        size: Float = paint.textSize,
    ) {
        val drawn = Paint(paint).apply {
            this.color = color.toArgb()
            textSize = size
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

    /** A line centred across the picture, from [top]; answers where the next one starts. */
    private fun centred(canvas: Canvas, text: String, paint: Paint, top: Float): Float {
        val metrics = paint.fontMetrics
        canvas.drawText(text, WIDTH / 2f, top - metrics.ascent, paint)
        return top + metrics.descent - metrics.ascent
    }

    /** The room between the header, the shape and the score. */
    private const val SPACE = 64f
}
