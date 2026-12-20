package com.callbackdev.thatsthenumber.widget

import android.content.Context
import androidx.compose.ui.unit.DpSize
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.model.AppPalette
import com.callbackdev.thatsthenumber.core.model.WidgetCardColor
import com.callbackdev.thatsthenumber.core.model.WidgetFinish
import com.callbackdev.thatsthenumber.core.model.WidgetGround
import com.callbackdev.thatsthenumber.core.model.WidgetLook
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Every form of the card, every ground, every standing of a day, drawn to `build/screenshots` to be
 * looked at after a change to the card (CLAUDE.md). Not an assertion: the arithmetic is pinned by
 * `CardFitTest`, and what is cut by `WidgetFitTest`.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w411dp-h891dp-xhdpi")
class WidgetGalleryTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val out = File("build/screenshots")

    @Test
    fun `every size`() {
        val board = HomeBoard(context)
        Grants.all.forEach { size ->
            board.row(size to renderCard(context, size) { TodayCardContent(WidgetSamples.model()) })
        }
        board.draw().saveTo(out, "widget-sizes")
    }

    @Test
    fun `every standing of a day, and no streak running`() {
        val board = HomeBoard(context)
        listOf(WidgetDays.mixed, WidgetDays.waiting, WidgetDays.done, WidgetDays.longest).forEach { today ->
            listOf(
                Grants.OneByOne,
                Grants.TwoByOne,
                Grants.FourByOne,
                Grants.TwoByTwo,
                Grants.FourByTwo,
            ).forEach { size ->
                board.row(size to renderCard(context, size) { TodayCardContent(WidgetSamples.model(today = today)) })
            }
        }
        board.draw().saveTo(out, "widget-states")
    }

    @Test
    fun `every ground, solid and see-through`() {
        val looks = listOf(
            WidgetLook(),
            WidgetLook(ground = WidgetGround.LIGHT),
            WidgetLook(ground = WidgetGround.DARK),
            WidgetLook(ground = WidgetGround.SYSTEM),
            WidgetLook(ground = WidgetGround.LIGHT, opacityPct = 70),
            WidgetLook(ground = WidgetGround.COLOR, opacityPct = 30),
        ) + WidgetCardColor.entries.filter { it != WidgetLook().cardColor }.map { WidgetLook(cardColor = it) }
        listOf(false, true).forEach { lightWallpaper ->
            val board = HomeBoard(context)
            looks.forEach { look ->
                board.row(
                    Grants.FourByTwo to
                        renderCard(context, Grants.FourByTwo) { TodayCardContent(WidgetSamples.model(look)) },
                )
            }
            board.draw(dark = !lightWallpaper)
                .saveTo(out, if (lightWallpaper) "widget-grounds-light" else "widget-grounds")
        }
    }

    @Test
    fun `the light and dark grounds in the paper dress`() {
        val board = HomeBoard(context)
        listOf(WidgetGround.LIGHT, WidgetGround.DARK).forEach { ground ->
            listOf(Grants.FourByOne, Grants.FourByTwo).forEach { size ->
                board.row(
                    size to renderCard(context, size) {
                        TodayCardContent(WidgetSamples.model(WidgetLook(ground = ground), palette = AppPalette.PAPER))
                    },
                )
            }
        }
        board.draw().saveTo(out, "widget-paper")
    }

    @Test
    fun `every finish, on every kind of ground`() {
        WidgetFinish.entries.forEach { finish ->
            fun card(size: DpSize, look: WidgetLook) =
                size to renderCard(context, size) { TodayCardContent(WidgetSamples.model(look)) }
            fun look(color: WidgetCardColor) = WidgetLook(cardColor = color, finish = finish)
            val board = HomeBoard(context)
            board.row(card(Grants.FourByOne, look(WidgetCardColor.AZURE)))
            board.row(card(Grants.FourByOne, look(WidgetCardColor.OCHRE)))
            board.row(
                card(Grants.TwoByTwo, look(WidgetCardColor.CLAY)),
                card(Grants.TwoByTwo, look(WidgetCardColor.PLUM)),
            )
            board.row(card(Grants.FourByTwo, look(WidgetCardColor.GREEN)))
            listOf(
                WidgetLook(ground = WidgetGround.LIGHT, finish = finish),
                WidgetLook(ground = WidgetGround.DARK, finish = finish),
                WidgetLook(cardColor = WidgetCardColor.TEAL, finish = finish, opacityPct = 60),
            ).forEach { board.row(card(Grants.FourByOne, it)) }
            board.draw().saveTo(out, "widget-finish-${finish.name.lowercase()}")
        }
    }

    @Test
    fun `the streaks and the date switched off`() {
        val board = HomeBoard(context)
        listOf(
            WidgetLook(showDate = false),
            WidgetLook(showStreak = false),
            WidgetLook(showDate = false, showStreak = false),
        ).forEach { look ->
            listOf(Grants.FourByOne, Grants.TwoByTwo, Grants.FourByTwo).forEach { size ->
                board.row(size to renderCard(context, size) { TodayCardContent(WidgetSamples.model(look)) })
            }
        }
        board.draw().saveTo(out, "widget-content")
    }

    @Test
    fun `a card that could not read the games`() {
        val board = HomeBoard(context)
        listOf(Grants.OneByOne, Grants.TwoByOne, Grants.FourByTwo).forEach { size ->
            board.row(size to renderCard(context, size) { TodayCardContent(WidgetModel.unavailable()) })
        }
        board.draw().saveTo(out, "widget-unavailable")
    }

    @Test
    @Config(qualifiers = "it-rIT-w411dp-h891dp-xhdpi")
    fun `in Italian`() {
        val board = HomeBoard(context)
        listOf(
            Grants.OneByOne,
            Grants.TwoByOne,
            Grants.FourByOne,
            Grants.TwoByTwo,
            Grants.FourByTwo,
            Grants.FourByThree,
        )
            .forEach { size ->
                board.row(size to renderCard(context, size) { TodayCardContent(WidgetSamples.model()) })
            }
        board.draw().saveTo(out, "widget-it")
    }

    @Test
    @Config(qualifiers = "es-rES-w411dp-h891dp-xhdpi")
    fun `in Spanish`() {
        val board = HomeBoard(context)
        listOf(
            Grants.OneByOne,
            Grants.TwoByOne,
            Grants.FourByOne,
            Grants.TwoByTwo,
            Grants.FourByTwo,
            Grants.FourByThree,
        )
            .forEach { size ->
                board.row(
                    size to
                        renderCard(context, size) { TodayCardContent(WidgetSamples.model(today = WidgetDays.mixed)) },
                )
            }
        board.draw().saveTo(out, "widget-es")
    }

    @Test
    @Config(qualifiers = "en-rGB-w411dp-h891dp-xhdpi", fontScale = 2f)
    fun `twice the text size`() {
        val board = HomeBoard(context)
        Grants.all.forEach { size ->
            board.row(size to renderCard(context, size) { TodayCardContent(WidgetSamples.model()) })
        }
        board.draw().saveTo(out, "widget-large-text")
    }
}
