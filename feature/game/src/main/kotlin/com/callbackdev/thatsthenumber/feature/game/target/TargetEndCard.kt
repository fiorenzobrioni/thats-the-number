package com.callbackdev.thatsthenumber.feature.game.target

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.callbackdev.thatsthenumber.core.designsystem.page.EndCard
import com.callbackdev.thatsthenumber.core.designsystem.page.EndHow
import com.callbackdev.thatsthenumber.core.designsystem.theme.balanced
import com.callbackdev.thatsthenumber.core.designsystem.theme.tabular
import com.callbackdev.thatsthenumber.core.designsystem.words.numberFormat
import com.callbackdev.thatsthenumber.core.domain.facts.of
import com.callbackdev.thatsthenumber.core.model.Equation
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.NumberCard
import com.callbackdev.thatsthenumber.feature.game.R

/**
 * The end of a game of Target (PLANNING.md §7.5): "That's the number." when won, "The target was
 * 176." when lost; how it went (built in so many steps, with so many helps; or left), and a
 * shortest way when the player's was longer or the game was lost.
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
    onShare: (() -> Unit)? = null,
    arriving: Boolean = false,
    onStartPlaying: () -> Unit = {},
) {
    val target = numberFormat().format(end.target)
    EndCard(
        line = if (end.won) stringResource(R.string.end_found) else stringResource(R.string.target_lost, target),
        won = end.won,
        number = target,
        factors = end.factors,
        card = remember(end.target) { NumberCard.of(end.target) },
        practice = state.practice,
        next = end.next,
        onLevel = onLevel,
        onPractice = onPractice,
        onAnother = onAnother,
        modifier = modifier,
        lineModifier = lineModifier,
        cardModifier = cardModifier,
        milestones = state.milestones,
        arriving = arriving,
        onShare = onShare.takeIf { state.shareable },
        onStartPlaying = onStartPlaying,
    ) {
        How(end)
        end.way?.let { Way(it, won = end.won) }
    }
}

/** How it went: "Built in 3 steps, with one help.", or "Left"; a game given up says nothing here. */
@Composable
private fun How(end: TargetEnd) {
    when {
        end.won -> EndHow(
            stringResource(
                R.string.target_how,
                pluralStringResource(R.plurals.target_built, end.steps, end.steps),
                if (end.helps > 0) pluralStringResource(R.plurals.target_with_helps, end.helps, end.helps) else "",
            ),
        )

        end.left -> EndHow(stringResource(R.string.end_left))
    }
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
