package com.callbackdev.thatsthenumber.feature.slide

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * Slide's game [gameId], on screen, from its view model, whatever its mode. A game that is not there
 * goes back.
 *
 * @param askToLeave whether the page opens asking if this game is to be left (PLANNING.md §4.10): a
 *   new one touched over a free one with a push, or over the classic.
 * @param onNext the game this page began (a level of the day, a practice, another free one, a new
 *   classic), to take this one's place on the back stack.
 */
@Composable
fun SlideRoute(
    gameId: Long,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    askToLeave: Boolean = false,
    onNext: (NextSlide) -> Unit = {},
) {
    val viewModel = hiltViewModel<SlideViewModel, SlideViewModel.Factory>(
        key = "slide-$gameId",
        creationCallback = { it.create(gameId, askToLeave) },
    )
    val state by viewModel.state.collectAsStateWithLifecycle()
    val missing by viewModel.missing.collectAsStateWithLifecycle()
    val next by viewModel.next.collectAsStateWithLifecycle()
    LaunchedEffect(missing) { if (missing) onBack() }
    LaunchedEffect(next) { next?.let(onNext) }
    val current = state ?: return
    SlideScreen(
        state = current,
        actions = SlideActions(
            onBack = onBack,
            onPush = viewModel::push,
            onUndo = viewModel::undo,
            onStartAgain = viewModel::startAgain,
            onSeeTheWay = viewModel::seeTheWay,
            onNewGame = viewModel::newGame,
            onLevel = viewModel::playLevel,
            onLeave = viewModel::leave,
            onKeep = viewModel::keep,
            onPractice = viewModel::playPractice,
            onAnother = viewModel::playAnother,
        ),
        modifier = modifier,
    )
}
