package com.callbackdev.thatsthenumber.feature.lattice

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * The Lattice's game [gameId], on screen, from its view model. A game that is not there goes back.
 *
 * @param onNext the grid this one's end opened, the next or this one as practice, to take its place on
 *   the back stack.
 */
@Composable
fun LatticeGridRoute(gameId: Long, onBack: () -> Unit, modifier: Modifier = Modifier, onNext: (Long) -> Unit = {}) {
    val viewModel = hiltViewModel<LatticeViewModel, LatticeViewModel.Factory>(
        key = "lattice-$gameId",
        creationCallback = { it.create(gameId) },
    )
    val state by viewModel.state.collectAsStateWithLifecycle()
    val missing by viewModel.missing.collectAsStateWithLifecycle()
    val next by viewModel.next.collectAsStateWithLifecycle()
    LaunchedEffect(missing) { if (missing) onBack() }
    LaunchedEffect(next) { next?.let(onNext) }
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
            onNext = viewModel::playNext,
            onPractice = viewModel::playPractice,
        ),
        modifier = modifier,
    )
}
