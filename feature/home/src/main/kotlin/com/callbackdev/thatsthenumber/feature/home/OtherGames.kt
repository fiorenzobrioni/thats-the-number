package com.callbackdev.thatsthenumber.feature.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.callbackdev.thatsthenumber.core.designsystem.theme.PieceColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.SlideTones
import com.callbackdev.thatsthenumber.core.designsystem.theme.latticeColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.numberRim
import com.callbackdev.thatsthenumber.core.designsystem.theme.slideBoardColors
import com.callbackdev.thatsthenumber.core.designsystem.R as DSR

/**
 * The other games (PLANNING.md §7.11; Open 105), one card right under today's: Slide and the Lattice,
 * a row each as a daily's, with a small picture of its board so that it is known at a glance. How a
 * row stands is one count; its parts are on the game's own page. Before the first daily Slide's row
 * has no count.
 */
@Composable
internal fun OtherGames(slide: SlideRowUi?, lattice: LatticeRowUi, onSlide: () -> Unit, onLattice: () -> Unit) {
    Group(Modifier.testTag(HomeTags.OTHERS), horizontal = 12.dp) {
        Eyebrow(stringResource(R.string.home_others))
        Spacer(Modifier.height(12.dp))
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            OtherRow(
                name = stringResource(DSR.string.slide_name),
                line = stringResource(R.string.home_slide_line),
                standing = slide?.let { slideStanding(it) },
                standingSaid = slide?.let { slideStandingSaid(it) },
                played = slide != null && slide.over > 0,
                onClick = onSlide,
                tag = HomeTags.SLIDE,
            ) { SlidePicture() }
            OtherRow(
                name = stringResource(DSR.string.lattice_name),
                line = stringResource(R.string.home_lattice_line),
                standing = latticeStanding(lattice),
                standingSaid = latticeStandingSaid(lattice),
                played = lattice.underWay || lattice.solved > 0,
                onClick = onLattice,
                tag = HomeTags.LATTICE,
            ) { LatticePicture() }
        }
    }
}

@Composable
private fun OtherRow(
    name: String,
    line: String,
    standing: String?,
    standingSaid: String?,
    played: Boolean,
    onClick: () -> Unit,
    tag: String,
    picture: @Composable () -> Unit,
) {
    GameRow(
        name = name,
        line = line,
        standing = standing,
        played = played,
        said = if (standingSaid != null) {
            stringResource(R.string.home_row_said, name, line, standingSaid)
        } else {
            stringResource(R.string.home_row_said_alone, name, line)
        },
        onClick = onClick,
        modifier = Modifier.testTag(tag),
        picture = picture,
    )
}

/** Slide's board of four with three tiles on it, in its own tones; the row says it, so TalkBack passes it. */
@Composable
private fun SlidePicture() {
    val board = slideBoardColors()
    val rim = numberRim()
    Canvas(Modifier.size(PICTURE)) {
        val gap = GAP.toPx()
        val side = (size.width - gap * 3) / 2
        ground(board.ground)
        SLIDE_STEPS.forEachIndexed { cell, step ->
            val tone = step?.let(SlideTones::of)
            piece(
                color = tone?.ground ?: board.cell,
                at = Offset(gap + (side + gap) * (cell % 2), gap + (side + gap) * (cell / 2)),
                side = side,
                rim = rim.takeIf { tone?.rimmed == true },
            )
        }
    }
}

/**
 * Four of the Lattice's cells, one given, with their signs, as 1, 2 over 3, 4 stand: 1 divides 2 and 3,
 * 2 divides 4, and between 3 and 4 there is none.
 */
@Composable
private fun LatticePicture() {
    val colors = latticeColors()
    val rim = numberRim()
    Canvas(Modifier.size(PICTURE)) {
        val inset = GAP.toPx()
        val gap = inset * 2
        val side = (size.width - inset * 2 - gap) / 2
        val far = inset + side + gap
        val near = inset + side / 2
        ground(colors.board)
        piece(PieceColors.Number, Offset(inset, inset), side, rim)
        for (at in listOf(Offset(far, inset), Offset(inset, far), Offset(far, far))) piece(colors.open, at, side)
        sign(colors.ink, Offset(center.x, near), turned = 0f)
        sign(colors.ink, Offset(near, center.y), turned = 90f)
        sign(colors.ink, Offset(far + side / 2, center.y), turned = 90f)
    }
}

private fun DrawScope.ground(color: Color) = drawRoundRect(color, cornerRadius = CornerRadius(BOARD_CORNER.toPx()))

private fun DrawScope.piece(color: Color, at: Offset, side: Float, rim: Color? = null) {
    val corner = PIECE_CORNER.toPx()
    drawRoundRect(color, at, Size(side, side), CornerRadius(corner))
    if (rim != null) {
        val width = PICTURE_RIM.toPx()
        drawRoundRect(
            color = rim,
            topLeft = at + Offset(width / 2, width / 2),
            size = Size(side - width, side - width),
            cornerRadius = CornerRadius(corner - width / 2),
            style = Stroke(width),
        )
    }
}

/** A sign with its middle [at], its tip to the left, or [turned] so that it looks up. */
private fun DrawScope.sign(color: Color, at: Offset, turned: Float) = rotate(turned, at) {
    val half = SIGN_HALF.toPx()
    val tip = SIGN_TIP.toPx()
    val path = Path().apply {
        moveTo(at.x + tip, at.y - half)
        lineTo(at.x - tip, at.y)
        lineTo(at.x + tip, at.y + half)
    }
    drawPath(path, color, style = Stroke(SIGN_WIDTH.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private val PICTURE = 44.dp
private val GAP = 3.5.dp
private val BOARD_CORNER = 9.dp
private val PIECE_CORNER = 4.dp

/** A deep piece's rim on a dark page: a game's, at this size. */
private val PICTURE_RIM = 1.dp

/** A sign of the picture: from its middle to its ends, to its tip, and its stroke. */
private val SIGN_HALF = 3.3.dp
private val SIGN_TIP = 1.5.dp
private val SIGN_WIDTH = 2.dp

/** The picture's four cells, each the step of its tile's tone; null, a cell with no tile. */
private val SLIDE_STEPS: List<Int?> = listOf(0, 2, null, 5)
