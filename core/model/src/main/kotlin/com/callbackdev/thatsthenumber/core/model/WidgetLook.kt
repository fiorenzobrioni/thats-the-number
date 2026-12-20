package com.callbackdev.thatsthenumber.core.model

/**
 * The seven colours a home-screen card can wear (PLANNING.md §8), the family's, hex for hex: their
 * hexes are the design system's, the one place hexes live.
 */
enum class WidgetCardColor { BLUE, AZURE, GREEN, TEAL, PLUM, CLAY, OCHRE }

/**
 * What a card is painted on: the app's light or dark surface, whichever the phone is in, or one of
 * the seven colours ([WidgetLook.cardColor]).
 */
enum class WidgetGround { LIGHT, DARK, SYSTEM, COLOR }

/**
 * How a card's ground is finished (the family's, PLANNING.md §8): [FLAT], the colour alone, as every
 * new card is; or one of three lights drawn from that colour, each with a shape of its own so the
 * four are told apart at a glance: [GLOW], a light in the upper-left corner over a ground that
 * deepens away from it; [GLASS], light from above and a thread along the top edge; [AURORA], two hues
 * washed in from opposite corners.
 */
enum class WidgetFinish { FLAT, GLOW, GLASS, AURORA }

/**
 * One card's look, chosen in its settings and kept per card (PLANNING.md §5, the `widgets` file,
 * never backed up: a restore renews the cards' ids). A new card is solid, flat and azure, the
 * nearest of the seven to the app's pavone (Open 63; `tools/measure/card_colour.py`), so it is told
 * from the twin's clay beside it.
 *
 * @property opacityPct the ground's opacity, 0 to 100; the ink never thins with it.
 * @property cardColor kept while another ground is picked, so coming back finds it.
 * @property showStreak the streaks: their line on a tall card, their column on a row. Whether there
 *   is room is the grant's decision; this can only take it away.
 * @property showDate the tall card's date, under the eyebrow; the same rule.
 */
data class WidgetLook(
    val ground: WidgetGround = WidgetGround.COLOR,
    val opacityPct: Int = DEFAULT_OPACITY,
    val cardColor: WidgetCardColor = WidgetCardColor.AZURE,
    val finish: WidgetFinish = WidgetFinish.FLAT,
    val showStreak: Boolean = true,
    val showDate: Boolean = true,
) {
    init {
        require(opacityPct in 0..100) { "an opacity is a share: $opacityPct" }
    }

    companion object {
        /** Solid: below half, the ink has to ask the wallpaper, a different conversation. */
        const val DEFAULT_OPACITY: Int = 100
    }
}
