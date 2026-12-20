package com.callbackdev.thatsthenumber.feature.game.target

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.callbackdev.thatsthenumber.feature.game.NextGame

/**
 * Target's game [gameId], on screen, from its view model. A game that is not there goes back.
 *
 * @param askToLeave whether the page opens asking if this free game is to be left (PLANNING.md
 *   §7.5): "A new one" touched over a game with a step.
 * @param onNext the game this page began (a level of the day, a practice, another one), to take
 *   this one's place on the back stack.
 * @param onStartPlaying the guided game over, "Start playing" touched: the start page in its place
 *   (PLANNING.md §4.17).
 */
@Composable
fun TargetRoute(
    gameId: Long,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    askToLeave: Boolean = false,
    onNext: (NextGame) -> Unit = {},
    onStartPlaying: () -> Unit = onBack,
) {
    val viewModel = hiltViewModel<TargetViewModel, TargetViewModel.Factory>(
        key = "target-$gameId",
        creationCallback = { it.create(gameId, askToLeave) },
    )
    val state by viewModel.state.collectAsStateWithLifecycle()
    val missing by viewModel.missing.collectAsStateWithLifecycle()
    val next by viewModel.next.collectAsStateWithLifecycle()
    LaunchedEffect(missing) { if (missing) onBack() }
    LaunchedEffect(next) { next?.let(onNext) }
    val current = state ?: return
    TargetScreen(
        state = current,
        actions = TargetActions(
            onBack = onBack,
            onNumber = viewModel::touchNumber,
            onOperation = viewModel::touchOperation,
            onUndo = viewModel::undo,
            onStartAgain = viewModel::startAgain,
            onHelp = viewModel::help,
            onGiveUp = viewModel::giveUp,
            onLevel = viewModel::playLevel,
            onLeave = viewModel::leave,
            onKeep = viewModel::keep,
            onPractice = viewModel::playPractice,
            onAnother = viewModel::playAnother,
            onStartPlaying = onStartPlaying,
        ),
        modifier = modifier,
    )
}
