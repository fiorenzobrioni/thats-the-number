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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberMotion
import com.callbackdev.thatsthenumber.core.designsystem.theme.reducedMotion
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.feature.game.riddle.RiddleRoute
import com.callbackdev.thatsthenumber.feature.game.target.TargetRoute
import com.callbackdev.thatsthenumber.feature.home.HomeRoute
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGridRoute
import com.callbackdev.thatsthenumber.feature.lattice.LatticePageRoute
import com.callbackdev.thatsthenumber.feature.notebook.NotebookRoute
import com.callbackdev.thatsthenumber.feature.onboarding.OnboardingRoute
import com.callbackdev.thatsthenumber.feature.progress.ProgressRoute
import com.callbackdev.thatsthenumber.feature.settings.LicencesScreen
import com.callbackdev.thatsthenumber.feature.settings.SettingsRoute
import com.callbackdev.thatsthenumber.feature.settings.data.DataRoute
import com.callbackdev.thatsthenumber.feature.slide.SlidePageRoute
import com.callbackdev.thatsthenumber.feature.slide.SlideRoute
import kotlinx.serialization.Serializable

/**
 * Where the shell can go, saved with the activity's state: the start page (`:feature:home`), and the
 * games' pages, the Notebook, the progress page, Settings with its licences, and Your data above it.
 */
@Serializable
data object StartKey : NavKey

/**
 * The first run (`:feature:onboarding`, PLANNING.md §4.17, §7.20): the shell's first page on a phone
 * that has not been through it, which the start page replaces once it is done.
 */
@Serializable
data object OnboardingKey : NavKey

/**
 * Target's game by its id; [askToLeave] when its page opens asking whether to leave it (PLANNING.md
 * §7.5): "A new one" touched over a free game with a step.
 */
@Serializable
data class TargetKey(val gameId: Long, val askToLeave: Boolean = false) : NavKey

/** The Riddle's game by its id; [askToLeave] as Target's. */
@Serializable
data class RiddleKey(val gameId: Long, val askToLeave: Boolean = false) : NavKey

/**
 * The Notebook (`:feature:notebook`), from the start page's card: it opens on the number met last
 * (PLANNING.md §7.16), so it needs no argument.
 */
@Serializable
data object NotebookKey : NavKey

/**
 * The progress page (`:feature:progress`), from the streaks at today's card's foot (PLANNING.md
 * §7.11, §7.17): it opens on Target at the player's level, so it needs no argument.
 */
@Serializable
data object ProgressKey : NavKey

/**
 * Your data (`:feature:settings`, `data/`), from the progress page's last card (PLANNING.md §7.18;
 * Open 51), and from Settings' Copies.
 */
@Serializable
data object DataKey : NavKey

/** Settings (`:feature:settings`, PLANNING.md §7.22), from the start page's upper corner. */
@Serializable
data object SettingsKey : NavKey

/** Licences and sources, from Settings' credits. */
@Serializable
data object LicencesKey : NavKey

/** Slide's page (`:feature:slide`, PLANNING.md §7.24), from its row on the start page. */
@Serializable
data object SlideKey : NavKey

/** A game of Slide by its id, whatever its mode; [askToLeave] as Target's, and over the classic. */
@Serializable
data class SlideGameKey(val gameId: Long, val askToLeave: Boolean = false) : NavKey

/**
 * The Lattice's page (`:feature:lattice`, PLANNING.md §7.27), from its row on the start page; on a
 * [number] of its ladder, from that number's card in the Notebook (§7.16).
 */
@Serializable
data class LatticeKey(val number: Int? = null) : NavKey

/** A grid of the Lattice by its game's id, counted or a practice. */
@Serializable
data class LatticeGridKey(val gameId: Long) : NavKey

/**
 * The app's pages (Navigation 3). Each page's view models live as long as its entry on the back
 * stack; predictive back pops it. [firstRunDue] opens the first run, once, before the start page.
 *
 * [todayRequest] is a game whose daily of today a row of the home-screen card asked for (PLANNING.md
 * §8): it is opened at the player's level over the start page, whatever page was open, and
 * [onTodayRequestHandled] clears it, so it is opened once. During the first run it waits for the
 * run's end: the level is the run's to choose first, and no game is begun before it.
 */
@Composable
fun ThatsTheNumberRoot(
    firstRunDue: Boolean = false,
    todayRequest: GameKind? = null,
    onTodayRequestHandled: () -> Unit = {},
) {
    val backStack = rememberNavBackStack(if (firstRunDue) OnboardingKey else StartKey)
    val shell = hiltViewModel<ShellViewModel>()
    val inFirstRun = backStack.firstOrNull() == OnboardingKey
    LaunchedEffect(todayRequest, inFirstRun) {
        val kind = todayRequest ?: return@LaunchedEffect
        if (inFirstRun) return@LaunchedEffect
        val id = shell.openToday(kind)
        while (backStack.size > 1) backStack.removeLastOrNull()
        backStack.add(gameKey(kind, id))
        onTodayRequestHandled()
    }

    // The start page in place of everything above it: the guided game over ("Start playing").
    fun backToStart() {
        while (backStack.size > 1 && backStack.lastOrNull() != StartKey) backStack.removeLastOrNull()
    }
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
                entry<OnboardingKey> {
                    // The run done, the start page is the first page, and the guided game, when
                    // begun, stands over it: Back from it is the start page (PLANNING.md §4.17).
                    OnboardingRoute(
                        onDone = { guided ->
                            backStack.clear()
                            backStack.add(StartKey)
                            if (guided != null) backStack.add(TargetKey(guided))
                        },
                    )
                }
                entry<StartKey> {
                    // One page at a time: a second touch before the first has opened its page finds
                    // the start page no longer on top, and opens nothing.
                    fun open(key: NavKey) {
                        if (backStack.lastOrNull() == StartKey) backStack.add(key)
                    }
                    HomeRoute(
                        onOpenGame = { kind, id -> open(gameKey(kind, id)) },
                        onAskToLeave = { kind, id -> open(gameKey(kind, id, askToLeave = true)) },
                        onOpenNotebook = { open(NotebookKey) },
                        onOpenProgress = { open(ProgressKey) },
                        onOpenSettings = { open(SettingsKey) },
                        onOpenSlide = { open(SlideKey) },
                        onOpenLattice = { open(LatticeKey()) },
                    )
                }
                entry<SlideKey> {
                    SlidePageRoute(
                        onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
                        // One page at a time, as from the start page.
                        onOpen = { game ->
                            if (backStack.lastOrNull() == SlideKey) {
                                backStack.add(SlideGameKey(game.id, game.askToLeave))
                            }
                        },
                    )
                }
                entry<SlideGameKey> { key ->
                    SlideRoute(
                        gameId = key.gameId,
                        askToLeave = key.askToLeave,
                        onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
                        // The next game takes the finished one's place, so Back lands on Slide's page.
                        onNext = { next ->
                            val at = backStack.lastIndexOf(key)
                            if (at >= 0) backStack[at] = SlideGameKey(next.id, next.askToLeave)
                        },
                    )
                }
                entry<LatticeKey> { key ->
                    LatticePageRoute(
                        onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
                        // One page at a time, as from the start page.
                        onOpen = { id -> if (backStack.lastOrNull() == key) backStack.add(LatticeGridKey(id)) },
                        number = key.number,
                    )
                }
                entry<LatticeGridKey> { key ->
                    LatticeGridRoute(
                        gameId = key.gameId,
                        onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
                        // The next grid takes the solved one's place, so Back lands on the Lattice's page.
                        onNext = { id ->
                            val at = backStack.lastIndexOf(key)
                            if (at >= 0) backStack[at] = LatticeGridKey(id)
                        },
                    )
                }
                entry<NotebookKey> {
                    NotebookRoute(
                        onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
                        // Over the Notebook: Back from the grids is the number's card.
                        onOpenGrids = { if (backStack.lastOrNull() == NotebookKey) backStack.add(LatticeKey(it)) },
                    )
                }
                entry<ProgressKey> {
                    ProgressRoute(
                        onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
                        // One page at a time, as from the start page.
                        onOpenData = { if (backStack.lastOrNull() == ProgressKey) backStack.add(DataKey) },
                    )
                }
                entry<DataKey> {
                    DataRoute(onBack = { if (backStack.size > 1) backStack.removeLastOrNull() })
                }
                entry<SettingsKey> {
                    // One page at a time, as from the start page.
                    fun open(key: NavKey) {
                        if (backStack.lastOrNull() == SettingsKey) backStack.add(key)
                    }
                    SettingsRoute(
                        onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
                        onOpenData = { open(DataKey) },
                        onOpenLicences = { open(LicencesKey) },
                        // The guided game over Settings: Back from it is Settings, and "Start
                        // playing" the start page (PLANNING.md §4.17).
                        onPlayGuided = { id -> open(TargetKey(id)) },
                    )
                }
                entry<LicencesKey> {
                    LicencesScreen(onBack = { if (backStack.size > 1) backStack.removeLastOrNull() })
                }
                entry<TargetKey> { key ->
                    TargetRoute(
                        gameId = key.gameId,
                        askToLeave = key.askToLeave,
                        // Back from a game is back to the start page, never out of the app.
                        onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
                        // The game begun from the end card takes the finished one's place, so Back
                        // lands where the finished one was opened from (PLANNING.md §7.5).
                        onNext = { next ->
                            val at = backStack.lastIndexOf(key)
                            if (at >= 0) backStack[at] = TargetKey(next.id, next.askToLeave)
                        },
                        onStartPlaying = { backToStart() },
                    )
                }
                entry<RiddleKey> { key ->
                    RiddleRoute(
                        gameId = key.gameId,
                        askToLeave = key.askToLeave,
                        onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
                        onNext = { next ->
                            val at = backStack.lastIndexOf(key)
                            if (at >= 0) backStack[at] = RiddleKey(next.id, next.askToLeave)
                        },
                    )
                }
            },
        )
    }
}

/** A game's page by its kind; [askToLeave] when it opens asking whether to leave it. */
private fun gameKey(kind: GameKind, id: Long, askToLeave: Boolean = false): NavKey = when (kind) {
    GameKind.TARGET -> TargetKey(id, askToLeave)
    GameKind.RIDDLE -> RiddleKey(id, askToLeave)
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
