package com.callbackdev.thatsthenumber.core.domain.card

import com.callbackdev.thatsthenumber.core.domain.card.CardFit.CARD_PADDING
import com.callbackdev.thatsthenumber.core.domain.card.CardFit.CARD_PADDING_SNUG
import com.callbackdev.thatsthenumber.core.domain.card.CardFit.CELL_PADDING
import com.callbackdev.thatsthenumber.core.domain.card.CardFit.COLUMN_GAP
import com.callbackdev.thatsthenumber.core.domain.card.CardFit.SECTION_GAP
import com.callbackdev.thatsthenumber.core.domain.card.CardFit.STACK_GAP
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test
import kotlin.math.max

/**
 * The card's arithmetic (PLANNING.md §4.18, §8) at the family's reference grants: one cell 85 dp;
 * rows 85, 189 and 293 dp high; two, three and four cells 159, 250 and 340 dp wide. Its words are
 * estimated here for a phone's sans in each language, the widest of each kind; the widget measures
 * them in the launcher's face (step 6) and `WidgetFitTest` lays every form out with those.
 */
class CardFitTest {
    private val english = CardWords(
        nameEm = 3.5f, // Target, Riddle
        initialEm = 0.75f,
        levelEm = 6.0f, // Intermediate
        standingEm = 8.4f, // Under way · 2 of 5
        eyebrowEm = 12.5f, // TODAY'S NUMBERS · #13
        eyebrowShortEm = 1.9f,
        dateEm = 11.5f, // Sunday 20 December 2026
        streakEm = 14.0f, // In a row: Target 6 · Riddle 2
        streakShortEm = 7.5f, // In a row: 6 · 2
        streakFigureEm = 2.4f, // 6 · 2
        streakWordEm = 3.8f, // in a row
    )
    private val italian = english.copy(
        nameEm = 5.2f, // Indovinello
        levelEm = 5.0f, // Intermedio
        standingEm = 8.2f, // Trovato con aiuto
        eyebrowEm = 12.0f,
        dateEm = 12.0f,
        streakEm = 17.0f,
        streakShortEm = 7.0f,
        streakWordEm = 3.0f,
    )
    private val spanish = english.copy(
        nameEm = 5.4f, // Adivinanza
        levelEm = 5.0f,
        standingEm = 10.2f, // Encontrado con ayuda
        eyebrowEm = 13.5f,
        dateEm = 14.5f,
        streakEm = 16.5f,
        streakShortEm = 7.8f,
        streakWordEm = 4.3f,
    )
    private val noStreak = english.copy(streakEm = 0f, streakShortEm = 0f, streakFigureEm = 0f, streakWordEm = 0f)

    private val widths = listOf(85f, 159f, 250f, 340f)
    private val heights = listOf(85f, 189f, 293f)
    private val scales = listOf(1f, 1.15f, 1.3f, 1.5f, 1.8f, 2f)

    private fun plan(width: Float, height: Float, scale: Float = 1f, words: CardWords = english) =
        CardFit.plan(CardSpec(width, height, scale, words))

    @Test
    fun `the forms by grant`() {
        assertThat(CardFit.form(85f, 85f)).isEqualTo(CardForm.CELL)
        assertThat(CardFit.form(159f, 85f)).isEqualTo(CardForm.ROW)
        assertThat(CardFit.form(340f, 85f)).isEqualTo(CardForm.ROW)
        assertThat(CardFit.form(85f, 189f)).isEqualTo(CardForm.TALL)
        assertThat(CardFit.form(340f, 189f)).isEqualTo(CardForm.TALL)
    }

    @Test
    fun `four by two, where a card is placed - everything, the marks at ease`() {
        val plan = plan(340f, 189f)
        assertThat(plan.form).isEqualTo(CardForm.TALL)
        assertThat(plan.label).isEqualTo(RowLabel.NAME)
        assertThat(plan.labelSp).isEqualTo(WidgetType.BODY)
        assertThat(plan.level).isTrue()
        assertThat(plan.standing).isTrue()
        assertThat(plan.mark).isAtLeast(CardFit.GOOD_MARK)
        assertThat(plan.date).isTrue()
        assertThat(plan.streak).isTrue()
        assertThat(plan.streakShort).isFalse()
        assertThat(plan.eyebrow).isEqualTo(Eyebrow.WHOLE)
    }

    @Test
    fun `four by three - the marks at their largest`() {
        val plan = plan(340f, 293f)
        assertThat(plan.mark).isEqualTo(CardFit.MAX_MARK)
        assertThat(plan.date).isTrue()
        assertThat(plan.standing).isTrue()
    }

    @Test
    fun `two by two - the names, the standing under them in the level's place, the streaks short`() {
        val plan = plan(159f, 189f)
        assertThat(plan.form).isEqualTo(CardForm.TALL)
        assertThat(plan.label).isEqualTo(RowLabel.NAME)
        assertThat(plan.date).isFalse()
        assertThat(plan.level).isFalse()
        assertThat(plan.standing).isFalse()
        assertThat(plan.standingUnder).isTrue()
        assertThat(plan.mark).isAtLeast(CardFit.GOOD_MARK)
        assertThat(plan.streak).isTrue()
        assertThat(plan.streakShort).isTrue()
        assertThat(plan.eyebrow).isEqualTo(Eyebrow.SHORT)
    }

    @Test
    fun `one by two - too narrow for a name, the initials`() {
        val plan = plan(85f, 189f)
        assertThat(plan.form).isEqualTo(CardForm.TALL)
        assertThat(plan.label).isEqualTo(RowLabel.INITIAL)
        assertThat(plan.mark).isAtLeast(CardFit.MIN_MARK)
    }

    @Test
    fun `four by one - a column a game, its standing under its mark, and the streaks'`() {
        val plan = plan(340f, 85f)
        assertThat(plan.form).isEqualTo(CardForm.ROW)
        assertThat(plan.label).isEqualTo(RowLabel.NAME)
        assertThat(plan.standing).isTrue()
        assertThat(plan.streak).isTrue()
        assertThat(plan.mark).isEqualTo(CardFit.MAX_ROW_MARK)
        assertThat(plan(340f, 85f, words = spanish).standing).isFalse()
    }

    @Test
    fun `two by one - no streaks' column, the mark alone says the standing`() {
        val plan = plan(159f, 85f)
        assertThat(plan.form).isEqualTo(CardForm.ROW)
        assertThat(plan.streak).isFalse()
        assertThat(plan.standing).isFalse()
        assertThat(plan.label).isEqualTo(RowLabel.NAME)
    }

    @Test
    fun `one cell - a row a game, its initial beside its mark, no eyebrow`() {
        val plan = plan(85f, 85f)
        assertThat(plan.form).isEqualTo(CardForm.CELL)
        assertThat(plan.eyebrow).isEqualTo(Eyebrow.NONE)
        assertThat(plan.label).isEqualTo(RowLabel.INITIAL)
        assertThat(plan.labelSp).isEqualTo(WidgetType.LABEL)
        assertThat(plan.mark).isEqualTo(CardFit.MAX_CELL_MARK)
    }

    @Test
    fun `one cell at twice the text size - the initials stay`() {
        val plan = plan(85f, 85f, scale = 2f)
        assertThat(plan.eyebrow).isEqualTo(Eyebrow.NONE)
        assertThat(plan.label).isEqualTo(RowLabel.INITIAL)
    }

    // On a phone (the owner's, 20 Dec 2026): Italian, both games found, the short standing.
    private val italianFound = italian.copy(standingEm = 3.6f)

    @Test
    fun `two by one, on a phone - the standing under the marks, where it fits`() {
        for (width in listOf(159f, 167f, 188f)) {
            val plan = plan(width, 85f, words = italianFound)
            assertWithMessage("$width").that(plan.standing).isTrue()
            assertWithMessage("$width").that(plan.mark).isEqualTo(CardFit.MAX_ROW_MARK)
        }
    }

    @Test
    fun `two by two, on a phone - the standing under the name, the help said`() {
        for (words in listOf(italian, italianFound)) {
            val plan = plan(167f, 194f, words = words)
            assertWithMessage("$words").that(plan.standingUnder).isTrue()
            assertWithMessage("$words").that(plan.level).isFalse()
            assertWithMessage("$words").that(plan.mark).isAtLeast(CardFit.GOOD_MARK)
        }
    }

    @Test
    fun `two by two, a standing too long even under the name - the mark alone says it`() {
        val plan = plan(159f, 189f, words = spanish)
        assertThat(plan.standing).isFalse()
        assertThat(plan.standingUnder).isFalse()
        assertThat(plan.label).isEqualTo(RowLabel.NAME)
    }

    @Test
    fun `three and four by two - the level under the name, the standing beside the mark`() {
        val cases = listOf(250f to italianFound, 340f to english, 340f to italian, 340f to italianFound)
        for ((width, words) in cases) {
            val plan = plan(width, 189f, words = words)
            assertWithMessage("$width, $words").that(plan.standing).isTrue()
            assertWithMessage("$width, $words").that(plan.level).isTrue()
            assertWithMessage("$width, $words").that(plan.standingUnder).isFalse()
        }
    }

    @Test
    fun `no streak running - no line and no column for it`() {
        assertThat(plan(340f, 189f, words = noStreak).streak).isFalse()
        assertThat(plan(340f, 85f, words = noStreak).streak).isFalse()
    }

    @Test
    fun `the switches take their part away, and never force it in`() {
        val off = CardFit.plan(CardSpec(340f, 293f, 1f, english, showDate = false, showStreak = false))
        assertThat(off.date).isFalse()
        assertThat(off.streak).isFalse()
        assertThat(CardFit.plan(CardSpec(85f, 189f, 1f, english, showDate = true)).date).isFalse()
    }

    @Test
    fun `nothing is cut - every grant, every text size, the three languages, a streak or none`() {
        for (words in listOf(english, italian, spanish, noStreak)) {
            for (width in widths) {
                for (height in heights) {
                    for (scale in scales) {
                        val spec = CardSpec(width, height, scale, words)
                        val plan = CardFit.plan(spec)
                        val at = "$width × $height at $scale, $words: $plan"
                        assertWithMessage(at).that(plan.mark).isAtLeast(CardFit.MIN_MARK)
                        assertWithMessage(at).that(WidgetType.steps).contains(plan.labelSp)
                        assertWithMessage(at).that(overflow(spec, plan)).isEmpty()
                    }
                }
            }
        }
    }

    /** What of [plan] would stand past [spec]'s grant, measured here apart from `CardFit`'s own search. */
    private fun overflow(spec: CardSpec, plan: CardPlan): List<String> {
        val s = spec.fontScale
        val w = spec.words
        fun line(sp: Float) = CardFit.line(sp, s)
        val out = mutableListOf<String>()
        fun check(what: String, size: Float, room: Float) {
            if (size > room + 0.01f) out += "$what: $size > $room"
        }
        val label = when (plan.label) {
            RowLabel.NAME -> w.nameEm * plan.labelSp * s
            RowLabel.INITIAL -> w.initialEm * plan.labelSp * s
            RowLabel.NONE -> 0f
        }
        val labelLine = if (plan.label == RowLabel.NONE) 0f else line(plan.labelSp)
        when (plan.form) {
            CardForm.TALL -> {
                val inner = spec.width - CARD_PADDING * 2
                val high = spec.height - CARD_PADDING * 2
                if (plan.eyebrow == Eyebrow.WHOLE) check("eyebrow", w.eyebrowEm * WidgetType.CAPTION * s, inner)
                if (plan.eyebrow == Eyebrow.SHORT) check("number", w.eyebrowShortEm * WidgetType.CAPTION * s, inner)
                if (plan.date) check("date", w.dateEm * WidgetType.BODY * s, inner)
                if (plan.streak) {
                    val em = if (plan.streakShort) w.streakShortEm else w.streakEm
                    check("streaks", em * WidgetType.LABEL * s, inner)
                }
                val under = when {
                    plan.level -> w.levelEm * WidgetType.CAPTION * s
                    plan.standingUnder -> w.standingEm * WidgetType.CAPTION * s
                    else -> 0f
                }
                val left = max(label, under)
                val standing = if (plan.standing) COLUMN_GAP + w.standingEm * WidgetType.LABEL * s else 0f
                check("a row's width", left + COLUMN_GAP + plan.mark + standing, inner)
                val words = max(
                    labelLine + if (plan.level || plan.standingUnder) STACK_GAP + line(WidgetType.CAPTION) else 0f,
                    if (plan.standing) line(WidgetType.LABEL) else 0f,
                )
                val row = max(plan.mark, words)
                val header = (if (plan.eyebrow != Eyebrow.NONE) line(WidgetType.CAPTION) else 0f) +
                    (if (plan.date) line(WidgetType.BODY) else 0f) + SECTION_GAP +
                    (if (plan.streak) SECTION_GAP + line(WidgetType.LABEL) else 0f)
                check("the height", header + row * 2 + plan.rowGap, high)
            }

            CardForm.ROW -> {
                val inner = spec.width - CARD_PADDING * 2
                val high = spec.height - CARD_PADDING_SNUG * 2
                val columns = 2 + if (plan.streak) 1 else 0
                val column = (inner - (columns - 1) * COLUMN_GAP) / columns
                check("a name", label, column)
                check("a mark's width", plan.mark, column)
                if (plan.standing) check("a standing", w.standingEm * WidgetType.CAPTION * s, column)
                if (plan.streak) {
                    check("the figures", w.streakFigureEm * WidgetType.TITLE * s, column)
                    check("the streaks' words", w.streakWordEm * WidgetType.CAPTION * s, column)
                    check("the streaks' height", line(WidgetType.TITLE) + line(WidgetType.CAPTION), high)
                }
                val stack = (if (labelLine > 0f) labelLine + STACK_GAP else 0f) + plan.mark +
                    (if (plan.standing) STACK_GAP + line(WidgetType.CAPTION) else 0f)
                if (plan.label != RowLabel.NONE) check("a column's height", stack, high)
            }

            CardForm.CELL -> {
                val inner = spec.width - CELL_PADDING * 2
                val high = spec.height - CARD_PADDING_SNUG * 2
                check("a row's width", (if (label > 0f) label + COLUMN_GAP else 0f) + plan.mark, inner)
                check("the cell's height", max(labelLine, plan.mark) * 2 + STACK_GAP, high)
            }
        }
        return out
    }
}
