package com.callbackdev.thatsthenumber.feature.game

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/** The game of [gameId], on screen, from its view model. A game that is not there goes back. */
@Composable
fun GameRoute(gameId: Long, onBack: () -> Unit, modifier: Modifier = Modifier) {
    val viewModel = hiltViewModel<GameViewModel, GameViewModel.Factory>(
        key = "game-$gameId",
        creationCallback = { it.create(gameId) },
    )
    val state by viewModel.state.collectAsStateWithLifecycle()
    val missing by viewModel.missing.collectAsStateWithLifecycle()
    LaunchedEffect(missing) { if (missing) onBack() }
    val current = state ?: return
    GameScreen(
        state = current,
        onBack = onBack,
        onKey = viewModel::type,
        onDelete = viewModel::delete,
        onEnter = viewModel::enter,
        onHardwareChar = viewModel::typeChar,
        modifier = modifier,
    )
}
