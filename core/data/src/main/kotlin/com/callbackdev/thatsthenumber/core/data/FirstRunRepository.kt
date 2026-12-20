package com.callbackdev.thatsthenumber.core.data

import com.callbackdev.thatsthenumber.core.domain.game.FirstRun
import javax.inject.Inject

/**
 * The first run's gate (PLANNING.md §4.17): whether the app opens on it, once. A phone that holds a
 * game and no word of the first run is past it, and the word is written then, so an update over a
 * version that had no first run never shows it, and nothing has to ask twice.
 */
class FirstRunRepository @Inject constructor(
    private val settings: SettingsRepository,
    private val games: GameRepository,
) {
    /** Whether the first run is still to show. */
    suspend fun due(): Boolean {
        val current = settings.current()
        if (current.firstRunDone) return false
        if (!FirstRun.done(current, games.hasGames())) return true
        settings.setFirstRunDone()
        return false
    }

    /** The first run seen or skipped: the guided game begun, or "I know how to play". */
    suspend fun done() = settings.setFirstRunDone()
}
