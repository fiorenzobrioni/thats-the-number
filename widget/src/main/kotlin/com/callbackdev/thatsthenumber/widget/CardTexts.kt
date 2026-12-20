package com.callbackdev.thatsthenumber.widget

import android.content.Context
import android.text.format.DateFormat
import com.callbackdev.thatsthenumber.core.designsystem.words.gameName
import com.callbackdev.thatsthenumber.core.designsystem.words.levelName
import com.callbackdev.thatsthenumber.core.domain.card.CardWords
import com.callbackdev.thatsthenumber.core.domain.card.TodayCard
import com.callbackdev.thatsthenumber.core.domain.daily.DayResult
import com.callbackdev.thatsthenumber.core.domain.daily.DayRow
import com.callbackdev.thatsthenumber.core.model.GameKind
import java.time.format.DateTimeFormatter

/**
 * Every word the card says (PLANNING.md §8), in the interface's language (the context Glance composes
 * with), and their widths in the launcher's face ([measured]), for
 * [com.callbackdev.thatsthenumber.core.domain.card.CardFit] to decide what fits. Capitals are drawn
 * ([eyebrow]), never written in a string, and TalkBack is given the words ([eyebrowWords]). No number
 * of the day is among them: neither a target nor a number found (Open 63).
 */
internal class CardTexts(private val context: Context, val today: TodayCard) {
    private val locale = context.widgetLocale()

    fun name(kind: GameKind): String = context.getString(gameName(kind))

    /** A game's initial in the interface's language, where its name does not fit. */
    fun initial(kind: GameKind): String = context.getString(
        when (kind) {
            GameKind.TARGET -> R.string.widget_initial_target
            GameKind.RIDDLE -> R.string.widget_initial_riddle
        },
    )

    /** The level the row says, the player's: "Intermediate". */
    fun level(row: DayRow): String = context.getString(levelName(row.level))

    /** How the game stands, as the start page says it (§7.9): "Found with help", "Under way · 2 of 5". */
    fun standing(row: DayRow): String = when (row.result) {
        DayResult.WON -> context.getString(
            if (row.helped) R.string.widget_row_found_help else R.string.widget_row_found,
        )

        DayResult.LOST -> context.getString(R.string.widget_row_missed)

        DayResult.UNDER_WAY -> when (row.kind) {
            GameKind.TARGET -> context.resources.getQuantityString(R.plurals.widget_row_steps, row.moves, row.moves)
            GameKind.RIDDLE -> context.getString(R.string.widget_row_of, row.moves, row.attempts)
        }

        DayResult.NOT_PLAYED -> context.getString(R.string.widget_row_to_play)
    }

    /** What TalkBack reads for a row, which opens its game: "Target, Intermediate: found with help." */
    fun rowDescription(row: DayRow): String {
        val said = when (row.result) {
            DayResult.WON -> context.getString(
                if (row.helped) R.string.widget_said_found_help else R.string.widget_said_found,
            )

            DayResult.LOST -> context.getString(R.string.widget_said_missed)

            DayResult.UNDER_WAY -> when (row.kind) {
                GameKind.TARGET -> context.resources.getQuantityString(
                    R.plurals.widget_said_steps,
                    row.moves,
                    row.moves,
                )

                GameKind.RIDDLE -> context.resources.getQuantityString(
                    R.plurals.widget_said_of,
                    row.moves,
                    row.moves,
                    row.attempts,
                )
            }

            DayResult.NOT_PLAYED -> context.getString(R.string.widget_said_to_play)
        }
        return context.getString(R.string.widget_row_said, name(row.kind), level(row), said)
    }

    val eyebrowWords: String = context.getString(R.string.widget_eyebrow, today.number)
    val eyebrow: String = eyebrowWords.uppercase(locale)
    val eyebrowShort: String = context.getString(R.string.widget_eyebrow_short, today.number)

    /** "Wednesday 30 December", "Mercoledì 30 dicembre": the locale's own order, its first letter a capital. */
    val date: String = DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, "EEEEdMMMM"), locale)
        .format(today.date)
        .replaceFirstChar { it.titlecase(locale) }

    private val target = today.streak(GameKind.TARGET)
    private val riddle = today.streak(GameKind.RIDDLE)

    /** "In a row: Target 6 · Riddle 2". */
    val streakLong: String =
        context.getString(R.string.widget_streak_line, name(GameKind.TARGET), target, name(GameKind.RIDDLE), riddle)

    /** "In a row: 6 · 2", for a narrow card. */
    val streakShort: String = context.getString(R.string.widget_streak_short, target, riddle)

    /** A one-row card's column: "6 · 2" over "In a row". */
    val streakFigure: String = context.getString(R.string.widget_streak_figures, target, riddle)
    val streakWord: String = context.getString(R.string.widget_streak_word)

    /** The words' widths, in ems of the launcher's face, the widest of each kind. */
    fun measured(): CardWords {
        val streak = target > 0 || riddle > 0
        return CardWords(
            nameEm = GameKind.entries.maxOf { textEm(context, name(it), TextWeight.MEDIUM) },
            initialEm = GameKind.entries.maxOf { textEm(context, initial(it), TextWeight.MEDIUM) },
            levelEm = today.rows.maxOf { textEm(context, level(it), TextWeight.REGULAR) },
            standingEm = today.rows.maxOf { textEm(context, standing(it), TextWeight.REGULAR) },
            eyebrowEm = textEm(context, eyebrow, TextWeight.MEDIUM),
            eyebrowShortEm = textEm(context, eyebrowShort, TextWeight.MEDIUM),
            dateEm = textEm(context, date, TextWeight.MEDIUM),
            streakEm = if (streak) textEm(context, streakLong, TextWeight.REGULAR) else 0f,
            streakShortEm = if (streak) textEm(context, streakShort, TextWeight.REGULAR) else 0f,
            streakFigureEm = if (streak) textEm(context, streakFigure, TextWeight.BOLD) else 0f,
            streakWordEm = if (streak) textEm(context, streakWord, TextWeight.REGULAR) else 0f,
        )
    }
}
