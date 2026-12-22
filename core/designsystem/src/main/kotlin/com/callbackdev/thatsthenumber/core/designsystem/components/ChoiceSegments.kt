package com.callbackdev.thatsthenumber.core.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberMotion
import com.callbackdev.thatsthenumber.core.designsystem.theme.balanced
import com.callbackdev.thatsthenumber.core.designsystem.theme.reducedMotion

/**
 * A choice among two to four (a daily's levels): a track with the chosen one's ink sliding under it
 * on the family's spring; in place under reduced motion. Each option is a tab for TalkBack, at least
 * 48dp high, its words wrapping between them at twice the text size and never inside one: a word too
 * long for its segment ("Intermediate" on a 320dp phone) is drawn smaller until it fits whole. The
 * chosen one is told by the ink, never by a mark's colour, and by the tab's selected state.
 */
@Composable
fun <T> ChoiceSegments(
    options: List<T>,
    selected: T,
    label: @Composable (T) -> String,
    onSelect: (T) -> Unit,
    tag: (T) -> String,
    modifier: Modifier = Modifier,
) {
    val reduced = reducedMotion()
    val colors = MaterialTheme.colorScheme
    val density = LocalDensity.current
    var width by remember { mutableIntStateOf(0) }
    val segment = with(density) { (width / options.size.coerceAtLeast(1)).toDp() }
    val index = options.indexOf(selected).coerceAtLeast(0)
    // The ink stands under the choice from the first measure: a page opened replays nothing, and
    // only a choice made while it is on screen slides.
    val offset = remember { Animatable(0.dp, Dp.VectorConverter) }
    var placed by remember { mutableStateOf(false) }
    LaunchedEffect(segment, index) {
        if (segment <= 0.dp) return@LaunchedEffect
        val target = segment * index
        if (!placed || reduced) {
            offset.snapTo(target)
            placed = true
        } else {
            offset.animateTo(target, ThatsTheNumberMotion.spatial())
        }
    }
    Box(
        modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(CircleShape)
            .background(colors.surfaceContainerHighest)
            .onSizeChanged { width = it.width },
    ) {
        if (width > 0) {
            Box(
                Modifier
                    .offset { IntOffset(offset.value.roundToPx(), 0) }
                    .width(segment)
                    .fillMaxHeight()
                    .padding(4.dp)
                    .clip(CircleShape)
                    .background(colors.inverseSurface),
            )
        }
        // A name on one line stands in the middle of a track that another's two lines made higher.
        Row(
            Modifier
                .fillMaxWidth()
                .align(Alignment.Center)
                .selectableGroup(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            options.forEach { option ->
                Segment(
                    text = label(option),
                    chosen = option == selected,
                    onSelect = { onSelect(option) },
                    modifier = Modifier.weight(1f).testTag(tag(option)),
                )
            }
        }
    }
}

/**
 * A choice among more than a row holds (Slide's four modes, PLANNING.md §7.17; Open 80): one block of
 * rows of [columns], every name whole and of one size, the chosen one's ink sliding under it as
 * [ChoiceSegments]' does, across the rows too; in place under reduced motion. Each option is a tab
 * for TalkBack, at least 48dp high.
 */
@Composable
fun <T> SegmentsBlock(
    options: List<T>,
    selected: T,
    label: @Composable (T) -> String,
    onSelect: (T) -> Unit,
    tag: (T) -> String,
    modifier: Modifier = Modifier,
    columns: Int = 2,
) {
    val reduced = reducedMotion()
    val colors = MaterialTheme.colorScheme
    val rows = options.chunked(columns)
    val index = options.indexOf(selected).coerceAtLeast(0)
    // Where the ink stands, in cells: a page opened replays nothing, only a choice made slides.
    val slide: AnimationSpec<Float> = if (reduced) snap() else ThatsTheNumberMotion.spatial()
    val x by animateFloatAsState((index % columns).toFloat(), slide, label = "column")
    val y by animateFloatAsState((index / columns).toFloat(), slide, label = "row")
    // A row is as high as its words need: the highest one's height is every row's.
    var tallest by remember { mutableIntStateOf(0) }
    val rowHeight = with(LocalDensity.current) { tallest.toDp() }
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(BLOCK_CORNER))
            .background(colors.surfaceContainerHighest)
            .drawBehind {
                // The track shows around the block, never between two cells.
                val inset = BLOCK_INSET.toPx()
                val cell = Size(
                    (this.size.width - inset * 2) / columns,
                    (this.size.height - inset * 2) / rows.size,
                )
                drawRoundRect(
                    color = colors.inverseSurface,
                    topLeft = Offset(inset + cell.width * x, inset + cell.height * y),
                    size = cell,
                    cornerRadius = CornerRadius((BLOCK_CORNER - BLOCK_INSET).toPx()),
                )
            }
            .selectableGroup(),
    ) {
        rows.forEachIndexed { row, inRow ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = rowHeight)
                    .onSizeChanged { tallest = maxOf(tallest, it.height) },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                inRow.forEachIndexed { column, option ->
                    Segment(
                        text = label(option),
                        chosen = option == selected,
                        onSelect = { onSelect(option) },
                        modifier = Modifier.weight(1f).testTag(tag(option)),
                        shift = DpOffset(towardsMiddle(column, columns), towardsMiddle(row, rows.size)),
                    )
                }
                repeat(columns - inRow.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/** How far a cell's ink stands from the cell's own middle, the track being around the block alone. */
private fun towardsMiddle(cell: Int, cells: Int): Dp = BLOCK_INSET * (1f - (2 * cell + 1f) / cells)

/**
 * One option's words, a tab: in the ink's ground colour while it is [chosen], drawn whole, and moved
 * by [shift] to the middle of its ink.
 */
@Composable
private fun Segment(
    text: String,
    chosen: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
    shift: DpOffset = DpOffset.Zero,
) {
    val colors = MaterialTheme.colorScheme
    val ink by animateColorAsState(
        if (chosen) colors.inverseOnSurface else colors.onSurface,
        ThatsTheNumberMotion.effects(reducedMotion()),
        label = "ink",
    )
    Box(
        modifier
            .heightIn(min = 48.dp)
            .clip(CircleShape)
            .selectable(selected = chosen, onClick = onSelect, role = Role.Tab)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        val style = MaterialTheme.typography.titleSmall.balanced()
        // No more lines than words: a word broken in two would need one more, so the
        // size steps down until every word stands whole on a line of its own at most.
        Text(
            text = text,
            style = style,
            color = ink,
            textAlign = TextAlign.Center,
            // Sized by its width alone: the track gives it a line's height, and at twice the text size a
            // pixel lost in rounding had every size refused and the words drawn at the smallest.
            modifier = Modifier.offset(shift.x, shift.y).wrapContentHeight(unbounded = true),
            maxLines = text.split(' ').count { it.isNotEmpty() }.coerceAtLeast(1),
            autoSize = TextAutoSize.StepBased(minFontSize = SMALLEST, maxFontSize = style.fontSize),
        )
    }
}

/**
 * One of a few choices, each with a line that says what it is (free play's levels): a radio, the
 * choice's name and its line; the whole row the target, at least 56dp high. Selected at a touch,
 * as a radio button is. [fontFamily] draws the title in a face of its own (Settings' typefaces, each
 * shown in itself).
 */
@Composable
fun ChoiceRow(
    title: String,
    line: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    fontFamily: FontFamily? = null,
) {
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(16.dp))
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(
            selected = selected,
            onClick = null,
            colors = RadioButtonDefaults.colors(
                selectedColor = MaterialTheme.colorScheme.onSurface,
            ),
        )
        Spacer(Modifier.size(16.dp))
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall.let {
                    if (fontFamily !=
                        null
                    ) {
                        it.copy(fontFamily = fontFamily)
                    } else {
                        it
                    }
                },
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = line,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * A segment's words are drawn no smaller than this to fit whole: at twice the text size, the only place
 * that asks for so little, it is 10dp.
 */
private val SMALLEST = 5.sp

/** A block's corner, a single row's own at 48dp, and what its track shows around the ink. */
private val BLOCK_CORNER = 24.dp
private val BLOCK_INSET = 4.dp
