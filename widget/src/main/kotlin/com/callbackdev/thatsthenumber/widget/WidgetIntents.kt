package com.callbackdev.thatsthenumber.widget

import android.content.Context
import android.content.Intent
import com.callbackdev.thatsthenumber.core.data.TodayDoor
import com.callbackdev.thatsthenumber.core.model.GameKind

/**
 * The doors a card's touches open (PLANNING.md §8): a game's row, that game of today at the player's
 * level; the rest of the card, the start page.
 */
internal object WidgetIntents {
    /** The app, by the launcher's own intent: a touch brings back its task rather than a second one. */
    fun openApp(context: Context): Intent? = context.packageManager.getLaunchIntentForPackage(context.packageName)

    fun today(context: Context, kind: GameKind): Intent? = TodayDoor.intent(context, kind)
}
