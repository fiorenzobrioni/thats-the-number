package com.callbackdev.thatsthenumber.core.designsystem.page

import androidx.annotation.StringRes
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
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.callbackdev.thatsthenumber.core.designsystem.R
import com.callbackdev.thatsthenumber.core.designsystem.components.NumberCardView
import com.callbackdev.thatsthenumber.core.designsystem.sound.GameSound
import com.callbackdev.thatsthenumber.core.designsystem.sound.rememberSounds
import com.callbackdev.thatsthenumber.core.designsystem.theme.GroupShape
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberMotion
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.designsystem.theme.accent
import com.callbackdev.thatsthenumber.core.designsystem.theme.balanced
import com.callbackdev.thatsthenumber.core.designsystem.theme.inkButtonColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.tabular
import com.callbackdev.thatsthenumber.core.designsystem.words.Notes
import com.callbackdev.thatsthenumber.core.designsystem.words.factorsRead
import com.callbackdev.thatsthenumber.core.designsystem.words.levelName
import com.callbackdev.thatsthenumber.core.designsystem.words.numberFormat
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Milestone
import com.callbackdev.thatsthenumber.core.model.NumberCard
import kotlinx.coroutines.delay

/** What comes after a game over (PLANNING.md §7.5, §7.26). */
data class WhatNext(
    /** "Play it again, as practice": a day's game, counted or a replay. */
    val practice: Boolean,
    /** "Play Advanced": a level of the same day still to play, the nearest above the one played, else below. */
    val level: Level?,
    /** "Another one", or the classic's "A new game": a game of no day. */
    val another: Boolean,
    /** "Start playing": the guided game over, the start page in its place (PLANNING.md §4.17). */
    val startPlaying: Boolean = false,
)

/**
 * What comes after a game whose next one the game itself names (PLANNING.md §7.29): "Next: grid 8", its
 * [text] already written, the first of what comes next.
 */
data class Onward(val text: String, val onClick: () -> Unit)

/**
 * The words of the end card that change with the game: in Italian and in Spanish what is played again,
 * or another of, has a gender, and the classic's next one is "A new game"; and [kept], what a practice
 * leaves as it was: the day's first result, or a grid's.
 */
@Immutable
data class NextWords(
    @param:StringRes val practice: Int = R.string.next_practice,
    @param:StringRes val another: Int = R.string.next_another,
    @param:StringRes val kept: Int = R.string.end_practice,
)

/**
 * The end of a game (PLANNING.md §7.5, §7.26), the same card for every game: the [line], "That's the
 * number." in the pavone when [won], in the page's ink otherwise; then the card, with the [number]
 * large, already written as its game writes it, and its [factors] under it, and under a hairline how
 * it went, each game's own ([how]), what a practice is, and what comes next. A game that ends on no
 * number (a Quotients board) has neither the number nor the hairline.
 *
 * Nothing here wears the dress's primary: on the game page a colour is a piece's. The pavone greets
 * the number found and a milestone, and is spent on nothing else here (PLANNING.md §7.13).
 *
 * Phase 2 (§7.5): a milestone this game reached is said between the line and the card ([milestones]);
 * "Share the result" stands among what comes next when the game can be shared ([onShare]: a counted
 * game, never a practice); the number's [card] (§7.15) stands under the end card, its own card, for
 * a game that ends on a number worth one.
 */
@Composable
fun EndCard(
    line: String,
    won: Boolean,
    number: String?,
    practice: Boolean,
    next: WhatNext,
    onLevel: (Level) -> Unit,
    onPractice: () -> Unit,
    onAnother: () -> Unit,
    modifier: Modifier = Modifier,
    factors: List<Long> = emptyList(),
    card: NumberCard? = null,
    words: NextWords = NextWords(),
    onward: Onward? = null,
    lineModifier: Modifier = Modifier,
    cardModifier: Modifier = Modifier,
    milestones: List<Milestone> = emptyList(),
    arriving: Boolean = false,
    onShare: (() -> Unit)? = null,
    onStartPlaying: () -> Unit = {},
    how: @Composable ColumnScope.() -> Unit,
) {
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
                .testTag(PageTags.END_LINE)
                .semantics { heading() },
        )
        for (milestone in milestones) MilestoneNote(milestone, arriving, Modifier.padding(top = 12.dp))
        Spacer(Modifier.height(20.dp))
        Column(
            cardModifier
                .fillMaxWidth()
                .testTag(PageTags.END_CARD)
                .background(MaterialTheme.colorScheme.surfaceContainer, GroupShape)
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (number != null) {
                Number(number, factors)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
            how()
            if (practice) {
                Text(
                    text = stringResource(words.kept),
                    style = MaterialTheme.typography.bodyMedium.balanced(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
            Next(next, words, onward, onLevel, onPractice, onAnother, onStartPlaying)
            onShare?.let { Share(it) }
        }
        card?.let {
            NumberCardView(card = it, note = Notes.noteOf(it.number), modifier = Modifier.padding(top = 16.dp))
        }
    }
}

/** The number a game ends on, large, and its factors when it has some to show. */
@Composable
private fun Number(number: String, factors: List<Long>) {
    val numbers = numberFormat()
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        // On one line whatever the text size: it steps down until it fits.
        val hero = ThatsTheNumberTheme.type.heroNumber
        Text(
            text = number,
            style = hero,
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false,
            autoSize = TextAutoSize.StepBased(minFontSize = HERO_MIN, maxFontSize = hero.fontSize),
            modifier = Modifier.fillMaxWidth().testTag(PageTags.END_NUMBER),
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
}

/**
 * How a game that ended on this page is told (PLANNING.md §7.8): once the end has come ([ending]),
 * its [line], then each milestone it reached, as the database answers with them. A page opened on a
 * game over ([endedHere] false) tells nothing.
 */
@Composable
fun TellEnd(voice: Voice, ending: Boolean, endedHere: Boolean, line: String?, milestones: List<Milestone>) {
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
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag(PageTags.SHARE),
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
 *
 * @param head how much of the end is brought into sight, from its top; all of it when null, where the
 *   play has left. A board that stays over its end asks for the head alone, and stays in sight.
 */
@Composable
fun RisingEnd(endedHere: Boolean, reduced: Boolean, head: Dp? = null, content: @Composable (Modifier) -> Unit) {
    val rise = remember { Animatable(if (endedHere) 0f else 1f) }
    val sight = remember { BringIntoViewRequester() }
    val density = LocalDensity.current
    LaunchedEffect(Unit) {
        rise.animateTo(1f, if (reduced) ThatsTheNumberMotion.fade() else ThatsTheNumberMotion.playful())
    }
    LaunchedEffect(Unit) {
        if (endedHere) {
            withFrameNanos { }
            val part = head?.let { Rect(0f, 0f, 1f, with(density) { it.toPx() }) }
            runCatching { sight.bringIntoView(part) }
        }
    }
    val distance = with(density) { RISE.toPx() }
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
fun EndHow(text: String) {
    Text(text = text, style = MaterialTheme.typography.bodyLarge.balanced(), textAlign = TextAlign.Center)
}

/**
 * What comes next (PLANNING.md §7.5), in the page's ink: the grid after this one, the day's nearest
 * level still to play, the same played again as practice, or another free game. The next game takes this one's place.
 * The guided game's one button, "Start playing", opens the start page in its place (§4.17).
 */
@Composable
private fun Next(
    next: WhatNext,
    words: NextWords,
    onward: Onward?,
    onLevel: (Level) -> Unit,
    onPractice: () -> Unit,
    onAnother: () -> Unit,
    onStartPlaying: () -> Unit,
) {
    Column(
        Modifier.fillMaxWidth().padding(top = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        onward?.let {
            Button(
                onClick = it.onClick,
                colors = inkButtonColors(),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag(PageTags.NEXT_ONWARD),
            ) {
                Text(it.text, textAlign = TextAlign.Center)
            }
        }
        next.level?.let { level ->
            Button(
                onClick = { onLevel(level) },
                colors = inkButtonColors(),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag(PageTags.NEXT_LEVEL),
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
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag(PageTags.NEXT_PRACTICE),
            ) {
                Text(
                    stringResource(words.practice),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
            }
        }
        if (next.another) {
            Button(
                onClick = onAnother,
                colors = inkButtonColors(),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag(PageTags.NEXT_ANOTHER),
            ) {
                Text(stringResource(words.another), textAlign = TextAlign.Center)
            }
        }
        if (next.startPlaying) {
            Button(
                onClick = onStartPlaying,
                colors = inkButtonColors(),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag(PageTags.NEXT_START),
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

/** How far the end card rises from as it arrives. */
private val RISE = 48.dp

/** A number found: what was played settles in its place before the lift. */
const val SETTLE_MILLIS = 350L

/** A number found: the lift of what found it, before the end card rises. */
const val LIFT_MILLIS = 550L
