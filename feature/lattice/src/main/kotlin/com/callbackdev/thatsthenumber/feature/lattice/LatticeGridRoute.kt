package com.callbackdev.thatsthenumber.feature.lattice

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/** The Lattice's game [gameId], on screen, from its view model. A game that is not there goes back. */
@Composable
fun LatticeGridRoute(gameId: Long, onBack: () -> Unit, modifier: Modifier = Modifier) {
    val viewModel = hiltViewModel<LatticeViewModel, LatticeViewModel.Factory>(
        key = "lattice-$gameId",
        creationCallback = { it.create(gameId) },
    )
    val state by viewModel.state.collectAsStateWithLifecycle()
    val missing by viewModel.missing.collectAsStateWithLifecycle()
    LaunchedEffect(missing) { if (missing) onBack() }
    val current = state ?: return
    LatticeScreen(
        state = current,
        actions = LatticeActions(
            onBack = onBack,
            onCell = viewModel::choose,
            onStep = viewModel::step,
            onDivisor = viewModel::touch,
            onUndo = viewModel::undo,
            onClear = viewModel::clear,
            onNotes = viewModel::toggleNotes,
            onHelp = viewModel::help,
            onCheck = viewModel::check,
            onAskAgain = viewModel::askToStartAgain,
            onStartAgain = viewModel::startAgain,
            onKeep = viewModel::keep,
        ),
        modifier = modifier,
    )
}
