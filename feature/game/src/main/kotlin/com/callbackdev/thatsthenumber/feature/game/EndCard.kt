package com.callbackdev.thatsthenumber.feature.game

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.callbackdev.thatsthenumber.core.designsystem.components.NumberCardView
import com.callbackdev.thatsthenumber.core.designsystem.sound.GameSound
import com.callbackdev.thatsthenumber.core.designsystem.sound.rememberSounds
import com.callbackdev.thatsthenumber.core.designsystem.theme.GroupShape
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberMotion
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.designsystem.theme.accent
import com.callbackdev.thatsthenumber.core.designsystem.theme.balanced
import com.callbackdev.thatsthenumber.core.designsystem.theme.inkButtonColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.reducedMotion
import com.callbackdev.thatsthenumber.core.designsystem.theme.tabular
import com.callbackdev.thatsthenumber.core.designsystem.words.Notes
import com.callbackdev.thatsthenumber.core.designsystem.words.factorsRead
import com.callbackdev.thatsthenumber.core.designsystem.words.levelName
import com.callbackdev.thatsthenumber.core.designsystem.words.milestoneLine
import com.callbackdev.thatsthenumber.core.designsystem.words.milestoneName
import com.callbackdev.thatsthenumber.core.designsystem.words.numberFormat
import com.callbackdev.thatsthenumber.core.domain.facts.of
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Milestone
import com.callbackdev.thatsthenumber.core.model.NumberCard
import kotlinx.coroutines.delay

/**
 * The end of a game (PLANNING.md §7.5), the same card for both games: the [line], "That's the
 * number." in the pavone when [won], in the page's ink otherwise; then the card, with the [number]
 * large and its [factors] under it, and under a hairline how it went, each game's own ([how]),
 * what a practice is, and what comes next.
 *
 * Nothing here wears the dress's primary: on the game page a colour is a piece's. The pavone greets
 * the number found and a milestone, and is spent on nothing else here (PLANNING.md §7.13).
 *
 * Phase 2 (§7.5): a milestone this game reached is said between the line and the card ([milestones]);
 * "Share the result" stands among what comes next when the game can be shared ([onShare]: a counted
 * game, never a practice); the number's card (§7.15) stands under the end card, its own card.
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
    milestones: List<Milestone> = emptyList(),
    arriving: Boolean = false,
    onShare: (() -> Unit)? = null,
    onStartPlaying: () -> Unit = {},
    how: @Composable ColumnScope.() -> Unit,
) {
    val numbers = numberFormat()
    // A milestone reached here is heard once as its note arrives (PLANNING.md §6.6): it comes when
    // the database has answered the move that ended the game, after the win.
    val sound = rememberSounds()
    LaunchedEffect(milestones.isNotEmpty()) {
        if (arriving && milestones.isNotEmpty()) {
            delay(MILESTONE_SOUND_MILLIS)
            sound(GameSound.MILESTONE)
        }
    }
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = line,
            style = MaterialTheme.typography.headlineSmall.balanced(),
            color = if (won) accent().ink else MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            // TalkBack is told how the game ended by the page's voice, as the line arrives
            // (PLANNING.md §7.8): a node that appears is not heard.
            modifier = lineModifier
                .testTag(GameTags.END_LINE)
                .semantics { heading() },
        )
        for (milestone in milestones) MilestoneNote(milestone, arriving)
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
                    val read = factorsRead(factors)
                    Text(
                        text = factors.joinToString(FACTORS_BETWEEN) { numbers.format(it) },
                        style = MaterialTheme.typography.titleMedium.tabular().balanced(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.semantics { contentDescription = read },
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
            Next(next, onLevel, onPractice, onAnother, onStartPlaying)
            onShare?.let { Share(it) }
        }
        NumberCardView(
            card = remember(number) { NumberCard.of(number) },
            note = Notes.noteOf(number),
            modifier = Modifier.padding(top = 16.dp),
        )
    }
}

/**
 * A milestone this game reached (PLANNING.md §4.8, §7.5): its eyebrow in the pavone (§7.13: the
 * app's own moment), its name and line; it arrives after the end's line, a light crossing it once,
 * and the page's voice tells TalkBack ([milestoneSaid]). Said on the page where the game ended,
 * never again.
 */
@Composable
private fun MilestoneNote(milestone: Milestone, arriving: Boolean) {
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
        Modifier
            .padding(top = 12.dp)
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
            .testTag(GameTags.milestone(milestone.name))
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
internal fun milestoneSaid(milestone: Milestone): String {
    val name = stringResource(milestoneName(milestone))
    return stringResource(R.string.milestone_said, stringResource(R.string.milestone_eyebrow), name) + ". " +
        stringResource(milestoneLine(milestone))
}

/**
 * How a game that ended on this page is told (PLANNING.md §7.8): once the end has come ([ending]),
 * its [line], then each milestone it reached, as the database answers with them. A page opened on a
 * game over ([endedHere] false) tells nothing.
 */
@Composable
internal fun TellEnd(voice: Voice, ending: Boolean, endedHere: Boolean, line: String?, milestones: List<Milestone>) {
    val said = milestones.map { milestoneSaid(it) }
    var lineTold by remember { mutableStateOf(false) }
    var milestonesTold by remember { mutableIntStateOf(0) }
    LaunchedEffect(ending, said.size) {
        if (!ending || !endedHere) return@LaunchedEffect
        if (!lineTold) {
            voice.tell(line)
            lineTold = true
        }
        said.drop(milestonesTold).forEach(voice::tell)
        milestonesTold = said.size
    }
}

/** "Share the result", a quiet button among what comes next (PLANNING.md §7.5, §7.19). */
@Composable
private fun Share(onShare: () -> Unit) {
    OutlinedButton(
        onClick = onShare,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag(GameTags.SHARE),
    ) {
        Text(
            stringResource(R.string.end_share),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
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
 * The guided game's one button, "Start playing", opens the start page in its place (§4.17).
 */
@Composable
private fun Next(
    next: WhatNext,
    onLevel: (Level) -> Unit,
    onPractice: () -> Unit,
    onAnother: () -> Unit,
    onStartPlaying: () -> Unit,
) {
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
        if (next.startPlaying) {
            Button(
                onClick = onStartPlaying,
                colors = inkButtonColors(),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag(GameTags.NEXT_START),
            ) {
                Text(stringResource(R.string.next_start_playing), textAlign = TextAlign.Center)
            }
        }
    }
}

/** A product as the end card writes it, the same in every language: 2 × 3 × 7. */
private const val FACTORS_BETWEEN = " \u00D7 "

private val HERO_MIN = 28.sp

/** How long after its note begins to rise a milestone's bells are heard. */
private const val MILESTONE_SOUND_MILLIS = 250L

/** A milestone's note: its corner, how far it rises from, and its light's crossing. */
private val MilestoneShape = RoundedCornerShape(16.dp)
private val MILESTONE_RISE = 8.dp
private const val LIGHT_MILLIS = 900

/** How far the end card rises from as it arrives. */
private val RISE = 48.dp

/** A number found: what was played settles in its place before the lift. */
internal const val SETTLE_MILLIS = 350L

/** A number found: the lift of what found it, before the end card rises. */
internal const val LIFT_MILLIS = 550L
