package com.callbackdev.thatsthenumber

import android.app.Application
import android.content.res.Configuration
import com.callbackdev.thatsthenumber.widget.WidgetPreviews
import com.callbackdev.thatsthenumber.widget.WidgetUpdater
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * The application: Hilt's graph root. Nothing ever runs on a timer: the game has no service and no
 * background work of its own (PLANNING.md §9). It starts one listener, idle until something is
 * written: the home-screen card's, which redraws a placed card when a move changes what it shows
 * (PLANNING.md §8). The card's picker preview is published once a version.
 */
@HiltAndroidApp
class ThatsTheNumberApplication : Application() {
    @Inject lateinit var cards: WidgetUpdater

    private var locales: String? = null

    override fun onCreate() {
        super.onCreate()
        cards.start()
        locales = resources.configuration.locales.toLanguageTags()
        CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
            runCatching {
                val version = packageManager.getPackageInfo(packageName, 0).longVersionCode
                WidgetPreviews.publishIfNeeded(this@ThatsTheNumberApplication, version)
            }
        }
    }

    /**
     * The interface's language changed while the app runs (the per-app page): the card speaks it at
     * once, not at its next move.
     */
    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        val now = newConfig.locales.toLanguageTags()
        if (now != locales) {
            locales = now
            cards.languageChanged()
        }
    }
}
