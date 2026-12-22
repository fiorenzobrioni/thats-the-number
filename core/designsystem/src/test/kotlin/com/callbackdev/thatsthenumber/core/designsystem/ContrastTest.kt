package com.callbackdev.thatsthenumber.core.designsystem

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import com.callbackdev.thatsthenumber.core.designsystem.components.PLACED_ALPHA
import com.callbackdev.thatsthenumber.core.designsystem.theme.AccentColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.PieceColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.SlideTones
import com.callbackdev.thatsthenumber.core.designsystem.theme.accentOn
import com.callbackdev.thatsthenumber.core.designsystem.theme.lattice
import com.callbackdev.thatsthenumber.core.designsystem.theme.schemeFor
import com.callbackdev.thatsthenumber.core.designsystem.theme.slideBoard
import com.callbackdev.thatsthenumber.core.designsystem.theme.widgetCardContainer
import com.callbackdev.thatsthenumber.core.model.AppPalette
import com.callbackdev.thatsthenumber.core.model.WidgetCardColor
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

    /** The pieces' colours are the game's own, the same on every dress (PLANNING.md §7.2). */
    @Test
    fun `a piece's numeral reads on its ground`() {
        expect("the pieces", "onNumber on number", PieceColors.OnNumber, PieceColors.Number)
        expect("the pieces", "onChosen on chosen", PieceColors.OnChosen, PieceColors.Chosen)
        for (dress in dresses) {
            val s = dress.scheme
            // A key's symbol: the only piece's ground that follows the dress.
            expect(dress.name, "a key's symbol", s.onSurface, s.surfaceContainerHighest)
        }
    }

    /** Slide's tiles (PLANNING.md §7.2): every tone under its numeral, and its place in the series. */
    @Test
    fun `a Slide tile's numeral reads on its tone, and the ink blue is the 128's`() {
        SlideTones.ALL.forEachIndexed { step, tone ->
            expect("Slide's tones", "the numeral of ${2 shl step}", tone.ink, tone.ground)
        }
        assertWithMessage("the 128").that(SlideTones.of(6).ground).isEqualTo(PieceColors.Number)
        assertWithMessage("the 2048").that(SlideTones.of(10).ground).isEqualTo(PieceColors.Chosen)
        assertWithMessage("past the summit").that(SlideTones.of(12)).isEqualTo(SlideTones.of(10))
    }

    /**
     * On the board a tile is told from an empty cell by its numeral and its edge; where the tone is
     * nearly as dark as a dark page's cells its rim tells it, 3:1. The dashed outline of a cell where
     * a tile will enter, in the page's ink, is seen on every cell.
     */
    @Test
    fun `a Slide tile stands apart from the board's cells`() {
        for (dress in dresses) {
            val board = dress.scheme.slideBoard()
            expect(dress.name, "the outline on a cell", dress.scheme.onSurface, board.cell, SHAPE_CONTRAST)
            if (dress.scheme.surface.luminance() >= 0.2f) continue
            for (tone in SlideTones.ALL) {
                val edge = if (tone.rimmed) PieceColors.NumberRim else tone.ground
                expect(dress.name, "a tile against its cell", edge, board.cell, SHAPE_CONTRAST)
            }
        }
    }

    /**
     * The Lattice's grid (PLANNING.md §7.2): a number and a note on every cell they stand on, a clash's
     * ink on its three grounds, a number key once its number is all placed, and a sign on the board.
     */
    @Test
    fun `the Lattice's numbers, its clashes and its signs read on their grounds`() {
        for (dress in dresses) {
            val grid = dress.scheme.lattice()
            for ((where, ground) in listOf("an open cell" to grid.open, "a cell in line" to grid.inLine)) {
                expect(dress, "a number on $where", grid.ink, ground)
                expect(dress, "a clash on $where", grid.clash, ground)
            }
            expect(dress, "a clash on a number given", grid.clashOnGiven, PieceColors.Number)
            expect(dress, "a clash on the cell chosen", grid.clashOnChosen, PieceColors.Chosen)
            expect(dress.name, "a sign on the board", grid.ink, grid.board, SHAPE_CONTRAST)
            expect(dress.name, "a clash's sign on the board", grid.clash, grid.board, SHAPE_CONTRAST)
            expect(
                dress,
                "a key's number, all placed",
                PieceColors.OnNumber.copy(alpha = PLACED_ALPHA),
                PieceColors.Number,
            )
        }
    }

    /**
     * On a dark page the ink blue is nearly as dark as what is around it, and its rim is what keeps
     * the tile apart: 3:1, WCAG's threshold for a shape, from the page, from the card it stands on
     * and from a key's ground.
     */
    @Test
    fun `the ink blue's rim stands apart from every dark ground`() {
        for (dress in dresses.filter { it.scheme.surface.luminance() < 0.2f }) {
            val s = dress.scheme
            val grounds = listOf(
                "the page" to s.surface,
                "a card" to s.surfaceContainer,
                "a board's cell" to s.surfaceContainerHigh,
                "a key" to s.surfaceContainerHighest,
            )
            for ((ground, color) in grounds) {
                expect(dress.name, "the rim against $ground", PieceColors.NumberRim, color, SHAPE_CONTRAST)
            }
        }
        assertWithMessage("a dark dress to check").that(
            dresses.count {
                it.scheme.surface.luminance() < 0.2f
            },
        ).isEqualTo(2)
    }

    /**
     * The pavone inside the app (PLANNING.md §7.13): its words on a button's ground, a line in its ink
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
                ).that(accent.ground).isEqualTo(AccentColors.PavoneBright)
            } else {
                assertWithMessage("${dress.name}: the light tone").that(accent.ink).isEqualTo(AccentColors.Pavone)
            }
        }
    }

    @Test
    fun `the home-screen card's inks read on each of its colours`() {
        // The card's colour grounds carry white, and its quiet ink at 75% (PLANNING.md §8).
        for (color in WidgetCardColor.entries) {
            val ground = widgetCardContainer(color)
            expect("the $color card", "white", Color.White, ground)
            expect("the $color card", "the quiet ink", Color.White.copy(alpha = 0.75f), ground)
            // A number found's mark takes the ink blue's light tone on a dark card (the ink blue is
            // as dark as the cards: `CardPalette.found`), 3:1 from the ground, the contrast a shape
            // needs; and the amber of a game under way the same.
            expect("the $color card", "a number found's mark", PieceColors.NumberRim, ground, atLeast = SHAPE_CONTRAST)
            expect("the $color card", "a game under way's mark", PieceColors.Chosen, ground, atLeast = SHAPE_CONTRAST)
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
