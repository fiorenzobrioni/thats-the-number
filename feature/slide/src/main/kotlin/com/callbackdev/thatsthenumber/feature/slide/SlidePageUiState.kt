package com.callbackdev.thatsthenumber.feature.slide

import androidx.compose.runtime.Immutable
import com.callbackdev.thatsthenumber.core.domain.daily.Dailies
import com.callbackdev.thatsthenumber.core.domain.slide.SlideDay
import com.callbackdev.thatsthenumber.core.domain.slide.SlideGames
import com.callbackdev.thatsthenumber.core.domain.slide.SlideStanding
import com.callbackdev.thatsthenumber.core.domain.slide.of
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.QuotientsBoard
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.SlideProblem
import com.callbackdev.thatsthenumber.core.model.SlideRecord
import com.callbackdev.thatsthenumber.core.model.SlideRecords
import com.callbackdev.thatsthenumber.core.model.SlideState
import com.callbackdev.thatsthenumber.core.model.UserSettings
import java.time.LocalDate

/**
 * Slide's page (PLANNING.md §7.24), whole and immutable: Make the 256, the Problems, Quotients and
 * the classic, each how it stands. Made by [of] from what is kept, so a test draws any moment of it
 * without a database.
 *
 * @property date the day the page shows, which a touch opens its games of.
 * @property make Make the 256; null on a date before the first daily, which has no game of the day.
 */
@Immutable
data class SlidePageUiState(
    val date: LocalDate,
    val make: MakeUi?,
    val problems: PuzzlesUi,
    val quotients: PuzzlesUi,
    val classic: ClassicUi,
) {
    companion object {
        /**
         * The page on [date].
         *
         * @param day the day's counted games that were begun.
         * @param underWay the games of no day under way, by their mode.
         * @param counted every counted game, for the classic's records.
         */
        fun of(
            date: LocalDate,
            day: SlideDay = SlideDay(emptyList()),
            underWay: Map<SlideMode, SlideState> = emptyMap(),
            counted: Collection<SlideRecord> = emptyList(),
            settings: UserSettings = UserSettings(),
        ): SlidePageUiState {
            val playable = Dailies.has(date)
            fun puzzles(mode: SlideMode) = PuzzlesUi(
                mode = mode,
                rows = if (playable) Level.entries.map { PuzzleRowUi.of(mode, it, date, day) } else emptyList(),
                level = settings.level(mode),
                // A free one begun and never played is not under way: "Another one" draws it again.
                underWay = underWay[mode]?.takeIf { it.moves > 0 }?.let { game ->
                    game.setup.level?.let { FreePuzzleUi(it, game.moves) }
                },
            )
            val records = SlideRecords.of(counted).classic
            return SlidePageUiState(
                date = date,
                make = if (playable) MakeUi.of(Dailies.number(date), day.make) else null,
                problems = puzzles(SlideMode.PROBLEM),
                quotients = puzzles(SlideMode.QUOTIENTS),
                classic = ClassicUi(
                    bestScore = records.bestScore,
                    highest = records.highest,
                    underWay = underWay[SlideMode.CLASSIC]?.takeIf { it.moves > 0 }?.score,
                ),
            )
        }
    }
}

/** Make the 256's card: the day's [number], how it stands, its pushes and its highest tile. */
@Immutable
data class MakeUi(val number: Int, val standing: SlideStanding, val moves: Int, val highest: Int) {
    companion object {
        fun of(number: Int, game: SlideState?) =
            MakeUi(number, SlideStanding.of(game), game?.moves ?: 0, game?.top ?: 0)
    }
}

/**
 * The Problems' card, or Quotients': the day's three, the [level] a free one is drawn at, and the
 * free one [underWay] with a push, if there is one.
 */
@Immutable
data class PuzzlesUi(val mode: SlideMode, val rows: List<PuzzleRowUi>, val level: Level, val underWay: FreePuzzleUi?)

/** A free Problem or board under way: its level and its pushes. */
@Immutable
data class FreePuzzleUi(val level: Level, val moves: Int)

/**
 * One of the day's three of a mode: what it asks (its [fewest] pushes; a Problem's [allowed], or a
 * board's [tiles]) and how it stands, in [moves].
 */
@Immutable
data class PuzzleRowUi(
    val mode: SlideMode,
    val level: Level,
    val standing: SlideStanding,
    val moves: Int,
    val fewest: Int,
    val allowed: Int,
    val tiles: Int,
) {
    companion object {
        /** [mode]'s puzzle of [date] at [level]: the one kept when it was begun, else the day's own. */
        fun of(mode: SlideMode, level: Level, date: LocalDate, day: SlideDay): PuzzleRowUi {
            val game = day.puzzle(mode, level)
            val puzzle = game?.setup?.puzzle ?: SlideGames.daily(mode, level, date).puzzle
            return PuzzleRowUi(
                mode = mode,
                level = level,
                standing = SlideStanding.of(game),
                moves = game?.moves ?: 0,
                fewest = (puzzle as? SlideProblem)?.fewest ?: (puzzle as? QuotientsBoard)?.fewest ?: 0,
                allowed = (puzzle as? SlideProblem)?.allowed ?: 0,
                tiles = (puzzle as? QuotientsBoard)?.board?.tiles ?: 0,
            )
        }
    }
}

/** The classic's card: its records, null with no game over, and the score of the one [underWay] with a push. */
@Immutable
data class ClassicUi(val bestScore: Int?, val highest: Int?, val underWay: Int?)
