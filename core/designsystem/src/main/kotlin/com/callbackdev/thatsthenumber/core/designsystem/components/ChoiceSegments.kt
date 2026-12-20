package com.callbackdev.thatsthenumber.core.designsystem.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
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
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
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
        Row(
            Modifier
                .fillMaxWidth()
                .selectableGroup(),
        ) {
            options.forEach { option ->
                val chosen = option == selected
                val ink by animateColorAsState(
                    if (chosen) colors.inverseOnSurface else colors.onSurface,
                    ThatsTheNumberMotion.effects(reduced),
                    label = "ink",
                )
                Box(
                    Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(CircleShape)
                        .selectable(selected = chosen, onClick = { onSelect(option) }, role = Role.Tab)
                        .testTag(tag(option))
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    val text = label(option)
                    val style = MaterialTheme.typography.titleSmall.balanced()
                    // No more lines than words: a word broken in two would need one more, so the
                    // size steps down until every word stands whole on a line of its own at most.
                    Text(
                        text = text,
                        style = style,
                        color = ink,
                        textAlign = TextAlign.Center,
                        maxLines = text.split(' ').count { it.isNotEmpty() }.coerceAtLeast(1),
                        autoSize = TextAutoSize.StepBased(minFontSize = SMALLEST, maxFontSize = style.fontSize),
                    )
                }
            }
        }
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

/** A segment's words are drawn no smaller than this to fit whole. */
private val SMALLEST = 6.sp
