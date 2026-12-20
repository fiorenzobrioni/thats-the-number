package com.callbackdev.thatsthenumber.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import com.callbackdev.thatsthenumber.core.model.AppPalette
import com.callbackdev.thatsthenumber.core.model.WidgetCardColor

/*
 * The colours a home-screen card can wear ([WidgetCardColor], PLANNING.md §8): the family's seven,
 * hex for hex, each a dark ground under white ink, measured against the inks they carry: white
 * never under 7.8:1, the 75% quiet ink never under 5.2:1 (`ContrastTest`). A new card wears the
 * azure, the nearest of the seven to the pavone (Open 63; `tools/measure/card_colour.py`), where the
 * twin's wears the clay.
 *
 * They are not roles and they do not follow the dress: the player is choosing what colour a card
 * on their wallpaper is, which is a different act from the app's own colour. So this is a table
 * of hexes, and it lives in `theme/`, the one place hexes are allowed to.
 */

/** The ground each colour paints, at full solidity; the player's opacity thins it. */
fun widgetCardContainer(color: WidgetCardColor): Color = when (color) {
    WidgetCardColor.BLUE -> Color(0xFF0F3B6B)
    WidgetCardColor.AZURE -> Color(0xFF0F5580)
    WidgetCardColor.GREEN -> Color(0xFF17572E)
    WidgetCardColor.TEAL -> Color(0xFF0F5B5B)
    WidgetCardColor.PLUM -> Color(0xFF4A2C63)
    WidgetCardColor.CLAY -> Color(0xFF7A3320)
    WidgetCardColor.OCHRE -> Color(0xFF5C4A0E)
}

/**
 * One dress as a card needs it: both schemes at once. A card cannot ask the theme which mode it is
 * in (the launcher draws it, on a ground the app does not control), so it resolves every colour
 * itself against the ground it really has.
 */
data class WidgetDress(val lightScheme: ColorScheme, val darkScheme: ColorScheme) {
    fun scheme(dark: Boolean): ColorScheme = if (dark) darkScheme else lightScheme
}

/** [palette]'s dress, both its schemes. The pieces' colours keep their own, as in the game. */
fun widgetDress(palette: AppPalette): WidgetDress = WidgetDress(
    lightScheme = schemeFor(palette, dark = false),
    darkScheme = schemeFor(palette, dark = true),
)
