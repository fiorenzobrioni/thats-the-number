package com.callbackdev.thatsthenumber.core.designsystem.words

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.model.Clue
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test
import org.junit.runner.RunWith
import java.text.NumberFormat
import java.util.Locale

/**
 * Every kind of clue has its sentence in the three languages (PLANNING.md §7.9): one string a
 * kind, its number in it, nothing left unwritten, and a count said in the plural it takes.
 */
@RunWith(AndroidJUnit4::class)
class ClueWordsTest {
    private val every = listOf(
        Clue.Even, Clue.Odd, Clue.MultipleOf(7), Clue.NotMultipleOf(4), Clue.DigitCount(3),
        Clue.LastDigit(6), Clue.TensDigit(8), Clue.HundredsDigit(9), Clue.DigitSum(17),
        Clue.Below(1000), Clue.Above(550), Clue.Prime, Clue.NotPrime, Clue.Square, Clue.Cube,
        Clue.DivisorCount(12), Clue.Triangular, Clue.Palindrome, Clue.DistinctDigits, Clue.RepeatedDigit,
    )

    @Test
    fun `every clue is a whole sentence in every language`() {
        for (tag in listOf("en", "it", "es")) {
            val (resources, numbers) = language(tag)
            val sentences = every.map { clueSentence(resources, it, numbers) }
            for ((clue, sentence) in every.zip(sentences)) {
                assertWithClue(tag, clue, sentence)
            }
            assertThat(sentences.toSet()).hasSize(every.size)
        }
    }

    @Test
    fun `a bound is written with the language's separators`() {
        val (english, inEnglish) = language("en")
        val (italian, inItalian) = language("it")
        assertThat(clueSentence(english, Clue.Below(1000), inEnglish)).isEqualTo("It is less than 1,000.")
        assertThat(clueSentence(italian, Clue.Below(1000), inItalian)).isEqualTo("È minore di 1.000.")
    }

    @Test
    fun `a count is said in its plural`() {
        val (english, numbers) = language("en")
        assertThat(clueSentence(english, Clue.DigitCount(1), numbers)).isEqualTo("It has one digit.")
        assertThat(clueSentence(english, Clue.DigitCount(2), numbers)).isEqualTo("It has 2 digits.")
        val (italian, inItalian) = language("it")
        assertThat(clueSentence(italian, Clue.DivisorCount(6), inItalian)).isEqualTo("Ha 6 divisori.")
        val (spanish, inSpanish) = language("es")
        assertThat(clueSentence(spanish, Clue.DigitCount(3), inSpanish)).isEqualTo("Tiene 3 cifras.")
        assertThat(clueSentence(spanish, Clue.Even, inSpanish)).isEqualTo("Es par.")
    }

    private fun assertWithClue(tag: String, clue: Clue, sentence: String) {
        val said = assertWithMessage("$clue in $tag")
        said.that(sentence).doesNotContain("%")
        said.that(sentence.last()).isEqualTo('.')
        val number = when (clue) {
            is Clue.MultipleOf -> clue.k
            is Clue.NotMultipleOf -> clue.k
            is Clue.LastDigit -> clue.digit
            is Clue.TensDigit -> clue.digit
            is Clue.HundredsDigit -> clue.digit
            is Clue.DigitSum -> clue.sum
            is Clue.DigitCount -> clue.count
            is Clue.DivisorCount -> clue.count
            is Clue.Above -> clue.bound
            else -> null
        }
        if (number != null) said.that(sentence).contains("$number")
    }

    private fun language(tag: String): Pair<Resources, NumberFormat> {
        val locale = Locale.forLanguageTag(tag)
        val base = ApplicationProvider.getApplicationContext<Context>()
        val configuration = Configuration(base.resources.configuration).apply { setLocale(locale) }
        return base.createConfigurationContext(configuration).resources to NumberFormat.getIntegerInstance(locale)
    }
}
