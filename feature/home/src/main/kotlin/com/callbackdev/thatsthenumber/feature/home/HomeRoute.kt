package com.callbackdev.thatsthenumber.feature.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * The start page on screen, from its view model. [onOpenGame] takes the id of the game a touch
 * began or took up; [onAskToLeave] the id of a free game with a row, to open with the question
 * whether to leave it for a new one (PLANNING.md §7.14). Its state is collected in the page's
 * lifecycle, so the ticker that sees the change of day runs only while the page is seen (§9).
 */
@Composable
fun HomeRoute(onOpenGame: (Long) -> Unit, onAskToLeave: (Long) -> Unit, modifier: Modifier = Modifier) {
    val viewModel = hiltViewModel<HomeViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val current = state ?: return
    HomeScreen(
        state = current,
        onDaily = { script, date -> viewModel.openDaily(script, date, onOpenGame) },
        onMonth = viewModel::showMonth,
        onDay = viewModel::toggleDay,
        onLevel = viewModel::setLevel,
        onTakeUpFree = { viewModel.takeUpFree(it, onOpenGame) },
        onNewFree = { viewModel.newFree(it, onOpenGame, onAskToLeave) },
        onHard = viewModel::setHard,
        modifier = modifier,
    )
}
