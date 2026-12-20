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
}
