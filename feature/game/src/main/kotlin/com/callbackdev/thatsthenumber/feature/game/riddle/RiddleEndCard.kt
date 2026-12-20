package com.callbackdev.thatsthenumber.feature.game.riddle

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.callbackdev.thatsthenumber.core.designsystem.words.numberFormat
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.feature.game.EndCard
import com.callbackdev.thatsthenumber.feature.game.EndHow
import com.callbackdev.thatsthenumber.feature.game.R

/**
 * The end of a game of the Riddle (PLANNING.md §7.5): "That's the number." when found, "It was
 * 72." when not; how it went, "Found in 3 attempts, with 3 clues.", "All the clues together led
 * only there.", or "Left".
 */
@Composable
internal fun RiddleEndCard(
    state: RiddleUiState,
    end: RiddleEnd,
    onLevel: (Level) -> Unit,
    onPractice: () -> Unit,
    onAnother: () -> Unit,
    modifier: Modifier = Modifier,
    onShare: (() -> Unit)? = null,
    arriving: Boolean = false,
) {
    EndCard(
        line = if (end.won) {
            stringResource(R.string.end_found)
        } else {
            stringResource(R.string.riddle_lost, numberFormat().format(end.number))
        },
        won = end.won,
        number = end.number,
        factors = end.factors,
        practice = state.practice,
        next = end.next,
        onLevel = onLevel,
        onPractice = onPractice,
        onAnother = onAnother,
        modifier = modifier,
        milestones = state.milestones,
        arriving = arriving,
        onShare = onShare.takeIf { state.shareable },
    ) {
        EndHow(
            when {
                end.won -> stringResource(
                    R.string.riddle_how,
                    pluralStringResource(R.plurals.riddle_found_in, end.attempts, end.attempts),
                    pluralStringResource(R.plurals.riddle_with_clues, end.clues, end.clues),
                )

                end.left -> stringResource(R.string.end_left)

                else -> stringResource(R.string.riddle_led_there)
            },
        )
    }
}
