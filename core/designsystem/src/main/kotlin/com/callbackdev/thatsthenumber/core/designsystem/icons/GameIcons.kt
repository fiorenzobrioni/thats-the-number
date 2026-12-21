package com.callbackdev.thatsthenumber.core.designsystem.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * The few icons the game draws, on Material's 24 grid, in rounded strokes like the family's: drawn
 * here rather than pulled from an icon library for a handful of shapes. Tinted by their caller.
 */
object GameIcons {
    private fun icon(name: String, block: PathBuilder.() -> Unit): ImageVector =
        ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                pathBuilder = block,
            )
        }.build()

    /** Enter: the return arrow. */
    val Enter: ImageVector by lazy {
        icon("Enter") {
            moveTo(19f, 5f)
            verticalLineTo(12f)
            arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 17f, y1 = 14f)
            horizontalLineTo(6f)
            moveTo(10f, 10f)
            lineTo(6f, 14f)
            lineTo(10f, 18f)
        }
    }

    /** Delete: the backspace tag with its cross. */
    val Delete: ImageVector by lazy {
        icon("Delete") {
            moveTo(9f, 5f)
            horizontalLineTo(19f)
            arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 21f, y1 = 7f)
            verticalLineTo(17f)
            arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 19f, y1 = 19f)
            horizontalLineTo(9f)
            lineTo(3f, 12f)
            close()
            moveTo(11.5f, 9.5f)
            lineTo(16.5f, 14.5f)
            moveTo(16.5f, 9.5f)
            lineTo(11.5f, 14.5f)
        }
    }

    /** Back: the arrow of a page that returns. */
    val Back: ImageVector by lazy {
        icon("Back") {
            moveTo(19f, 12f)
            horizontalLineTo(5f)
            moveTo(11f, 6f)
            lineTo(5f, 12f)
            lineTo(11f, 18f)
        }
    }

    /** A push to the left (PLANNING.md §7.25): on a key, and on where a tile will enter. */
    val ArrowLeft: ImageVector by lazy {
        icon("ArrowLeft") {
            moveTo(20f, 12f)
            lineTo(4f, 12f)
            moveTo(11f, 5f)
            lineTo(4f, 12f)
            lineTo(11f, 19f)
        }
    }

    /** A push up. */
    val ArrowUp: ImageVector by lazy {
        icon("ArrowUp") {
            moveTo(12f, 20f)
            lineTo(12f, 4f)
            moveTo(5f, 11f)
            lineTo(12f, 4f)
            lineTo(19f, 11f)
        }
    }

    /** A push to the right. */
    val ArrowRight: ImageVector by lazy {
        icon("ArrowRight") {
            moveTo(4f, 12f)
            lineTo(20f, 12f)
            moveTo(13f, 5f)
            lineTo(20f, 12f)
            lineTo(13f, 19f)
        }
    }

    /** A push down. */
    val ArrowDown: ImageVector by lazy {
        icon("ArrowDown") {
            moveTo(12f, 4f)
            lineTo(12f, 20f)
            moveTo(5f, 13f)
            lineTo(12f, 20f)
            lineTo(19f, 13f)
        }
    }

    /** A milestone reached: the check on its badge. */
    val Check: ImageVector by lazy {
        icon("Check") {
            moveTo(5f, 12.5f)
            lineTo(10f, 17.5f)
            lineTo(19f, 7f)
        }
    }

    /** A row that opens a page: the chevron at its end. */
    val Open: ImageVector by lazy {
        icon("Open") {
            moveTo(9f, 6f)
            lineTo(15f, 12f)
            lineTo(9f, 18f)
        }
    }

    /** Settings, the start page's door: three sliders, each with its knob at another place. */
    val Settings: ImageVector by lazy {
        icon("Settings") {
            moveTo(4f, 6f)
            horizontalLineTo(11f)
            moveTo(15f, 6f)
            horizontalLineTo(20f)
            moveTo(15f, 4f)
            verticalLineTo(8f)
            moveTo(4f, 12f)
            horizontalLineTo(7f)
            moveTo(11f, 12f)
            horizontalLineTo(20f)
            moveTo(7f, 10f)
            verticalLineTo(14f)
            moveTo(4f, 18f)
            horizontalLineTo(13f)
            moveTo(17f, 18f)
            horizontalLineTo(20f)
            moveTo(17f, 16f)
            verticalLineTo(20f)
        }
    }

    /** A page outside the app (the system's, the browser's): an arrow leaving its box. */
    val External: ImageVector by lazy {
        icon("External") {
            moveTo(14f, 4f)
            horizontalLineTo(20f)
            verticalLineTo(10f)
            moveTo(20f, 4f)
            lineTo(11f, 13f)
            moveTo(18f, 14f)
            verticalLineTo(18f)
            arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 16f, y1 = 20f)
            horizontalLineTo(6f)
            arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 4f, y1 = 18f)
            verticalLineTo(8f)
            arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 6f, y1 = 6f)
            horizontalLineTo(10f)
        }
    }
}
