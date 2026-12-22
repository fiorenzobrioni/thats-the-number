package com.callbackdev.thatsthenumber.feature.notebook

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.snap
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.callbackdev.thatsthenumber.core.designsystem.components.DENSE_TARGETS_TAG
import com.callbackdev.thatsthenumber.core.designsystem.components.StandingCell
import com.callbackdev.thatsthenumber.core.designsystem.theme.PieceColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.TILE_CORNER_PERCENT
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberMotion
import com.callbackdev.thatsthenumber.core.designsystem.words.numberFormat
import com.callbackdev.thatsthenumber.core.designsystem.words.standingName
import com.callbackdev.thatsthenumber.core.designsystem.words.standingSaid
import com.callbackdev.thatsthenumber.core.model.NumberStanding

/**
 * The hundred's numbers in rows of ten (PLANNING.md §7.16), each a cell in its standing as the
 * Riddle's board draws them: dense targets under 48dp, about 33dp a slot on a 360dp phone, as the
 * board and the calendar (Open 40). A hundred turned slides in from the side it was turned to, as
 * the calendar's month; a fade under reduced motion. The same hundred with a lens or a number opened
 * is drawn in place.
 */
@Composable
internal fun Hundred(page: HundredUi, reduced: Boolean, onNumber: (Int) -> Unit) {
    AnimatedContent(
        targetState = page,
        contentKey = { it.hundred },
        transitionSpec = {
            if (reduced) {
                fadeIn(ThatsTheNumberMotion.fade()) togetherWith fadeOut(ThatsTheNumberMotion.fade())
            } else {
                val sign = if (targetState.hundred > initialState.hundred) 1 else -1
                (
                    fadeIn(ThatsTheNumberMotion.spatial()) +
                        slideInHorizontally(ThatsTheNumberMotion.spatial()) { sign * it / HUNDRED_SLIDE }
                    ) togetherWith (
                    fadeOut(ThatsTheNumberMotion.spatial()) +
                        slideOutHorizontally(ThatsTheNumberMotion.spatial()) { -sign * it / HUNDRED_SLIDE }
                    )
            } using SizeTransform(clip = false) { _, _ -> if (reduced) snap() else ThatsTheNumberMotion.spatial() }
        },
        label = "hundred",
    ) { shown ->
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val slot = maxWidth / ROW
            Column(
                Modifier
                    .fillMaxWidth()
                    .testTag(DENSE_TARGETS_TAG),
            ) {
                shown.cells.chunked(ROW).forEach { row ->
                    Row {
                        row.forEach { Slot(it, slot, onNumber) }
                    }
                }
            }
        }
    }
}

/**
 * A number of the hundred in its slot: the cell, and around it the ring that says it is opened (the
 * amber, which says "chosen" across the app; Open 57) or that the lens holds for it (the page's ink,
 * never a standing's colour). The ring stands on the page's ground, so it is seen against any cell.
 * Heard as "144, found"; a number not met is heard and takes no touch.
 */
@Composable
private fun Slot(cell: NotebookCellUi, slot: Dp, onNumber: (Int) -> Unit) {
    val shape = RoundedCornerShape(TILE_CORNER_PERCENT)
    val ring = when {
        cell.opened -> PieceColors.Chosen
        cell.lensed -> MaterialTheme.colorScheme.onSurface
        else -> null
    }
    val said = stringResource(standingSaid(cell.standing), numberFormat().format(cell.number))
    val touch = if (cell.met) {
        Modifier
            .clip(shape)
            .clickable { onNumber(cell.number) }
            .clearAndSetSemantics {
                contentDescription = said
                role = Role.Button
                // Said of the number opened alone: of every other the phone would say "not selected" first.
                if (cell.opened) selected = true
                onClick {
                    onNumber(cell.number)
                    true
                }
            }
    } else {
        Modifier.clearAndSetSemantics { contentDescription = said }
    }
    Box(
        Modifier
            .size(slot)
            .testTag(NotebookTags.cell(cell.number))
            .then(if (ring != null) Modifier.border(RING, ring, shape) else Modifier)
            .then(touch)
            .padding(RING),
        contentAlignment = Alignment.Center,
    ) {
        StandingCell(cell.number, cell.standing, slot - RING * 2)
    }
}

/** What a cell's look means, each beside its 12dp sample (PLANNING.md §7.16). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun NotebookKey() {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(NotebookTags.KEY)
            .padding(horizontal = 8.dp),
    ) {
        listOf(NumberStanding.FOUND, NumberStanding.FOUND_WITH_HELP, NumberStanding.MISSED, null).forEach {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StandingCell(number = 0, standing = it, size = KEY_SAMPLE, numeral = false)
                Spacer(Modifier.width(6.dp))
                Text(
                    text = stringResource(standingName(it)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private const val ROW = 10

/** A hundred turned slides by this share of its width, as the calendar's month. */
private const val HUNDRED_SLIDE = 6

/** The ring around a cell opened or under a lens (PLANNING.md §7.16): 2dp, in the slot's margin. */
private val RING = 2.dp

private val KEY_SAMPLE = 12.dp
