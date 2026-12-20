package com.callbackdev.thatsthenumber.core.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.callbackdev.thatsthenumber.core.model.GameKind

/**
 * The one door into a game of today (PLANNING.md §8): a row of the home-screen card opens the game by
 * it, and the app reads it back ([kindOf]) and opens that game of today at the player's level, over
 * the start page. Named here, where the card and the app can both see it.
 */
object TodayDoor {
    /** The game whose daily to open, its stored name ("target"). */
    const val EXTRA_TODAY_GAME: String = "com.callbackdev.thatsthenumber.extra.TODAY_GAME"

    /**
     * The app, by the launcher's own intent (a touch brings back its task rather than a second one),
     * asked for [kind]'s game of today. Each game's intent carries its own data, so the card's two
     * rows are two pending intents, never one.
     */
    fun intent(context: Context, kind: GameKind): Intent? =
        context.packageManager.getLaunchIntentForPackage(context.packageName)
            ?.setAction(Intent.ACTION_VIEW)
            ?.setData(Uri.Builder().scheme("thatsthenumber").authority("today").appendPath(Stored.of(kind)).build())
            ?.putExtra(EXTRA_TODAY_GAME, Stored.of(kind))

    /** The game an intent asks for, if it is one of these; a name this version does not know asks for none. */
    fun kindOf(intent: Intent?): GameKind? =
        intent?.getStringExtra(EXTRA_TODAY_GAME)?.let { name -> runCatching { Stored.kind(name) }.getOrNull() }
}

/**
 * The home-screen card, as Settings reaches it (PLANNING.md §8, the pin request): bound by `:widget`,
 * which the feature modules cannot see.
 */
interface HomeScreenCards {
    /** Whether the launcher takes a pin request. */
    fun canPin(): Boolean

    /** Asks the launcher to place the card; whether it took the request. */
    fun pin(): Boolean

    /** Whether a card is on a home screen now. */
    fun placed(): Boolean
}
