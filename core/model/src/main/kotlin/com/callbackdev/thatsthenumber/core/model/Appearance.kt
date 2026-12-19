package com.callbackdev.thatsthenumber.core.model

import com.callbackdev.thatsthenumber.core.model.scripts.Script

/** Light, dark, or whatever the phone says: the player's choice, the phone's by default. */
enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

/**
 * Which of the family's two dresses the app wears when it is not wearing the wallpaper's:
 * [PAPER], warm white and amber; [VIVID], cool white and azure, the default. The feedback's
 * colours are the game's own and never change with the dress.
 */
enum class AppPalette {
    PAPER,
    VIVID,
}

/**
 * The typeface: two bundled faces, the same drawing on every phone, and the phone's own sans as
 * the third answer.
 */
enum class AppFont {
    GOOGLE_SANS,
    INTER,
    SYSTEM,
}

/**
 * What the player chose (PLANNING.md §5), and what a new player finds, which is written here only:
 * the phone's light or dark, the vivid dress, Google Sans; free play at the intermediate level in
 * every script, and Hard off. Sound, touch, motion and the lens join it with their phases.
 *
 * @property levels the level free play is played at, a script each (PLANNING.md §4.13); the daily
 *   ignores it. A script missing here is at the intermediate level.
 * @property hard whether a game not yet begun is played in Hard (PLANNING.md §4.4), in every script
 *   and mode.
 */
data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val palette: AppPalette = AppPalette.VIVID,
    val font: AppFont = AppFont.GOOGLE_SANS,
    val levels: Map<Script, Level> = Script.entries.associateWith { Level.INTERMEDIATE },
    val hard: Boolean = false,
) {
    /** The level free play of [script] is played at. */
    fun level(script: Script): Level = levels[script] ?: Level.INTERMEDIATE
}
