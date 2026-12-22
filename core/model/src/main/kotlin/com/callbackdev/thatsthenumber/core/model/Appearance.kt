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
 * How much the pages move (PLANNING.md §7.7), the twin's three answers: [SYSTEM] as the phone asks,
 * the default; [LESS], every movement a fade whatever the phone says; [FULL], every movement played
 * even where the phone asks for less.
 */
enum class Motion {
    SYSTEM,
    LESS,
    FULL,
}

/**
 * What the player chose (PLANNING.md §5), and what a new player finds, which is written here only:
 * the phone's light or dark, the vivid dress, Google Sans, each game at the intermediate level, the
 * sounds and the vibration on, the motion as the phone's.
 *
 * @property levels the player's level, one a game (Open 37): the level today's game opens at and
 *   free play is played at, kept when it is chosen on the game page or in free play. A game missing
 *   here is at the intermediate level.
 * @property slideLevels the player's level at Slide's Problems and at its Quotients (Phase 4, §4.10),
 *   kept and read as [levels] are.
 * @property latticeNotes who writes the notes in the Lattice's cells (Phase 5, §4.11; Open 88): the
 *   player, until the app is asked for its own.
 * @property sound the game's sounds (PLANNING.md §6.6); on until turned off (Open 64).
 * @property haptics the touch under a number, a key and a refusal (§7.7); on until turned off.
 * @property firstRunDone the first run seen or skipped (§4.17): the phone's, never in a copy.
 * @property riddleLessonsDone the first Riddle played to its end, its lines said (§4.17): the
 *   phone's, never in a copy.
 */
data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val palette: AppPalette = AppPalette.VIVID,
    val font: AppFont = AppFont.GOOGLE_SANS,
    val levels: Map<GameKind, Level> = GameKind.entries.associateWith { Level.INTERMEDIATE },
    val slideLevels: Map<SlideMode, Level> = SlideMode.entries.filter { it.leveled }
        .associateWith { Level.INTERMEDIATE },
    val latticeNotes: LatticeNotes = LatticeNotes.HAND,
    val sound: Boolean = true,
    val haptics: Boolean = true,
    val motion: Motion = Motion.SYSTEM,
    val firstRunDone: Boolean = false,
    val riddleLessonsDone: Boolean = false,
) {
    /** The player's level at [kind]. */
    fun level(kind: GameKind): Level = levels[kind] ?: Level.INTERMEDIATE

    /** The player's level at Slide's [mode], one that is played at a level. */
    fun level(mode: SlideMode): Level {
        require(mode.leveled) { "$mode has no level" }
        return slideLevels[mode] ?: Level.INTERMEDIATE
    }
}
