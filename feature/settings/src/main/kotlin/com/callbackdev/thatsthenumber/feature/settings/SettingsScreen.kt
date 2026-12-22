package com.callbackdev.thatsthenumber.feature.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.callbackdev.thatsthenumber.core.designsystem.components.ChoiceRow
import com.callbackdev.thatsthenumber.core.designsystem.components.ChoiceSegments
import com.callbackdev.thatsthenumber.core.designsystem.theme.ScreenMargin
import com.callbackdev.thatsthenumber.core.designsystem.theme.balanced
import com.callbackdev.thatsthenumber.core.designsystem.theme.fontFamilyOf
import com.callbackdev.thatsthenumber.core.designsystem.theme.padding
import com.callbackdev.thatsthenumber.core.designsystem.theme.pageGutter
import com.callbackdev.thatsthenumber.core.designsystem.theme.systemReducedMotion
import com.callbackdev.thatsthenumber.core.designsystem.words.gameName
import com.callbackdev.thatsthenumber.core.designsystem.words.latticeNotesName
import com.callbackdev.thatsthenumber.core.designsystem.words.levelName
import com.callbackdev.thatsthenumber.core.designsystem.words.slideGamesName
import com.callbackdev.thatsthenumber.core.model.AppFont
import com.callbackdev.thatsthenumber.core.model.AppPalette
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.LatticeNotes
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Motion
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.ThemeMode
import com.callbackdev.thatsthenumber.core.model.UserSettings
import com.callbackdev.thatsthenumber.core.designsystem.R as DSR

/** What the page's rows ask for: the screen is a plain composable a test draws from a state. */
@Immutable
class SettingsActions(
    val level: (GameKind, Level) -> Unit = { _, _ -> },
    val slideLevel: (SlideMode, Level) -> Unit = { _, _ -> },
    val latticeNotes: (LatticeNotes) -> Unit = {},
    val appLanguage: () -> Unit = {},
    val sound: (Boolean) -> Unit = {},
    val haptics: (Boolean) -> Unit = {},
    val motion: (Motion) -> Unit = {},
    val theme: (ThemeMode) -> Unit = {},
    val palette: (AppPalette) -> Unit = {},
    val font: (AppFont) -> Unit = {},
    val playGuided: () -> Unit = {},
    val data: () -> Unit = {},
    val licences: () -> Unit = {},
    val openLink: (String) -> Unit = {},
    val addCard: () -> Unit = {},
)

/**
 * Settings (PLANNING.md §7.22), drawn from the player's choices alone, the twin's in its order:
 * how to play (§7.23), first, for whoever comes back after a while; the games' levels; the app's
 * language (the system's per-app page, opened, never copied); sound, touch and motion; the
 * appearance; the copies; about (what the app sends, nothing; its version, who makes it, whose it
 * is, its licence and where its code is); the credits, and the page with every source. [homeCard]
 * is where the home-screen card stands (PLANNING.md §8, the pin request): its section comes after
 * the games', and null draws none.
 *
 * The sections arrive one after another the first time the page is drawn, at rest under reduced
 * motion. [version] is the app's, read by the route; empty draws no row.
 */
@Composable
fun SettingsScreen(
    settings: UserSettings,
    onBack: () -> Unit,
    actions: SettingsActions,
    modifier: Modifier = Modifier,
    version: String = "",
    homeCard: HomeCard? = null,
) {
    val arrived = rememberSaveable { mutableStateOf(false) }
    Surface(modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top)),
        ) {
            SettingsTopBar(stringResource(R.string.settings_title), onBack)
            Column(
                Modifier
                    .fillMaxSize()
                    .testTag(SettingsTags.PAGE)
                    .verticalScroll(rememberScrollState())
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
                    .padding(pageGutter())
                    .padding(horizontal = ScreenMargin)
                    .padding(top = 8.dp, bottom = 40.dp),
                verticalArrangement = Arrangement.spacedBy(28.dp),
            ) {
                HowToPlay(actions.playGuided, Modifier.arrive(0, arrived))
                GamesSection(settings, actions, Modifier.arrive(1, arrived))
                homeCard?.let { HomeCardSection(it, actions, Modifier.arrive(2, arrived)) }
                SettingsSection(stringResource(R.string.settings_language_section), Modifier.arrive(3, arrived)) {
                    LinkRow(
                        title = stringResource(R.string.settings_language_now),
                        line = stringResource(R.string.settings_language_line),
                        onClick = actions.appLanguage,
                        tag = SettingsTags.APP_LANGUAGE,
                        external = true,
                    )
                }
                FeelSection(settings, actions, Modifier.arrive(4, arrived))
                AppearanceSection(settings, actions, Modifier.arrive(5, arrived))
                SettingsSection(stringResource(R.string.settings_copies), Modifier.arrive(6, arrived)) {
                    LinkRow(
                        title = stringResource(R.string.settings_data),
                        line = stringResource(R.string.settings_data_line),
                        onClick = actions.data,
                        tag = SettingsTags.DATA,
                    )
                }
                AboutSection(version, actions, Modifier.arrive(7, arrived))
                CreditsSection(actions, Modifier.arrive(8, arrived))
            }
        }
    }
}

/**
 * Each game with its three levels, the player's chosen (Open 37): the same choice the game page and
 * free play keep; then Slide's Problems and Quotients, the choice Slide's page keeps, and the line that
 * says what a level is for. Last, who writes the Lattice's notes, which has no level: the choice its page
 * keeps (PLANNING.md §7.27).
 */
@Composable
private fun GamesSection(settings: UserSettings, actions: SettingsActions, modifier: Modifier = Modifier) {
    SettingsSection(stringResource(R.string.settings_games), modifier) {
        GameKind.entries.forEachIndexed { i, kind ->
            if (i > 0) RowDivider()
            ChoiceBlock(title = stringResource(gameName(kind)), line = null) {
                ChoiceSegments(
                    options = Level.entries,
                    selected = settings.level(kind),
                    label = { stringResource(levelName(it)) },
                    onSelect = { actions.level(kind, it) },
                    tag = { SettingsTags.level(kind, it) },
                )
            }
        }
        SlideMode.entries.filter { it.leveled }.forEach { mode ->
            RowDivider()
            val problems = mode == SlideMode.PROBLEM
            ChoiceBlock(
                // Quotients says itself; "Problems" alone, among the games, would not say whose.
                title = stringResource(if (problems) R.string.settings_slide_problems else slideGamesName(mode)),
                line = null,
            ) {
                ChoiceSegments(
                    options = Level.entries,
                    selected = settings.level(mode),
                    label = { stringResource(levelName(it)) },
                    onSelect = { actions.slideLevel(mode, it) },
                    tag = { SettingsTags.level(mode, it) },
                )
            }
        }
        Text(
            text = stringResource(R.string.settings_games_line),
            style = MaterialTheme.typography.bodyMedium.balanced(),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
        )
        RowDivider()
        ChoiceBlock(
            title = stringResource(R.string.settings_lattice_notes),
            line = stringResource(DSR.string.lattice_notes_line),
        ) {
            ChoiceSegments(
                options = LatticeNotes.entries,
                selected = settings.latticeNotes,
                label = { stringResource(latticeNotesName(it)) },
                onSelect = actions.latticeNotes,
                tag = SettingsTags::latticeNotes,
            )
        }
    }
}

/**
 * Where the home-screen card stands (PLANNING.md §8): one to add, in a touch, where the launcher takes
 * the request; on a home screen already; or to be added from the launcher's own widgets, where it
 * does not.
 */
enum class HomeCard { ADD, PLACED, BY_HAND }

@Composable
private fun HomeCardSection(card: HomeCard, actions: SettingsActions, modifier: Modifier = Modifier) {
    SettingsSection(stringResource(R.string.settings_card_section), modifier) {
        when (card) {
            HomeCard.ADD -> LinkRow(
                title = stringResource(R.string.settings_card_add),
                line = stringResource(R.string.settings_card_add_line),
                onClick = actions.addCard,
                tag = SettingsTags.HOME_CARD,
            )

            HomeCard.PLACED -> TextRow(
                title = stringResource(R.string.settings_card_placed),
                line = stringResource(R.string.settings_card_placed_line),
                tag = SettingsTags.HOME_CARD,
            )

            HomeCard.BY_HAND -> TextRow(
                title = stringResource(R.string.settings_card_by_hand),
                line = stringResource(R.string.settings_card_by_hand_line),
                tag = SettingsTags.HOME_CARD,
            )
        }
    }
}

@Composable
private fun FeelSection(settings: UserSettings, actions: SettingsActions, modifier: Modifier = Modifier) {
    SettingsSection(stringResource(R.string.settings_feel), modifier) {
        SwitchRow(
            title = stringResource(R.string.settings_sound),
            line = stringResource(R.string.settings_sound_line),
            checked = settings.sound,
            onChange = actions.sound,
            tag = SettingsTags.SOUND,
        )
        RowDivider()
        SwitchRow(
            title = stringResource(R.string.settings_haptics),
            line = stringResource(R.string.settings_haptics_line),
            checked = settings.haptics,
            onChange = actions.haptics,
            tag = SettingsTags.HAPTICS,
        )
        RowDivider()
        // What "as the phone" means on this phone now, so the choice is not a guess.
        val phone = stringResource(
            if (systemReducedMotion()) R.string.settings_motion_phone_less else R.string.settings_motion_phone_full,
        )
        ChoiceBlock(
            title = stringResource(R.string.settings_motion),
            line = stringResource(R.string.settings_motion_line, phone),
        ) {
            ChoiceSegments(
                options = Motion.entries,
                selected = settings.motion,
                label = { stringResource(motionName(it)) },
                onSelect = actions.motion,
                tag = SettingsTags::motion,
            )
        }
    }
}

@Composable
private fun AppearanceSection(settings: UserSettings, actions: SettingsActions, modifier: Modifier = Modifier) {
    SettingsSection(stringResource(R.string.settings_appearance), modifier) {
        ChoiceBlock(title = stringResource(R.string.settings_theme), line = null) {
            ChoiceSegments(
                options = ThemeMode.entries,
                selected = settings.themeMode,
                label = { stringResource(themeName(it)) },
                onSelect = actions.theme,
                tag = SettingsTags::theme,
            )
        }
        RowDivider()
        ChoiceBlock(
            title = stringResource(R.string.settings_dress),
            line = stringResource(R.string.settings_dress_line),
        ) {
            Column(Modifier.selectableGroup()) {
                AppPalette.entries.forEach { palette ->
                    ChoiceRow(
                        title = stringResource(dressName(palette)),
                        line = stringResource(dressLine(palette)),
                        selected = settings.palette == palette,
                        onClick = { actions.palette(palette) },
                        modifier = Modifier.testTag(SettingsTags.dress(palette)),
                    )
                }
            }
        }
        RowDivider()
        ChoiceBlock(title = stringResource(R.string.settings_font), line = null) {
            Column(Modifier.selectableGroup()) {
                AppFont.entries.forEach { font ->
                    ChoiceRow(
                        title = stringResource(fontName(font)),
                        line = stringResource(fontLine(font)),
                        selected = settings.font == font,
                        onClick = { actions.font(font) },
                        modifier = Modifier.testTag(SettingsTags.font(font)),
                        // Each face shown in itself; the phone's own is the platform's default.
                        fontFamily = fontFamilyOf(font),
                    )
                }
            }
        }
    }
}

@Composable
private fun AboutSection(version: String, actions: SettingsActions, modifier: Modifier = Modifier) {
    SettingsSection(stringResource(R.string.settings_about), modifier) {
        Text(
            text = stringResource(R.string.settings_privacy),
            style = MaterialTheme.typography.bodyLarge.balanced(),
            modifier = Modifier
                .fillMaxWidth()
                .semantics(mergeDescendants = true) {}
                .testTag(SettingsTags.PRIVACY)
                .padding(horizontal = 20.dp, vertical = 16.dp),
        )
        if (version.isNotEmpty()) {
            RowDivider()
            TextRow(stringResource(R.string.settings_version), version, SettingsTags.VERSION)
        }
        RowDivider()
        TextRow(
            title = stringResource(R.string.settings_developer),
            line = stringResource(R.string.settings_developer_name),
            tag = SettingsTags.DEVELOPER,
        )
        RowDivider()
        TextRow(
            title = stringResource(R.string.settings_copyright),
            line = stringResource(R.string.settings_copyright_line),
            tag = SettingsTags.COPYRIGHT,
        )
        RowDivider()
        LinkRow(
            title = stringResource(R.string.settings_licence),
            line = stringResource(R.string.settings_licence_line),
            onClick = { actions.openLink(LICENCE_URL) },
            tag = SettingsTags.LICENCE,
            external = true,
        )
        RowDivider()
        LinkRow(
            title = stringResource(R.string.settings_source),
            line = stringResource(R.string.settings_source_line),
            onClick = { actions.openLink(SOURCE_URL) },
            tag = SettingsTags.SOURCE,
            external = true,
        )
    }
}

/**
 * Whose work the app stands on, said where a player looks for it, and the way to the page that
 * gives every library and typeface its version and its licence. The icons and the sounds are the
 * app's own, so nobody is owed a line for them.
 */
@Composable
private fun CreditsSection(actions: SettingsActions, modifier: Modifier = Modifier) {
    SettingsSection(stringResource(R.string.settings_credits), modifier) {
        TextRow(
            title = stringResource(R.string.settings_credit_typefaces),
            line = stringResource(R.string.settings_credit_typefaces_line),
            tag = SettingsTags.CREDIT_TYPEFACES,
        )
        RowDivider()
        TextRow(
            title = stringResource(R.string.settings_credit_notes),
            line = stringResource(R.string.settings_credit_notes_line),
            tag = SettingsTags.CREDIT_NOTES,
        )
        RowDivider()
        LinkRow(
            title = stringResource(R.string.settings_licences),
            line = stringResource(R.string.settings_licences_line),
            onClick = actions.licences,
            tag = SettingsTags.LICENCES,
        )
    }
}

/** The licence's own text, and the app's code: pages outside the app, opened by the phone's browser. */
internal const val LICENCE_URL = "https://www.gnu.org/licenses/gpl-3.0.html"
internal const val SOURCE_URL = "https://github.com/fiorenzobrioni/thats-the-number"

@StringRes
private fun motionName(motion: Motion): Int = when (motion) {
    Motion.SYSTEM -> R.string.settings_as_phone
    Motion.LESS -> R.string.settings_motion_less
    Motion.FULL -> R.string.settings_motion_full
}

@StringRes
private fun themeName(mode: ThemeMode): Int = when (mode) {
    ThemeMode.SYSTEM -> R.string.settings_as_phone
    ThemeMode.LIGHT -> R.string.settings_theme_light
    ThemeMode.DARK -> R.string.settings_theme_dark
}

@StringRes
private fun dressName(palette: AppPalette): Int = when (palette) {
    AppPalette.PAPER -> R.string.settings_dress_paper
    AppPalette.VIVID -> R.string.settings_dress_vivid
}

@StringRes
private fun dressLine(palette: AppPalette): Int = when (palette) {
    AppPalette.PAPER -> R.string.settings_dress_paper_line
    AppPalette.VIVID -> R.string.settings_dress_vivid_line
}

@StringRes
private fun fontName(font: AppFont): Int = when (font) {
    AppFont.GOOGLE_SANS -> R.string.settings_font_google_sans
    AppFont.INTER -> R.string.settings_font_inter
    AppFont.SYSTEM -> R.string.settings_font_system
}

@StringRes
private fun fontLine(font: AppFont): Int = when (font) {
    AppFont.GOOGLE_SANS -> R.string.settings_font_google_sans_line
    AppFont.INTER -> R.string.settings_font_inter_line
    AppFont.SYSTEM -> R.string.settings_font_system_line
}

/** What the tests find the page's parts by. */
object SettingsTags {
    const val PAGE = "settings_page"
    const val BACK = "settings_back"
    const val HOW_TO_PLAY = "settings_how_to_play"
    const val TARGET_PICTURE = "settings_how_target"
    const val RIDDLE_PICTURE = "settings_how_riddle"
    const val SLIDE_PICTURE = "settings_how_slide"
    const val LATTICE_PICTURE = "settings_how_lattice"
    const val PLAY_GUIDED = "settings_play_guided"
    const val APP_LANGUAGE = "settings_app_language"
    const val HOME_CARD = "settings_home_card"
    const val SOUND = "settings_sound"
    const val HAPTICS = "settings_haptics"
    const val DATA = "settings_data"
    const val PRIVACY = "settings_privacy"
    const val VERSION = "settings_version"
    const val DEVELOPER = "settings_developer"
    const val COPYRIGHT = "settings_copyright"
    const val LICENCE = "settings_licence"
    const val SOURCE = "settings_source"
    const val CREDIT_TYPEFACES = "settings_credit_typefaces"
    const val CREDIT_NOTES = "settings_credit_notes"
    const val LICENCES = "settings_licences"
    const val LICENCES_PAGE = "settings_licences_page"

    fun level(kind: GameKind, level: Level) = "settings_level_${kind.name.lowercase()}_${level.name.lowercase()}"

    fun level(mode: SlideMode, level: Level) = "settings_level_${mode.name.lowercase()}_${level.name.lowercase()}"

    fun latticeNotes(notes: LatticeNotes) = "settings_lattice_notes_${notes.name.lowercase()}"

    fun motion(motion: Motion) = "settings_motion_${motion.name.lowercase()}"

    fun theme(mode: ThemeMode) = "settings_theme_${mode.name.lowercase()}"

    fun dress(palette: AppPalette) = "settings_dress_${palette.name.lowercase()}"

    fun font(font: AppFont) = "settings_font_${font.name.lowercase()}"
}
