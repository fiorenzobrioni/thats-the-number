package com.callbackdev.thatsthenumber.shell

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberMotion
import com.callbackdev.thatsthenumber.core.designsystem.theme.reducedMotion
import com.callbackdev.thatsthenumber.feature.game.GameRoute
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

/** Where the shell can go: the start page, and a game by its id. Saved with the activity's state. */
@Serializable
data object StartKey : NavKey

/**
 * A game by its id; [askToLeave] when its page opens asking whether to leave it (PLANNING.md §7.14):
 * "A new number" touched over a free game with a row.
 */
@Serializable
data class GameKey(val gameId: Long, val askToLeave: Boolean = false) : NavKey

/**
 * The app's pages (Navigation 3): the start page, and the game page above it. Each page's view
 * models live as long as its entry on the back stack; predictive back pops it.
 */
@Composable
fun ThatsTheNumberRoot() {
    val backStack = rememberNavBackStack(StartKey)
    val reduced = reducedMotion()
    Surface(Modifier.fillMaxSize()) {
        NavDisplay(
            backStack = backStack,
            onBack = { backStack.removeLastOrNull() },
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
            transitionSpec = { pageTransition(reduced, forward = true) },
            popTransitionSpec = { pageTransition(reduced, forward = false) },
            predictivePopTransitionSpec = { pageTransition(reduced, forward = false) },
            entryProvider = entryProvider {
                entry<StartKey> {
                    // One game page at a time: a second touch before the first has opened its game
                    // finds the start page no longer on top, and opens nothing.
                    StartRoute(onOpenGame = { if (backStack.lastOrNull() == StartKey) backStack.add(GameKey(it)) })
                }
                entry<GameKey> { key ->
                    GameRoute(
                        gameId = key.gameId,
                        askToLeave = key.askToLeave,
                        // Back from the game is back to the start page, never out of the app.
                        onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
                        // The game begun from the end card takes the finished one's place, so Back
                        // lands where the finished one was opened from (PLANNING.md §7.14).
                        onNext = { id, ask ->
                            val at = backStack.lastIndexOf(key)
                            if (at >= 0) backStack[at] = GameKey(id, ask)
                        },
                    )
                }
            },
        )
    }
}

/** A page arriving slides a little and fades, on the family's spring; a fade alone under reduced motion. */
private fun pageTransition(reduced: Boolean, forward: Boolean): ContentTransform {
    if (reduced) return fadeIn(ThatsTheNumberMotion.fade()) togetherWith fadeOut(ThatsTheNumberMotion.fade())
    val sign = if (forward) 1 else -1
    val arriving = fadeIn(ThatsTheNumberMotion.spatial()) +
        slideInHorizontally(ThatsTheNumberMotion.spatial()) { sign * it / PAGE_SLIDE }
    val leaving = fadeOut(ThatsTheNumberMotion.spatial()) +
        slideOutHorizontally(ThatsTheNumberMotion.spatial()) { -sign * it / PAGE_SLIDE }
    return arriving togetherWith leaving
}

/** A page slides by this share of its width as it arrives or leaves. */
private const val PAGE_SLIDE = 6

/** The start page from its view model: nothing is drawn until the day's games are read. */
@Composable
private fun StartRoute(onOpenGame: (Long) -> Unit) {
    val viewModel = hiltViewModel<StartViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val current = state ?: return
    StartPage(
        state = current,
        // The game of the date the page shows: a touch a moment after midnight opens what was touched.
        onOpen = { script -> scope.launch { onOpenGame(viewModel.open(script, current.date)) } },
    )
}
