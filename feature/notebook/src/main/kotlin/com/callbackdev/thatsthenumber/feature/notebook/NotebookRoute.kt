package com.callbackdev.thatsthenumber.feature.notebook

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/** The Notebook on screen, from its view model (PLANNING.md §7.16); [onBack] leaves it. */
@Composable
fun NotebookRoute(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val viewModel = hiltViewModel<NotebookViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val current = state ?: return
    NotebookScreen(
        state = current,
        onBack = onBack,
        onType = viewModel::type,
        onFind = viewModel::find,
        onLens = viewModel::lens,
        onHundred = viewModel::turn,
        onNumber = viewModel::toggle,
        modifier = modifier,
    )
}
