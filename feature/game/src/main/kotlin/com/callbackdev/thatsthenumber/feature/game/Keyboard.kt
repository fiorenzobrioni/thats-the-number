package com.callbackdev.thatsthenumber.feature.game

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.callbackdev.thatsthenumber.core.designsystem.components.GameActionKey
import com.callbackdev.thatsthenumber.core.designsystem.components.GameKey
import com.callbackdev.thatsthenumber.core.designsystem.components.KeyGap
import com.callbackdev.thatsthenumber.core.designsystem.components.KeyHeight
import com.callbackdev.thatsthenumber.core.designsystem.icons.GameIcons

/**
 * The game's keyboard (PLANNING.md §7.3, §7.14): its rows of symbols, each key in its symbol's best
 * mark, one to three by the level's keys, and a last row with Enter and Delete. Five symbols a row at
 * the most, so every key is a finger's 48dp each way on every phone; a shorter row is centred under
 * the longer, its keys as wide.
 *
 * Enter is at the start of the third row and Delete at its end, each under the thumb that looks for it.
 */
@Composable
internal fun Keyboard(
    state: GameUiState,
    onKey: (Int) -> Unit,
    onDelete: () -> Unit,
    onEnter: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val widest = state.keyboard.maxOf { it.size }
    Column(
        modifier.fillMaxWidth().testTag(GameTags.KEYBOARD),
        verticalArrangement = Arrangement.spacedBy(KeyGap),
    ) {
        for (row in state.keyboard) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(KeyGap)) {
                val spare = (widest - row.size) / 2f
                if (spare > 0f) Spacer(Modifier.weight(spare))
                for (key in row) {
                    GameKey(
                        symbol = key.symbol,
                        mark = key.mark,
                        label = keyLabel(key),
                        onClick = { onKey(key.tile) },
                        modifier = Modifier.weight(1f),
                        enabled = !key.quiet,
                    )
                }
                if (spare > 0f) Spacer(Modifier.weight(spare))
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(KeyGap)) {
            GameActionKey(
                icon = GameIcons.Enter,
                label = stringResource(R.string.key_enter),
                onClick = onEnter,
                modifier = Modifier.weight(1f),
                enabled = state.canEnter,
            )
            GameActionKey(
                icon = GameIcons.Delete,
                label = stringResource(R.string.key_delete),
                onClick = onDelete,
                modifier = Modifier.weight(1f),
                enabled = state.canDelete,
            )
        }
    }
}

/** What the page leaves above the keys and under them. */
internal val KEYBOARD_ABOVE = 4.dp
internal val KEYBOARD_BELOW = 12.dp

/**
 * The keyboard of [symbolRows] rows of symbols, with Enter and Delete's and its padding, as the page
 * lays it out: the room the grid's sums count for it. A game's rows of keys never change, so neither
 * do its tiles.
 */
internal fun keyboardHeight(symbolRows: Int): Dp =
    KeyHeight * (symbolRows + 1) + KeyGap * symbolRows + KEYBOARD_ABOVE + KEYBOARD_BELOW

/** The keyboard reaches nearer the edges than the page's text, as a phone's keyboard does. */
internal val KEYBOARD_MARGIN = 6.dp
