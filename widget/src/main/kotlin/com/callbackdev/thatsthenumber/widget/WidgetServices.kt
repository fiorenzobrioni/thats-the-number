package com.callbackdev.thatsthenumber.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.os.Build
import androidx.collection.intSetOf
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.glance.appwidget.GlanceAppWidgetManager
import com.callbackdev.thatsthenumber.core.data.DayTicker
import com.callbackdev.thatsthenumber.core.data.GameRepository
import com.callbackdev.thatsthenumber.core.data.HomeScreenCards
import com.callbackdev.thatsthenumber.core.data.SettingsRepository
import com.callbackdev.thatsthenumber.core.domain.card.TodayCard
import com.callbackdev.thatsthenumber.core.domain.daily.Dailies
import com.callbackdev.thatsthenumber.core.model.AppPalette
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The app's side of the refresh (PLANNING.md §8, pushed, never polled): a change of what the card
 * draws (a game of today begun, a move that changes its row, a game ended, a streak, the player's
 * level, the dress), once its write is committed, redraws the cards at once, whatever wrote it: a
 * game's page, a restore, Settings. Only with a card on a home screen, and only for a change the card
 * shows: a move in a free game, or in a daily at another level, redraws nothing. Nothing runs on a
 * timer, and the listener costs nothing until something is written.
 */
@Singleton
class WidgetUpdater
@Inject
constructor(
    @ApplicationContext private val context: Context,
    private val games: GameRepository,
    private val settings: SettingsRepository,
    private val ticker: DayTicker,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    /** What the card draws, and nothing else: today's rows and streaks, and the dress. */
    internal data class Drawn(val today: TodayCard?, val palette: AppPalette)

    /** What the card would draw now, as it changes; the date read again at midnight. */
    @OptIn(ExperimentalCoroutinesApi::class)
    internal fun drawn(): Flow<Drawn> = ticker.dates.flatMapLatest { date ->
        combine(
            games.dailies(date),
            games.counted(Dailies.FIRST, date),
            settings.settings,
        ) { todays, counted, current -> Drawn(todayCardOf(date, current, todays, counted), current.palette) }
    }

    /** A tick each time what the card draws changes, after what it drew first: each one a redraw. */
    internal fun redraws(): Flow<Unit> = drawn().distinctUntilChanged().drop(1).map { }

    /** From the Application: listens for as long as the process lives. */
    fun start() {
        scope.launch {
            redraws().conflate().collect { redraw() }
        }
    }

    /** The interface's language changed under a running app (the per-app picker): new words. */
    fun languageChanged() {
        scope.launch { redraw() }
    }

    private suspend fun redraw() {
        if (HomeCards.hasCards(context)) runCatching { HomeCards.updateAll(context) }
    }
}

/** The pin request (PLANNING.md §8), for Settings. */
@Singleton
class PinnedCards @Inject constructor(@ApplicationContext private val context: Context) : HomeScreenCards {
    private val manager: AppWidgetManager? get() = runCatching { AppWidgetManager.getInstance(context) }.getOrNull()

    override fun canPin(): Boolean = manager?.isRequestPinAppWidgetSupported == true

    override fun pin(): Boolean = runCatching {
        manager?.requestPinAppWidget(HomeCards.provider(context), null, null) == true
    }.getOrDefault(false)

    override fun placed(): Boolean = HomeCards.hasCards(context)
}

@Module
@InstallIn(SingletonComponent::class)
internal abstract class WidgetModule {
    @Binds
    abstract fun homeScreenCards(pins: PinnedCards): HomeScreenCards
}

/**
 * The picker's generated preview (Android 15+): the real card, drawn from [WidgetSamples] by
 * `providePreview`, published once per app version. The platform rate-limits the call, and a
 * preview only changes when the app does, so the version it was published for is remembered; a
 * refused call is tried again at the next start. Below Android 15 the static `previewLayout` is what
 * the picker shows.
 */
object WidgetPreviews {
    suspend fun publishIfNeeded(context: Context, appVersion: Long) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) return
        val store = context.widgetLookDataStore
        if (store.data.first()[PublishedFor] == appVersion) return
        val categories = intSetOf(AppWidgetProviderInfo.WIDGET_CATEGORY_HOME_SCREEN)
        // Bounded: this runs at every app start until it succeeds, and nothing is worth a coroutine
        // left hanging on the launcher's side of a binder call.
        val result = runCatching {
            withTimeoutOrNull(PUBLISH_TIMEOUT_MILLIS) {
                GlanceAppWidgetManager(context).setWidgetPreviews(TodayCardReceiver::class, categories)
            }
        }
            .onFailure { logWidgetFailure("Publishing the picker preview failed", it) }
            .getOrNull()
        if (result == GlanceAppWidgetManager.SET_WIDGET_PREVIEWS_RESULT_SUCCESS) {
            store.edit { it[PublishedFor] = appVersion }
        }
    }

    private val PublishedFor = longPreferencesKey("previews_published_for")
    private const val PUBLISH_TIMEOUT_MILLIS = 30_000L
}
