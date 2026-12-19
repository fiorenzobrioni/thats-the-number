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
 * the phone's light or dark, the vivid dress, Google Sans, and each game at the intermediate level.
 * Sound, touch and motion join it with their phases.
 *
 * @property levels the player's level, one a game (Open 37): the level today's game opens at and
 *   free play is played at, kept when it is chosen on the game page or in free play. A game missing
 *   here is at the intermediate level.
 */
data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val palette: AppPalette = AppPalette.VIVID,
    val font: AppFont = AppFont.GOOGLE_SANS,
    val levels: Map<GameKind, Level> = GameKind.entries.associateWith { Level.INTERMEDIATE },
) {
    /** The player's level at [kind]. */
    fun level(kind: GameKind): Level = levels[kind] ?: Level.INTERMEDIATE
}
