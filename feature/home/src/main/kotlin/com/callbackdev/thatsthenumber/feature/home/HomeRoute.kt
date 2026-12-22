package com.callbackdev.thatsthenumber.feature.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.callbackdev.thatsthenumber.core.model.GameKind

/**
 * The start page on screen, from its view model. [onOpenGame] takes the kind and the id of the game
 * a touch began or took up; [onAskToLeave] those of a free game with a move, to open with the
 * question whether to leave it for a new one (PLANNING.md §7.5); [onOpenNotebook] the Notebook, from
 * its card (§7.11); [onOpenProgress] the progress page, from the streaks (§7.17); [onOpenSlide] Slide's page, from its card (§7.24);
 * [onOpenLattice] the Lattice's (§7.27). Its state is collected in the page's lifecycle, so the ticker
 * that sees the change of day runs only while the page is seen (§9).
 */
@Composable
fun HomeRoute(
    onOpenGame: (GameKind, Long) -> Unit,
    onAskToLeave: (GameKind, Long) -> Unit,
    onOpenNotebook: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSlide: () -> Unit,
    onOpenLattice: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel = hiltViewModel<HomeViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val current = state ?: return
    HomeScreen(
        state = current,
        onDaily = { kind, level, date -> viewModel.openDaily(kind, level, date, onOpenGame) },
        onMonth = viewModel::showMonth,
        onDay = viewModel::toggleDay,
        onLevel = viewModel::setLevel,
        onTakeUpFree = { viewModel.takeUpFree(it, onOpenGame) },
        onNewFree = { viewModel.newFree(it, onOpenGame, onAskToLeave) },
        onNotebook = onOpenNotebook,
        onProgress = onOpenProgress,
        onSettings = onOpenSettings,
        onSlide = onOpenSlide,
        onLattice = onOpenLattice,
        modifier = modifier,
    )
}
