package com.callbackdev.thatsthenumber.widget

import androidx.compose.ui.graphics.Color
import com.callbackdev.thatsthenumber.core.designsystem.theme.PieceColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.widgetDress
import com.callbackdev.thatsthenumber.core.model.AppPalette
import com.callbackdev.thatsthenumber.core.model.WidgetGround
import com.google.common.truth.Truth.assertThat
import org.junit.Test

/** The ink rule (PLANNING.md §8; the twin's ADR 0004), every ground, solid and see-through. */
class WidgetInkTest {
    @Test
    fun `a solid card is its own ground`() {
        assertThat(
            widgetInk(WidgetGround.COLOR, 100, night = false, wallpaperCarriesDarkInk = true),
        ).isEqualTo(WidgetInk.OVER_COLOR)
        assertThat(
            widgetInk(WidgetGround.LIGHT, 100, night = true, wallpaperCarriesDarkInk = false),
        ).isEqualTo(WidgetInk.ON_LIGHT)
        assertThat(
            widgetInk(WidgetGround.DARK, 50, night = false, wallpaperCarriesDarkInk = true),
        ).isEqualTo(WidgetInk.ON_DARK)
        assertThat(
            widgetInk(WidgetGround.SYSTEM, 100, night = true, wallpaperCarriesDarkInk = true),
        ).isEqualTo(WidgetInk.ON_DARK)
        assertThat(
            widgetInk(WidgetGround.SYSTEM, 100, night = false, wallpaperCarriesDarkInk = false),
        ).isEqualTo(WidgetInk.ON_LIGHT)
    }

    @Test
    fun `see-through, a light or dark card keeps its ink, the others ask the wallpaper`() {
        assertThat(
            widgetInk(WidgetGround.LIGHT, 20, night = true, wallpaperCarriesDarkInk = false),
        ).isEqualTo(WidgetInk.ON_LIGHT)
        assertThat(
            widgetInk(WidgetGround.DARK, 20, night = false, wallpaperCarriesDarkInk = true),
        ).isEqualTo(WidgetInk.ON_DARK)
        assertThat(
            widgetInk(WidgetGround.COLOR, 20, night = false, wallpaperCarriesDarkInk = true),
        ).isEqualTo(WidgetInk.ON_LIGHT)
        assertThat(
            widgetInk(WidgetGround.SYSTEM, 0, night = false, wallpaperCarriesDarkInk = false),
        ).isEqualTo(WidgetInk.ON_DARK)
    }

    @Test
    fun `a number found's mark takes the light tone wherever the ground is dark, and only there`() {
        val dress = widgetDress(AppPalette.VIVID)
        assertThat(cardPaletteFor(WidgetInk.OVER_COLOR, dress).found).isEqualTo(PieceColors.NumberRim)
        assertThat(cardPaletteFor(WidgetInk.ON_DARK, dress).found).isEqualTo(PieceColors.NumberRim)
        assertThat(cardPaletteFor(WidgetInk.ON_LIGHT, dress).found).isEqualTo(PieceColors.Number)
        assertThat(cardPaletteFor(WidgetInk.OVER_COLOR, dress).primary).isEqualTo(Color.White)
        assertThat(cardPaletteFor(WidgetInk.ON_LIGHT, dress).primary).isEqualTo(dress.lightScheme.onSurface)
    }
}
