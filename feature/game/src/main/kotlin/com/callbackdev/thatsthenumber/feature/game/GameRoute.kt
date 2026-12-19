package com.callbackdev.thatsthenumber.feature.game

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * The game of [gameId], on screen, from its view model. A game that is not there goes back.
 *
 * @param askToLeave whether the page opens asking if this free number is to be left (PLANNING.md
 *   §7.14): "A new number" touched over a game with a row.
 * @param onNext the game the end card began, to take this one's place on the back stack: its id,
 *   and whether its page asks first.
 */
@Composable
fun GameRoute(
    gameId: Long,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    askToLeave: Boolean = false,
    onNext: (gameId: Long, askToLeave: Boolean) -> Unit = { _, _ -> },
) {
    val viewModel = hiltViewModel<GameViewModel, GameViewModel.Factory>(
        key = "game-$gameId",
        creationCallback = { it.create(gameId, askToLeave) },
    )
    val state by viewModel.state.collectAsStateWithLifecycle()
    val missing by viewModel.missing.collectAsStateWithLifecycle()
    val next by viewModel.next.collectAsStateWithLifecycle()
    LaunchedEffect(missing) { if (missing) onBack() }
    LaunchedEffect(next) { next?.let { onNext(it.id, it.askToLeave) } }
    val current = state ?: return
    GameScreen(
        state = current,
        onBack = onBack,
        onKey = viewModel::type,
        onDelete = viewModel::delete,
        onEnter = viewModel::enter,
        onHardwareChar = viewModel::typeChar,
        onLeave = viewModel::leave,
        onKeep = viewModel::keep,
        onNext = viewModel::playNext,
        modifier = modifier,
    )
}
