package com.callbackdev.thatsthenumber.widget

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.createBitmap
import com.callbackdev.thatsthenumber.core.designsystem.theme.TILE_CORNER_PERCENT
import com.callbackdev.thatsthenumber.core.domain.daily.DayResult
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * A game's standing of today in the calendar's marks (PLANNING.md §7.12, §8): found, a square in the
 * pieces' ink blue (on a dark ground its light tone, [CardPalette.found]); missed, a square sunk into
 * the ground; under way, the amber circle; to play, an empty outline. The shapes say it with the
 * colours, never the colours alone, and the row's words say it again.
 *
 * A bitmap, painted at the size shown: a rounded square in the tiles' proportion, a circle and an
 * outline are drawings boxes cannot build, and the card's ground may be see-through.
 */
internal object MarkPainter {
    fun paint(result: DayResult, markDp: Float, density: Float, palette: CardPalette): Bitmap {
        val side = (markDp * density).roundToInt().coerceIn(1, MAX_SIDE_PX)
        val bitmap = createBitmap(side, side)
        val canvas = Canvas(bitmap)
        val box = RectF(0f, 0f, side.toFloat(), side.toFloat())
        val radius = side * TILE_CORNER_PERCENT / 100f
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        when (result) {
            DayResult.WON -> canvas.drawRoundRect(box, radius, radius, fill.ink(palette.found))

            DayResult.LOST -> {
                val inset = side * (1 - SUNK) / 2
                val sunk = RectF(box).apply { inset(inset, inset) }
                canvas.drawRoundRect(sunk, radius * SUNK, radius * SUNK, fill.ink(palette.sunk))
            }

            DayResult.UNDER_WAY -> canvas.drawOval(box, fill.ink(UnderWayMark))

            DayResult.NOT_PLAYED -> {
                val line = max(FRAME_MIN_DP * density, side * FRAME_SHARE)
                val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = line
                }
                val edge = RectF(box).apply { inset(line / 2, line / 2) }
                canvas.drawRoundRect(edge, radius, radius, stroke.ink(palette.frame))
            }
        }
        return bitmap
    }

    private fun Paint.ink(color: Color): Paint = apply { this.color = color.toArgb() }

    /**
     * A missed game's square sinks: smaller than a found one as well as fainter, so on a card's
     * ground, which the calendar's page is not, the shape says it too.
     */
    private const val SUNK = 0.86f

    /** An outline is never thinner than this, and grows with its mark. */
    private const val FRAME_MIN_DP = 1.25f
    private const val FRAME_SHARE = 0.08f

    /** The launcher keeps every card's bitmaps in one parcel: nothing here needs to be larger. */
    private const val MAX_SIDE_PX = 400
}
