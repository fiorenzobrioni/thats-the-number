package com.callbackdev.thatsthenumber.feature.lattice

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * The Lattice's page on screen, from its view model. [onOpen] takes the game of the grid touched;
 * [number] is the one the page opens on, from its card in the Notebook (PLANNING.md §7.16), whatever
 * grid was played last; without one it opens on that grid's.
 */
@Composable
fun LatticePageRoute(onBack: () -> Unit, onOpen: (Long) -> Unit, modifier: Modifier = Modifier, number: Int? = null) {
    val viewModel = hiltViewModel<LatticePageViewModel, LatticePageViewModel.Factory>(
        creationCallback = { it.create(number) },
    )
    val state by viewModel.state.collectAsStateWithLifecycle()
    val current = state ?: return
    LatticePageScreen(
        state = current,
        actions = LatticePageActions(
            onBack = onBack,
            onNumber = viewModel::chooseNumber,
            onLevel = viewModel::chooseLevel,
            onGrid = { viewModel.open(current.number, current.level, it, onOpen) },
            onNotes = viewModel::setNotes,
        ),
        modifier = modifier,
    )
}
