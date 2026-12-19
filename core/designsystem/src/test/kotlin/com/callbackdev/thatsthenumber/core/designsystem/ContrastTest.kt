package com.callbackdev.thatsthenumber.core.designsystem

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import com.callbackdev.thatsthenumber.core.designsystem.theme.AccentColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.FeedbackColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.accentOn
import com.callbackdev.thatsthenumber.core.designsystem.theme.schemeFor
import com.callbackdev.thatsthenumber.core.model.AppPalette
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test

/**
 * Every ink the app sets text in reads on every ground it stands on, in both dresses and both
 * themes: WCAG's 4.5:1 for text, the Accessibility Scanner's threshold. The generated schemes are
 * never hand-edited, so this pins the pairs the screens use. A screen that sets text on a new pair
 * adds it here.
 */
class ContrastTest {
    private val dresses = AppPalette.entries.flatMap { palette ->
        listOf(false, true).map { dark ->
            Dress("$palette ${if (dark) "dark" else "light"}", schemeFor(palette, dark))
        }
    }

    private class Dress(val name: String, val scheme: ColorScheme)

    @Test
    fun `text reads on every ground it is set on`() {
        for (dress in dresses) {
            val s = dress.scheme
            val grounds = listOf(
                "surface" to s.surface,
                "surfaceContainerLow" to s.surfaceContainerLow,
                "surfaceContainer" to s.surfaceContainer,
                "surfaceContainerHigh" to s.surfaceContainerHigh,
                "surfaceContainerHighest" to s.surfaceContainerHighest,
            )
            for ((ground, color) in grounds) {
                expect(dress, "onSurface on $ground", s.onSurface, color)
                expect(dress, "onSurfaceVariant on $ground", s.onSurfaceVariant, color)
                expect(dress, "primary on $ground", s.primary, color)
                expect(dress, "error on $ground", s.error, color)
            }
            expect(dress, "onPrimary on primary", s.onPrimary, s.primary)
            expect(dress, "onPrimaryContainer on primaryContainer", s.onPrimaryContainer, s.primaryContainer)
            expect(dress, "onSecondaryContainer on secondaryContainer", s.onSecondaryContainer, s.secondaryContainer)
            expect(dress, "onErrorContainer on errorContainer", s.onErrorContainer, s.errorContainer)
            expect(dress, "inverseOnSurface on inverseSurface", s.inverseOnSurface, s.inverseSurface)
        }
    }

    /** The marks' colours are the game's own, the same on every dress (PLANNING.md §7.2). */
    @Test
    fun `a mark's symbol reads on its ground`() {
        expect("the marks", "onRight on right", FeedbackColors.OnRight, FeedbackColors.Right)
        expect("the marks", "onElsewhere on elsewhere", FeedbackColors.OnElsewhere, FeedbackColors.Elsewhere)
        for (dress in dresses) {
            val s = dress.scheme
            // An absent tile, a tile typed and not yet marked: the only grounds that follow the dress.
            expect(dress.name, "an absent tile's ink", s.onSurfaceVariant, s.surfaceContainerHighest)
            expect(dress.name, "a typed tile's ink", s.onSurface, s.surfaceContainerHigh)
        }
    }

    /**
     * On a dark page the right place's ink blue is nearly as dark as what is around it, and its
     * rim is what keeps the tile apart: 3:1, WCAG's threshold for a shape, from the page, from an
     * empty tile, from a typed one and from an absent one.
     */
    @Test
    fun `the right place's rim stands apart from every dark ground`() {
        for (dress in dresses.filter { it.scheme.surface.luminance() < 0.2f }) {
            val s = dress.scheme
            val grounds = listOf(
                "the page" to s.surface,
                "an empty tile" to s.surfaceContainerLow,
                "a typed tile" to s.surfaceContainerHigh,
                "an absent tile" to s.surfaceContainerHighest,
            )
            for ((ground, color) in grounds) {
                expect(dress.name, "the rim against $ground", FeedbackColors.RightRim, color, SHAPE_CONTRAST)
            }
        }
        assertWithMessage("a dark dress to check").that(
            dresses.count {
                it.scheme.surface.luminance() < 0.2f
            },
        ).isEqualTo(2)
    }

    /**
     * The viola inside the app (PLANNING.md §7.16): its words on a button's ground, a line in its ink
     * on every ground of the page it is set on, and on a dark page the button 3:1 from the card it
     * lies on, so it reads as a button and not as a hole.
     */
    @Test
    fun `the accent reads on every page it is spent on`() {
        for (dress in dresses) {
            val s = dress.scheme
            val accent = accentOn(s.surface)
            expect(dress, "the accent button's words", accent.onGround, accent.ground)
            val grounds = listOf(
                "surface" to s.surface,
                "surfaceContainerLow" to s.surfaceContainerLow,
                "surfaceContainer" to s.surfaceContainer,
                "surfaceContainerHigh" to s.surfaceContainerHigh,
                "surfaceContainerHighest" to s.surfaceContainerHighest,
            )
            for ((ground, color) in grounds) expect(dress, "the accent's ink on $ground", accent.ink, color)
            if (s.surface.luminance() < 0.2f) {
                expect(
                    dress.name,
                    "the accent button against its card",
                    accent.ground,
                    s.surfaceContainer,
                    SHAPE_CONTRAST,
                )
                assertWithMessage(
                    "${dress.name}: the dark tones",
                ).that(accent.ground).isEqualTo(AccentColors.ViolaBright)
            } else {
                assertWithMessage("${dress.name}: the light tone").that(accent.ink).isEqualTo(AccentColors.Viola)
            }
        }
    }

    private fun expect(dress: Dress, what: String, ink: Color, ground: Color) = expect(dress.name, what, ink, ground)

    private fun expect(where: String, what: String, ink: Color, ground: Color, atLeast: Double = TEXT_CONTRAST) {
        val ratio = contrast(ink.compositeOver(ground), ground)
        assertWithMessage("$where: $what is ${"%.2f".format(ratio)}:1").that(ratio).isAtLeast(atLeast)
    }

    private fun contrast(a: Color, b: Color): Double {
        val (light, dark) = listOf(a.luminance(), b.luminance()).sortedDescending()
        return (light + 0.05) / (dark + 0.05)
    }

    private companion object {
        const val TEXT_CONTRAST = 4.5
        const val SHAPE_CONTRAST = 3.0
    }
}
