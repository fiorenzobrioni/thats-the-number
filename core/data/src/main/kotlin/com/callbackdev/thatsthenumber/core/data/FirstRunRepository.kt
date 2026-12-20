package com.callbackdev.thatsthenumber.core.data

import com.callbackdev.thatsthenumber.core.domain.game.FirstRun
import com.callbackdev.thatsthenumber.core.model.GameKind
import javax.inject.Inject

/**
 * What a phone meets once (PLANNING.md §4.17): the first run's gate, whether the app opens on it;
 * and the first Riddle's lines, whether a Riddle says its rules as it is played. A phone that holds
 * a game and no word of the first run is past it, and the word is written then, so an update over a
 * version that had no first run never shows it, and nothing has to ask twice; a phone that has
 * played a Riddle to its end is past the lines in the same way.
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

    /**
     * Whether a Riddle opened now says its lines: the player's first, until one Riddle has ended.
     * A phone with a Riddle over and no word of the lines (one of 0.20.0) is past them, and the
     * word is written then.
     */
    suspend fun riddleLinesDue(): Boolean {
        if (settings.current().riddleLessonsDone) return false
        if (!games.hasEnded(GameKind.RIDDLE)) return true
        settings.setRiddleLessonsDone()
        return false
    }

    /** The first Riddle over, won or lost: the lines are said no more. */
    suspend fun riddleLinesDone() = settings.setRiddleLessonsDone()
}
