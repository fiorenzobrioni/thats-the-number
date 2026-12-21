package com.callbackdev.thatsthenumber.feature.slide

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * Slide's page on screen, from its view model. [onOpen] takes the game a touch began or took up, and
 * whether its page is to ask if it is left (PLANNING.md §7.24). Its state is collected in the page's
 * lifecycle, so the ticker that sees the change of day runs only while the page is seen (§9).
 */
@Composable
fun SlidePageRoute(onBack: () -> Unit, onOpen: (NextSlide) -> Unit, modifier: Modifier = Modifier) {
    val viewModel = hiltViewModel<SlidePageViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val current = state ?: return
    SlidePageScreen(
        state = current,
        actions = SlidePageActions(
            onBack = onBack,
            onMake = { viewModel.openMake(current.date, onOpen) },
            onMakePractice = { viewModel.practiceMake(current.date, onOpen) },
            onPuzzle = { mode, level -> viewModel.openPuzzle(mode, level, current.date, onOpen) },
            onLevel = viewModel::setLevel,
            onTakeUpFree = { viewModel.takeUpFree(it, onOpen) },
            onNewFree = { viewModel.newFree(it, onOpen) },
            onClassic = { viewModel.openClassic(onOpen) },
            onNewClassic = { viewModel.newClassic(onOpen) },
        ),
        modifier = modifier,
    )
}
