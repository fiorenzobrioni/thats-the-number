package com.callbackdev.thatsthenumber.core.domain.slide

import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.SlideState
import com.callbackdev.thatsthenumber.core.model.SlideStatus

/** How a game of Slide's day stands (PLANNING.md §7.11, §7.24). */
enum class SlideStanding {
    /** Never opened, or opened with no push: it is still to play, as a daily with no move is. */
    WAITING,
    UNDER_WAY,
    WON,

    /** Make the 256 blocked before it; a puzzle's way seen. */
    LOST,
    ;

    companion object {
        /** How [game] stands; null is a game never begun. */
        fun of(game: SlideState?): SlideStanding = when {
            game == null -> WAITING
            game.status == SlideStatus.WON -> WON
            game.status.finished -> LOST
            game.moves > 0 -> UNDER_WAY
            else -> WAITING
        }
    }
}

/**
 * Slide's day (PLANNING.md §4.10): Make the 256, three Problems and three Quotients boards, from its
 * counted [games] that were begun. One rule for the start page's card and for Slide's own page.
 */
data class SlideDay(val games: List<SlideState>) {
    /** Make the 256, if it was begun. */
    val make: SlideState? get() = games.firstOrNull { it.setup.mode == SlideMode.DAY }

    /** The day's Problem or board at [level], if it was begun. */
    fun puzzle(mode: SlideMode, level: Level): SlideState? =
        games.firstOrNull { it.setup.mode == mode && it.setup.level == level }

    /**
     * How many of the day's [PUZZLES] are over, won or not, a way seen too (Open 83): the others are
     * still to play.
     */
    val over: Int get() = games.count { it.status.finished }

    /**
     * The day's nearest level of [mode] still to play after the one [played]: the levels above it, the
     * nearest first, then those below; null when none is left. Only a level the day can still open is
     * offered ([open]): of a day that is past, those it began.
     */
    fun nearestToPlay(mode: SlideMode, played: Level, open: Collection<Level> = Level.entries): Level? =
        (Level.entries.filter { it > played } + Level.entries.filter { it < played }.reversed())
            .firstOrNull { it in open && puzzle(mode, it)?.status?.finished != true }

    companion object {
        /** What a day of Slide's holds: Make the 256, and a Problem and a Quotients board at each level. */
        val PUZZLES: Int = 1 + SlideMode.entries.count { it.leveled } * Level.entries.size
    }
}
