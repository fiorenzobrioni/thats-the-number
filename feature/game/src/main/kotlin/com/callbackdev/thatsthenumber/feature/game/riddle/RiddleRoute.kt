package com.callbackdev.thatsthenumber.feature.game.riddle

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.callbackdev.thatsthenumber.feature.game.NextGame

/**
 * The Riddle's game [gameId], on screen, from its view model. A game that is not there goes back.
 *
 * @param askToLeave whether the page opens asking if this free game is to be left (PLANNING.md
 *   §7.5): "A new one" touched over a game with an attempt.
 * @param onNext the game this page began (a level of the day, a practice, another one), to take
 *   this one's place on the back stack.
 */
@Composable
fun RiddleRoute(
    gameId: Long,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    askToLeave: Boolean = false,
    onNext: (NextGame) -> Unit = {},
) {
    val viewModel = hiltViewModel<RiddleViewModel, RiddleViewModel.Factory>(
        key = "riddle-$gameId",
        creationCallback = { it.create(gameId, askToLeave) },
    )
    val state by viewModel.state.collectAsStateWithLifecycle()
    val missing by viewModel.missing.collectAsStateWithLifecycle()
    val next by viewModel.next.collectAsStateWithLifecycle()
    LaunchedEffect(missing) { if (missing) onBack() }
    LaunchedEffect(next) { next?.let(onNext) }
    val current = state ?: return
    RiddleScreen(
        state = current,
        actions = RiddleActions(
            onBack = onBack,
            onNumber = viewModel::touchNumber,
            onCrossOut = viewModel::toggleCrossOut,
            onDigit = viewModel::type,
            onDelete = viewModel::delete,
            onTry = viewModel::enter,
            onLevel = viewModel::playLevel,
            onLeave = viewModel::leave,
            onKeep = viewModel::keep,
            onPractice = viewModel::playPractice,
            onAnother = viewModel::playAnother,
        ),
        modifier = modifier,
    )
}
