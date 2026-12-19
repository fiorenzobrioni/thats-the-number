package com.callbackdev.thatsthenumber.feature.game.target

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.callbackdev.thatsthenumber.core.designsystem.theme.GroupShape
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.designsystem.theme.accent
import com.callbackdev.thatsthenumber.core.designsystem.theme.balanced
import com.callbackdev.thatsthenumber.core.designsystem.theme.inkButtonColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.tabular
import com.callbackdev.thatsthenumber.core.designsystem.words.levelName
import com.callbackdev.thatsthenumber.core.designsystem.words.numberFormat
import com.callbackdev.thatsthenumber.core.model.Equation
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.feature.game.GameTags
import com.callbackdev.thatsthenumber.feature.game.R

/**
 * The end of a game of Target (PLANNING.md §7.5): the line, "That's the number." in the viola when
 * won, "The target was 176." in the page's ink when lost; then the card, with the number large
 * and its factors under it, and under a hairline how it went (built in so many steps, with so many
 * helps; or left), a shortest way when the player's was longer or the game was lost, what a
 * practice is, and what comes next.
 *
 * Nothing here wears the dress's primary: on the game page a colour is a piece's. The viola greets
 * the number found and is spent on nothing else here (PLANNING.md §7.13).
 */
@Composable
internal fun TargetEndCard(
    state: TargetUiState,
    end: TargetEnd,
    onLevel: (Level) -> Unit,
    onPractice: () -> Unit,
    onAnother: () -> Unit,
    modifier: Modifier = Modifier,
    lineModifier: Modifier = Modifier,
    cardModifier: Modifier = Modifier,
) {
    val numbers = numberFormat()
    val target = numbers.format(end.target)
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = if (end.won) stringResource(R.string.end_found) else stringResource(R.string.target_lost, target),
            style = MaterialTheme.typography.headlineSmall.balanced(),
            color = if (end.won) accent().ink else MaterialTheme.colorScheme.onSurface,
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
                    text = target,
                    style = hero,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false,
                    autoSize = TextAutoSize.StepBased(minFontSize = HERO_MIN, maxFontSize = hero.fontSize),
                    modifier = Modifier.fillMaxWidth().testTag(GameTags.END_NUMBER),
                )
                if (end.factors.isNotEmpty()) {
                    Text(
                        text = end.factors.joinToString(FACTORS_BETWEEN) { numbers.format(it) },
                        style = MaterialTheme.typography.titleMedium.tabular().balanced(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            How(end)
            end.way?.let { Way(it, won = end.won) }
            if (state.practice) {
                Text(
                    text = stringResource(R.string.end_practice),
                    style = MaterialTheme.typography.bodyMedium.balanced(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
            Next(end.next, onLevel, onPractice, onAnother)
        }
    }
}

/** How it went: "Built in 3 steps, with one help.", or "Left"; a game given up says nothing here. */
@Composable
private fun How(end: TargetEnd) {
    val text = when {
        end.won -> stringResource(
            R.string.target_how,
            pluralStringResource(R.plurals.target_built, end.steps, end.steps),
            if (end.helps > 0) pluralStringResource(R.plurals.target_with_helps, end.helps, end.helps) else "",
        )

        end.left -> stringResource(R.string.end_left)

        else -> return
    }
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge.balanced(),
        textAlign = TextAlign.Center,
    )
}

/**
 * A shortest way, its steps one a line: "The shortest way takes 3 steps:" after a longer way of
 * the player's, "One way to reach it:" after a game lost. TalkBack reads each step as a sentence.
 */
@Composable
private fun Way(way: List<Equation>, won: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = if (won) {
                pluralStringResource(R.plurals.target_shortest, way.size, way.size)
            } else {
                stringResource(R.string.target_one_way)
            },
            style = MaterialTheme.typography.bodyMedium.balanced(),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 4.dp),
        )
        for (equation in way) {
            val read = equationRead(equation)
            Text(
                text = equationText(equation),
                style = MaterialTheme.typography.titleMedium.tabular(),
                textAlign = TextAlign.Center,
                modifier = Modifier.clearAndSetSemantics { contentDescription = read },
            )
        }
    }
}

/**
 * What comes next (PLANNING.md §7.5), in the page's ink: the day's nearest level still to play,
 * the day played again as practice, or another free game. The next game takes this one's place.
 */
@Composable
private fun Next(next: TargetNext, onLevel: (Level) -> Unit, onPractice: () -> Unit, onAnother: () -> Unit) {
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
