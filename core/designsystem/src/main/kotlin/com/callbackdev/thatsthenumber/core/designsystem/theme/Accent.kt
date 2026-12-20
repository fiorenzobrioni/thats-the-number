package com.callbackdev.thatsthenumber.core.designsystem.theme

import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/**
 * The app's own colour inside the app (PLANNING.md §7.13; the owner, §15, 20 Dec 2026): the
 * launcher mark's pavone, a peacock blue, one step deeper where it stands on a page, its hue kept.
 * Like the pieces' colours it follows neither the dress nor the wallpaper, and it is spent on three
 * things only: the start page's one button while a game of today is to play or to take up, the line
 * a number found is greeted with, and a milestone the moment it is reached. The tones are measured by
 * `tools/measure/accent.py` and their pairs pinned by `ContrastTest`.
 */
object AccentColors {
    /** On a light page: a button's ground under white, and the ink of a line set on the page. */
    val Pavone = Color(0xFF026279)

    /**
     * On a dark page a button's ground: the pavone a step lighter. The light tone is too near a dark
     * page to read as a button there; this stands 3:1 from the card under it and keeps its white
     * words above 4.5:1.
     */
    val PavoneBright = Color(0xFF1F748C)

    /** On a dark page the ink of a line: the pavone, lit, 4.5:1 on every dark ground. */
    val PavoneLight = Color(0xFF59B9D8)

    /** What is written on a button's ground, light or dark. */
    val OnAccent = Color.White
}

/** The accent as a page wears it: a button's [ground] and what is written [onGround], and the [ink] of a line. */
@Immutable
data class Accent(val ground: Color, val onGround: Color, val ink: Color)

/** The accent for a page whose ground is [surface]: the dark tones where the page is dark. */
fun accentOn(surface: Color): Accent = if (surface.luminance() < DARK_PAGE) {
    Accent(AccentColors.PavoneBright, AccentColors.OnAccent, AccentColors.PavoneLight)
} else {
    Accent(AccentColors.Pavone, AccentColors.OnAccent, AccentColors.Pavone)
}

/** The accent for the page being drawn. */
@Composable
@ReadOnlyComposable
fun accent(): Accent = accentOn(MaterialTheme.colorScheme.surface)

/**
 * The one button in the app's own colour: the thing to do today. A page has one at most, and none
 * once it is done; every other button keeps the dress's ink.
 */
@Composable
fun accentButtonColors(): ButtonColors = accent().let {
    ButtonDefaults.buttonColors(containerColor = it.ground, contentColor = it.onGround)
}

/**
 * Every other button: the page's ink, its words in the page's ground. On the game page a colour is a
 * mark's, and the dress's primary is worn nowhere (PLANNING.md §7.2); a button there is ink.
 */
@Composable
fun inkButtonColors(): ButtonColors = ButtonDefaults.buttonColors(
    containerColor = MaterialTheme.colorScheme.inverseSurface,
    contentColor = MaterialTheme.colorScheme.inverseOnSurface,
)
