package com.callbackdev.thatsthenumber.core.model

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
 * the phone's light or dark, the vivid dress, Google Sans. The levels, Hard, sound, touch, motion
 * and the lens join it with their phases.
 */
data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val palette: AppPalette = AppPalette.VIVID,
    val font: AppFont = AppFont.GOOGLE_SANS,
)
