package com.callbackdev.thatsthenumber.core.domain.card

import kotlin.math.max
import kotlin.math.min

/**
 * **The cards' type scale** (PLANNING.md §8): the sizes a home-screen card prints in, by role, the
 * family's steps, so a line of one kind is the same size on every card of the family.
 *
 * - [CAPTION]: read last; the eyebrow, a level's line, a standing under its mark.
 * - [LABEL]: a standing beside its mark, the streaks' line, a game's name in a small card.
 * - [BODY]: a game's name, the date.
 * - [TITLE]: the streaks' figures in a one-row card.
 */
object WidgetType {
    const val CAPTION = 11f
    const val LABEL = 13f
    const val BODY = 16f
    const val TITLE = 22f

    /** Every step, for the test that holds the card to them. */
    val steps: Set<Float> = setOf(CAPTION, LABEL, BODY, TITLE)
}

/**
 * The card's three shapes, read off the size the launcher granted: [CELL] one cell (a row a game,
 * its initial beside its mark), [ROW] one row high (a column a game, and the streaks' when it fits),
 * [TALL] two rows and up (the eyebrow, the date, a row a game, the streaks' line).
 */
enum class CardForm { CELL, ROW, TALL }

/** How a game is named on the card: its name, its initial in the interface's language, or not at all. */
enum class RowLabel { NAME, INITIAL, NONE }

/** The eyebrow: whole ("TODAY'S NUMBERS · #13"), its number alone ("#13"), or none. */
enum class Eyebrow { WHOLE, SHORT, NONE }

/**
 * The card's words, measured in the launcher's face, in ems (a text's width at 1 sp, the font scale
 * left out): the widest of each kind, so whichever game a row shows, its words fit.
 *
 * @property nameEm the wider game's name, in the label's weight; [initialEm] the wider initial.
 * @property levelEm the wider level's name the two rows show.
 * @property standingEm the wider standing the two rows say ("Found with help", "Under way · 2 of 5").
 * @property eyebrowEm "TODAY'S NUMBERS · #13", and [eyebrowShortEm] its short form ("#13").
 * @property dateEm the date in the locale's long form.
 * @property streakEm the streaks' line ("In a row: Target 6 · Riddle 2"); 0 with no streak running;
 *   [streakShortEm] its short form ("In a row: 6 · 2"), for a narrow card.
 * @property streakFigureEm the streaks' figures, bold ("6 · 2"); [streakWordEm] the words under them.
 */
data class CardWords(
    val nameEm: Float,
    val initialEm: Float,
    val levelEm: Float,
    val standingEm: Float,
    val eyebrowEm: Float,
    val eyebrowShortEm: Float,
    val dateEm: Float,
    val streakEm: Float,
    val streakShortEm: Float,
    val streakFigureEm: Float,
    val streakWordEm: Float,
) {
    val hasStreak: Boolean get() = streakEm > 0f
}

/**
 * A grant and the words to set in it; [fontScale] is the player's text size. [showDate] and
 * [showStreak] are the card's own switches (PLANNING.md §8): off, the part is never drawn and its
 * room goes to the rows; on, the grant still decides whether it fits.
 */
data class CardSpec(
    val width: Float,
    val height: Float,
    val fontScale: Float,
    val words: CardWords,
    val showDate: Boolean = true,
    val showStreak: Boolean = true,
) {
    /** Whether a streak is running and the player wants it said. */
    val streakShown: Boolean get() = showStreak && words.hasStreak
}

/**
 * What the card draws at a size: every choice a form makes, decided here and only here, so a test
 * pins it at the family's reference grants.
 *
 * @property label how a game is named, at [labelSp]; [level] whether its level's line is under the
 *   name; [standing] whether its standing is said in words beside (a tall card) or under (a row) its
 *   mark, which is said in any case.
 * @property mark the standing's mark, its side in dp: the calendar's (§7.12).
 * @property eyebrow the eyebrow whole, short or none; none on one cell, as the twin's.
 * @property date the date under the eyebrow; [streak] the streaks' line, or their column on a row;
 *   [streakShort] the line in its short form.
 * @property rowGap the gap between a tall card's two rows: the family's 6 dp, growing a little where
 *   the card is taller than its rows, so they stand apart rather than huddle in the middle.
 */
data class CardPlan(
    val form: CardForm,
    val label: RowLabel,
    val labelSp: Float,
    val level: Boolean,
    val standing: Boolean,
    val mark: Float,
    val eyebrow: Eyebrow = Eyebrow.WHOLE,
    val date: Boolean = false,
    val streak: Boolean = false,
    val streakShort: Boolean = false,
    val rowGap: Float = CardFit.ROW_GAP,
)

/**
 * The card's arithmetic (PLANNING.md §4.18, §8), the twin's rule for this card's rows: the widget
 * measures its words, this decides what fits. Pure, so `CardFitTest` pins it at the family's
 * reference grants: one cell 85 dp; rows 85, 189 and 293 dp high; two, three and four cells 159,
 * 250 and 340 dp wide.
 *
 * A line is counted as the family's cards count it, 1.32 em; nothing is cut, a part is left out
 * instead, in the order the card can best spare it (`TALL_ORDER`: the date, the level's line, the
 * standing in words, the streaks' line), then the names for their initials.
 *
 * **Said where the twin's says it** (the owner, PLANNING.md §15, 20 Dec 2026): the two cards stand
 * side by side on a home screen, so at one size they say the same parts. The twin's row says its
 * status beside or under five tiles, and only where those five have room; this card's single mark
 * would leave room for a standing the twin's has given up. So the standing in words (and with it
 * the level's line and the date, which come only with it) asks for the room the twin's five tiles
 * would take: at ease on a tall card ([TWIN_TILES_AT_EASE]), at their least in a column three games
 * wide on a row ([TWIN_TILES_LEAST], [TWIN_COLUMNS]).
 */
object CardFit {
    /** The family's insets: 14 dp on a card, 6 dp top and bottom on a row, 8 dp on one cell. */
    const val CARD_PADDING = 14f
    const val CARD_PADDING_SNUG = 6f
    const val CELL_PADDING = 8f

    /** From two rows high a card stands tall; under it, from two cells wide, it is a row. */
    const val TALL_MIN_HEIGHT = 130f
    const val ROW_MIN_WIDTH = 130f

    /** The family's line: 1.32 em. */
    const val LINE = 1.32f

    const val COLUMN_GAP = 10f
    const val ROW_GAP = 6f
    const val SECTION_GAP = 8f
    const val STACK_GAP = 4f

    /** A mark never grows past the start page's, nor shrinks past what an eye reads. */
    const val MAX_MARK = 24f
    const val MAX_ROW_MARK = 18f
    const val MAX_CELL_MARK = 16f
    const val GOOD_MARK = 14f
    const val MIN_MARK = 8f

    /**
     * The twin's five tiles: at a good size (16 dp, gaps of a share of a tile) on a tall card, and at
     * the least it draws them (9 dp, gaps of 2 dp) in a row's column; and its three columns of a row.
     */
    const val TWIN_TILES_AT_EASE = 16f * 5 + 16f * 0.16f * 4
    const val TWIN_TILES_LEAST = 9f * 5 + 2f * 4
    const val TWIN_COLUMNS = 3

    fun line(sp: Float, fontScale: Float): Float = sp * fontScale * LINE

    fun form(width: Float, height: Float): CardForm = when {
        height >= TALL_MIN_HEIGHT -> CardForm.TALL
        width >= ROW_MIN_WIDTH -> CardForm.ROW
        else -> CardForm.CELL
    }

    fun plan(spec: CardSpec): CardPlan = when (form(spec.width, spec.height)) {
        CardForm.TALL -> tall(spec)
        CardForm.ROW -> row(spec)
        CardForm.CELL -> cell(spec)
    }

    /** The eyebrow, a row a game, and around them the date and the streaks' line where they fit. */
    private fun tall(spec: CardSpec): CardPlan {
        val s = spec.fontScale
        val w = spec.words
        val inner = spec.width - CARD_PADDING * 2
        val high = spec.height - CARD_PADDING * 2
        val eyebrow = when {
            w.eyebrowEm * WidgetType.CAPTION * s <= inner -> Eyebrow.WHOLE
            w.eyebrowShortEm * WidgetType.CAPTION * s <= inner -> Eyebrow.SHORT
            else -> Eyebrow.NONE
        }
        val dateFits = spec.showDate && w.dateEm * WidgetType.BODY * s <= inner
        val streakLong = spec.streakShown && w.streakEm * WidgetType.LABEL * s <= inner
        val streakShort = !streakLong && spec.streakShown && w.streakShortEm * WidgetType.LABEL * s <= inner
        // Richest first; the first option whose mark is comfortable wins, then the first readable.
        val options = TALL_ORDER
            .filter { !it.date || dateFits }
            .map { it.copy(streak = it.streak && (streakLong || streakShort)) }
            .flatMap { listOf(it, it.copy(labelSp = WidgetType.LABEL)) }
            .distinct()
        for (threshold in listOf(GOOD_MARK, MIN_MARK)) {
            for (option in options) {
                val mark = tallMark(option, eyebrow, inner, high, s, w) ?: continue
                if (mark >= threshold) {
                    val slot = (high - tallHeader(option, eyebrow, s) - ROW_GAP) / 2
                    val row = max(mark, tallRowHeight(option, s))
                    return CardPlan(
                        form = CardForm.TALL,
                        label = option.label,
                        labelSp = option.labelSp,
                        level = option.level,
                        standing = option.standing,
                        mark = mark,
                        eyebrow = eyebrow,
                        date = option.date,
                        streak = option.streak,
                        streakShort = option.streak && streakShort,
                        rowGap = ROW_GAP + min(MAX_EXTRA_ROW_GAP, max(0f, slot - row)),
                    )
                }
            }
        }
        // Too narrow even for an initial beside its mark: the cell's drawing, in the tall card's room.
        return cell(spec)
    }

    private data class TallOption(
        val date: Boolean,
        val level: Boolean,
        val standing: Boolean,
        val streak: Boolean,
        val label: RowLabel,
        val labelSp: Float,
    )

    private fun tallHeader(option: TallOption, eyebrow: Eyebrow, s: Float): Float =
        (if (eyebrow != Eyebrow.NONE) line(WidgetType.CAPTION, s) else 0f) +
            (if (option.date) line(WidgetType.BODY, s) else 0f) +
            SECTION_GAP +
            (if (option.streak) SECTION_GAP + line(WidgetType.LABEL, s) else 0f)

    /** A row's words, without its mark: the name over the level's line, and the standing beside. */
    private fun tallRowHeight(option: TallOption, s: Float): Float {
        val left = line(option.labelSp, s) + if (option.level) STACK_GAP + line(WidgetType.CAPTION, s) else 0f
        return max(left, if (option.standing) line(WidgetType.LABEL, s) else 0f)
    }

    /** The mark [option] leaves, or null where its words do not fit at all. */
    private fun tallMark(
        option: TallOption,
        eyebrow: Eyebrow,
        inner: Float,
        high: Float,
        s: Float,
        w: CardWords,
    ): Float? {
        val slot = (high - tallHeader(option, eyebrow, s) - ROW_GAP) / 2
        if (slot < tallRowHeight(option, s)) return null
        val labelEm = if (option.label == RowLabel.NAME) w.nameEm else w.initialEm
        val left = max(labelEm * option.labelSp * s, if (option.level) w.levelEm * WidgetType.CAPTION * s else 0f)
        val standing = if (option.standing) COLUMN_GAP + w.standingEm * WidgetType.LABEL * s else 0f
        val room = inner - left - COLUMN_GAP - standing
        // The standing beside the mark only where the twin's five tiles would stand beside theirs.
        if (option.standing && room < TWIN_TILES_AT_EASE) return null
        return min(min(slot, MAX_MARK), room).takeIf { it >= MIN_MARK }
    }

    /** One row high: a column a game, its name over its mark over its standing; the streaks' own column. */
    private fun row(spec: CardSpec): CardPlan {
        val s = spec.fontScale
        val w = spec.words
        val inner = spec.width - CARD_PADDING * 2
        val high = spec.height - CARD_PADDING_SNUG * 2
        for (streak in listOf(spec.streakShown, false).distinct()) {
            val columns = GAMES + if (streak) 1 else 0
            val column = (inner - (columns - 1) * COLUMN_GAP) / columns
            if (streak && !streakFitsColumn(column, high, s, w)) continue
            val label = if (w.nameEm * WidgetType.LABEL * s <= column) RowLabel.NAME else RowLabel.INITIAL
            // An initial too wide for its column at a large text size steps down a size first.
            val labelSp = if (label == RowLabel.NAME || w.initialEm * WidgetType.LABEL * s <= column) {
                WidgetType.LABEL
            } else {
                WidgetType.CAPTION
            }
            val labelLine = line(labelSp, s) + STACK_GAP
            // The twin's column, three games and the streaks' where this card has it.
            val twins = TWIN_COLUMNS + if (streak) 1 else 0
            val twinColumn = (inner - (twins - 1) * COLUMN_GAP) / twins
            for (standing in listOf(true, false)) {
                if (standing && w.standingEm * WidgetType.CAPTION * s > column) continue
                if (standing && twinColumn < TWIN_TILES_LEAST) continue
                val standingLine = if (standing) STACK_GAP + line(WidgetType.CAPTION, s) else 0f
                val mark = min(min(MAX_ROW_MARK, high - labelLine - standingLine), column)
                if (mark >= MIN_MARK) {
                    return CardPlan(
                        CardForm.ROW,
                        label,
                        labelSp,
                        level = false,
                        standing = standing,
                        mark = mark,
                        streak = streak,
                    )
                }
            }
        }
        // Too low even for an initial over its mark: the marks alone, side by side.
        val column = (inner - COLUMN_GAP) / GAMES
        val mark = min(min(MAX_ROW_MARK, high), column).coerceAtLeast(MIN_MARK)
        return CardPlan(CardForm.ROW, RowLabel.NONE, WidgetType.CAPTION, level = false, standing = false, mark = mark)
    }

    private fun streakFitsColumn(column: Float, high: Float, s: Float, w: CardWords): Boolean =
        w.streakFigureEm * WidgetType.TITLE * s <= column &&
            w.streakWordEm * WidgetType.CAPTION * s <= column &&
            line(WidgetType.TITLE, s) + line(WidgetType.CAPTION, s) <= high

    /**
     * One cell, as the twin's: a row a game, Target first, its initial beside its mark, no eyebrow;
     * at a large text size the initials step down a size, then give way to the marks alone.
     */
    private fun cell(spec: CardSpec): CardPlan {
        val s = spec.fontScale
        val w = spec.words
        val inner = spec.width - CELL_PADDING * 2
        val high = spec.height - CARD_PADDING_SNUG * 2
        val slot = (high - (GAMES - 1) * STACK_GAP) / GAMES
        val labelSp = listOf(WidgetType.LABEL, WidgetType.CAPTION).firstOrNull {
            line(it, s) <= slot && w.initialEm * it * s + COLUMN_GAP + MIN_MARK <= inner
        }
        val room = inner - (labelSp?.let { w.initialEm * it * s + COLUMN_GAP } ?: 0f)
        val mark = min(min(MAX_CELL_MARK, slot), room).coerceAtLeast(MIN_MARK)
        return CardPlan(
            form = CardForm.CELL,
            label = if (labelSp != null) RowLabel.INITIAL else RowLabel.NONE,
            labelSp = labelSp ?: WidgetType.CAPTION,
            level = false,
            standing = false,
            mark = mark,
            eyebrow = Eyebrow.NONE,
        )
    }

    /** How much a tall card's row gap may grow: never more than the slots leave. */
    private const val MAX_EXTRA_ROW_GAP = 10f

    /** Target and the Riddle: a row, a column, a mark each. */
    private const val GAMES = 2

    /**
     * A tall card's options, richest first, each part given up in the order the card can best spare
     * it: the date, the level's line, the standing in words (the mark still says it), the streaks'
     * line; then the names for their initials.
     */
    private val TALL_ORDER = listOf(
        TallOption(date = true, level = true, standing = true, streak = true, RowLabel.NAME, WidgetType.BODY),
        TallOption(date = false, level = true, standing = true, streak = true, RowLabel.NAME, WidgetType.BODY),
        TallOption(date = false, level = false, standing = true, streak = true, RowLabel.NAME, WidgetType.BODY),
        TallOption(date = false, level = false, standing = false, streak = true, RowLabel.NAME, WidgetType.BODY),
        TallOption(date = false, level = false, standing = false, streak = false, RowLabel.NAME, WidgetType.BODY),
        TallOption(date = false, level = false, standing = false, streak = true, RowLabel.INITIAL, WidgetType.BODY),
        TallOption(date = false, level = false, standing = false, streak = false, RowLabel.INITIAL, WidgetType.BODY),
    )
}
