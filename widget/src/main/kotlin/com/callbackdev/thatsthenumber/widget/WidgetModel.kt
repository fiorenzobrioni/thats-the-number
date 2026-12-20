package com.callbackdev.thatsthenumber.widget

import android.util.Log
import com.callbackdev.thatsthenumber.core.data.GameRepository
import com.callbackdev.thatsthenumber.core.data.SavedGame
import com.callbackdev.thatsthenumber.core.data.SettingsRepository
import com.callbackdev.thatsthenumber.core.domain.card.TodayCard
import com.callbackdev.thatsthenumber.core.domain.card.TodayCards
import com.callbackdev.thatsthenumber.core.domain.daily.CountedGame
import com.callbackdev.thatsthenumber.core.domain.daily.Dailies
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.domain.daily.DayGame
import com.callbackdev.thatsthenumber.core.model.AppPalette
import com.callbackdev.thatsthenumber.core.model.UserSettings
import com.callbackdev.thatsthenumber.core.model.WidgetLook
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeout
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Provider
import javax.inject.Singleton

/**
 * What the card knows when it draws: today's two rows and the streaks ([TodayCard]), read at render
 * time from the games, the settings and the date (PLANNING.md §4.18: a card never shows a day that
 * has ended), and the dress it is drawn in.
 *
 * @property today null when the games could not be read (an error, or a read that did not finish in
 *   time): said, not waited on.
 */
data class WidgetModel(val look: WidgetLook, val palette: AppPalette, val today: TodayCard?) {
    companion object {
        /** A card that says it could not read the games, in the default dress. */
        fun unavailable(): WidgetModel = WidgetModel(WidgetLook(), UserSettings().palette, today = null)
    }
}

/**
 * Today's card from what is kept (PLANNING.md §4.18): the date's counted games begun, the counted
 * games a streak can reach, and the player's levels, read by the start page's one rule
 * ([TodayCards]). Null on a date before the first daily, which has none.
 */
internal fun todayCardOf(
    date: LocalDate,
    settings: UserSettings,
    todays: Collection<SavedGame>,
    counted: Collection<CountedGame>,
): TodayCard? = TodayCards.of(date, settings, todays.map { DayGame(it.state, it.startedOn) }, counted)

/** Reads a [WidgetModel]: the games, the settings, the card's look and today's date. */
@Singleton
class WidgetModelLoader
@Inject
constructor(
    private val games: GameRepository,
    private val settings: SettingsRepository,
    private val looks: WidgetLookStore,
    private val calendar: Provider<DailyCalendar>,
) {
    /**
     * [appWidgetId]'s model, in its stored look, or in [chosen]: the settings page's, which reads the
     * card's day with a choice not yet saved.
     */
    suspend fun load(appWidgetId: Int, chosen: WidgetLook? = null): WidgetModel {
        val current = settings.current()
        val look = chosen ?: looks.lookFor(appWidgetId)
        val date = calendar.get().today()
        val today = if (Dailies.has(date)) {
            todayCardOf(date, current, games.dailies(date).first(), games.counted(Dailies.FIRST, date).first())
        } else {
            null
        }
        return WidgetModel(look = look, palette = current.palette, today = today)
    }

    /**
     * [load] for a card that is waiting to be drawn: never longer than [LOAD_TIMEOUT_MILLIS] and
     * never an exception, because Glance shows its loading spinner until `provideContent` is reached
     * and a card stuck on it says nothing to anybody. A failure is logged under [TAG] and drawn as a
     * card that says the games could not be read; the next redraw tries again.
     */
    suspend fun loadForCard(appWidgetId: Int): WidgetModel =
        guardedLoad(LOAD_TIMEOUT_MILLIS, "card $appWidgetId") { load(appWidgetId) }

    companion object {
        /** The log tag of everything the card reports: `adb logcat -s ThatsTheNumberCard`. */
        const val TAG: String = "ThatsTheNumberCard"

        /** A read is a few queries on the phone's own storage; ten seconds is something wrong. */
        const val LOAD_TIMEOUT_MILLIS: Long = 10_000L
    }
}

/**
 * [load], bounded by [timeoutMillis] and never throwing but for cancellation: a failure is logged as
 * [what] and becomes [WidgetModel.unavailable]. Split off the loader so a test can pin it.
 */
internal suspend fun guardedLoad(timeoutMillis: Long, what: String, load: suspend () -> WidgetModel): WidgetModel =
    try {
        withTimeout(timeoutMillis) { load() }
    } catch (e: TimeoutCancellationException) {
        logWidgetFailure("Reading the games for $what took over $timeoutMillis ms", e)
        WidgetModel.unavailable()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        logWidgetFailure("Reading the games for $what failed", e)
        WidgetModel.unavailable()
    }

/** A failure, in the log; quiet on a JVM without Android's log, where the tests run. */
internal fun logWidgetFailure(message: String, error: Throwable) {
    runCatching { Log.w(WidgetModelLoader.TAG, message, error) }
}

/** A line of what the card did, for `adb logcat -s ThatsTheNumberCard`. */
internal fun logWidget(message: String) {
    runCatching { Log.i(WidgetModelLoader.TAG, message) }
}
