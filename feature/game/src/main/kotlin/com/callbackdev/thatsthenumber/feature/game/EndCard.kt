package com.callbackdev.thatsthenumber.feature.game

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.callbackdev.thatsthenumber.core.designsystem.theme.GroupShape
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberMotion
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.designsystem.theme.accent
import com.callbackdev.thatsthenumber.core.designsystem.theme.balanced
import com.callbackdev.thatsthenumber.core.designsystem.theme.inkButtonColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.tabular
import com.callbackdev.thatsthenumber.core.designsystem.words.levelName
import com.callbackdev.thatsthenumber.core.designsystem.words.numberFormat
import com.callbackdev.thatsthenumber.core.model.Level

/**
 * The end of a game (PLANNING.md §7.5), the same card for both games: the [line], "That's the
 * number." in the pavone when [won], in the page's ink otherwise; then the card, with the [number]
 * large and its [factors] under it, and under a hairline how it went, each game's own ([how]),
 * what a practice is, and what comes next.
 *
 * Nothing here wears the dress's primary: on the game page a colour is a piece's. The pavone greets
 * the number found and is spent on nothing else here (PLANNING.md §7.13).
 */
@Composable
internal fun EndCard(
    line: String,
    won: Boolean,
    number: Int,
    factors: List<Long>,
    practice: Boolean,
    next: WhatNext,
    onLevel: (Level) -> Unit,
    onPractice: () -> Unit,
    onAnother: () -> Unit,
    modifier: Modifier = Modifier,
    lineModifier: Modifier = Modifier,
    cardModifier: Modifier = Modifier,
    how: @Composable ColumnScope.() -> Unit,
) {
    val numbers = numberFormat()
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = line,
            style = MaterialTheme.typography.headlineSmall.balanced(),
            color = if (won) accent().ink else MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            // TalkBack is told how the game ended as the line arrives (PLANNING.md §7.8).
            modifier = lineModifier
                .testTag(GameTags.END_LINE)
                .semantics {
                    heading()
                    liveRegion = LiveRegionMode.Polite
                },
        )
        Spacer(Modifier.height(20.dp))
        Column(
            cardModifier
                .fillMaxWidth()
                .testTag(GameTags.END_CARD)
                .background(MaterialTheme.colorScheme.surfaceContainer, GroupShape)
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // On one line whatever the text size: it steps down until it fits.
                val hero = ThatsTheNumberTheme.type.heroNumber
                Text(
                    text = numbers.format(number),
                    style = hero,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false,
                    autoSize = TextAutoSize.StepBased(minFontSize = HERO_MIN, maxFontSize = hero.fontSize),
                    modifier = Modifier.fillMaxWidth().testTag(GameTags.END_NUMBER),
                )
                if (factors.isNotEmpty()) {
                    Text(
                        text = factors.joinToString(FACTORS_BETWEEN) { numbers.format(it) },
                        style = MaterialTheme.typography.titleMedium.tabular().balanced(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            how()
            if (practice) {
                Text(
                    text = stringResource(R.string.end_practice),
                    style = MaterialTheme.typography.bodyMedium.balanced(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
            Next(next, onLevel, onPractice, onAnother)
        }
    }
}

/**
 * The end arriving in the play's place (PLANNING.md §7.6): when the game ended on this page
 * ([endedHere]) it rises from near and, on a page too short for it, is brought into sight; a page
 * that opens on a game over shows it at rest. Under reduced motion it fades in where it stands.
 */
@Composable
internal fun RisingEnd(endedHere: Boolean, reduced: Boolean, content: @Composable (Modifier) -> Unit) {
    val rise = remember { Animatable(if (endedHere) 0f else 1f) }
    val sight = remember { BringIntoViewRequester() }
    LaunchedEffect(Unit) {
        rise.animateTo(1f, if (reduced) ThatsTheNumberMotion.fade() else ThatsTheNumberMotion.playful())
    }
    LaunchedEffect(Unit) {
        if (endedHere) {
            withFrameNanos { }
            runCatching { sight.bringIntoView() }
        }
    }
    val distance = with(LocalDensity.current) { RISE.toPx() }
    content(
        Modifier
            .padding(top = 12.dp)
            .bringIntoViewRequester(sight)
            .graphicsLayer {
                val shown = rise.value
                alpha = shown.coerceIn(0f, 1f)
                if (!reduced) translationY = (1f - shown) * distance
            },
    )
}

/** How a game went, one sentence under the hairline: "Found in 4 attempts, with 4 clues.", "Left". */
@Composable
internal fun EndHow(text: String) {
    Text(text = text, style = MaterialTheme.typography.bodyLarge.balanced(), textAlign = TextAlign.Center)
}

/**
 * What comes next (PLANNING.md §7.5), in the page's ink: the day's nearest level still to play,
 * the day played again as practice, or another free game. The next game takes this one's place.
 */
@Composable
private fun Next(next: WhatNext, onLevel: (Level) -> Unit, onPractice: () -> Unit, onAnother: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(top = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        next.level?.let { level ->
            Button(
                onClick = { onLevel(level) },
                colors = inkButtonColors(),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag(GameTags.NEXT_LEVEL),
            ) {
                Text(
                    stringResource(R.string.next_level, stringResource(levelName(level))),
                    textAlign = TextAlign.Center,
                )
            }
        }
        if (next.practice) {
            OutlinedButton(
                onClick = onPractice,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag(GameTags.NEXT_PRACTICE),
            ) {
                Text(
                    stringResource(R.string.next_practice),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
            }
        }
        if (next.another) {
            Button(
                onClick = onAnother,
                colors = inkButtonColors(),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag(GameTags.NEXT_ANOTHER),
            ) {
                Text(stringResource(R.string.next_another), textAlign = TextAlign.Center)
            }
        }
    }
}

/** A product as the end card writes it, the same in every language: 2 × 3 × 7. */
private const val FACTORS_BETWEEN = " \u00D7 "

private val HERO_MIN = 28.sp

/** How far the end card rises from as it arrives. */
private val RISE = 48.dp

/** A number found: what was played settles in its place before the lift. */
internal const val SETTLE_MILLIS = 350L

/** A number found: the lift of what found it, before the end card rises. */
internal const val LIFT_MILLIS = 550L
