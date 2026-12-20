package com.callbackdev.thatsthenumber.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.os.SystemClock
import android.util.Log
import androidx.glance.appwidget.GlanceAppWidgetManager
import com.callbackdev.thatsthenumber.core.model.WidgetLook
import com.callbackdev.thatsthenumber.widget.refresh.MidnightAlarm
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.withContext

/**
 * The cards «Today's numbers» on the home screens (PLANNING.md §8): whether one is placed, whether an
 * id is one of them, and how to redraw them. Redraws go by the system's own mapping of ids to the
 * provider, and always through [WidgetRefresh] first, because `update()` alone wakes a live session
 * without reloading it.
 */
object HomeCards {
    /** The card's provider, for a pin request. */
    fun provider(context: Context): ComponentName = ComponentName(context, TodayCardReceiver::class.java)

    private fun ids(context: Context): IntArray {
        val manager = runCatching { AppWidgetManager.getInstance(context) }.getOrNull() ?: return IntArray(0)
        return runCatching { manager.getAppWidgetIds(provider(context)) }.getOrNull() ?: IntArray(0)
    }

    /** Whether a card is on a home screen. */
    fun hasCards(context: Context): Boolean = ids(context).isNotEmpty()

    /** Whether [appWidgetId] is one of the app's cards. */
    fun isCard(context: Context, appWidgetId: Int): Boolean {
        val name = runCatching {
            AppWidgetManager.getInstance(context).getAppWidgetInfo(appWidgetId)?.provider?.className
        }.getOrNull()
        return name == TodayCardReceiver::class.java.name
    }

    /** Every placed card, with a fresh model. */
    suspend fun updateAll(context: Context) {
        update(context) { true }
    }

    /** One card, with a fresh model: its settings page's «apply now». */
    suspend fun updateOne(context: Context, appWidgetId: Int) {
        update(context) { it == appWidgetId }
    }

    private val fromSettings = SettingsWork(CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate))

    /**
     * A look chosen in a card's settings: saved, then the card redrawn with it, whatever becomes of
     * the page that chose it ([SettingsWork]).
     */
    fun applyLook(context: Context, appWidgetId: Int, look: WidgetLook) {
        val app = context.applicationContext
        fromSettings.apply(
            save = { app.widgetEntryPoint().looks().set(appWidgetId, look) },
            repaint = { redrawFromSettings(app, appWidgetId) },
        )
    }

    /**
     * The card redrawn once more as its settings close, after every choice still on its way: each
     * choice redraws by itself, and this is what is left to count on if one of those did not get
     * through. The card on the home screen is then the one the settings showed last.
     */
    fun settle(context: Context, appWidgetId: Int) {
        val app = context.applicationContext
        fromSettings.settle { redrawFromSettings(app, appWidgetId) }
    }

    /**
     * Off the main thread, as every other redraw is: asking which cards are placed is a call to the
     * system, and the settings ask as the player leaves, in the middle of the way out.
     */
    private suspend fun redrawFromSettings(app: Context, appWidgetId: Int) {
        withContext(Dispatchers.Default) { runCatching { updateOne(app, appWidgetId) } }
    }

    /**
     * Every placed card, with a fresh model, and the caller kept until they are drawn (never longer
     * than [timeoutMillis]): a receiver holds the process awake for exactly the redraw it asked for
     * ([WidgetRefresh]). [why] names it in the log.
     */
    suspend fun redrawAll(context: Context, why: String, timeoutMillis: Long) {
        val started = SystemClock.elapsedRealtime()
        val (revision, ids) = update(context) { true }
        val drawn = WidgetRefresh.awaitDrawn(ids, revision, timeoutMillis)
        val took = SystemClock.elapsedRealtime() - started
        val line = if (drawn) {
            "$why: ${ids.size} card(s) drawn in $took ms"
        } else {
            "$why: not every card drawn in $timeoutMillis ms"
        }
        logWidget(line)
    }

    /** The revision the cards will reload at, and the cards asked to. */
    private suspend fun update(context: Context, which: (Int) -> Boolean): Pair<Long, List<Int>> {
        val revision = WidgetRefresh.invalidate()
        val glance = GlanceAppWidgetManager(context)
        val widget = TodayCardWidget()
        val updated = mutableListOf<Int>()
        ids(context).filter(which).forEach { id ->
            runCatching { widget.update(context, glance.getGlanceIdBy(id)) }
                .onSuccess { updated += id }
                .onFailure { logWidgetFailure("Updating card $id failed", it) }
        }
        return revision to updated
    }
}

/** What Glance's classes, which Hilt does not build, need from the graph. */
@EntryPoint
@InstallIn(SingletonComponent::class)
internal interface WidgetEntryPoint {
    fun loader(): WidgetModelLoader

    fun looks(): WidgetLookStore

    fun midnight(): MidnightAlarm
}

internal fun Context.widgetEntryPoint(): WidgetEntryPoint =
    EntryPointAccessors.fromApplication(applicationContext, WidgetEntryPoint::class.java)

/**
 * Where one card's model comes from, for its `provideGlance`: the loader when the graph can hand one
 * over, and otherwise a card that says the games could not be read. Either way the card reaches
 * `provideContent`: Glance keeps its loading spinner on screen until it does. After each read the
 * midnight alarm is armed (PLANNING.md §8): the next redraw a card needs by itself.
 */
internal class CardModels(context: Context, private val appWidgetId: Int) {
    private val entry: WidgetEntryPoint? = try {
        context.widgetEntryPoint()
    } catch (e: Exception) {
        Log.e(WidgetModelLoader.TAG, "No model loader for card $appWidgetId", e)
        null
    }

    suspend fun load(): WidgetModel {
        val model = entry?.loader()?.loadForCard(appWidgetId) ?: WidgetModel.unavailable()
        runCatching { entry?.midnight()?.arm() }
        return model
    }
}
