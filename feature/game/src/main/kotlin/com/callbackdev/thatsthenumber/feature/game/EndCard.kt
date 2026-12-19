package com.callbackdev.thatsthenumber.feature.game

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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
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
import com.callbackdev.thatsthenumber.core.designsystem.words.numberFormat
import com.callbackdev.thatsthenumber.core.designsystem.words.scriptName
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.scripts.Script

/**
 * The end of a game (PLANNING.md §7.4, §7.14): the line the name stands for, or what the number
 * was; then the card, with the number large on one line, the number in its three scripts, each with
 * its name, and under a hairline how the game went (found, all attempts used, or left), what a
 * practice is, and what comes next: the day played again as practice, or another free number. The
 * facts, the note, the share and the notebook's mark join it in Phase 3.
 *
 * Nothing here wears the dress's primary: on the game page a colour is a mark's (PLANNING.md §7.2).
 * A number found is greeted in the app's viola (§7.16); a number missed is said in the page's ink.
 */
@Composable
internal fun EndCard(
    state: GameUiState,
    end: EndUi,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
    lineModifier: Modifier = Modifier,
    cardModifier: Modifier = Modifier,
) {
    val numbers = numberFormat()
    val number = numbers.format(end.number)
    val won = state.status == GameStatus.WON
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = if (won) stringResource(R.string.end_found) else stringResource(R.string.end_missed, number),
            style = MaterialTheme.typography.headlineSmall.balanced(),
            color = if (won) accent().ink else MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            // TalkBack is told how the game ended as the line arrives (PLANNING.md §7.7).
            modifier = lineModifier.semantics {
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
            // On one line whatever the text size: it steps down until it fits.
            val hero = ThatsTheNumberTheme.type.heroNumber
            Text(
                text = number,
                style = hero,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false,
                autoSize = TextAutoSize.StepBased(minFontSize = HERO_MIN, maxFontSize = hero.fontSize),
                modifier = Modifier.fillMaxWidth().testTag(GameTags.END_NUMBER),
            )
            Written(Script.FACTORS, end.factors.joinToString(FACTORS_BETWEEN), end.factors.map { it.toString() })
            Written(Script.DIGITS, end.digits.joinToString(DIGITS_BETWEEN), end.digits.map { it.toString() })
            end.numeral?.let { Written(Script.NUMERALS, it, it.map(Char::toString)) }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Text(
                text = when {
                    won -> pluralStringResource(R.plurals.end_found_in, state.attemptsUsed, state.attemptsUsed)

                    state.left ->
                        pluralStringResource(
                            R.plurals.end_left_after,
                            state.attemptsUsed,
                            state.attemptsUsed,
                            state.attempts,
                        )

                    else -> pluralStringResource(R.plurals.end_missed_after, state.attempts, state.attempts)
                },
                style = MaterialTheme.typography.bodyLarge.balanced(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            if (state.practice) {
                Text(
                    text = stringResource(R.string.end_practice),
                    style = MaterialTheme.typography.bodyMedium.balanced(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
            state.next?.let { next -> Next(next, onNext) }
        }
    }
}

/**
 * The number in one script, under the script's name. TalkBack reads it as one line, symbol by
 * symbol: a numeral's letters are letters, not a word to be pronounced.
 */
@Composable
private fun Written(script: Script, text: String, symbols: List<String>) {
    val locale = LocalConfiguration.current.locales[0]
    val name = stringResource(scriptName(script))
    val line = stringResource(R.string.end_script_line, name, symbols.joinToString(", "))
    Column(
        Modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = line },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = name.uppercase(locale),
            style = ThatsTheNumberTheme.type.eyebrow,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Text(text = text, style = MaterialTheme.typography.titleMedium.balanced(), textAlign = TextAlign.Center)
    }
}

/**
 * What comes next (PLANNING.md §7.14), in the page's ink: a colour on the game page is a mark's, and
 * the viola greets the number. The next game takes this one's place as it is begun; a second touch
 * before it has opened begins nothing more (the view model's).
 */
@Composable
private fun Next(next: NextUi, onNext: () -> Unit) {
    Button(
        onClick = onNext,
        colors = inkButtonColors(),
        modifier = Modifier.padding(top = 4.dp).heightIn(min = 48.dp).testTag(GameTags.NEXT),
    ) {
        Text(
            text = when (next) {
                NextUi.PRACTICE -> stringResource(R.string.next_practice)
                NextUi.ANOTHER -> stringResource(R.string.next_another)
            },
            textAlign = TextAlign.Center,
        )
    }
}

/** The plan's own way of writing a product: 2 · 5 · 7 · 17 · 17. */
private const val FACTORS_BETWEEN = " · "

/** The digits apart, as the tiles of a row are. */
private const val DIGITS_BETWEEN = " "

private val HERO_MIN = 28.sp
