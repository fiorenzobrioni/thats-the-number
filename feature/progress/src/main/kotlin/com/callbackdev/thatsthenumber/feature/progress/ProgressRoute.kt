package com.callbackdev.thatsthenumber.feature.progress

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * The progress page on screen, from its view model (PLANNING.md §7.17); [onBack] leaves it,
 * [onOpenData] opens Your data (§7.18). Its
 * state is collected in the page's lifecycle, so the ticker that sees the change of day runs only
 * while the page is seen (§9).
 */
@Composable
fun ProgressRoute(onBack: () -> Unit, onOpenData: () -> Unit, modifier: Modifier = Modifier) {
    val viewModel = hiltViewModel<ProgressViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val current = state ?: return
    ProgressScreen(
        state = current,
        onBack = onBack,
        onGame = viewModel::showGame,
        onMode = viewModel::showMode,
        onLevel = viewModel::showLevel,
        onData = onOpenData,
        modifier = modifier,
    )
}
