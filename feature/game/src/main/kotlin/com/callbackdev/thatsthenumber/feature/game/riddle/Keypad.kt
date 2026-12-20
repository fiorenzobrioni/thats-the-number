package com.callbackdev.thatsthenumber.feature.game.riddle

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.callbackdev.thatsthenumber.core.designsystem.components.GameActionKey
import com.callbackdev.thatsthenumber.core.designsystem.components.GameKey
import com.callbackdev.thatsthenumber.core.designsystem.components.KeyGap
import com.callbackdev.thatsthenumber.core.designsystem.components.KeyHeight
import com.callbackdev.thatsthenumber.core.designsystem.icons.GameIcons
import com.callbackdev.thatsthenumber.core.designsystem.theme.PieceColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.ScreenMargin
import com.callbackdev.thatsthenumber.core.designsystem.theme.TILE_CORNER_PERCENT
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberMotion
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.designsystem.theme.padding
import com.callbackdev.thatsthenumber.core.designsystem.theme.pageGutter
import com.callbackdev.thatsthenumber.core.designsystem.theme.tabular
import com.callbackdev.thatsthenumber.core.designsystem.words.numberFormat
import com.callbackdev.thatsthenumber.feature.game.GameTags
import com.callbackdev.thatsthenumber.feature.game.R

/**
 * The keypad (PLANNING.md §7.4), the advanced level's, fixed at the page's foot as a keyboard under
 * a hairline: what the directions leave, large ("Between 551 and 999"); the number typed, in three
 * places; the keys 1 to 9, Delete, 0 and Try, three across. Try is quiet until three digits are
 * typed, and 0 as the first, so what is tried is always a number of the range; a refused number
 * shakes where it is typed.
 *
 * @param saidAtStart the moment the line spoke for when the page was drawn: it is not shaken again.
 * @param celebrate the number found lifts.
 */
@Composable
internal fun Keypad(
    state: RiddleUiState,
    saidAtStart: Int?,
    celebrate: Boolean,
    reduced: Boolean,
    onDigit: (Int) -> Unit,
    onDelete: () -> Unit,
    onTry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val typed = state.typed.orEmpty()
    val numbers = numberFormat()
    Column(modifier.fillMaxWidth().testTag(GameTags.KEYPAD)) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Column(
            Modifier
                .fillMaxWidth()
                .padding(pageGutter(sideInsets = false))
                .padding(horizontal = ScreenMargin)
                .padding(top = 10.dp, bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(
                    R.string.keypad_between,
                    numbers.format(state.bounds.first),
                    numbers.format(state.bounds.last),
                ),
                style = MaterialTheme.typography.titleLarge.tabular(),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .testTag(GameTags.BETWEEN)
                    .padding(bottom = 8.dp),
            )
            Typed(typed, state, saidAtStart, celebrate, reduced)
            Spacer(Modifier.height(10.dp))
            val keys = listOf(listOf(1, 2, 3), listOf(4, 5, 6), listOf(7, 8, 9))
            Column(verticalArrangement = Arrangement.spacedBy(KeyGap)) {
                for (row in keys) {
                    Row(horizontalArrangement = Arrangement.spacedBy(KeyGap)) {
                        for (digit in row) {
                            Digit(digit, typed, onDigit, Modifier.weight(1f))
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(KeyGap)) {
                    GameActionKey(
                        icon = GameIcons.Delete,
                        label = stringResource(R.string.keypad_delete),
                        onClick = onDelete,
                        enabled = typed.isNotEmpty(),
                        modifier = Modifier.weight(1f).height(KeyHeight).testTag(GameTags.DELETE),
                    )
                    Digit(0, typed, onDigit, Modifier.weight(1f))
                    GameActionKey(
                        icon = GameIcons.Enter,
                        label = stringResource(R.string.keypad_try),
                        onClick = onTry,
                        enabled = state.canTry,
                        modifier = Modifier.weight(1f).height(KeyHeight).testTag(GameTags.TRY),
                    )
                }
            }
        }
    }
}

/** A digit's key: quiet once three are typed, and 0 as the first. */
@Composable
private fun Digit(digit: Int, typed: String, onDigit: (Int) -> Unit, modifier: Modifier) {
    val numbers = numberFormat()
    val symbol = numbers.format(digit)
    GameKey(
        symbol = symbol,
        label = symbol,
        onClick = { onDigit(digit) },
        enabled = typed.length < RiddleUiState.DIGITS && !(typed.isEmpty() && digit == 0),
        modifier = modifier.height(KeyHeight).testTag(GameTags.digit(digit)),
    )
}

/**
 * The number typed, in three places: a digit typed on the board's quiet ground, a place still
 * empty on the card's; the number found in the amber. TalkBack reads it whole, as it changes, as a
 * text field reads back what is typed in it: a digit typed, one deleted, the last deleted
 * ("Nothing typed"). An attempt that empties it says nothing more than the attempt's sentence.
 */
@Composable
private fun Typed(typed: String, state: RiddleUiState, saidAtStart: Int?, celebrate: Boolean, reduced: Boolean) {
    val read = if (typed.isEmpty()) {
        stringResource(R.string.keypad_nothing)
    } else {
        stringResource(R.string.keypad_typed, typed)
    }
    // The attempts there were when something was last typed: emptied with more, an attempt emptied it.
    val attempts = state.attempts.size
    var typedAt by remember { mutableIntStateOf(attempts) }
    SideEffect { if (typed.isNotEmpty()) typedAt = attempts }
    val readBack = typed.isNotEmpty() || typedAt == attempts
    val shake = state.said?.takeIf { it.id != saidAtStart }?.id
    val shaking = remember { Animatable(0f) }
    val velocity = with(LocalDensity.current) { SHAKE_VELOCITY.toPx() }
    LaunchedEffect(shake) {
        if (shake != null && !reduced) {
            shaking.snapTo(0f)
            shaking.animateTo(0f, spring(dampingRatio = 0.22f, stiffness = 1400f), initialVelocity = velocity)
        }
    }
    val lift = remember { Animatable(0f) }
    LaunchedEffect(celebrate) {
        if (celebrate && !reduced) {
            lift.animateTo(1f, spring(dampingRatio = 1f, stiffness = 900f))
            lift.animateTo(0f, ThatsTheNumberMotion.playful())
        }
    }
    val found = state.found != null
    val colors = MaterialTheme.colorScheme
    Row(
        Modifier
            .graphicsLayer {
                translationX = shaking.value
                translationY = -lift.value * PLACE_LIFT.toPx()
            }
            .testTag(GameTags.TYPED)
            .clearAndSetSemantics {
                contentDescription = read
                if (readBack) liveRegion = LiveRegionMode.Polite
            },
        horizontalArrangement = Arrangement.spacedBy(PLACE_GAP),
    ) {
        val shown = if (found) state.found.toString() else typed
        for (place in 0 until RiddleUiState.DIGITS) {
            val digit = shown.getOrNull(place)
            val (ground, ink) = when {
                found -> PieceColors.Chosen to PieceColors.OnChosen
                digit != null -> colors.surfaceContainerHigh to colors.onSurface
                else -> colors.surfaceContainer to colors.onSurface
            }
            Box(
                Modifier
                    .size(PLACE)
                    .clip(PlaceShape)
                    .background(ground),
                contentAlignment = Alignment.Center,
            ) {
                val size = with(LocalDensity.current) { (PLACE * FIGURE).toSp() }
                Text(
                    text = digit?.toString().orEmpty(),
                    style = ThatsTheNumberTheme.type.tileSymbol.tabular().copy(fontSize = size, lineHeight = size),
                    color = ink,
                    maxLines = 1,
                )
            }
        }
    }
}

private val PLACE = 48.dp
private val PLACE_GAP = 8.dp
private val PlaceShape = RoundedCornerShape(TILE_CORNER_PERCENT)
private const val FIGURE = 0.5f
private val PLACE_LIFT = 8.dp
private val SHAKE_VELOCITY = 900.dp
