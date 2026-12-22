package com.callbackdev.thatsthenumber.feature.lattice

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/** The Lattice's page on screen, from its view model. [onOpen] takes the game of the grid touched. */
@Composable
fun LatticePageRoute(onBack: () -> Unit, onOpen: (Long) -> Unit, modifier: Modifier = Modifier) {
    val viewModel = hiltViewModel<LatticePageViewModel>()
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
