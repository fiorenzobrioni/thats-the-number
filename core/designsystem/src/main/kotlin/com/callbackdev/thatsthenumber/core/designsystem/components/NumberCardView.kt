package com.callbackdev.thatsthenumber.core.designsystem.components

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.callbackdev.thatsthenumber.core.designsystem.R
import com.callbackdev.thatsthenumber.core.designsystem.theme.GroupShape
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.designsystem.theme.balanced
import com.callbackdev.thatsthenumber.core.designsystem.theme.tabular
import com.callbackdev.thatsthenumber.core.designsystem.words.factorsRead
import com.callbackdev.thatsthenumber.core.designsystem.words.numberFormat
import com.callbackdev.thatsthenumber.core.designsystem.words.numbersRead
import com.callbackdev.thatsthenumber.core.designsystem.words.signsRead
import com.callbackdev.thatsthenumber.core.model.Abundance
import com.callbackdev.thatsthenumber.core.model.NumberCard
import com.callbackdev.thatsthenumber.core.model.NumberKind

/**
 * The number's card (PLANNING.md §7.15), drawn from [card], the domain's (`NumberCard.of`): what the
 * number is, its divisors and what those below it add up to, the classes that hold with what shows
 * each true, its Roman numeral and binary form, and its [note] when it has one (§6.4). On the card's
 * ground and in the page's ink: nothing on it is a piece, so nothing wears the ink blue or the amber.
 *
 * [head] draws the number large with its factors and [history] (the Notebook, where nothing above
 * says them); without it the card opens on its eyebrow, "The card of 144" (the end page, whose end
 * card already shows the number). At rest: nothing on it moves. TalkBack reads it a line at a time:
 * the factors with their sign in words, the divisors as a list, a numeral letter by letter and a
 * binary form digit by digit, each after its label.
 */
@Composable
fun NumberCardView(
    card: NumberCard,
    modifier: Modifier = Modifier,
    @StringRes note: Int? = null,
    head: Boolean = false,
    history: String? = null,
) {
    val numbers = numberFormat()
    val locale = LocalConfiguration.current.locales[0]
    val colors = MaterialTheme.colorScheme
    val n = numbers.format(card.number)
    Column(
        modifier
            .fillMaxWidth()
            .testTag(CardTags.CARD)
            .background(colors.surfaceContainer, GroupShape)
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (head) {
            Text(
                text = n,
                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold).tabular(),
                modifier = Modifier.semantics { heading() },
            )
            if (card.factors.size > 1) {
                val read = factorsRead(card.factors)
                Text(
                    text = card.factors.joinToString(FACTORS_BETWEEN) { numbers.format(it) },
                    style = MaterialTheme.typography.titleMedium.tabular().balanced(),
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.semantics { contentDescription = read },
                )
            }
            history?.let {
                Text(it, style = MaterialTheme.typography.bodyMedium.balanced(), color = colors.onSurfaceVariant)
            }
            HorizontalDivider(color = colors.outlineVariant)
        } else {
            val eyebrow = stringResource(R.string.card_of, n)
            Text(
                text = eyebrow.uppercase(locale),
                style = ThatsTheNumberTheme.type.eyebrow,
                color = colors.onSurfaceVariant,
                modifier = Modifier.semantics(mergeDescendants = true) {
                    heading()
                    contentDescription = eyebrow
                },
            )
        }
        when (card.kind) {
            NumberKind.UNIT -> Fact(stringResource(R.string.card_unit))
            NumberKind.PRIME -> Fact(stringResource(R.string.card_prime))
            NumberKind.COMPOSITE -> Unit
        }
        Text(
            text = pluralStringResource(R.plurals.card_divisors, card.divisors.size, card.divisors.size),
            style = MaterialTheme.typography.titleSmall,
        )
        val divisors = numbersRead(card.divisors)
        Text(
            text = card.divisors.joinToString(DIVISORS_BETWEEN) { numbers.format(it) },
            style = MaterialTheme.typography.bodyMedium.tabular(),
            color = colors.onSurfaceVariant,
            modifier = Modifier
                .testTag(CardTags.DIVISORS)
                .semantics { contentDescription = divisors },
        )
        if (card.kind == NumberKind.COMPOSITE) {
            val sum = numbers.format(card.aliquot)
            Fact(
                when (card.abundance) {
                    Abundance.ABUNDANT -> stringResource(R.string.card_abundant, n, sum)
                    Abundance.PERFECT -> stringResource(R.string.card_perfect, n)
                    Abundance.DEFICIENT -> stringResource(R.string.card_deficient, n, sum)
                },
            )
        }
        card.square?.let { Fact(stringResource(R.string.card_square, numbers.format(it))) }
        card.cube?.let { Fact(stringResource(R.string.card_cube, numbers.format(it))) }
        card.triangular?.let { Fact(stringResource(R.string.card_triangular, sumTo(it, numbers::format))) }
        card.fibonacci?.let {
            Fact(stringResource(R.string.card_fibonacci, numbers.format(it.first), numbers.format(it.second)))
        }
        card.powerOfTwo?.let { Fact(pluralStringResource(R.plurals.card_power_of_two, it, it)) }
        if (card.palindrome) Fact(stringResource(R.string.card_palindrome))
        HorizontalDivider(color = colors.outlineVariant)
        card.roman?.let { Written(stringResource(R.string.card_roman), it) }
        Written(stringResource(R.string.card_binary), card.binary)
        note?.let {
            val said = stringResource(it)
            Text(
                text = said,
                style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic).balanced(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(CardTags.NOTE)
                    .readInWords(said)
                    .background(colors.surfaceContainerHighest, NoteShape)
                    .padding(14.dp),
            )
        }
    }
}

/** The numbers from 1 to [last] added: "1 + 2 + … + 8", whole while it is short ("1 + 2 + 3"). */
private fun sumTo(last: Int, written: (Int) -> String): String =
    if (last <= WHOLE_SUM) (1..last).joinToString(" + ", transform = written) else "1 + 2 + … + ${written(last)}"

@Composable
private fun Fact(text: String) {
    Text(text = text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.readInWords(text))
}

/** [text] read by TalkBack with its signs in words, when it has any (PLANNING.md §7.8). */
@Composable
private fun Modifier.readInWords(text: String): Modifier {
    val read = signsRead(text)
    return if (read == text) this else semantics { contentDescription = read }
}

/**
 * A way the number is written: its label, and its letters or digits, read one by one after it as one
 * line ("In Roman numerals: C, X, L, I, V").
 */
@Composable
private fun Written(label: String, value: String) {
    val read = stringResource(R.string.card_written, label, value.toList().joinToString(", "))
    Row(
        Modifier
            .fillMaxWidth()
            .clearAndSetSemantics { contentDescription = read },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f).padding(end = 12.dp),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.tabular(),
            textAlign = TextAlign.End,
        )
    }
}

/** What the tests find the card's parts by. */
object CardTags {
    const val CARD = "number_card"
    const val DIVISORS = "number_card_divisors"
    const val NOTE = "number_card_note"
}

/** A product as the cards write it, the same in every language: 2 × 3 × 7. */
private const val FACTORS_BETWEEN = " \u00D7 "

/** Between two divisors: the dot kept with the number before it, so a line never starts on one. */
private const val DIVISORS_BETWEEN = "\u00A0· "

/** Up to here a sum from 1 is written whole: an ellipsis would stand for one number, or for none. */
private const val WHOLE_SUM = 4
private val NoteShape = RoundedCornerShape(14.dp)
