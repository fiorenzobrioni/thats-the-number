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
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberMotion
import com.callbackdev.thatsthenumber.core.designsystem.theme.reducedMotion
import kotlinx.serialization.Serializable

/**
 * Where the shell can go, saved with the activity's state: for now the provisional start page alone
 * (PLANNING.md §15, Open 41). The game pages join it with Phase 1's steps 4 and 5, and the start
 * page of the two games takes its place with step 6.
 */
@Serializable
data object StartKey : NavKey

/**
 * The app's pages (Navigation 3). Each page's view models live as long as its entry on the back
 * stack; predictive back pops it.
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
                entry<StartKey> { StartPage() }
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
