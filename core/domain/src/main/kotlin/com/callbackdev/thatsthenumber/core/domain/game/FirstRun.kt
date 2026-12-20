package com.callbackdev.thatsthenumber.core.domain.game

import com.callbackdev.thatsthenumber.core.model.UserSettings

/**
 * Whether the first run is behind a phone (PLANNING.md §4.17): seen or skipped there, or, with no
 * word of it kept, a phone that already holds a game. So a phone that had the app before the first
 * run existed (0.10.0 and 0.20.0) never meets it on an update.
 */
object FirstRun {
    fun done(settings: UserSettings, hasGames: Boolean): Boolean = settings.firstRunDone || hasGames
}
