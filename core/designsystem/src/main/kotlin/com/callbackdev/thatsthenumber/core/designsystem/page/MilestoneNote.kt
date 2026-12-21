package com.callbackdev.thatsthenumber.core.designsystem.page

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.callbackdev.thatsthenumber.core.designsystem.R
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberMotion
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.designsystem.theme.accent
import com.callbackdev.thatsthenumber.core.designsystem.theme.balanced
import com.callbackdev.thatsthenumber.core.designsystem.theme.reducedMotion
import com.callbackdev.thatsthenumber.core.designsystem.words.milestoneLine
import com.callbackdev.thatsthenumber.core.designsystem.words.milestoneName
import com.callbackdev.thatsthenumber.core.model.Milestone

/**
 * A milestone this game reached (PLANNING.md §4.8, §7.5): its eyebrow in the pavone (§7.13: the
 * app's own moment), its name and line; it arrives after the end's line, a light crossing it once,
 * and the page's voice tells TalkBack ([milestoneSaid]). Said on the page where the game reached it,
 * never again.
 */
@Composable
fun MilestoneNote(milestone: Milestone, arriving: Boolean, modifier: Modifier = Modifier) {
    val reduced = reducedMotion()
    val locale = LocalConfiguration.current.locales[0]
    // A note on a page opened again stands at rest: only one reached while the page is looked at arrives.
    val light = remember { Animatable(if (arriving) 0f else 1f) }
    val arrival = remember { Animatable(if (arriving) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (!arriving) return@LaunchedEffect
        arrival.animateTo(1f, if (reduced) ThatsTheNumberMotion.fade() else ThatsTheNumberMotion.playful())
        if (!reduced) light.animateTo(1f, tween(LIGHT_MILLIS, easing = FastOutSlowInEasing))
    }
    val glow = MaterialTheme.colorScheme.surfaceBright
    val eyebrow = stringResource(R.string.milestone_eyebrow)
    val name = stringResource(milestoneName(milestone))
    val line = stringResource(milestoneLine(milestone))
    val said = milestoneSaid(milestone)
    Column(
        modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = arrival.value.coerceIn(0f, 1f)
                if (!reduced) translationY = (1f - arrival.value) * MILESTONE_RISE.toPx()
            }
            .clip(MilestoneShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            .drawWithContent {
                drawContent()
                // The light: a soft band crossing the note once, left to right.
                if (light.value in 0.001f..0.999f) {
                    val band = size.width * 0.45f
                    val x = -band + (size.width + band * 2) * light.value
                    drawRect(
                        Brush.horizontalGradient(
                            0f to Color.Transparent,
                            0.5f to glow.copy(alpha = 0.55f),
                            1f to Color.Transparent,
                            startX = x - band,
                            endX = x + band,
                        ),
                    )
                }
            }
            // The tag outside what is cleared: one node, said whole, found by the tests.
            .testTag(PageTags.milestone(milestone.name))
            .clearAndSetSemantics { contentDescription = said }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = eyebrow.uppercase(locale), style = ThatsTheNumberTheme.type.eyebrow, color = accent().ink)
        Spacer(Modifier.height(4.dp))
        Text(text = name, style = MaterialTheme.typography.titleMedium.balanced(), textAlign = TextAlign.Center)
        Text(
            text = line,
            style = MaterialTheme.typography.bodyMedium.balanced(),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

/** A milestone as TalkBack hears it: "Milestone: Both in a day. Target and Riddle won on the same day." */
@Composable
fun milestoneSaid(milestone: Milestone): String {
    val name = stringResource(milestoneName(milestone))
    return stringResource(R.string.milestone_said, stringResource(R.string.milestone_eyebrow), name) + ". " +
        stringResource(milestoneLine(milestone))
}

/** A milestone's note: its corner, how far it rises from, and its light's crossing. */
private val MilestoneShape = RoundedCornerShape(16.dp)
private val MILESTONE_RISE = 8.dp
private const val LIGHT_MILLIS = 900
