package com.callbackdev.thatsthenumber.widget

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.domain.daily.DayResult
import com.callbackdev.thatsthenumber.core.domain.daily.DayRow
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.Level
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * What the card says, and what TalkBack reads of it, in the three languages (PLANNING.md §8): the
 * sample day is the 13th, Wednesday 30 December 2026, Target found with help, the Riddle under way
 * with two of five attempts used, streaks of 6 and 2.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CardTextsTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun texts() = CardTexts(context, WidgetSamples.today)

    private val target get() = WidgetSamples.today.rows[0]
    private val riddle get() = WidgetSamples.today.rows[1]

    @Test
    @Config(qualifiers = "en-rGB")
    fun `in English`() {
        val texts = texts()
        assertThat(texts.eyebrow).isEqualTo("TODAY’S NUMBERS · #13")
        assertThat(texts.eyebrowWords).isEqualTo("Today’s numbers · #13")
        assertThat(texts.eyebrowShort).isEqualTo("#13")
        assertThat(texts.date).isEqualTo("Wednesday 30 December")
        assertThat(texts.streakLong).isEqualTo("In a row: Target 6 · Riddle 2")
        assertThat(texts.streakShort).isEqualTo("In a row: 6 · 2")
        assertThat(texts.streakFigure).isEqualTo("6 · 2")
        assertThat(texts.initial(GameKind.TARGET)).isEqualTo("T")
        assertThat(texts.initial(GameKind.RIDDLE)).isEqualTo("R")
        assertThat(texts.level(target)).isEqualTo("Intermediate")
        assertThat(texts.standing(target)).isEqualTo("Found with help")
        assertThat(texts.standing(riddle)).isEqualTo("Under way · 2 of 5")
        assertThat(texts.rowDescription(target)).isEqualTo("Target, Intermediate: found with help.")
        assertThat(texts.rowDescription(riddle)).isEqualTo("Riddle, Intermediate: under way, 2 attempts of 5 used.")
    }

    @Test
    @Config(qualifiers = "en-rGB")
    fun `every standing, as the start page says it`() {
        val texts = texts()
        fun row(kind: GameKind, result: DayResult, moves: Int = 0, helped: Boolean = false) =
            DayRow(kind, Level.BASE, result, moves = moves, attempts = 5, helped = helped, today = true)
        assertThat(texts.standing(row(GameKind.TARGET, DayResult.NOT_PLAYED))).isEqualTo("To play")
        assertThat(texts.standing(row(GameKind.TARGET, DayResult.UNDER_WAY, moves = 1))).isEqualTo("Under way · 1 step")
        assertThat(
            texts.standing(row(GameKind.TARGET, DayResult.UNDER_WAY, moves = 3)),
        ).isEqualTo("Under way · 3 steps")
        assertThat(texts.standing(row(GameKind.TARGET, DayResult.WON))).isEqualTo("Found")
        assertThat(texts.standing(row(GameKind.RIDDLE, DayResult.LOST, moves = 5))).isEqualTo("Missed")
        assertThat(texts.rowDescription(row(GameKind.RIDDLE, DayResult.NOT_PLAYED)))
            .isEqualTo("Riddle, Base: to play.")
        assertThat(texts.rowDescription(row(GameKind.TARGET, DayResult.UNDER_WAY, moves = 1)))
            .isEqualTo("Target, Base: under way, 1 step made.")
        assertThat(texts.rowDescription(row(GameKind.TARGET, DayResult.LOST, moves = 2)))
            .isEqualTo("Target, Base: missed.")
    }

    @Test
    @Config(qualifiers = "it-rIT")
    fun `in Italian`() {
        val texts = texts()
        assertThat(texts.eyebrow).isEqualTo("I NUMERI DI OGGI · #13")
        assertThat(texts.date).isEqualTo("Mercoledì 30 dicembre")
        assertThat(texts.streakLong).isEqualTo("Di fila: Bersaglio 6 · Indovinello 2")
        assertThat(texts.initial(GameKind.TARGET)).isEqualTo("B")
        assertThat(texts.standing(riddle)).isEqualTo("In corso · 2 su 5")
        assertThat(texts.rowDescription(target)).isEqualTo("Bersaglio, Intermedio: trovato con aiuto.")
    }

    @Test
    @Config(qualifiers = "es-rES")
    fun `in Spanish`() {
        val texts = texts()
        assertThat(texts.eyebrow).isEqualTo("LOS NÚMEROS DE HOY · #13")
        assertThat(texts.date).isEqualTo("Miércoles, 30 de diciembre")
        assertThat(texts.streakLong).isEqualTo("Seguidos: Diana 6 · Adivinanza 2")
        assertThat(texts.initial(GameKind.RIDDLE)).isEqualTo("A")
        assertThat(texts.standing(target)).isEqualTo("Encontrado con ayuda")
        assertThat(texts.rowDescription(riddle)).isEqualTo("Adivinanza, Intermedio: en curso, 2 intentos de 5.")
    }

    @Test
    @Config(qualifiers = "en-rGB")
    fun `TalkBack reads each row as one sentence, the eyebrow as words, the streaks as written`() {
        val described = describedViews(context, Grants.FourByTwo) { TodayCardContent(WidgetSamples.model()) }
        assertThat(described).containsAtLeast(
            "Today’s numbers · #13",
            "Target, Intermediate: found with help.",
            "Riddle, Intermediate: under way, 2 attempts of 5 used.",
            "In a row: Target 6 · Riddle 2",
        ).inOrder()
    }

    @Test
    @Config(qualifiers = "en-rGB")
    fun `no number of the day is ever on the card`() {
        // The sample day's numbers: the day's own target and hidden number are never in a line the
        // card shows, whatever its size (Open 63): its figures are the day's number (#13), the date, the
        // streaks and the attempts counted.
        for (size in Grants.all) {
            val shown = shownTexts(context, size) { TodayCardContent(WidgetSamples.model()) }
            shown.forEach { line ->
                val figures = Regex("\\d+").findAll(line).map { it.value }.toSet()
                assertThat(figures - setOf("13", "30", "6", "2", "5")).isEmpty()
            }
        }
    }
}
