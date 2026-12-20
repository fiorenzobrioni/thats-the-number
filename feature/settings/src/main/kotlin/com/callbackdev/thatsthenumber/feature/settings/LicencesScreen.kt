package com.callbackdev.thatsthenumber.feature.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.callbackdev.thatsthenumber.core.designsystem.theme.ScreenMargin
import com.callbackdev.thatsthenumber.core.designsystem.theme.balanced
import com.callbackdev.thatsthenumber.core.designsystem.theme.padding
import com.callbackdev.thatsthenumber.core.designsystem.theme.pageGutter

/**
 * One thing that ships and is not ours, or is ours under a licence: its name, what it gives (or,
 * for a library, its version), and its licence.
 */
internal data class Credit(@param:StringRes val name: Int, val gives: Gives, @param:StringRes val licence: Int)

/** What a credit's middle line says: a sentence of the page's, or a library's version, said as written. */
internal sealed interface Gives {
    data class Words(@param:StringRes val text: Int) : Gives

    data class Version(val version: String) : Gives
}

private val APP =
    listOf(Credit(R.string.licences_app_name, Gives.Words(R.string.licences_app_gives), R.string.licences_gpl))

private val TYPEFACES = listOf(
    Credit(R.string.licences_google_sans, Gives.Words(R.string.licences_google_sans_gives), R.string.licences_ofl),
    Credit(R.string.licences_inter, Gives.Words(R.string.licences_inter_gives), R.string.licences_ofl),
)

/**
 * Every library the app ships, each with the version the catalog gives it
 * (`gradle/libs.versions.toml`, through `BuildConfig`), all under the Apache License 2.0. A library
 * added to the app is added here.
 */
internal val LIBRARIES = listOf(
    R.string.licences_kotlin to BuildConfig.VERSION_KOTLIN,
    R.string.licences_coroutines to BuildConfig.VERSION_COROUTINES,
    R.string.licences_serialization to BuildConfig.VERSION_SERIALIZATION,
    R.string.licences_compose to BuildConfig.VERSION_COMPOSE_BOM,
    R.string.licences_activity to BuildConfig.VERSION_ACTIVITY,
    R.string.licences_lifecycle to BuildConfig.VERSION_LIFECYCLE,
    R.string.licences_navigation3 to BuildConfig.VERSION_NAVIGATION3,
    R.string.licences_room to BuildConfig.VERSION_ROOM,
    R.string.licences_datastore to BuildConfig.VERSION_DATASTORE,
    R.string.licences_hilt to BuildConfig.VERSION_HILT,
    R.string.licences_hilt_androidx to BuildConfig.VERSION_HILT_ANDROIDX,
    R.string.licences_glance to BuildConfig.VERSION_GLANCE,
    R.string.licences_work to BuildConfig.VERSION_WORK,
).map { (name, version) -> Credit(name, Gives.Version(version), R.string.licences_apache) }

/**
 * Licences and sources (PLANNING.md §7.22): the app's own licence, the typefaces (`licenses/`),
 * every library with its version and its licence, as each asks to be credited where the player can
 * read it, not only in a file of the repository; where the notes come from; and the sounds, the
 * app's own.
 */
@Composable
fun LicencesScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val arrived = rememberSaveable { mutableStateOf(false) }
    Surface(modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top)),
        ) {
            SettingsTopBar(stringResource(R.string.settings_licences), onBack)
            Column(
                Modifier
                    .fillMaxSize()
                    .testTag(SettingsTags.LICENCES_PAGE)
                    .verticalScroll(rememberScrollState())
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
                    .padding(pageGutter())
                    .padding(horizontal = ScreenMargin)
                    .padding(top = 8.dp, bottom = 40.dp),
                verticalArrangement = Arrangement.spacedBy(28.dp),
            ) {
                Text(
                    text = stringResource(R.string.licences_intro),
                    style = MaterialTheme.typography.bodyLarge.balanced(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp)
                        .arrive(0, arrived),
                )
                Credits(R.string.licences_section_app, APP, Modifier.arrive(1, arrived))
                Credits(R.string.settings_credit_typefaces, TYPEFACES, Modifier.arrive(2, arrived))
                Credits(R.string.licences_section_libraries, LIBRARIES, Modifier.arrive(3, arrived))
                Said(R.string.settings_credit_notes, R.string.settings_credit_notes_line, Modifier.arrive(4, arrived))
                Said(R.string.licences_section_sounds, R.string.licences_sounds, Modifier.arrive(5, arrived))
            }
        }
    }
}

@Composable
private fun Credits(@StringRes title: Int, credits: List<Credit>, modifier: Modifier) {
    SettingsSection(stringResource(title), modifier) {
        credits.forEachIndexed { i, credit ->
            if (i > 0) RowDivider()
            Column(
                Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true) {}
                    .padding(horizontal = 20.dp, vertical = 14.dp),
            ) {
                Text(stringResource(credit.name), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(2.dp))
                Text(
                    text = when (val gives = credit.gives) {
                        is Gives.Words -> stringResource(gives.text)
                        is Gives.Version -> gives.version
                    },
                    style = MaterialTheme.typography.bodyMedium.balanced(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(credit.licence),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

/** A section that only says something, in one paragraph. */
@Composable
private fun Said(@StringRes title: Int, @StringRes text: Int, modifier: Modifier) {
    SettingsSection(stringResource(title), modifier) {
        Text(
            text = stringResource(text),
            style = MaterialTheme.typography.bodyMedium.balanced(),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
        )
    }
}
