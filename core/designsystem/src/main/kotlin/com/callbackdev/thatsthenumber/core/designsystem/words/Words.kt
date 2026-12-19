package com.callbackdev.thatsthenumber.core.designsystem.words

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import com.callbackdev.thatsthenumber.core.designsystem.R
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.Level
import java.text.NumberFormat

/*
 * The words two pages say (PLANNING.md §7.9): the games' names and the levels' names. They live
 * here, in the one module every page reads, so the game pages and the start page never say the
 * same thing in two ways. The levels' lines, a daily's state and the clues join them with the
 * steps that bring their second page.
 */

/** A game's name (PLANNING.md §7.9), each written in its language: Target, Bersaglio, Diana. */
@StringRes
fun gameName(kind: GameKind): Int = when (kind) {
    GameKind.TARGET -> R.string.game_target
    GameKind.RIDDLE -> R.string.game_riddle
}

/** A level's name (PLANNING.md §7.9): Base, Intermediate, Advanced. */
@StringRes
fun levelName(level: Level): Int = when (level) {
    Level.BASE -> R.string.level_base
    Level.INTERMEDIATE -> R.string.level_intermediate
    Level.ADVANCED -> R.string.level_advanced
}

/** A whole number as the interface's language writes it: 20,230 in English, 20.230 in Italian. */
@Composable
fun numberFormat(): NumberFormat {
    val locale = LocalConfiguration.current.locales[0]
    return remember(locale) { NumberFormat.getIntegerInstance(locale) }
}
