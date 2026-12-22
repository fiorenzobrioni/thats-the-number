package com.callbackdev.thatsthenumber.feature.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.designsystem.theme.LocalSystemReducedMotion
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.model.AppFont
import com.callbackdev.thatsthenumber.core.model.AppPalette
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.LatticeNotes
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Motion
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.ThemeMode
import com.callbackdev.thatsthenumber.core.model.UserSettings
import com.callbackdev.thatsthenumber.core.testing.assertAccessible
import com.callbackdev.thatsthenumber.core.testing.walkPage
import com.callbackdev.thatsthenumber.core.testing.writeScreenshot
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Settings drawn from the player's choices (PLANNING.md §7.22, §7.23): how to play first, with its
 * four pictures said as examples and the guided game again; every choice said with its line, and a
 * touch on it asking for it; the motion's line under the phone's two answers; the rows that open the
 * system's language page, the licence, the source code, Your data and the licences; the page in
 * other states, in the three languages, dark, at twice the text size, on a narrow phone and an open
 * foldable. The licences page lists every library with the catalog's version.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w411dp-h891dp-xxhdpi")
class SettingsScreenTest {
    @get:Rule val compose = createComposeRule()

    private var backs = 0
    private var guided = 0
    private var languages = 0
    private var data = 0
    private var licences = 0
    private val levels = mutableListOf<Pair<GameKind, Level>>()
    private val slideLevels = mutableListOf<Pair<SlideMode, Level>>()
    private val latticeNotes = mutableListOf<LatticeNotes>()
    private val sounds = mutableListOf<Boolean>()
    private val haptics = mutableListOf<Boolean>()
    private val motions = mutableListOf<Motion>()
    private val themes = mutableListOf<ThemeMode>()
    private val palettes = mutableListOf<AppPalette>()
    private val fonts = mutableListOf<AppFont>()
    private val links = mutableListOf<String>()
    private var pins = 0
    private val homeCard = mutableStateOf<HomeCard?>(HomeCard.ADD)

    private fun draw(
        settings: UserSettings = UserSettings(),
        dark: Boolean = false,
        phoneReduced: Boolean = false,
        version: String = "0.30.0",
    ) {
        compose.setContent {
            ThatsTheNumberTheme(darkTheme = dark, palette = settings.palette, font = settings.font) {
                CompositionLocalProvider(LocalSystemReducedMotion provides phoneReduced) {
                    SettingsScreen(
                        settings = settings,
                        onBack = { backs++ },
                        actions = SettingsActions(
                            level = { kind, level -> levels += kind to level },
                            slideLevel = { mode, level -> slideLevels += mode to level },
                            latticeNotes = { latticeNotes += it },
                            appLanguage = { languages++ },
                            sound = { sounds += it },
                            haptics = { haptics += it },
                            motion = { motions += it },
                            theme = { themes += it },
                            palette = { palettes += it },
                            font = { fonts += it },
                            playGuided = { guided++ },
                            data = { data++ },
                            licences = { licences++ },
                            openLink = { links += it },
                            addCard = { pins++ },
                        ),
                        version = version,
                        homeCard = homeCard.value,
                    )
                }
            }
        }
    }

    private val page = hasTestTag(SettingsTags.PAGE)

    private fun said(tag: String): String? = compose.onNodeWithTag(tag).fetchSemanticsNode()
        .config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString()

    @Test
    fun `how to play comes first, a part a game with its picture said, and the first game again`() {
        draw()
        compose.onNodeWithText("Settings").assertExists()
        compose.onNodeWithContentDescription("How to play").assertExists()
        compose.onNodeWithText(
            "Reach the target from a few numbers. Two of them and an operation make a new one in their place; " +
                "each number once, and not all are needed.",
        ).assertExists()
        assertThat(said(SettingsTags.TARGET_PICTURE)).isEqualTo("An example: 2 times 3 makes 6.")
        assertThat(said(SettingsTags.RIDDLE_PICTURE))
            .isEqualTo("An example: 50, the number is lower; 25, it is higher; 37, found.")
        compose.onNodeWithText(
            "Push the tiles: two equal ones that meet become their sum. In Quotients you empty the board: two equal " +
                "ones vanish, and one that divides the other leaves the quotient.",
        ).assertExists()
        assertThat(
            said(SettingsTags.SLIDE_PICTURE),
        ).isEqualTo("An example: 2 and 2 make 4. In Quotients, 12 and 3 leave 4.")
        compose.onNodeWithText(
            "Fill the grid with a number’s divisors, each once in every row and column. A sign between two cells " +
                "looks at the one that divides the other; where there is no sign, neither does.",
        ).assertExists()
        assertThat(said(SettingsTags.LATTICE_PICTURE))
            .isEqualTo("An example: 3 divides 12; between 4 and 6, neither divides the other.")
        // Pictures, not buttons: nothing in them takes a touch.
        for (picture in listOf(SettingsTags.TARGET_PICTURE, SettingsTags.SLIDE_PICTURE, SettingsTags.LATTICE_PICTURE)) {
            compose.onNodeWithTag(picture).fetchSemanticsNode().let { node ->
                assertThat(node.config.getOrNull(SemanticsProperties.Role)).isNull()
                assertThat(node.children).isEmpty()
            }
        }
        compose.onNodeWithTag(SettingsTags.PLAY_GUIDED).performScrollTo().assertHasClickAction().performClick()
        assertThat(guided).isEqualTo(1)
        compose.writeScreenshot("settings-how-to-play")
        compose.assertAccessible()
    }

    @Test
    fun `each game's level is chosen there, the player's selected`() {
        draw(UserSettings(levels = mapOf(GameKind.TARGET to Level.BASE, GameKind.RIDDLE to Level.ADVANCED)))
        compose.onNodeWithTag(SettingsTags.level(GameKind.TARGET, Level.BASE)).performScrollTo().assertIsSelected()
        compose.onNodeWithTag(SettingsTags.level(GameKind.RIDDLE, Level.ADVANCED)).assertIsSelected()
        compose.onNodeWithText("The level today’s game opens at, and free play’s.").assertExists()
        compose.onNodeWithTag(SettingsTags.level(GameKind.TARGET, Level.ADVANCED)).performScrollTo().performClick()
        compose.onNodeWithTag(SettingsTags.level(GameKind.RIDDLE, Level.BASE)).performScrollTo().performClick()
        assertThat(levels).containsExactly(GameKind.TARGET to Level.ADVANCED, GameKind.RIDDLE to Level.BASE).inOrder()
    }

    @Test
    fun `Slide's two levels stand with the games', the player's selected`() {
        draw(UserSettings(slideLevels = mapOf(SlideMode.PROBLEM to Level.BASE, SlideMode.QUOTIENTS to Level.ADVANCED)))
        compose.onNodeWithText("Slide’s Problems").performScrollTo()
        compose.onNodeWithTag(SettingsTags.level(SlideMode.PROBLEM, Level.BASE)).performScrollTo().assertIsSelected()
        compose.onNodeWithTag(SettingsTags.level(SlideMode.QUOTIENTS, Level.ADVANCED)).performScrollTo()
            .assertIsSelected()
        compose.onNodeWithTag(SettingsTags.level(SlideMode.PROBLEM, Level.ADVANCED)).performScrollTo().performClick()
        compose.onNodeWithTag(SettingsTags.level(SlideMode.QUOTIENTS, Level.BASE)).performScrollTo().performClick()
        assertThat(slideLevels)
            .containsExactly(SlideMode.PROBLEM to Level.ADVANCED, SlideMode.QUOTIENTS to Level.BASE).inOrder()
        assertThat(levels).isEmpty()
        compose.writeScreenshot("settings-games")
    }

    @Test
    fun `who writes the Lattice's notes stands last among the games, after the levels' line`() {
        draw(UserSettings(latticeNotes = LatticeNotes.APP))
        compose.onNodeWithText("The Lattice’s notes").performScrollTo()
        compose.onNodeWithText("The app writes in each cell what the numbers placed and the signs leave it.")
            .assertExists()
        compose.onNodeWithTag(SettingsTags.latticeNotes(LatticeNotes.APP)).performScrollTo().assertIsSelected()
        val levels = compose.onNodeWithText("The level today’s game opens at, and free play’s.").getBoundsInRoot()
        val notes = compose.onNodeWithText("The Lattice’s notes").getBoundsInRoot()
        assertThat(levels.bottom).isLessThan(notes.top)
        compose.onNodeWithTag(SettingsTags.latticeNotes(LatticeNotes.HAND)).performClick()
        assertThat(latticeNotes).containsExactly(LatticeNotes.HAND)
        compose.assertAccessible()
        compose.writeScreenshot("settings-lattice-notes")
    }

    @Test
    fun `the Lattice's picture in the dark`() {
        draw(dark = true)
        compose.onNodeWithTag(SettingsTags.PLAY_GUIDED).performScrollTo()
        compose.writeScreenshot("settings-how-to-play-dark")
    }

    @Test
    fun `the home screen's card - added by a touch, on the home screen, or added by hand`() {
        draw()
        compose.onNodeWithText("Add the card").performScrollTo().assertExists()
        compose.onNodeWithText("Today’s numbers, done and still to play, and your streaks, on your home screen.")
            .assertExists()
        compose.onNodeWithTag(SettingsTags.HOME_CARD).assertHasClickAction().performClick()
        assertThat(pins).isEqualTo(1)
        compose.writeScreenshot("settings-home-card-add")

        homeCard.value = HomeCard.PLACED
        compose.waitForIdle()
        compose.onNodeWithText("The card is on your home screen").performScrollTo().assertExists()
        compose.onNodeWithText("Hold it there to choose what it stands on.").assertExists()
        compose.onNodeWithTag(SettingsTags.HOME_CARD).assertHasNoClickAction()

        homeCard.value = HomeCard.BY_HAND
        compose.waitForIdle()
        compose.onNodeWithText("Today’s numbers, on the home screen").performScrollTo().assertExists()
        compose.onNodeWithText("Add it from the home screen’s widgets: hold an empty spot, then Widgets.")
            .assertExists()
        compose.onNodeWithTag(SettingsTags.HOME_CARD).assertHasNoClickAction()
        compose.assertAccessible()
    }

    @Test
    fun `the switches say their state and ask for the other`() {
        draw(UserSettings(sound = true, haptics = false))
        compose.onNodeWithTag(SettingsTags.SOUND).performScrollTo().assertIsOn().performClick()
        compose.onNodeWithTag(SettingsTags.HAPTICS).performScrollTo().assertIsOff().performClick()
        assertThat(sounds).containsExactly(false)
        assertThat(haptics).containsExactly(true)
        compose.onNodeWithText("Short and soft, while you play. Silent whenever your phone is.").assertExists()
    }

    @Test
    fun `the motion's line says what the phone asks for now - full`() {
        draw(phoneReduced = false)
        compose.onNodeWithText(
            "Less motion turns every movement into a fade. Your phone asks for full motion now.",
        ).performScrollTo()
        compose.onNodeWithTag(SettingsTags.motion(Motion.SYSTEM)).performScrollTo().assertIsSelected()
        compose.onNodeWithTag(SettingsTags.motion(Motion.LESS)).performClick()
        compose.onNodeWithTag(SettingsTags.motion(Motion.FULL)).performClick()
        assertThat(motions).containsExactly(Motion.LESS, Motion.FULL).inOrder()
    }

    @Test
    fun `the motion's line says what the phone asks for now - less`() {
        draw(UserSettings(motion = Motion.FULL), phoneReduced = true)
        compose.onNodeWithText(
            "Less motion turns every movement into a fade. Your phone asks for less motion now.",
        ).performScrollTo()
        compose.onNodeWithTag(SettingsTags.motion(Motion.FULL)).performScrollTo().assertIsSelected()
        compose.writeScreenshot("settings-motion-phone-less")
    }

    @Test
    fun `the appearance chooses the theme, the dress and the typeface, each face drawn in itself`() {
        draw(UserSettings(themeMode = ThemeMode.DARK, palette = AppPalette.PAPER, font = AppFont.INTER))
        compose.onNodeWithTag(SettingsTags.theme(ThemeMode.DARK)).performScrollTo().assertIsSelected()
        compose.onNodeWithTag(SettingsTags.dress(AppPalette.PAPER)).performScrollTo().assertIsSelected()
        compose.onNodeWithTag(SettingsTags.font(AppFont.INTER)).performScrollTo().assertIsSelected()
        compose.onNodeWithText("Warm paper, amber").assertExists()
        compose.onNodeWithText("Whatever face your phone uses.").assertExists()
        compose.onNodeWithTag(SettingsTags.theme(ThemeMode.SYSTEM)).performScrollTo().performClick()
        compose.onNodeWithTag(SettingsTags.dress(AppPalette.VIVID)).performScrollTo().performClick()
        compose.onNodeWithTag(SettingsTags.font(AppFont.SYSTEM)).performScrollTo().performClick()
        assertThat(themes).containsExactly(ThemeMode.SYSTEM)
        assertThat(palettes).containsExactly(AppPalette.VIVID)
        assertThat(fonts).containsExactly(AppFont.SYSTEM)
    }

    @Test
    fun `the language row names the language the app speaks, and opens the system's page`() {
        draw()
        compose.onNodeWithTag(SettingsTags.APP_LANGUAGE).performScrollTo().performClick()
        compose.onNodeWithText("English").assertExists()
        compose.onNodeWithText("Every page speaks it. Your phone’s language settings keep the choice.").assertExists()
        assertThat(languages).isEqualTo(1)
    }

    @Test
    fun `your data, about and the credits open their pages`() {
        draw()
        compose.onNodeWithTag(SettingsTags.DATA).performScrollTo().performClick()
        compose.onNodeWithText(
            "That’s The Number sends nothing. A copy of your games leaves this phone only when you save one, " +
                "or when Android’s own backup takes it.",
        ).performScrollTo()
        compose.onNodeWithTag(SettingsTags.VERSION).performScrollTo()
        compose.onNodeWithText("0.30.0").assertExists()
        compose.onNodeWithText("Callback Dev").assertExists()
        compose.onNodeWithText("© 2026 Fiorenzo Brioni").assertExists()
        compose.onNodeWithTag(SettingsTags.LICENCE).performScrollTo().performClick()
        compose.onNodeWithTag(SettingsTags.SOURCE).performScrollTo().performClick()
        compose.onNodeWithText("Google Sans and Inter, under the SIL Open Font License.").performScrollTo()
        compose.onNodeWithTag(SettingsTags.LICENCES).performScrollTo().performClick()
        assertThat(data).isEqualTo(1)
        assertThat(links).containsExactly(LICENCE_URL, SOURCE_URL).inOrder()
        assertThat(licences).isEqualTo(1)
        compose.onNodeWithTag(SettingsTags.BACK).performClick()
        assertThat(backs).isEqualTo(1)
    }

    @Test
    fun `with no version read there is no version row`() {
        draw(version = "")
        compose.onNodeWithTag(SettingsTags.VERSION).assertDoesNotExist()
    }

    @Test
    fun `the links are the system's language page for this app, and the browser's`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val language = SettingsIntents.appLanguage(context)
        assertThat(language.action).isEqualTo(Settings.ACTION_APP_LOCALE_SETTINGS)
        assertThat(language.data).isEqualTo(Uri.parse("package:${context.packageName}"))
        listOf(LICENCE_URL, SOURCE_URL).forEach { url ->
            val browser = SettingsIntents.browser(url)
            assertThat(browser.action).isEqualTo(Intent.ACTION_VIEW)
            assertThat(browser.data).isEqualTo(Uri.parse(url))
        }
        assertThat(LICENCE_URL).isEqualTo("https://www.gnu.org/licenses/gpl-3.0.html")
        assertThat(SOURCE_URL).isEqualTo("https://github.com/fiorenzobrioni/thats-the-number")
    }

    @Test
    fun `the page whole`() {
        draw()
        compose.walkPage(page, "settings", maxScreens = 20)
    }

    @Test
    fun `the page in another state, in the dark`() {
        draw(
            UserSettings(
                themeMode = ThemeMode.DARK,
                palette = AppPalette.PAPER,
                font = AppFont.INTER,
                sound = false,
                haptics = false,
                motion = Motion.LESS,
                levels = mapOf(GameKind.TARGET to Level.ADVANCED, GameKind.RIDDLE to Level.BASE),
            ),
            dark = true,
        )
        compose.walkPage(page, "settings-dark", maxScreens = 20)
    }

    @Test
    @Config(qualifiers = "it-rIT-w411dp-h891dp-xxhdpi")
    fun `in Italian`() {
        draw()
        compose.onNodeWithText("Impostazioni").assertExists()
        assertThat(said(SettingsTags.TARGET_PICTURE)).isEqualTo("Un esempio: 2 per 3 fa 6.")
        assertThat(said(SettingsTags.RIDDLE_PICTURE))
            .isEqualTo("Un esempio: 50, il numero è più basso; 25, è più alto; 37, trovato.")
        assertThat(said(SettingsTags.SLIDE_PICTURE))
            .isEqualTo("Un esempio: 2 e 2 fanno 4. Nei Quozienti, 12 e 3 lasciano 4.")
        assertThat(said(SettingsTags.LATTICE_PICTURE))
            .isEqualTo("Un esempio: 3 divide 12; tra 4 e 6, nessuno dei due divide l’altro.")
        compose.onNodeWithText("Problemi di Scorri").assertExists()
        compose.onNodeWithText("Le note di Reticolo").assertExists()
        compose.onNodeWithText("Rigioca la prima partita").performScrollTo()
        compose.onNodeWithText("Italiano").performScrollTo()
        compose.onNodeWithText(
            "Con meno movimento ogni animazione diventa una dissolvenza. Ora il telefono chiede il movimento pieno.",
        ).performScrollTo()
        compose.walkPage(page, "settings-it", maxScreens = 20)
    }

    @Test
    @Config(qualifiers = "es-rES-w411dp-h891dp-xxhdpi")
    fun `in Spanish`() {
        draw(dark = true)
        compose.onNodeWithText("Ajustes").assertExists()
        assertThat(said(SettingsTags.TARGET_PICTURE)).isEqualTo("Un ejemplo: 2 por 3 da 6.")
        assertThat(said(SettingsTags.RIDDLE_PICTURE))
            .isEqualTo("Un ejemplo: 50, el número es menor; 25, es mayor; 37, encontrado.")
        assertThat(said(SettingsTags.SLIDE_PICTURE))
            .isEqualTo("Un ejemplo: 2 y 2 hacen 4. En Cocientes, 12 y 3 dejan 4.")
        assertThat(said(SettingsTags.LATTICE_PICTURE))
            .isEqualTo("Un ejemplo: 3 divide a 12; entre 4 y 6, ninguno divide al otro.")
        compose.onNodeWithText("Problemas de Desliza").assertExists()
        compose.onNodeWithText("Las notas de Retículo").assertExists()
        compose.onNodeWithText("Español").performScrollTo()
        compose.walkPage(page, "settings-es", maxScreens = 20)
    }

    @Test
    @Config(qualifiers = "it-rIT-w360dp-h640dp-xhdpi", fontScale = 2f)
    fun `at twice the text size nothing is cut, in Italian on a small phone`() {
        draw()
        compose.walkPage(page, "settings-large-text", maxScreens = 40)
    }

    @Test
    @Config(qualifiers = "en-rGB-w320dp-h568dp-xhdpi")
    fun `on a narrow phone the pictures and the segments fit`() {
        draw()
        compose.walkPage(page, "settings-320", maxScreens = 30)
    }

    @Test
    @Config(qualifiers = "en-rGB-w841dp-h701dp-xxhdpi")
    fun `on an open foldable the page is a centred column`() {
        draw()
        compose.walkPage(page, "settings-foldable", maxScreens = 20)
    }

    @Test
    fun `the licences page credits the app, the typefaces and every library with the catalog's version`() {
        var back = 0
        compose.setContent { ThatsTheNumberTheme { LicencesScreen(onBack = { back++ }) } }
        compose.onNodeWithText("Licences and sources").assertExists()
        compose.onNodeWithText("GNU General Public License v3.0 or later").performScrollTo()
        compose.onNodeWithText("Inter, by Rasmus Andersson").performScrollTo()
        assertThat(LIBRARIES).hasSize(13)
        // The home-screen card's two, with their versions from the catalog (PLANNING.md §1).
        compose.onNodeWithText("Jetpack Glance").performScrollTo()
        compose.onNodeWithText(BuildConfig.VERSION_GLANCE).assertExists()
        compose.onNodeWithText("WorkManager").performScrollTo()
        compose.onNodeWithText(BuildConfig.VERSION_WORK).assertExists()
        compose.onNodeWithText("Room").performScrollTo()
        compose.onNodeWithText(BuildConfig.VERSION_ROOM).assertExists()
        compose.onNodeWithText("Jetpack Compose, Material 3").performScrollTo()
        compose.onNodeWithText(BuildConfig.VERSION_COMPOSE_BOM).assertExists()
        compose.onNodeWithText(
            "Made by the app’s own code, from a few lines of arithmetic. No recording, nothing borrowed.",
        ).performScrollTo()
        compose.walkPage(hasTestTag(SettingsTags.LICENCES_PAGE), "licences", maxScreens = 20)
        compose.onNodeWithTag(SettingsTags.BACK).performClick()
        assertThat(back).isEqualTo(1)
    }

    @Test
    @Config(qualifiers = "es-rES-w360dp-h640dp-xhdpi", fontScale = 2f)
    fun `the licences page at twice the text size, in Spanish`() {
        compose.setContent { ThatsTheNumberTheme { LicencesScreen(onBack = {}) } }
        compose.onNodeWithText("Licencias y fuentes").assertExists()
        compose.walkPage(hasTestTag(SettingsTags.LICENCES_PAGE), "licences-large-text", maxScreens = 40)
    }
}
