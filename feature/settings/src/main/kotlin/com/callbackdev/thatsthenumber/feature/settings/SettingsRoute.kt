package com.callbackdev.thatsthenumber.feature.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * Settings on screen, from its view model. The page reads what only the system knows (the app's
 * version) and opens the pages outside the app (PLANNING.md §10): the system's per-app language
 * page, and the licence's text and the source code in the phone's browser, through an intent,
 * nothing asked; and asks the launcher to place the home-screen card. [onPlayGuided] opens the guided
 * game by its id.
 */
@Composable
fun SettingsRoute(
    onBack: () -> Unit,
    onOpenData: () -> Unit,
    onOpenLicences: () -> Unit,
    onPlayGuided: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel = hiltViewModel<SettingsViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var homeCard by remember { mutableStateOf(viewModel.homeCard()) }
    // Back from the system's pages (the language, the launcher's question about the card), read again.
    LifecycleResumeEffect(Unit) {
        homeCard = viewModel.homeCard()
        onPauseOrDispose {}
    }
    val current = state ?: return
    val version = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull().orEmpty()
    }
    val actions = remember(viewModel) {
        SettingsActions(
            level = viewModel::setLevel,
            slideLevel = viewModel::setLevel,
            latticeNotes = viewModel::setLatticeNotes,
            appLanguage = { context.openOutside(SettingsIntents.appLanguage(context)) },
            sound = viewModel::setSound,
            haptics = viewModel::setHaptics,
            motion = viewModel::setMotion,
            theme = viewModel::setTheme,
            palette = viewModel::setPalette,
            font = viewModel::setFont,
            playGuided = { viewModel.playGuided(onPlayGuided) },
            data = onOpenData,
            licences = onOpenLicences,
            openLink = { url -> context.openOutside(SettingsIntents.browser(url)) },
            addCard = viewModel::addCard,
        )
    }
    SettingsScreen(
        settings = current,
        onBack = onBack,
        actions = actions,
        version = version,
        modifier = modifier,
        homeCard = homeCard,
    )
}

/** The intents of the pages outside the app (PLANNING.md §7.22, §10). */
internal object SettingsIntents {
    /** The system's per-app language page for this app (the family's way: the phone keeps the choice). */
    fun appLanguage(context: Context): Intent =
        Intent(Settings.ACTION_APP_LOCALE_SETTINGS).setData(Uri.fromParts("package", context.packageName, null))

    /** A page on the web, in the phone's browser: the app itself has no internet. */
    fun browser(url: String): Intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
}

/** A page outside the app, if the phone has one to open it: no browser is no crash. */
private fun Context.openOutside(intent: Intent) {
    runCatching { startActivity(intent) }
}
